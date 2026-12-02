<template>
  <view class="app-tabbar">
    <view class="tabbar-inner">
      <view
        v-for="item in items"
        :key="item.key"
        class="tab-item"
        :class="{ active: current === item.key }"
        @click="go(item)"
      >
        <image
          class="tab-icon"
          :src="current === item.key ? item.activeIcon : item.icon"
          mode="aspectFit"
        />
        <text class="tab-label">{{ item.label }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
interface TabItem {
  key: string
  label: string
  icon: string
  activeIcon: string
  path: string
}

const props = defineProps<{ current: string }>()

const items: TabItem[] = [
  {
    key: 'home',
    label: '首页',
    icon: '/static/home.svg',
    activeIcon: '/static/home-fill.svg',
    path: '/pages/home/home',
  },
  {
    key: 'orders',
    label: '订单',
    icon: '/static/truck.svg',
    activeIcon: '/static/truck-fill.svg',
    path: '/pages/orders/orders',
  },
  {
    key: 'inventory',
    label: '库存',
    icon: '/static/inventory.svg',
    activeIcon: '/static/inventory-fill.svg',
    path: '/pages/inventory/inventory',
  },
  {
    key: 'profile',
    label: '我的',
    icon: '/static/profile.svg',
    activeIcon: '/static/profile-fill.svg',
    path: '/pages/profile/profile',
  },
]

function go(item: TabItem) {
  if (item.key === props.current) return
  uni.switchTab({ url: item.path })
}
</script>

<style lang="scss" scoped>
.app-tabbar {
  position: fixed;
  left: 50%;
  bottom: calc(20rpx + env(safe-area-inset-bottom));
  z-index: 99;
  width: 92%;
  transform: translateX(-50%);
}

.tabbar-inner {
  display: flex;
  align-items: center;
  justify-content: space-around;
  height: 112rpx;
  padding: 0 12rpx;
  background: #17171a;
  border: 1rpx solid rgba(255, 196, 0, 0.16);
  border-radius: 999rpx;
  box-shadow: 0 18rpx 48rpx rgba(23, 23, 26, 0.34);
}

.tab-item {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.tab-icon {
  width: 46rpx;
  height: 46rpx;
  transition: transform 0.18s ease;
}

.tab-item.active .tab-icon {
  transform: translateY(-2rpx) scale(1.08);
  animation: tab-pop 0.5s cubic-bezier(0.22, 1, 0.36, 1) both;
}

@keyframes tab-pop {
  0% {
    transform: translateY(0) scale(1);
  }
  35% {
    transform: translateY(-14rpx) scale(1.34);
  }
  55% {
    transform: translateY(2rpx) scale(0.92);
  }
  74% {
    transform: translateY(-6rpx) scale(1.14);
  }
  100% {
    transform: translateY(-2rpx) scale(1.08);
  }
}

.tab-label {
  font-size: 18rpx;
  color: rgba(255, 255, 255, 0.62);
}

.tab-item.active .tab-label {
  color: #ffc400;
  font-weight: 700;
}
</style>
