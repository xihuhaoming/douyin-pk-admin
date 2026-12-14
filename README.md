# 古墓夺宝运营后台

基于 `douyin_pk` 游戏服务使用的 MySQL / Redis 数据，提供对局与观众查询、积分补发、礼物补录和操作审计。

## 目录

```text
douyin_pk_admin/
├── backend/      # Spring Boot 3.2 后端，直连 douyin_pk 库与同一个 Redis
├── admin/        # Vue 3 + Element Plus 管理后台
└── miniapp/      # 原模板遗留目录，本项目未使用
```

## 配置

后端读取环境变量（或在 `backend/.env.properties` 本地配置，该文件已被 git 忽略）：

| 变量 | 说明 | 默认值 |
|---|---|---|
| `MYSQL_ADDRESS` | 抖音云 MySQL 地址 `host:port` | `127.0.0.1:3306` |
| `MYSQL_USERNAME` | 数据库用户名 | `root` |
| `MYSQL_PASSWORD` | 数据库密码 | 空 |
| `MYSQL_DATABASE` | 库名 | `douyin_pk` |
| `REDIS_ADDRESS` / `REDIS_PORT` / `REDIS_PASSWORD` | 与游戏服务同一个 Redis | `127.0.0.1:6379` |
| `PK_ADMIN_TOKEN` | 后台访问 Token，未配置时接口全部拒绝 | `douyin-pk-admin` |

游戏服务的业务表由 `douyin_pk` 启动时创建；本服务启动时只补一张 `admin_operation_log` 审计表。

## 启动

```bash
cd backend
mvn spring-boot:run     # http://localhost:8081

cd ../admin
npm install
npm run dev             # http://localhost:5174，/api 代理到 8081
```

登录页输入 `PK_ADMIN_TOKEN` 的值。

## 功能

- 运营概览：最近对局数、积分池、红蓝胜场
- 对局数据：列表 + 详情（固定落库的送礼榜 `match_player`）
- 观众数据：列表 + 详情（累计送礼、段位、送礼明细、历史战绩）
- 积分补发：`point_account` + `point_ledger` 同事务，`request_id` 幂等
- 礼物补录：`viewer_gift_record.msg_id` 幂等，同时累加 `viewer_profile` 并同步 Redis 局内榜
- 数据对账：DB 累计送礼分 vs Redis 局内贡献分
- 操作日志：所有补发/补录留痕
