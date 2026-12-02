<template>
  <view class="tab-page">
    <view class="page-header" :class="{ collapsed }">
      <view class="status-bar"></view>

      <view class="header-main">
        <view class="header-title">我的订单</view>
        <view class="header-sub">今天有 6 单待配送</view>

        <view class="filter-row">
          <view
            v-for="tab in tabs"
            :key="tab"
            class="filter-item"
            :class="{ active: activeTab === tab }"
            @click="activeTab = tab"
          >
            {{ tab }}
          </view>
        </view>
      </view>
    </view>

    <view class="page-body" :class="{ collapsed }">
      <view class="order-card" v-for="order in filteredOrders" :key="order.id">
        <view class="order-head">
          <text class="customer">{{ order.customer }}</text>
          <text
            class="status"
            :class="{
              progress: order.status === '配送中',
              done: order.status === '已送达',
            }"
          >
            {{ order.status }}
          </text>
        </view>

        <view class="address">{{ order.address }}</view>
        <view class="goods">{{ order.goods }}</view>

        <view class="footer">
          <text class="time">要求送达：{{ order.time }}</text>
          <button class="action-btn" size="mini" @click="handleDeliver(order)">
            去配送
          </button>
        </view>
      </view>

      <view v-if="filteredOrders.length === 0" class="empty">
        <text class="empty-icon">📭</text>
        <text class="empty-text">暂无{{ activeTab }}订单</text>
      </view>
    </view>

    <app-tab-bar current="orders" />
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onPageScroll, onShow } from '@dcloudio/uni-app'

interface Order {
  id: number
  customer: string
  address: string
  goods: string
  status: string
  time: string
}

const tabs = ['待配送', '配送中', '已送达']
const activeTab = ref('待配送')
const collapsed = ref(false)

onPageScroll((event) => {
  collapsed.value = event.scrollTop > 24
})

const orders: Order[] = [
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
  {
    id: 4,
    customer: '滨江花园 · 赵姐',
    address: '滨江区江滨路 6 号',
    goods: '腻子粉 15 袋',
    status: '已送达',
    time: '09:00 前',
  },
]

const filteredOrders = computed(() =>
  orders.filter((order) => order.status === activeTab.value),
)

onShow(() => {
  uni.hideTabBar({ animation: false })
})

function handleDeliver(order: Order) {
  uni.showToast({ title: `开始配送：${order.customer}`, icon: 'none' })
}
</script>

<style lang="scss" scoped>
.tab-page {
  min-height: 100vh;
  padding-bottom: 200rpx;
  background: #f7f5f0;
}

.page-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 20;
  height: calc(var(--status-bar-height) + 280rpx);
  background: #17171a;
  border-radius: 0 0 48rpx 48rpx;
  overflow: hidden;
  transition: height 0.26s cubic-bezier(0.4, 0, 0.2, 1),
    border-radius 0.26s ease, box-shadow 0.26s ease;
}

.page-header.collapsed {
  height: calc(var(--status-bar-height) + 120rpx);
  border-radius: 0 0 24rpx 24rpx;
  box-shadow: 0 12rpx 32rpx rgba(23, 23, 26, 0.2);
}

.page-header::after {
  content: '';
  position: absolute;
  right: -170rpx;
  top: -180rpx;
  width: 420rpx;
  height: 420rpx;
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
  height: 280rpx;
  padding: 28rpx 32rpx 0;
  transition: height 0.26s cubic-bezier(0.4, 0, 0.2, 1),
    padding-top 0.26s ease;
}

.page-header.collapsed .header-main {
  display: flex;
  flex-direction: column;
  justify-content: center;
  height: 120rpx;
  padding-top: 0;
}

.header-title {
  font-size: 44rpx;
  font-weight: 900;
  color: #ffffff;
  transition: font-size 0.2s ease;
}

.page-header.collapsed .header-title {
  font-size: 32rpx;
}

.header-sub {
  max-height: 60rpx;
  margin-top: 8rpx;
  overflow: hidden;
  font-size: 24rpx;
  color: #a9a29a;
  transition: max-height 0.26s ease, margin-top 0.26s ease, opacity 0.15s ease;
}

.filter-row {
  display: flex;
  gap: 16rpx;
  max-height: 100rpx;
  margin-top: 32rpx;
  overflow: hidden;
  transition: max-height 0.26s ease, margin-top 0.26s ease, opacity 0.15s ease;
}

.page-header.collapsed .header-sub,
.page-header.collapsed .filter-row {
  max-height: 0;
  margin-top: 0;
  opacity: 0;
}

.filter-item {
  padding: 12rpx 28rpx;
  background: rgba(255, 255, 255, 0.07);
  border: 1rpx solid rgba(255, 255, 255, 0.12);
  border-radius: 999rpx;
  font-size: 24rpx;
  color: #c9c2b8;
}

.filter-item.active {
  background: #ffc400;
  border-color: #ffc400;
  color: #17171a;
  font-weight: 700;
}

.page-body {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 312rpx);
  transition: padding-top 0.26s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-body.collapsed {
  padding-top: calc(var(--status-bar-height) + 152rpx);
}

.order-card {
  margin-bottom: 20rpx;
  padding: 28rpx;
  background: #fffdf8;
  border: 1rpx solid #ede7da;
  border-radius: 28rpx;
  box-shadow: 0 10rpx 24rpx rgba(23, 23, 26, 0.04);
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.customer {
  font-size: 30rpx;
  font-weight: 700;
  color: #17171a;
}

.status {
  padding: 6rpx 16rpx;
  background: #fff1bf;
  border-radius: 999rpx;
  font-size: 20rpx;
  font-weight: 600;
  color: #7a5a00;
}

.status.progress {
  background: #17171a;
  color: #ffc400;
}

.status.done {
  background: #f1ece2;
  color: #948d82;
}

.address {
  margin-top: 14rpx;
  font-size: 24rpx;
  color: #948d82;
}

.goods {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #5b564e;
}

.footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 24rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f3ede1;
}

.time {
  font-size: 22rpx;
  color: #b3aba0;
}

.action-btn {
  margin: 0;
  padding: 0 30rpx;
  height: 56rpx;
  line-height: 56rpx;
  background: #ffc400;
  color: #17171a;
  border: none;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 800;
}

.action-btn::after {
  border: none;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 160rpx;
}

.empty-icon {
  font-size: 80rpx;
}

.empty-text {
  margin-top: 20rpx;
  font-size: 26rpx;
  color: #b3aba0;
}
</style>
