<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { logout } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const isScrolled = ref(false)
const mobileMenuOpen = ref(false)

function handleScroll() {
  isScrolled.value = window.scrollY > 20
}

onMounted(() => window.addEventListener('scroll', handleScroll))
onUnmounted(() => window.removeEventListener('scroll', handleScroll))

async function handleLogout() {
  try {
    await logout()
  } finally {
    userStore.clearUser()
    router.push('/')
  }
}

function goHome() {
  router.push('/')
  mobileMenuOpen.value = false
}
</script>

<template>
  <header class="app-header" :class="{ scrolled: isScrolled }">
    <div class="header-inner container">
      <div class="logo" @click="goHome">
        <span class="logo-icon">🐾</span>
        <span class="logo-text">校园宠物图鉴</span>
      </div>

      <nav class="nav-desktop">
        <RouterLink to="/" class="nav-link">首页</RouterLink>
        <template v-if="userStore.isLoggedIn">
          <RouterLink v-if="userStore.isAdmin()" to="/admin/animal/create" class="nav-link">录入宠物</RouterLink>
          <span class="nav-user">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          <button class="btn btn-sm btn-secondary" @click="handleLogout">退出</button>
        </template>
        <template v-else>
          <RouterLink to="/login" class="nav-link">登录</RouterLink>
          <RouterLink to="/register" class="btn btn-sm btn-primary">注册</RouterLink>
        </template>
      </nav>

      <button class="mobile-toggle" @click="mobileMenuOpen = !mobileMenuOpen" :aria-label="mobileMenuOpen ? '关闭菜单' : '打开菜单'">
        <span class="bar" :class="{ open: mobileMenuOpen }"></span>
        <span class="bar" :class="{ open: mobileMenuOpen }"></span>
        <span class="bar" :class="{ open: mobileMenuOpen }"></span>
      </button>
    </div>

    <Transition name="fade">
      <div v-if="mobileMenuOpen" class="mobile-menu">
        <RouterLink to="/" class="mobile-link" @click="mobileMenuOpen = false">首页</RouterLink>
        <template v-if="userStore.isLoggedIn">
          <RouterLink v-if="userStore.isAdmin()" to="/admin/animal/create" class="mobile-link" @click="mobileMenuOpen = false">录入宠物</RouterLink>
          <span class="mobile-user">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          <button class="btn btn-secondary" @click="handleLogout(); mobileMenuOpen = false">退出</button>
        </template>
        <template v-else>
          <RouterLink to="/login" class="mobile-link" @click="mobileMenuOpen = false">登录</RouterLink>
          <RouterLink to="/register" class="btn btn-primary" @click="mobileMenuOpen = false">注册</RouterLink>
        </template>
      </div>
    </Transition>
  </header>
</template>

<style scoped>
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255, 250, 245, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  transition: all var(--transition-normal);
  border-bottom: 1px solid transparent;
}

.app-header.scrolled {
  background: rgba(255, 250, 245, 0.95);
  border-bottom-color: var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 68px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.logo:hover {
  transform: scale(1.03);
}

.logo-icon {
  font-size: 1.6rem;
}

.logo-text {
  font-family: var(--font-display);
  font-size: 1.35rem;
  font-weight: 700;
  color: var(--color-text);
  letter-spacing: -0.02em;
}

.nav-desktop {
  display: flex;
  align-items: center;
  gap: 24px;
}

.nav-link {
  font-size: 0.95rem;
  font-weight: 500;
  color: var(--color-text-secondary);
  padding: 6px 2px;
  position: relative;
  transition: color var(--transition-fast);
}

.nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: var(--color-accent);
  border-radius: 1px;
  transition: width var(--transition-normal);
}

.nav-link:hover,
.nav-link.router-link-active {
  color: var(--color-text);
}

.nav-link:hover::after,
.nav-link.router-link-active::after {
  width: 100%;
}

.nav-user {
  font-size: 0.9rem;
  color: var(--color-primary-dark);
  font-weight: 500;
}

.mobile-toggle {
  display: none;
  flex-direction: column;
  gap: 5px;
  background: none;
  padding: 8px;
}

.bar {
  display: block;
  width: 22px;
  height: 2px;
  background: var(--color-text);
  border-radius: 1px;
  transition: all var(--transition-normal);
}

.bar.open:nth-child(1) {
  transform: rotate(45deg) translate(5px, 5px);
}

.bar.open:nth-child(2) {
  opacity: 0;
}

.bar.open:nth-child(3) {
  transform: rotate(-45deg) translate(5px, -5px);
}

.mobile-menu {
  display: none;
  flex-direction: column;
  gap: 12px;
  padding: 16px 24px 24px;
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border-light);
}

.mobile-link {
  font-size: 1rem;
  font-weight: 500;
  color: var(--color-text-secondary);
  padding: 8px 0;
}

.mobile-user {
  font-size: 0.9rem;
  color: var(--color-primary-dark);
  font-weight: 500;
  padding: 4px 0;
}

@media (max-width: 768px) {
  .nav-desktop {
    display: none;
  }

  .mobile-toggle {
    display: flex;
  }

  .mobile-menu {
    display: flex;
  }
}
</style>
