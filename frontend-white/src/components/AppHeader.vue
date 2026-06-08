<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { logout } from '@/api'
import { useUserStore } from '@/composables/useUserStore'

const router = useRouter()
const mobileMenuOpen = ref(false)
const { isLoggedIn, userInfo, clearUser } = useUserStore()

const handleLogout = async () => {
  try {
    await logout()
  } catch {
    // ignore
  }
  clearUser()
  router.push('/')
}

const goLogin = () => {
  router.push('/login')
  mobileMenuOpen.value = false
}

const goRegister = () => {
  router.push('/register')
  mobileMenuOpen.value = false
}

const goHome = () => {
  router.push('/')
  mobileMenuOpen.value = false
}
</script>

<template>
  <header class="header">
    <div class="header-inner container">
      <!-- Logo -->
      <div class="logo" @click="goHome">
        <span class="logo-icon">
          <svg width="28" height="28" viewBox="0 0 28 28" fill="none">
            <circle cx="14" cy="14" r="12" stroke="currentColor" stroke-width="2"/>
            <circle cx="10" cy="12" r="1.5" fill="currentColor"/>
            <circle cx="18" cy="12" r="1.5" fill="currentColor"/>
            <path d="M10 17c1.5 2 6 2 8 0" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
        </span>
        <span class="logo-text">校园宠物图鉴</span>
      </div>

      <!-- Desktop Nav -->
      <nav class="nav-desktop">
        <router-link to="/" class="nav-link">首页</router-link>
        <template v-if="isLoggedIn">
          <span class="nav-user">{{ userInfo?.nickname || userInfo?.username }}</span>
          <button class="btn-ghost" @click="handleLogout">退出</button>
        </template>
        <template v-else>
          <button class="btn-ghost" @click="goLogin">登录</button>
          <button class="btn-primary" @click="goRegister">注册</button>
        </template>
      </nav>

      <!-- Mobile Toggle -->
      <button class="mobile-toggle" @click="mobileMenuOpen = !mobileMenuOpen">
        <span :class="['hamburger', { active: mobileMenuOpen }]">
          <span></span><span></span><span></span>
        </span>
      </button>
    </div>

    <!-- Mobile Menu -->
    <transition name="slide-down">
      <div v-if="mobileMenuOpen" class="mobile-menu">
        <router-link to="/" class="mobile-link" @click="mobileMenuOpen = false">首页</router-link>
        <template v-if="isLoggedIn">
          <span class="mobile-user">{{ userInfo?.nickname || userInfo?.username }}</span>
          <button class="mobile-link" @click="handleLogout(); mobileMenuOpen = false">退出</button>
        </template>
        <template v-else>
          <button class="mobile-link" @click="goLogin">登录</button>
          <button class="mobile-link" @click="goRegister">注册</button>
        </template>
      </div>
    </transition>
  </header>
</template>

<style scoped>
.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: var(--header-height);
  background: rgba(238, 244, 250, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-light);
  z-index: 100;
}

.header-inner {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  cursor: pointer;
  color: var(--accent-primary);
  transition: opacity var(--transition-fast);
}

.logo:hover {
  opacity: 0.8;
}

.logo-icon {
  display: flex;
  align-items: center;
}

.logo-text {
  font-family: var(--font-display);
  font-size: 1.25rem;
  color: var(--text-primary);
  letter-spacing: 0.02em;
}

.nav-desktop {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
}

.nav-link {
  font-size: 0.9rem;
  font-weight: 500;
  color: var(--text-secondary);
  transition: color var(--transition-fast);
  position: relative;
}

.nav-link::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 0;
  width: 0;
  height: 2px;
  background: var(--accent-primary);
  border-radius: 1px;
  transition: width var(--transition-normal);
}

.nav-link:hover,
.nav-link.router-link-active {
  color: var(--text-primary);
}

.nav-link.router-link-active::after,
.nav-link:hover::after {
  width: 100%;
}

.nav-user {
  font-size: 0.875rem;
  color: var(--text-secondary);
  font-weight: 500;
}

.btn-ghost {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-secondary);
  padding: 6px 14px;
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.btn-ghost:hover {
  color: var(--text-primary);
  background: var(--bg-hover);
}

.btn-primary {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-inverse);
  background: var(--accent-primary);
  padding: 6px 18px;
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.btn-primary:hover {
  background: var(--accent-hover);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(58, 123, 213, 0.3);
}

.mobile-toggle {
  display: none;
  padding: var(--space-sm);
}

.hamburger {
  display: flex;
  flex-direction: column;
  gap: 4px;
  width: 20px;
}

.hamburger span {
  display: block;
  height: 2px;
  background: var(--text-primary);
  border-radius: 1px;
  transition: all var(--transition-fast);
}

.hamburger.active span:nth-child(1) {
  transform: rotate(45deg) translate(4px, 4px);
}

.hamburger.active span:nth-child(2) {
  opacity: 0;
}

.hamburger.active span:nth-child(3) {
  transform: rotate(-45deg) translate(4px, -4px);
}

.mobile-menu {
  display: none;
  flex-direction: column;
  padding: var(--space-md) var(--space-lg);
  background: var(--bg-card);
  border-bottom: 1px solid var(--border-light);
}

.mobile-link {
  font-size: 0.95rem;
  font-weight: 500;
  color: var(--text-secondary);
  padding: var(--space-sm) 0;
  text-align: left;
  transition: color var(--transition-fast);
}

.mobile-link:hover {
  color: var(--text-primary);
}

.mobile-user {
  font-size: 0.875rem;
  color: var(--accent-primary);
  font-weight: 500;
  padding: var(--space-sm) 0;
}

.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.25s ease;
}

.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

@media (max-width: 768px) {
  .nav-desktop {
    display: none;
  }

  .mobile-toggle {
    display: block;
  }

  .mobile-menu {
    display: flex;
  }
}
</style>
