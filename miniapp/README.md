# 配送员端（uni-app）

## 页面

- 登录：`src/pages/login/login.vue`（黑黄主题，模拟登录）
- 首页：`src/pages/home/home.vue`
- 订单：`src/pages/orders/orders.vue`
- 库存：`src/pages/inventory/inventory.vue`
- 我的：`src/pages/profile/profile.vue`

## 运行

```bash
cd miniapp
npm install
npm run dev:h5
```

微信小程序：

```bash
npm run dev:mp-weixin
```

然后用微信开发者工具导入 `miniapp/dist/dev/mp-weixin`，并在 `src/manifest.json` 填入你的小程序 appid。

## 说明

- 视觉主题：墨黑 + 亮黄（`#17171A` / `#FFC400`），色板变量在 `src/uni.scss`。
- 登录目前是前端模拟，下一步接后端 `/api/auth/login` 或微信手机号授权。
- 吉祥物是 CSS 占位，拿到 3D 图后替换登录页 `.mascot-card` 区域。
- UI 生成提示词见 `docs/ui-prompts.md`。
