<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api'
import { useUserStore } from '@/composables/useUserStore'

const router = useRouter()
const { setUser } = useUserStore()
const username = ref('')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

const handleLogin = async () => {
  if (!username.value.trim() || !password.value.trim()) {
    errorMsg.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await login({
      username: username.value.trim(),
      password: password.value,
    })
    setUser(res.data)
    router.push('/')
  } catch (e: any) {
    errorMsg.value = e?.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-header">
        <div class="auth-logo">
          <svg width="36" height="36" viewBox="0 0 28 28" fill="none">
            <circle cx="14" cy="14" r="12" stroke="currentColor" stroke-width="2"/>
            <circle cx="10" cy="12" r="1.5" fill="currentColor"/>
            <circle cx="18" cy="12" r="1.5" fill="currentColor"/>
            <path d="M10 17c1.5 2 6 2 8 0" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
        </div>
        <h1 class="auth-title">欢迎回来</h1>
        <p class="auth-subtitle">登录你的账号，继续探索校园宠物</p>
      </div>

      <form class="auth-form" @submit.prevent="handleLogin">
        <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>

        <div class="form-group">
          <label class="form-label">用户名</label>
          <input
            v-model="username"
            type="text"
            class="form-input"
            placeholder="请输入用户名"
            autocomplete="username"
          />
        </div>

        <div class="form-group">
          <label class="form-label">密码</label>
          <input
            v-model="password"
            type="password"
            class="form-input"
            placeholder="请输入密码"
            autocomplete="current-password"
          />
        </div>

        <button type="submit" class="btn-auth" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <div class="auth-footer">
        <span>还没有账号？</span>
        <router-link to="/register" class="auth-link">立即注册</router-link>
      </div>
    </div>

    <!-- 装饰元素 -->
    <div class="deco deco-1">
      <svg width="80" height="80" viewBox="0 0 48 48" fill="none" opacity="0.06">
        <circle cx="24" cy="30" r="10" fill="currentColor"/>
        <circle cx="15" cy="18" r="5" fill="currentColor"/>
        <circle cx="33" cy="18" r="5" fill="currentColor"/>
        <circle cx="10" cy="27" r="4" fill="currentColor"/>
        <circle cx="38" cy="27" r="4" fill="currentColor"/>
      </svg>
    </div>
    <div class="deco deco-2">
      <svg width="60" height="60" viewBox="0 0 48 48" fill="none" opacity="0.04">
        <circle cx="24" cy="30" r="10" fill="currentColor"/>
        <circle cx="15" cy="18" r="5" fill="currentColor"/>
        <circle cx="33" cy="18" r="5" fill="currentColor"/>
        <circle cx="10" cy="27" r="4" fill="currentColor"/>
        <circle cx="38" cy="27" r="4" fill="currentColor"/>
      </svg>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: calc(100vh - var(--header-height));
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-xl);
  position: relative;
  overflow: hidden;
}

.auth-card {
  width: 100%;
  max-width: 400px;
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: var(--space-2xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
  animation: fadeUp 0.5s ease both;
  position: relative;
  z-index: 1;
}

.auth-header {
  text-align: center;
  margin-bottom: var(--space-xl);
}

.auth-logo {
  display: inline-flex;
  color: var(--accent-primary);
  margin-bottom: var(--space-md);
}

.auth-title {
  font-family: var(--font-display);
  font-size: 1.5rem;
  color: var(--text-primary);
  margin-bottom: var(--space-xs);
}

.auth-subtitle {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.error-msg {
  font-size: 0.82rem;
  color: #D94F4F;
  background: #FFF0F0;
  padding: 8px 12px;
  border-radius: var(--radius-sm);
  border: 1px solid #FFD9D9;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
}

.form-label {
  font-size: 0.82rem;
  font-weight: 600;
  color: var(--text-primary);
}

.form-input {
  padding: 10px 14px;
  font-size: 0.9rem;
  color: var(--text-primary);
  background: var(--bg-input);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.form-input::placeholder {
  color: var(--text-placeholder);
}

.form-input:focus {
  border-color: var(--accent-primary);
  box-shadow: 0 0 0 3px rgba(58, 123, 213, 0.1);
  background: var(--bg-card);
}

.btn-auth {
  margin-top: var(--space-sm);
  padding: 12px;
  font-size: 0.95rem;
  font-weight: 600;
  color: var(--text-inverse);
  background: var(--accent-primary);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.btn-auth:hover:not(:disabled) {
  background: var(--accent-hover);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(58, 123, 213, 0.3);
}

.btn-auth:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.auth-footer {
  text-align: center;
  margin-top: var(--space-lg);
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.auth-link {
  color: var(--accent-primary);
  font-weight: 600;
  margin-left: 4px;
}

.auth-link:hover {
  text-decoration: underline;
}

/* Decorations */
.deco {
  position: absolute;
  color: var(--accent-primary);
  pointer-events: none;
}

.deco-1 {
  top: 10%;
  right: 8%;
  transform: rotate(-20deg);
}

.deco-2 {
  bottom: 15%;
  left: 5%;
  transform: rotate(15deg);
}

@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
