<template>
  <view class="login-page">
    <view class="hero">
      <view class="status-bar"></view>

      <view class="speech">HI!</view>

      <view class="deco deco-one"></view>
      <view class="deco deco-two"></view>

      <view class="mascot-card">
        <text class="mascot-emoji">🐶</text>
      </view>
    </view>

    <view class="sheet">
      <view class="provider">平台提供认证服务</view>
      <view class="phone">{{ maskedPhone }}</view>

      <button class="primary-btn" :loading="loading" @click="handleLogin">
        一键登录
      </button>

      <view class="slogan">这不就送到了吗</view>

      <view class="divider">
        <view class="line"></view>
        <text class="divider-text">其他方式登录</text>
        <view class="line"></view>
      </view>

      <view class="other-login">
        <view class="other-item" @click="handleOther('微信')">
          <text class="other-icon">微</text>
          <text class="other-label">微信</text>
        </view>
        <view class="other-item" @click="handleOther('手机号')">
          <text class="other-icon">☎</text>
          <text class="other-label">手机号</text>
        </view>
        <view class="other-item" @click="handleOther('账号')">
          <text class="other-icon">账</text>
          <text class="other-label">账号</text>
        </view>
      </view>

      <view class="agreement" @click="agreed = !agreed">
        <view class="checkbox" :class="{ 'is-checked': agreed }">
          <text v-if="agreed" class="check">✓</text>
        </view>
        <text class="agreement-text">
          我已阅读并同意
          <text class="link" @click.stop="openAgreement('服务协议')">《服务协议》</text>
          和
          <text class="link" @click.stop="openAgreement('隐私政策')">《隐私政策》</text>
        </text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'

// 演示阶段默认勾选；正式上线建议改为 false，强制用户主动勾选
const agreed = ref(true)
const loading = ref(false)
const maskedPhone = '130****4941'

onShow(() => {
  const token = uni.getStorageSync('peisong_token')
  if (token) {
    uni.switchTab({ url: '/pages/home/home' })
  }
})

function handleLogin() {
  if (!agreed.value) {
    uni.showToast({ title: '请先阅读并同意协议', icon: 'none' })
    return
  }

  loading.value = true

  // TODO: 下一步接后端 /api/auth/login 或微信手机号授权
  setTimeout(() => {
    uni.setStorageSync('peisong_token', `mock-token-${Date.now()}`)
    uni.setStorageSync('peisong_user', {
      name: '张师傅',
      phone: maskedPhone,
      role: '配送员',
    })

    loading.value = false
    uni.showToast({ title: '登录成功', icon: 'success' })

    setTimeout(() => {
      uni.switchTab({ url: '/pages/home/home' })
    }, 400)
  }, 600)
}

function handleOther(type: string) {
  uni.showToast({ title: `${type}登录暂未开放`, icon: 'none' })
}

function openAgreement(name: string) {
  uni.showModal({
    title: name,
    content: `${name}内容待接入`,
    showCancel: false,
  })
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: #f7f5f0;
  overflow-x: hidden;
}

.hero {
  position: relative;
  height: 48vh;
  min-height: 400rpx;
  background: #17171a;
  border-radius: 0 0 56rpx 56rpx;
  overflow: hidden;
}

.hero::before {
  content: '';
  position: absolute;
  left: -140rpx;
  bottom: -240rpx;
  z-index: 0;
  width: 460rpx;
  height: 460rpx;
  border: 2rpx solid rgba(255, 196, 0, 0.2);
  border-radius: 50%;
}

.hero::after {
  content: '';
  position: absolute;
  right: -170rpx;
  top: -150rpx;
  z-index: 0;
  width: 540rpx;
  height: 540rpx;
  background: linear-gradient(140deg, #ffdb4d 0%, #ffc400 55%, #ffb000 100%);
  border-radius: 50%;
}

.status-bar {
  position: relative;
  z-index: 1;
  height: var(--status-bar-height);
}

.speech {
  position: absolute;
  left: 64rpx;
  top: 176rpx;
  z-index: 3;
  padding: 18rpx 30rpx;
  background: #ffc400;
  border-radius: 28rpx 28rpx 28rpx 8rpx;
  font-size: 40rpx;
  font-weight: 900;
  color: #17171a;
  transform: rotate(-4deg);
  box-shadow: 0 14rpx 34rpx rgba(0, 0, 0, 0.28);
}

.mascot-card {
  position: absolute;
  left: 50%;
  top: 140rpx;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 336rpx;
  height: 336rpx;
  transform: translateX(-50%);
  background: linear-gradient(150deg, #ffdb4d 0%, #ffc400 60%, #ffb000 100%);
  border: 10rpx solid #17171a;
  border-radius: 50%;
  box-shadow: 0 30rpx 60rpx rgba(0, 0, 0, 0.35);
}

.mascot-emoji {
  position: relative;
  z-index: 2;
  font-size: 168rpx;
  line-height: 1;
}

.deco {
  position: absolute;
  z-index: 1;
  border-radius: 50%;
  background: rgba(255, 196, 0, 0.16);
}

.deco-one {
  left: -30rpx;
  top: 70rpx;
  width: 120rpx;
  height: 120rpx;
}

.deco-two {
  right: 220rpx;
  top: 330rpx;
  width: 64rpx;
  height: 64rpx;
  background: rgba(255, 196, 0, 0.28);
}

.sheet {
  position: relative;
  z-index: 5;
  margin-top: -48rpx;
  padding: 56rpx 56rpx calc(40rpx + env(safe-area-inset-bottom));
  background: #f7f5f0;
  border-radius: 56rpx 56rpx 0 0;
  box-shadow: 0 -20rpx 60rpx rgba(23, 23, 26, 0.14);
}

.provider {
  text-align: center;
  font-size: 26rpx;
  color: #948d82;
}

.phone {
  margin-top: 18rpx;
  text-align: center;
  font-size: 64rpx;
  font-weight: 900;
  letter-spacing: 4rpx;
  color: #17171a;
}

.primary-btn {
  margin-top: 48rpx;
  width: 100%;
  height: 104rpx;
  padding: 0;
  line-height: 104rpx;
  background: #ffc400;
  color: #17171a;
  border: none;
  border-radius: 999rpx;
  font-size: 34rpx;
  font-weight: 800;
  letter-spacing: 6rpx;
  box-shadow: 0 16rpx 36rpx rgba(255, 196, 0, 0.35);
}

.primary-btn::after {
  border: none;
}

.slogan {
  margin-top: 40rpx;
  text-align: center;
  font-size: 66rpx;
  font-weight: 900;
  letter-spacing: 2rpx;
  white-space: nowrap;
  color: rgba(23, 23, 26, 0.05);
  -webkit-text-stroke: 2rpx rgba(23, 23, 26, 0.16);
}

.divider {
  display: flex;
  align-items: center;
  margin-top: 64rpx;
}

.line {
  flex: 1;
  height: 1rpx;
  background: #e7e0d2;
}

.divider-text {
  margin: 0 24rpx;
  font-size: 24rpx;
  color: #b3aba0;
}

.other-login {
  display: flex;
  justify-content: center;
  gap: 56rpx;
  margin-top: 40rpx;
}

.other-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.other-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 92rpx;
  height: 92rpx;
  background: #fffdf8;
  border: 1rpx solid #ede7da;
  border-radius: 50%;
  font-size: 34rpx;
  font-weight: 700;
  color: #17171a;
}

.other-label {
  font-size: 22rpx;
  color: #948d82;
}

.agreement {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  margin-top: 56rpx;
}

.checkbox {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32rpx;
  height: 32rpx;
  margin-top: 2rpx;
  margin-right: 12rpx;
  border: 2rpx solid #d8d0c2;
  border-radius: 50%;
}

.checkbox.is-checked {
  background: #17171a;
  border-color: #17171a;
}

.check {
  font-size: 20rpx;
  font-weight: 700;
  color: #ffc400;
}

.agreement-text {
  flex: 1;
  font-size: 22rpx;
  line-height: 1.6;
  color: #948d82;
}

.link {
  color: #17171a;
  font-weight: 700;
}
</style>
