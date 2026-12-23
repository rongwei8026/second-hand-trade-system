#!/usr/bin/env bash
# 校园二手交易平台 一键部署脚本（Ubuntu 22.04 / 24.04，root 执行）
# 用法：
#   sudo bash install.sh
# 可选环境变量：
#   DB_PASSWORD=xxx JWT_SECRET=xxx ENABLE_NGINX=1 sudo -E bash install.sh
set -euo pipefail

APP_DIR=/opt/second-hand
APP_USER=secondhand
ENV_DIR=/etc/second-hand
ENV_FILE=${ENV_DIR}/second-hand.env
DB_NAME=${DB_NAME:-second_hand_trade}
DB_USER=${DB_USER:-secondhand}
DB_PASSWORD=${DB_PASSWORD:-}
REDIS_PASSWORD=${REDIS_PASSWORD:-}
JWT_SECRET=${JWT_SECRET:-}
SERVER_PORT=${SERVER_PORT:-8080}
ENABLE_NGINX=${ENABLE_NGINX:-1}
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [[ "${EUID}" -ne 0 ]]; then
  echo "请使用 root 执行：sudo bash install.sh"
  exit 1
fi

echo "[1/8] 安装运行环境（Java 17、MySQL、Redis、Nginx）..."
export DEBIAN_FRONTEND=noninteractive
apt-get update -y
apt-get install -y openjdk-17-jre-headless mysql-server redis-server nginx curl

echo "[2/8] 启动 MySQL 与 Redis..."
systemctl enable --now mysql
systemctl enable --now redis-server

if [[ -z "${DB_PASSWORD}" ]]; then
  DB_PASSWORD="$(openssl rand -base64 24 | tr -dc 'A-Za-z0-9' | head -c 18)"
fi
if [[ -z "${JWT_SECRET}" ]]; then
  JWT_SECRET="$(openssl rand -hex 32)"
fi

echo "[3/8] 创建数据库账号并导入初始化脚本..."
mysql <<SQL
CREATE USER IF NOT EXISTS '${DB_USER}'@'localhost' IDENTIFIED BY '${DB_PASSWORD}';
CREATE USER IF NOT EXISTS '${DB_USER}'@'127.0.0.1' IDENTIFIED BY '${DB_PASSWORD}';
ALTER USER '${DB_USER}'@'localhost' IDENTIFIED BY '${DB_PASSWORD}';
ALTER USER '${DB_USER}'@'127.0.0.1' IDENTIFIED BY '${DB_PASSWORD}';
GRANT ALL PRIVILEGES ON \`${DB_NAME}\`.* TO '${DB_USER}'@'localhost';
GRANT ALL PRIVILEGES ON \`${DB_NAME}\`.* TO '${DB_USER}'@'127.0.0.1';
FLUSH PRIVILEGES;
SQL
# init.sql 会 DROP/CREATE second_hand_trade 并写入演示数据；重复执行会把数据重置为初始状态
mysql --default-character-set=utf8mb4 < "${SCRIPT_DIR}/sql/init.sql"

echo "[4/8] 安装后端程序与配置..."
id -u "${APP_USER}" >/dev/null 2>&1 || useradd --system --home "${APP_DIR}" --shell /usr/sbin/nologin "${APP_USER}"
mkdir -p "${APP_DIR}/app" "${APP_DIR}/sql" "${ENV_DIR}"
cp "${SCRIPT_DIR}/app/second-hand-backend.jar" "${APP_DIR}/app/second-hand-backend.jar"
cp "${SCRIPT_DIR}/sql/init.sql" "${APP_DIR}/sql/init.sql"
chown -R "${APP_USER}:${APP_USER}" "${APP_DIR}"

cat > "${ENV_FILE}" <<EOF
SERVER_PORT=${SERVER_PORT}
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=${DB_NAME}
DB_USERNAME=${DB_USER}
DB_PASSWORD=${DB_PASSWORD}
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
REDIS_PASSWORD=${REDIS_PASSWORD}
JWT_SECRET=${JWT_SECRET}
JWT_EXPIRE=604800000
EOF
chmod 600 "${ENV_FILE}"

echo "[5/8] 注册并启动 systemd 服务..."
cp "${SCRIPT_DIR}/second-hand-backend.service" /etc/systemd/system/second-hand-backend.service
systemctl daemon-reload
systemctl enable second-hand-backend
systemctl restart second-hand-backend

echo "[6/8] 配置 Nginx..."
if [[ "${ENABLE_NGINX}" == "1" ]]; then
  cp "${SCRIPT_DIR}/nginx/second-hand.conf" /etc/nginx/conf.d/second-hand.conf
  rm -f /etc/nginx/sites-enabled/default
  nginx -t
  systemctl enable nginx
  systemctl reload nginx || systemctl restart nginx
  if command -v ufw >/dev/null 2>&1; then
    ufw allow 80/tcp >/dev/null 2>&1 || true
  fi
else
  if command -v ufw >/dev/null 2>&1; then
    ufw allow "${SERVER_PORT}/tcp" >/dev/null 2>&1 || true
  fi
fi

echo "[7/8] 等待后端启动..."
READY=0
for i in $(seq 1 45); do
  if curl -fsS "http://127.0.0.1:${SERVER_PORT}/api/product/list" >/dev/null 2>&1; then
    READY=1
    break
  fi
  sleep 1
done
if [[ "${READY}" != "1" ]]; then
  echo "后端启动失败，最近日志："
  journalctl -u second-hand-backend -n 80 --no-pager || true
  exit 1
fi

echo "[8/8] 部署完成！"
PUBLIC_IP="$(curl -s --max-time 5 https://api.ipify.org || true)"
echo "----------------------------------------------"
echo "服务器公网 IP（自动探测，可能为空）：${PUBLIC_IP}"
if [[ "${ENABLE_NGINX}" == "1" ]]; then
  echo "买家端（手机）：http://${PUBLIC_IP:-服务器IP}/buyer/"
  echo "卖家端（电脑）：http://${PUBLIC_IP:-服务器IP}/seller/"
  echo "接口地址示例  ：http://${PUBLIC_IP:-服务器IP}/api/product/list"
else
  echo "买家端（手机）：http://${PUBLIC_IP:-服务器IP}:${SERVER_PORT}/buyer/"
  echo "卖家端（电脑）：http://${PUBLIC_IP:-服务器IP}:${SERVER_PORT}/seller/"
fi
echo "接口文档      ：http://${PUBLIC_IP:-服务器IP}/swagger-ui.html"
echo "演示账号      ：卖家 seller / 123456，买家 buyer / 123456"
echo "数据库密码保存在 ${ENV_FILE}（仅 root 可读）"
echo "----------------------------------------------"
echo "请确认云服务器安全组已放行 80 端口（若 ENABLE_NGINX=0 则放行 ${SERVER_PORT} 端口）。"