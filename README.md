# 校园二手交易平台

一个单人完成的校园二手交易系统：买家在手机 H5 浏览商品、下单、确认收货；卖家在 PC 后台管理商品、处理订单、标记发货；系统通过 WebSocket 实时推送新订单 / 发货 / 完成通知，并持久化到消息表。

## 技术栈

- 后端：Spring Boot 3.3、Java 17、MyBatis-Plus、MySQL 8、Redis、WebSocket、JWT、Springdoc
- 买家端：Vue 3、Vite、Vant 4、Axios（手机 H5，访问路径 `/buyer/`）
- 卖家端：Vue 3、Vite、Element Plus、Axios（PC 后台，访问路径 `/seller/`）
- 部署：单 Jar（内嵌两个前端）+ Nginx 整体反代 + systemd + 云服务器

## 目录

```text
backend/            后端（含 PageController 单 Jar 页面转发、prod 环境变量配置）
frontend-buyer/     买家移动端 H5
frontend-seller/    卖家 PC 后台
sql/init.sql        数据库初始化脚本（建库建表 + 演示账号/商品）
deploy/             构建脚本、Nginx 配置、systemd 服务、一键部署脚本、部署产物
docs/               接口文档、接口与代码对照、部署文档、答辩准备、自查清单、验收交付说明
```

## 已实现功能

- 用户：买家/卖家登录、买家注册、JWT 鉴权、`@RequireRole` 角色控制
- 商品：卖家新增 / 修改 / 删除 / 上下架、买家列表搜索、商品详情、越权校验
- 订单：买家下单（事务 + 条件扣库存防超卖）、卖家/买家订单列表（带商品明细）、卖家发货、买家确认收货
- 消息：`message` 表持久化通知、消息列表、单条/全部已读
- 实时通知：WebSocket 定向推送 `new_order`、`shipped`、`completed`，断线自动重连
- 部署：单 Jar 内嵌前端、history 路由刷新转发、Nginx 整体反代、一键部署脚本

## 快速开始（本地开发）

1. 在 MySQL 中执行 `sql/init.sql`（默认库名 `second_hand_trade`）。
2. 启动 Redis（可选，不影响下单）。
3. 启动后端（数据库密码默认 `123456`，可用环境变量 `DB_PASSWORD` 覆盖）：

   ```bash
   cd backend
   mvn spring-boot:run
   ```

4. 启动买家端：

   ```bash
   cd frontend-buyer
   npm install
   npm run dev        # http://localhost:5173
   ```

5. 启动卖家端：

   ```bash
   cd frontend-seller
   npm install
   npm run dev        # http://localhost:5174
   ```

## 一键生产构建（单 Jar + 部署包）

Windows PowerShell：

```powershell
powershell -ExecutionPolicy Bypass -File .\deploy\build-prod.ps1
```

产物：

- `deploy/dist/second-hand-backend.jar`：内嵌两个前端的单 Jar
- `deploy/dist/second-hand-trade-deploy.tar.gz`：上传云服务器的部署包

本地以生产模式运行：

```powershell
$env:DB_PASSWORD = '123456'
java -jar .\deploy\dist\second-hand-backend.jar --spring.profiles.active=prod
# 买家端 http://localhost:8080/buyer/
# 卖家端 http://localhost:8080/seller/
```

## 部署到云服务器

上传 `deploy/dist/second-hand-trade-deploy.tar.gz` 到服务器后：

```bash
tar -xzf second-hand-trade-deploy.tar.gz
cd second-hand-deploy
sudo bash install.sh
```

详细步骤、验证方法、常见问题见 `docs/部署文档.md`。

## 演示账号

| 角色 | 账号 | 密码 | 入口 |
| --- | --- | --- | --- |
| 卖家 | seller | 123456 | `/seller/` |
| 买家 | buyer | 123456 | `/buyer/` |

## 远程仓库

- Gitee（主仓库）：https://gitee.com/wide-receiver/second-hand-trade-system
- GitHub（镜像）：https://github.com/rongwei8026/second-hand-trade-system
- 分支：`main`（稳定版）、`dev`（开发分支）

## 核心业务链路

```text
买家下单 ──事务──▶ 扣库存(product) + 生成订单(order) + 写明细(order_item) + 写消息(message:new_order)
                   └─ 事务提交后 ─▶ WebSocket 推送卖家 new_order

卖家发货 ──事务──▶ 更新订单 status 0→1 + 写消息(message:shipped)
                   └─ 事务提交后 ─▶ WebSocket 推送买家 shipped

买家确认收货 ──▶ 更新订单 status 1→2 + 写消息(message:completed)
                   └─ 事务提交后 ─▶ WebSocket 推送卖家 completed
```

## 文档

- `docs/接口与代码对照.md`：验收要求 3，逐接口列出前端触发位置、完整 URL、后端 Controller/Service/Mapper、数据库表与作用
- `docs/接口文档.md`：接口参数、返回、WebSocket 报文
- `docs/部署文档.md`：云服务器一键部署、异网验证、运维排查
- `docs/答辩准备.md`：演示顺序、高频提问回答
- `docs/自查清单.md`：四项验收标准逐条自查与自动化回归结果
- `docs/验收交付说明.md`：当前完成度、剩余待办（需要你提供服务器信息）