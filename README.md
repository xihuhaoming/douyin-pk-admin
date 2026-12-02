# 建材进销存 SaaS（MVP）

## 目录结构

```text
pei_song/
├── backend/              # Java Spring Boot 后端
│   ├── pom.xml
│   └── src/
├── admin/                # 商家管理后台（Vue 3 + Element Plus）
│   ├── package.json
│   └── src/
├── miniapp/              # 配送员端（uni-app + Vue 3 + wot-design-uni）
│   ├── package.json
│   └── src/
├── docker-compose.yml    # 本地 MySQL（宿主机 3307）
└── README.md
```

## 当前范围

- 后端：Spring Boot 3.2 + MyBatis-Plus + MySQL 8 + Flyway
- 后端已实现：商户基础 CRUD、统一响应、参数校验、全局异常、CORS
- 管理后台：登录、运营概览、商户、订单、库存、系统设置、403/404
- 配送员端：登录、首页、订单、库存、我的
- 暂未包含：登录鉴权接口、多租户拦截、商品/客户、库存流水、订单接口、打印

## 环境要求

- JDK 17
- Maven 3.9+
- Docker

## 启动后端

```bash
# 1. 在项目根目录启动 MySQL（宿主机 3307，避免和已有 3306 冲突）
docker compose up -d --wait

# 2. 进入后端目录，用 JDK 17 启动
cd backend
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
mvn spring-boot:run
```

默认端口是 `8081`（本机 8080 已被其他应用占用）。如果 8080 空闲，可以这样切回：

```bash
SERVER_PORT=8080 mvn spring-boot:run
```

## 启动管理后台

```bash
cd admin
npm install
npm run dev
```

访问 `http://localhost:5174`，演示账号 `admin` / `123456`。`/api` 已代理到 `http://localhost:8081`。

## 启动配送员端

```bash
cd miniapp
npm install

# H5 调试
npm run dev:h5

# 微信小程序：产物在 dist/dev/mp-weixin，用微信开发者工具导入
npm run dev:mp-weixin
```

配送员端说明见 `miniapp/README.md`。

## 测试

```bash
cd backend
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
mvn test
```

测试使用 Testcontainers 启动临时 MySQL，不需要提前建库。

## 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | /api/health | 健康检查 |
| POST | /api/merchants | 创建商户 |
| GET | /api/merchants | 商户列表 |
| GET | /api/merchants/{id} | 商户详情 |

创建示例：

```bash
curl http://localhost:8081/api/health

curl -X POST http://localhost:8081/api/merchants \
  -H 'Content-Type: application/json' \
  -d '{"name":"测试建材商","contactName":"张三","contactPhone":"13800138000"}'
```

## 下一步

1. 登录鉴权（JWT / Sa-Token）+ 商户成员
2. MyBatis-Plus 租户插件，`merchant_id` 自动隔离
3. 商品、客户、仓库
4. 库存：入库、调拨、流水、锁定
5. 开单与配送员小程序接口
6. 送货单/小票打印
