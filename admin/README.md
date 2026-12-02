# 管理后台（admin）

建材商户进销存 SaaS 的商家管理后台，Kova 风格：白色侧栏、浅灰底、细边框卡片、黑色主按钮。

## 技术栈

- Vue 3 + Vite 5 + TypeScript
- Element Plus（主色覆盖为 `#111827`）
- Pinia + Vue Router
- Sass

## 启动

```bash
cd admin
npm install
npm run dev
```

默认地址 `http://localhost:5174`，`/api` 已代理到后端 `http://localhost:8081`。

演示账号：`admin` / `123456`（当前为前端 mock，尚未接入 `/api/auth/login`）。

构建与类型检查：

```bash
npm run build
```

## 目录结构

```text
admin/
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── src/
    ├── App.vue
    ├── main.ts
    ├── env.d.ts
    ├── layout/index.vue        # 侧栏 + 顶栏 + 内容区
    ├── router/index.ts         # 路由与登录/权限守卫
    ├── stores/auth.ts          # 登录态、权限判断（含演示账号）
    ├── styles/index.scss       # 全局样式与 Element Plus 主题覆盖
    ├── types/auth.ts
    └── views/
        ├── login/index.vue
        ├── dashboard/index.vue
        ├── merchants/index.vue
        ├── orders/index.vue
        ├── inventory/index.vue
        ├── settings/index.vue
        └── error/
            ├── 403.vue
            └── 404.vue
```

## 页面

| 路由 | 页面 | 权限标识 |
|---|---|---|
| `/login` | 登录 | 公开 |
| `/dashboard` | 运营概览 | `dashboard:view` |
| `/merchants` | 商户管理 | `merchant:view` |
| `/orders` | 订单管理 | `order:view` |
| `/inventory` | 库存管理 | `inventory:view` |
| `/settings` | 系统设置 | `settings:view` |
| `/403` | 无权访问 | 公开 |
| `*` | 404 | 公开 |

## 说明

- 列表数据目前为本地示例数据，后续替换为后端接口。
- 登录成功后写入 `localStorage`（`peisong_admin_token`、`peisong_admin_user`），退出时清除。
- 无权限访问会跳转 `/403`；未登录访问受保护页面会带 `redirect` 参数跳转登录页。
