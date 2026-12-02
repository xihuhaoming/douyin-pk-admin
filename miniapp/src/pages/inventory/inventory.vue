<template>
  <view class="tab-page">
    <view class="page-header" :class="{ collapsed }">
      <view class="status-bar"></view>

      <view class="header-main">
        <view class="header-title">随身库存</view>
        <view class="header-sub">车上现有 4 种建材</view>

        <view class="summary-row">
          <view class="summary-card">
            <text class="summary-value">4</text>
            <text class="summary-label">品类</text>
          </view>
          <view class="summary-card">
            <text class="summary-value">86</text>
            <text class="summary-label">总件数</text>
          </view>
          <view class="summary-card warn">
            <text class="summary-value">2</text>
            <text class="summary-label">库存预警</text>
          </view>
        </view>
      </view>
    </view>

    <view class="page-body" :class="{ collapsed }">
      <view class="stock-card" v-for="item in stocks" :key="item.name">
        <view class="stock-icon">
          <image class="stock-icon-img" :src="item.icon" mode="aspectFit" />
        </view>

        <view class="stock-info">
          <view class="stock-name">{{ item.name }}</view>
          <view class="stock-spec">{{ item.spec }}</view>
        </view>

        <view class="stock-right">
          <view class="stock-qty" :class="{ low: item.qty <= item.warn }">
            {{ item.qty }} {{ item.unit }}
          </view>
          <view v-if="item.qty <= item.warn" class="stock-warn">库存偏低</view>
        </view>
      </view>
    </view>

    <app-tab-bar current="inventory" />
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onPageScroll, onShow } from '@dcloudio/uni-app'

interface StockItem {
  icon: string
  name: string
  spec: string
  qty: number
  unit: string
  warn: number
}

const collapsed = ref(false)

onPageScroll((event) => {
  collapsed.value = event.scrollTop > 24
})

const stocks: StockItem[] = [
  {
    icon: '/static/stock-cement.svg',
    name: '水泥',
    spec: 'P.O42.5 / 50kg',
    qty: 20,
    unit: '袋',
    warn: 10,
  },
  {
    icon: '/static/stock-rebar.svg',
    name: '螺纹钢',
    spec: 'HRB400 Φ12',
    qty: 5,
    unit: '捆',
    warn: 8,
  },
  {
    icon: '/static/stock-tile.svg',
    name: '瓷砖',
    spec: '800×800 浅灰',
    qty: 30,
    unit: '箱',
    warn: 10,
  },
  {
    icon: '/static/stock-paint.svg',
    name: '防水涂料',
    spec: '20kg / 桶',
    qty: 8,
    unit: '桶',
    warn: 10,
  },
]

onShow(() => {
  uni.hideTabBar({ animation: false })
})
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
  height: calc(var(--status-bar-height) + 350rpx);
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
  right: -180rpx;
  top: -190rpx;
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
  height: 350rpx;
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

.summary-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  max-height: 200rpx;
  margin-top: 32rpx;
  overflow: hidden;
  transition: max-height 0.26s ease, margin-top 0.26s ease, opacity 0.15s ease;
}

.page-header.collapsed .header-sub,
.page-header.collapsed .summary-row {
  max-height: 0;
  margin-top: 0;
  opacity: 0;
}

.summary-card {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  padding: 24rpx;
  background: rgba(255, 255, 255, 0.06);
  border: 1rpx solid rgba(255, 196, 0, 0.16);
  border-radius: 24rpx;
}

.summary-value {
  font-size: 40rpx;
  font-weight: 900;
  color: #ffc400;
}

.summary-label {
  font-size: 22rpx;
  color: #9c958b;
}

.summary-card.warn {
  background: #ffc400;
  border-color: #ffc400;
}

.summary-card.warn .summary-value,
.summary-card.warn .summary-label {
  color: #17171a;
}

.page-body {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 382rpx);
  transition: padding-top 0.26s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-body.collapsed {
  padding-top: calc(var(--status-bar-height) + 152rpx);
}

.stock-card {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
  padding: 28rpx;
  background: #fffdf8;
  border: 1rpx solid #ede7da;
  border-radius: 28rpx;
  box-shadow: 0 10rpx 24rpx rgba(23, 23, 26, 0.04);
}

.stock-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 88rpx;
  height: 88rpx;
  margin-right: 20rpx;
  background: #fff1bf;
  border-radius: 24rpx;
}

.stock-icon-img {
  width: 48rpx;
  height: 48rpx;
}

.stock-info {
  flex: 1;
}

.stock-name {
  font-size: 28rpx;
  font-weight: 700;
  color: #17171a;
}

.stock-spec {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #b3aba0;
}

.stock-right {
  text-align: right;
}

.stock-qty {
  font-size: 30rpx;
  font-weight: 800;
  color: #17171a;
}

.stock-qty.low {
  color: #17171a;
}

.stock-warn {
  display: inline-block;
  margin-top: 8rpx;
  padding: 4rpx 14rpx;
  background: #17171a;
  border-radius: 999rpx;
  font-size: 18rpx;
  color: #ffc400;
}
</style>
