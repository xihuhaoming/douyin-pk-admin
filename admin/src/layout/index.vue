<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand" @click="router.push('/dashboard')">
        <span class="brand-mark">古</span>
        <span class="brand-name">古墓夺宝</span>
      </div>
      <div class="brand-sub">直播互动运营后台</div>

      <nav class="nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          active-class="is-active"
        >
          <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <span class="footer-dot" />
        <span>数据来自 douyin_pk</span>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="breadcrumb">
          <span>运营后台</span>
          <span class="sep">/</span>
          <span class="current">{{ currentTitle }}</span>
        </div>

        <el-dropdown trigger="click" @command="handleCommand">
          <div class="user-chip">
            <span class="user-avatar">A</span>
            <span class="user-name">{{ auth.displayName }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { Component } from 'vue'
import {
  ArrowDown,
  DataAnalysis,
  Present,
  HomeFilled,
  List,
  Tickets,
  Trophy,
  User,
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

interface NavItem {
  label: string
  path: string
  icon: Component
}

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const navItems: NavItem[] = [
  { label: '运营概览', path: '/dashboard', icon: HomeFilled },
  { label: '对局数据', path: '/matches', icon: Tickets },
  { label: '观众数据', path: '/viewers', icon: User },
  { label: '周月榜', path: '/leaderboard', icon: Trophy },
  { label: '积分补发', path: '/points', icon: DataAnalysis },
  { label: '礼物补录', path: '/gifts', icon: Present },
  { label: '操作日志', path: '/operations', icon: List },
]

const currentTitle = computed(() => (route.meta.title as string) || '运营概览')

function handleCommand(command: string) {
  if (command === 'logout') {
    auth.logout()
    router.replace('/login')
  }
}
</script>

<style lang="scss" scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: #f7f8fa;
}

.sidebar {
  display: flex;
  flex: none;
  flex-direction: column;
  width: 232px;
  height: 100vh;
  padding: 24px 16px 18px;
  background: #ffffff;
  border-right: 1px solid #eceef2;
  position: sticky;
  top: 0;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 12px;
  cursor: pointer;
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  background: #1f2233;
  color: #ffd9a0;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 800;
}

.brand-name {
  font-size: 18px;
  font-weight: 800;
  color: #111827;
}

.brand-sub {
  padding: 6px 12px 28px;
  font-size: 12px;
  color: #9ca3af;
}

.nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  color: #6b7280;
  font-size: 14px;
}

.nav-item:hover {
  background: #f7f8fa;
  color: #111827;
}

.nav-item.is-active {
  background: #f2f3f5;
  color: #111827;
  font-weight: 600;
}

.nav-icon {
  font-size: 17px;
}

.sidebar-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: auto;
  padding: 12px;
  font-size: 12px;
  color: #9ca3af;
}

.footer-dot {
  width: 7px;
  height: 7px;
  background: #22c55e;
  border-radius: 50%;
}

.main {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 32px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid #eceef2;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #9ca3af;
}

.breadcrumb .current {
  color: #111827;
  font-weight: 500;
}

.sep {
  color: #d1d5db;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px 4px 4px;
  border-radius: 999px;
  cursor: pointer;
  color: #111827;
}

.user-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  background: #1f2233;
  color: #ffd9a0;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 700;
}

.user-name {
  font-size: 13px;
}

.content {
  flex: 1;
  padding: 32px;
}

@media (max-width: 900px) {
  .sidebar {
    display: none;
  }

  .content {
    padding: 20px 16px;
  }
}
</style>
