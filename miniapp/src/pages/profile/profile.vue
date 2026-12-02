<template>
  <view class="tab-page">
    <view class="page-header" :class="{ collapsed }">
      <view class="status-bar"></view>

      <view class="header-main">
        <view class="profile-row">
          <view class="avatar">🐶</view>
          <view class="profile-info">
            <view class="name">张师傅</view>
            <view class="role">配送员 · 建材配送</view>
          </view>
        </view>

        <view class="profile-stats">
          <view class="profile-stat">
            <text class="value">128</text>
            <text class="label">累计送达</text>
          </view>
          <view class="profile-stat">
            <text class="value">4.9</text>
            <text class="label">评分</text>
          </view>
          <view class="profile-stat">
            <text class="value">6</text>
            <text class="label">今日完成</text>
          </view>
        </view>
      </view>
    </view>

    <view class="page-body" :class="{ collapsed }">
      <view class="menu-card">
        <view
          class="menu-item"
          v-for="item in menus"
          :key="item.label"
          @click="handleMenu(item)"
        >
          <image class="menu-icon" :src="item.icon" mode="aspectFit" />
          <text class="menu-label">{{ item.label }}</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>

      <button class="logout-btn" @click="handleLogout">退出登录</button>
      <view class="version">建材配送 v1.0.0</view>
    </view>

    <app-tab-bar current="profile" />
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onPageScroll, onShow } from '@dcloudio/uni-app'

interface MenuItem {
  icon: string
  label: string
}

const collapsed = ref(false)

onPageScroll((event) => {
  collapsed.value = event.scrollTop > 24
})

const menus: MenuItem[] = [
  { icon: '/static/menu-user.svg', label: '个人资料' },
  { icon: '/static/menu-truck.svg', label: '我的车辆' },
  { icon: '/static/menu-printer.svg', label: '打印设置' },
  { icon: '/static/menu-chat.svg', label: '帮助与反馈' },
  { icon: '/static/menu-settings.svg', label: '设置' },
]

onShow(() => {
  uni.hideTabBar({ animation: false })
})

function handleMenu(item: MenuItem) {
  uni.showToast({ title: `${item.label}建设中`, icon: 'none' })
}

function handleLogout() {
  uni.removeStorageSync('peisong_token')
  uni.removeStorageSync('peisong_user')
  uni.reLaunch({ url: '/pages/login/login' })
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
  height: calc(var(--status-bar-height) + 380rpx);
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
  top: -200rpx;
  width: 440rpx;
  height: 440rpx;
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
  height: 380rpx;
  padding: 40rpx 32rpx 0;
  transition: height 0.26s cubic-bezier(0.4, 0, 0.2, 1),
    padding 0.26s ease;
}

.page-header.collapsed .header-main {
  display: flex;
  flex-direction: column;
  justify-content: center;
  height: 120rpx;
  padding: 0 32rpx;
}

.profile-row {
  display: flex;
  align-items: center;
}

.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 120rpx;
  height: 120rpx;
  margin-right: 24rpx;
  background: #ffc400;
  border: 4rpx solid rgba(255, 255, 255, 0.14);
  border-radius: 50%;
  font-size: 56rpx;
  transition: width 0.2s ease, height 0.2s ease, font-size 0.2s ease;
}

.page-header.collapsed .avatar {
  width: 72rpx;
  height: 72rpx;
  font-size: 34rpx;
}

.name {
  font-size: 40rpx;
  font-weight: 900;
  color: #ffffff;
  transition: font-size 0.2s ease;
}

.page-header.collapsed .name {
  font-size: 32rpx;
}

.role {
  max-height: 60rpx;
  margin-top: 8rpx;
  overflow: hidden;
  font-size: 24rpx;
  color: #a9a29a;
  transition: max-height 0.26s ease, margin-top 0.26s ease, opacity 0.15s ease;
}

.profile-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  max-height: 200rpx;
  margin-top: 36rpx;
  padding: 24rpx;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.06);
  border: 1rpx solid rgba(255, 196, 0, 0.16);
  border-radius: 24rpx;
  transition: max-height 0.26s ease, margin-top 0.26s ease,
    padding 0.26s ease, opacity 0.15s ease;
}

.page-header.collapsed .role,
.page-header.collapsed .profile-stats {
  max-height: 0;
  margin-top: 0;
  opacity: 0;
}

.page-header.collapsed .profile-stats {
  padding-top: 0;
  padding-bottom: 0;
  border-width: 0;
}

.profile-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.value {
  font-size: 36rpx;
  font-weight: 900;
  color: #ffc400;
}

.label {
  font-size: 22rpx;
  color: #9c958b;
}

.page-body {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 412rpx);
  transition: padding-top 0.26s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-body.collapsed {
  padding-top: calc(var(--status-bar-height) + 152rpx);
}

.menu-card {
  overflow: hidden;
  background: #fffdf8;
  border: 1rpx solid #ede7da;
  border-radius: 28rpx;
  box-shadow: 0 10rpx 24rpx rgba(23, 23, 26, 0.04);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx 28rpx;
  border-bottom: 1rpx solid #f3ede1;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  width: 40rpx;
  height: 40rpx;
  margin-right: 20rpx;
}

.menu-label {
  flex: 1;
  font-size: 28rpx;
  color: #17171a;
}

.menu-arrow {
  font-size: 36rpx;
  color: #cfc5bb;
}

.logout-btn {
  margin-top: 48rpx;
  width: 100%;
  height: 92rpx;
  line-height: 92rpx;
  padding: 0;
  background: #fffdf8;
  color: #17171a;
  border: 1rpx solid #17171a;
  border-radius: 999rpx;
  font-size: 28rpx;
  font-weight: 700;
}

.logout-btn::after {
  border: none;
}

.version {
  margin-top: 32rpx;
  text-align: center;
  font-size: 22rpx;
  color: #b3aba0;
}
</style>
