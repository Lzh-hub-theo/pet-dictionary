<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAnimalById, getDynamicsByAnimalId, createDynamic, getUserById } from '@/api'
import type { Animal, AnimalDynamic, User } from '@/api'
import { useUserStore } from '@/composables/useUserStore'

const route = useRoute()
const router = useRouter()
const { isLoggedIn } = useUserStore()

const animal = ref<Animal | null>(null)
const dynamics = ref<AnimalDynamic[]>([])
const dynamicUsers = ref<Record<number, User>>({})
const loading = ref(true)
const dynamicsLoading = ref(false)
const showDynamicForm = ref(false)
const newDynamicContent = ref('')
const submittingDynamic = ref(false)
const dynamicsTotal = ref(0)
const dynamicsPage = ref(1)
const dynamicsPages = ref(0)

const animalId = computed(() => Number(route.params.id))

const getTypeLabel = (type: string) => {
  return type === 'CAT' ? '猫咪' : type === 'DOG' ? '狗狗' : type
}

const getTypeClass = (type: string) => {
  return type === 'CAT' ? 'badge-cat' : type === 'DOG' ? 'badge-dog' : ''
}

const getDefaultCover = (type: string) => {
  return type === 'CAT'
    ? 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20orange%20cat%20sitting%20on%20grass%20campus%20warm%20sunlight%20soft%20illustration%20style&image_size=landscape_16_9'
    : 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20golden%20retriever%20sitting%20on%20campus%20lawn%20warm%20sunlight%20soft%20illustration%20style&image_size=landscape_16_9'
}

const formatTime = (time: string) => {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

const fetchAnimal = async () => {
  loading.value = true
  try {
    const res = await getAnimalById(animalId.value)
    animal.value = res.data
  } catch (e) {
    console.error('获取动物详情失败', e)
  } finally {
    loading.value = false
  }
}

const fetchDynamics = async () => {
  dynamicsLoading.value = true
  try {
    const res = await getDynamicsByAnimalId(animalId.value, {
      pageNum: dynamicsPage.value,
      pageSize: 10,
    })
    dynamics.value = res.data?.records || []
    dynamicsTotal.value = res.data?.total || 0
    dynamicsPages.value = res.data?.pages || 0

    // 获取动态关联的用户信息
    const userIds = [...new Set(dynamics.value.map(d => d.userId))]
    for (const uid of userIds) {
      if (!dynamicUsers.value[uid]) {
        try {
          const userRes = await getUserById(uid)
          dynamicUsers.value[uid] = userRes.data
        } catch {
          dynamicUsers.value[uid] = { id: uid, username: `用户${uid}`, nickname: `用户${uid}`, role: '', avatar: '', createTime: '', updateTime: '', deleted: 0 }
        }
      }
    }
  } catch (e) {
    console.error('获取动态失败', e)
  } finally {
    dynamicsLoading.value = false
  }
}

const handleSubmitDynamic = async () => {
  if (!newDynamicContent.value.trim()) return
  submittingDynamic.value = true
  try {
    await createDynamic({
      animalId: animalId.value,
      content: newDynamicContent.value.trim(),
    })
    newDynamicContent.value = ''
    showDynamicForm.value = false
    dynamicsPage.value = 1
    await fetchDynamics()
  } catch (e) {
    console.error('发布动态失败', e)
  } finally {
    submittingDynamic.value = false
  }
}

const loadMoreDynamics = () => {
  if (dynamicsPage.value < dynamicsPages.value) {
    dynamicsPage.value++
    fetchDynamics()
  }
}

onMounted(() => {
  fetchAnimal()
  fetchDynamics()
})
</script>

<template>
  <div class="detail-page">
    <!-- Loading -->
    <div v-if="loading" class="container detail-loading">
      <div class="skeleton" style="height: 320px; border-radius: var(--radius-xl); margin-bottom: 24px;"></div>
      <div class="skeleton" style="height: 28px; width: 40%; margin-bottom: 12px;"></div>
      <div class="skeleton" style="height: 16px; width: 60%; margin-bottom: 8px;"></div>
      <div class="skeleton" style="height: 16px; width: 50%;"></div>
    </div>

    <template v-else-if="animal">
      <!-- Cover -->
      <section class="cover-section">
        <div class="cover-image">
          <img
            v-if="animal.coverImage"
            :src="animal.coverImage"
            :alt="animal.name"
          />
          <img
            v-else
            :src="getDefaultCover(animal.type)"
            :alt="animal.name"
          />
          <div class="cover-overlay"></div>
        </div>
      </section>

      <!-- Info -->
      <section class="info-section container">
        <div class="info-card">
          <div class="info-header">
            <div>
              <span :class="['type-badge', getTypeClass(animal.type)]">
                {{ getTypeLabel(animal.type) }}
              </span>
              <h1 class="pet-name">{{ animal.name }}</h1>
            </div>
            <button class="btn-back" @click="router.back()">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/>
              </svg>
              返回
            </button>
          </div>

          <div class="info-meta">
            <div v-if="animal.area" class="meta-item">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                <circle cx="12" cy="10" r="3"/>
              </svg>
              <span>{{ animal.area }}</span>
            </div>
            <div v-if="animal.createTime" class="meta-item">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>
              </svg>
              <span>首次记录于 {{ new Date(animal.createTime).toLocaleDateString('zh-CN') }}</span>
            </div>
          </div>

          <p v-if="animal.description" class="pet-desc">{{ animal.description }}</p>
        </div>
      </section>

      <!-- Dynamics Timeline -->
      <section class="dynamics-section container">
        <div class="section-header">
          <h2 class="section-title">偶遇记录</h2>
          <span class="section-count">{{ dynamicsTotal }} 条动态</span>
        </div>

        <!-- Post Dynamic -->
        <div v-if="isLoggedIn" class="dynamic-form-trigger">
          <button v-if="!showDynamicForm" class="btn-add-dynamic" @click="showDynamicForm = true">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
            </svg>
            分享一次偶遇
          </button>
          <div v-else class="dynamic-form">
            <textarea
              v-model="newDynamicContent"
              class="dynamic-textarea"
              placeholder="记录你与它的温暖邂逅..."
              rows="3"
            ></textarea>
            <div class="form-actions">
              <button class="btn-cancel" @click="showDynamicForm = false; newDynamicContent = ''">取消</button>
              <button
                class="btn-submit"
                :disabled="!newDynamicContent.trim() || submittingDynamic"
                @click="handleSubmitDynamic"
              >
                {{ submittingDynamic ? '发布中...' : '发布' }}
              </button>
            </div>
          </div>
        </div>
        <div v-else class="login-hint">
          <router-link to="/login">登录</router-link> 后可以发布偶遇动态
        </div>

        <!-- Timeline -->
        <div v-if="dynamicsLoading" class="timeline-loading">
          <div v-for="i in 3" :key="i" class="skeleton-timeline">
            <div class="skeleton" style="width: 40px; height: 40px; border-radius: 50%;"></div>
            <div style="flex: 1; display: flex; flex-direction: column; gap: 8px;">
              <div class="skeleton" style="height: 14px; width: 30%;"></div>
              <div class="skeleton" style="height: 14px; width: 80%;"></div>
            </div>
          </div>
        </div>

        <div v-else-if="dynamics.length === 0" class="empty-dynamics">
          <p>还没有偶遇记录，来做第一个分享的人吧</p>
        </div>

        <div v-else class="timeline">
          <div v-for="(dynamic, index) in dynamics" :key="dynamic.id" class="timeline-item" :style="{ animationDelay: `${index * 0.08}s` }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-header">
                <span class="timeline-user">{{ dynamicUsers[dynamic.userId]?.nickname || dynamicUsers[dynamic.userId]?.username || '匿名用户' }}</span>
                <span class="timeline-time">{{ formatTime(dynamic.createTime) }}</span>
              </div>
              <p class="timeline-text">{{ dynamic.content }}</p>
            </div>
          </div>
        </div>

        <!-- Load More -->
        <div v-if="dynamicsPage < dynamicsPages" class="load-more">
          <button class="btn-load-more" @click="loadMoreDynamics">加载更多</button>
        </div>
      </section>
    </template>

    <!-- Not Found -->
    <div v-else class="container not-found">
      <p>未找到该宠物信息</p>
      <router-link to="/" class="btn-back-home">返回首页</router-link>
    </div>
  </div>
</template>

<style scoped>
.detail-page {
  padding-bottom: var(--space-3xl);
}

.detail-loading {
  padding-top: var(--space-2xl);
}

/* Cover */
.cover-section {
  position: relative;
}

.cover-image {
  width: 100%;
  max-height: 360px;
  overflow: hidden;
  position: relative;
}

.cover-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 120px;
  background: linear-gradient(to top, var(--bg-primary), transparent);
}

/* Info */
.info-section {
  margin-top: -60px;
  position: relative;
  z-index: 2;
}

.info-card {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: var(--space-xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
  animation: fadeUp 0.4s ease both;
}

.info-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
}

.type-badge {
  display: inline-block;
  font-size: 0.75rem;
  font-weight: 600;
  padding: 3px 12px;
  border-radius: var(--radius-full);
  margin-bottom: var(--space-sm);
}

.badge-cat {
  color: var(--tag-cat);
  background: var(--tag-cat-bg);
}

.badge-dog {
  color: var(--tag-dog);
  background: var(--tag-dog-bg);
}

.pet-name {
  font-family: var(--font-display);
  font-size: 1.75rem;
  color: var(--text-primary);
  line-height: 1.3;
}

.btn-back {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 0.85rem;
  color: var(--text-secondary);
  padding: 6px 14px;
  border-radius: var(--radius-full);
  border: 1px solid var(--border-light);
  transition: all var(--transition-fast);
  white-space: nowrap;
}

.btn-back:hover {
  color: var(--text-primary);
  border-color: var(--border-medium);
  background: var(--bg-hover);
}

.info-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-lg);
  margin-bottom: var(--space-md);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.pet-desc {
  font-size: 0.95rem;
  color: var(--text-primary);
  line-height: 1.7;
  padding-top: var(--space-md);
  border-top: 1px solid var(--border-light);
}

/* Dynamics */
.dynamics-section {
  margin-top: var(--space-2xl);
}

.section-header {
  display: flex;
  align-items: baseline;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
}

.section-title {
  font-family: var(--font-display);
  font-size: 1.35rem;
  color: var(--text-primary);
}

.section-count {
  font-size: 0.8rem;
  color: var(--text-placeholder);
}

/* Dynamic Form */
.dynamic-form-trigger {
  margin-bottom: var(--space-lg);
}

.btn-add-dynamic {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 0.9rem;
  font-weight: 500;
  color: var(--accent-primary);
  padding: 10px 20px;
  border: 1px dashed var(--accent-primary);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  width: 100%;
  justify-content: center;
}

.btn-add-dynamic:hover {
  background: var(--accent-light);
}

.dynamic-form {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  padding: var(--space-md);
}

.dynamic-textarea {
  width: 100%;
  padding: var(--space-sm);
  font-size: 0.9rem;
  color: var(--text-primary);
  background: var(--bg-input);
  border-radius: var(--radius-sm);
  resize: vertical;
  min-height: 80px;
  line-height: 1.6;
}

.dynamic-textarea::placeholder {
  color: var(--text-placeholder);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.btn-cancel {
  font-size: 0.85rem;
  color: var(--text-secondary);
  padding: 6px 16px;
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.btn-cancel:hover {
  background: var(--bg-hover);
}

.btn-submit {
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--text-inverse);
  background: var(--accent-primary);
  padding: 6px 20px;
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.btn-submit:hover:not(:disabled) {
  background: var(--accent-hover);
}

.btn-submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.login-hint {
  font-size: 0.85rem;
  color: var(--text-secondary);
  padding: var(--space-sm) 0;
  margin-bottom: var(--space-lg);
}

.login-hint a {
  color: var(--accent-primary);
  font-weight: 500;
}

/* Timeline */
.timeline-loading {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.skeleton-timeline {
  display: flex;
  gap: var(--space-md);
  align-items: flex-start;
}

.empty-dynamics {
  text-align: center;
  padding: var(--space-2xl);
  color: var(--text-secondary);
  font-size: 0.9rem;
}

.timeline {
  position: relative;
  padding-left: 24px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 8px;
  bottom: 8px;
  width: 2px;
  background: var(--border-light);
  border-radius: 1px;
}

.timeline-item {
  position: relative;
  padding-bottom: var(--space-lg);
  animation: fadeUp 0.4s ease both;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -20px;
  top: 6px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--accent-light);
  border: 2px solid var(--accent-primary);
}

.timeline-content {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  padding: var(--space-md);
  transition: border-color var(--transition-fast);
}

.timeline-content:hover {
  border-color: var(--accent-light);
}

.timeline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-xs);
}

.timeline-user {
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--text-primary);
}

.timeline-time {
  font-size: 0.75rem;
  color: var(--text-placeholder);
}

.timeline-text {
  font-size: 0.9rem;
  color: var(--text-primary);
  line-height: 1.6;
}

.load-more {
  text-align: center;
  margin-top: var(--space-lg);
}

.btn-load-more {
  font-size: 0.85rem;
  color: var(--accent-primary);
  padding: 8px 24px;
  border: 1px solid var(--accent-light);
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.btn-load-more:hover {
  background: var(--accent-light);
}

.not-found {
  text-align: center;
  padding: var(--space-3xl);
  color: var(--text-secondary);
}

.btn-back-home {
  display: inline-block;
  margin-top: var(--space-md);
  color: var(--accent-primary);
  font-weight: 500;
}

@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .info-card {
    padding: var(--space-lg);
  }

  .pet-name {
    font-size: 1.4rem;
  }

  .cover-image {
    max-height: 240px;
  }
}
</style>
