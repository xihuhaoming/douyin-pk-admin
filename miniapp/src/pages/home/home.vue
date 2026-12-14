<template>
  <view class="home-page">
    <view class="header" :class="{ collapsed }">
      <view class="status-bar"></view>

      <view class="header-main">
        <view class="header-top">
          <view class="header-text">
            <view class="greeting">{{ greeting }}，{{ userName }}</view>
            <view class="sub-greeting">今天有 6 单待配送，注意安全</view>
          </view>
          <view class="avatar">🐶</view>
        </view>

        <view class="stats">
          <view class="stat-card" v-for="item in stats" :key="item.label">
            <view class="stat-value">{{ item.value }}</view>
            <view class="stat-label">{{ item.label }}</view>
          </view>
        </view>
      </view>
    </view>

    <view class="content" :class="{ collapsed }">
      <view class="notice-card" @click="goOrders">
        <image class="notice-icon" src="/static/notice-truck.svg" mode="aspectFit" />
        <view class="notice-info">
          <view class="notice-title">今日 6 单待配送</view>
          <view class="notice-sub">出发前核对货物与收货地址</view>
        </view>
        <view class="notice-btn">去查看</view>
      </view>

      <view class="section">
        <view class="section-title">快捷操作</view>
        <view class="quick-grid">
          <view
            class="quick-item"
            v-for="item in quickActions"
            :key="item.label"
            @click="handleQuick(item)"
          >
            <view class="quick-icon">
              <image class="quick-icon-img" :src="item.icon" mode="aspectFit" />
            </view>
            <text class="quick-label">{{ item.label }}</text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-head">
          <view class="section-title">今日待办</view>
          <text class="more" @click="goOrders">全部订单</text>
        </view>

        <view
          class="order-card"
          v-for="order in orders"
          :key="order.id"
          @click="goOrders"
        >
          <view class="order-top">
            <text class="order-customer">{{ order.customer }}</text>
            <text
              class="order-status"
              :class="{ 'is-progress': order.status === '配送中' }"
            >
              {{ order.status }}
            </text>
          </view>
          <view class="order-address">{{ order.address }}</view>
          <view class="order-bottom">
            <text class="order-goods">{{ order.goods }}</text>
            <text class="order-time">{{ order.time }}</text>
          </view>
        </view>
      </view>
    </view>

    <app-tab-bar current="home" />
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onPageScroll, onShow } from '@dcloudio/uni-app'

interface QuickAction {
  icon: string
  label: string
  url?: string
}

interface DeliveryOrder {
  id: number
  customer: string
  address: string
  goods: string
  status: string
  time: string
}

const userName = ref('张师傅')
const collapsed = ref(false)

onPageScroll((event) => {
  collapsed.value = event.scrollTop > 24
})

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 12) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const stats = [
  { label: '今日订单', value: 12 },
  { label: '待配送', value: 6 },
  { label: '已送达', value: 5 },
  { label: '库存预警', value: 2 },
]

const quickActions: QuickAction[] = [
  { icon: '/static/quick-order.svg', label: '我的订单', url: '/pages/orders/orders' },
  { icon: '/static/quick-stock.svg', label: '随身库存', url: '/pages/inventory/inventory' },
  { icon: '/static/menu-printer.svg', label: '打印送货单' },
  { icon: '/static/menu-user.svg', label: '个人中心', url: '/pages/profile/profile' },
]

const orders: DeliveryOrder[] = [
  {
    id: 1,
    customer: '城东工地 · 王工',
    address: '东城区建设路 88 号',
    goods: '水泥 20 袋 / 钢筋 5 捆',
    status: '待配送',
    time: '10:30 前',
  },
  {
    id: 2,
    customer: '锦绣家园 · 李经理',
    address: '高新区锦绣路 12 号',
    goods: '瓷砖 30 箱',
    status: '配送中',
    time: '14:00 前',
  },
  {
    id: 3,
    customer: '老陈建材 · 陈老板',
    address: '建材市场 A 区 6 号',
    goods: '防水涂料 8 桶',
    status: '待配送',
    time: '16:30 前',
  },
]

onShow(() => {
  uni.hideTabBar({ animation: false })

  const token = uni.getStorageSync('peisong_token')
  if (!token) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }

  const stored = uni.getStorageSync('peisong_user') as { name?: string } | null
  if (stored && stored.name) {
    userName.value = stored.name
  }
})

function handleQuick(item: QuickAction) {
  if (item.url) {
    uni.switchTab({ url: item.url })
  } else {
    uni.showToast({ title: '功能建设中', icon: 'none' })
  }
}

function goOrders() {
  uni.switchTab({ url: '/pages/orders/orders' })
}
</script>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  padding-bottom: 200rpx;
  background: #f7f5f0;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 20;
  height: calc(var(--status-bar-height) + 500rpx);
  background: #17171a;
  border-radius: 0 0 48rpx 48rpx;
  overflow: hidden;
  transition: height 0.26s cubic-bezier(0.4, 0, 0.2, 1),
    border-radius 0.26s ease, box-shadow 0.26s ease;
}

.header.collapsed {
  height: calc(var(--status-bar-height) + 120rpx);
  border-radius: 0 0 24rpx 24rpx;
  box-shadow: 0 12rpx 32rpx rgba(23, 23, 26, 0.2);
}

.header::after {
  content: '';
  position: absolute;
  right: -160rpx;
  top: -190rpx;
  width: 460rpx;
  height: 460rpx;
  background: linear-gradient(140deg, #ffdb4d 0%, #ffc400 60%, #ffb000 100%);
  border-radius: 50%;
  opacity: 0.14;
}

.status-bar {
  position: relative;
  z-index: 1;
  height: var(--status-bar-height);
}

.header-main {
  position: relative;
  z-index: 1;
  box-sizing: border-box;
  height: 500rpx;
  padding: 28rpx 32rpx 40rpx;
  transition: height 0.26s cubic-bezier(0.4, 0, 0.2, 1),
    padding 0.26s ease;
}

.header.collapsed .header-main {
  display: flex;
  flex-direction: column;
  justify-content: center;
  height: 120rpx;
  padding: 0 32rpx;
}

.header-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.greeting {
  font-size: 44rpx;
  font-weight: 900;
  color: #ffffff;
  transition: font-size 0.2s ease;
}

.header.collapsed .greeting {
  font-size: 32rpx;
}

.sub-greeting {
  max-height: 60rpx;
  margin-top: 8rpx;
  overflow: hidden;
  font-size: 24rpx;
  color: #a9a29a;
  transition: max-height 0.26s ease, margin-top 0.26s ease, opacity 0.15s ease;
}

.header.collapsed .sub-greeting {
  max-height: 0;
  margin-top: 0;
  opacity: 0;
}

.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 88rpx;
  height: 88rpx;
  background: #ffc400;
  border: 4rpx solid rgba(255, 255, 255, 0.14);
  border-radius: 50%;
  font-size: 44rpx;
  transition: width 0.2s ease, height 0.2s ease, font-size 0.2s ease;
}

.header.collapsed .avatar {
  width: 64rpx;
  height: 64rpx;
  font-size: 32rpx;
}

.stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
  max-height: 340rpx;
  margin-top: 36rpx;
  overflow: hidden;
  transition: max-height 0.26s ease, margin-top 0.26s ease, opacity 0.15s ease;
}

.header.collapsed .stats {
  max-height: 0;
  margin-top: 0;
  opacity: 0;
}

.stat-card {
  padding: 24rpx;
  background: rgba(255, 255, 255, 0.06);
  border: 1rpx solid rgba(255, 196, 0, 0.16);
  border-radius: 24rpx;
}

.stat-value {
  font-size: 44rpx;
  font-weight: 900;
  color: #ffc400;
}

.stat-label {
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #9c958b;
}

.content {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 532rpx);
  transition: padding-top 0.26s cubic-bezier(0.4, 0, 0.2, 1);
}

.content.collapsed {
  padding-top: calc(var(--status-bar-height) + 152rpx);
}

.notice-card {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 36rpx;
  padding: 28rpx 30rpx;
  background: linear-gradient(120deg, #ffdb4d 0%, #ffc400 60%, #ffb000 100%);
  border-radius: 28rpx;
  box-shadow: 0 16rpx 36rpx rgba(255, 180, 0, 0.28);
}

.notice-icon {
  flex: none;
  width: 64rpx;
  height: 64rpx;
  margin-right: 20rpx;
}

.notice-info {
  flex: 1;
}

.notice-title {
  font-size: 30rpx;
  font-weight: 900;
  color: #17171a;
}

.notice-sub {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: rgba(23, 23, 26, 0.66);
}

.notice-btn {
  flex: none;
  padding: 10rpx 24rpx;
  background: #17171a;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: #ffc400;
}

.section {
  margin-bottom: 36rpx;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-title {
  font-size: 32rpx;
  font-weight: 800;
  color: #17171a;
}

.more {
  font-size: 24rpx;
  color: #948d82;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
  margin-top: 20rpx;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx 8rpx;
  background: #fffdf8;
  border: 1rpx solid #ede7da;
  border-radius: 24rpx;
}

.quick-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52rpx;
  height: 52rpx;
}

.quick-icon-img {
  width: 52rpx;
  height: 52rpx;
}

.quick-label {
  font-size: 22rpx;
  color: #5b564e;
}

.order-card {
  margin-top: 20rpx;
  padding: 28rpx;
  background: #fffdf8;
  border: 1rpx solid #ede7da;
  border-radius: 28rpx;
  box-shadow: 0 10rpx 24rpx rgba(23, 23, 26, 0.04);
}

.order-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.order-customer {
  font-size: 28rpx;
  font-weight: 700;
  color: #17171a;
}

.order-status {
  padding: 6rpx 16rpx;
  background: #fff1bf;
  border-radius: 999rpx;
  font-size: 20rpx;
  font-weight: 600;
  color: #7a5a00;
}

.order-status.is-progress {
  background: #17171a;
  color: #ffc400;
}

.order-address {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #948d82;
}

.order-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18rpx;
}

.order-goods {
  font-size: 24rpx;
  color: #5b564e;
}

.order-time {
  font-size: 22rpx;
  color: #b3aba0;
}
</style>
