# 校园二手交易平台

一个单人完成的校园二手交易系统：买家在手机 H5 浏览下单，卖家在 PC 后台管理商品和订单，并通过 WebSocket 实时收到新订单通知。

## 技术栈

- 后端：Spring Boot 3.3、Java 17、MyBatis-Plus、MySQL 8、Redis、WebSocket、JWT、Springdoc
- 买家端：Vue 3、Vite、Vant 4、Axios
- 卖家端：Vue 3、Vite、Element Plus、Axios
- 部署：Nginx、云服务器

## 目录

```text
backend/            后端
frontend-buyer/     买家移动端 H5
frontend-seller/    卖家 PC 后台
sql/init.sql        数据库初始化脚本
docs/               文档
```

## 快速开始

1. 在 MySQL 中执行 `sql/init.sql`。
2. 修改 `backend/src/main/resources/application-dev.yml` 的数据库账号密码。
3. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

4. 启动买家端：

```bash
cd frontend-buyer
npm install
npm run dev
```

5. 启动卖家端：

```bash
cd frontend-seller
npm install
npm run dev
```

## 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 卖家 | seller | 123456 |
| 买家 | buyer | 123456 |

## 核心业务链路

```text
买家下单 -> 事务生成订单 + 扣库存 + 写消息 -> WebSocket 推送给卖家
卖家发货 -> 更新订单状态 + 写消息 -> WebSocket 推送给买家
```

详细说明见 `docs/` 与项目根目录外的《校园二手交易平台-完整实现指南.md》。
