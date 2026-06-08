<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAnimalById, deleteAnimal, uploadCover } from '@/api/animal'
import { getDynamicsByAnimalId, createDynamic } from '@/api/dynamic'
import { useUserStore } from '@/stores/user'
import type { Animal } from '@/api/animal'
import type { AnimalDynamic } from '@/api/dynamic'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const animal = ref<Animal | null>(null)
const dynamics = ref<AnimalDynamic[]>([])
const loading = ref(true)
const dynamicsLoading = ref(false)
const newDynamicContent = ref('')
const submittingDynamic = ref(false)
const uploadingCover = ref(false)

const animalId = computed(() => Number(route.params.id))

const typeMap: Record<string, { label: string; emoji: string }> = {
  CAT: { label: '猫咪', emoji: '🐱' },
  DOG: { label: '狗狗', emoji: '🐶' },
}

function getTypeInfo(type: string) {
  return typeMap[type] || { label: type, emoji: '🐾' }
}

function formatDate(dateStr: string) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleString('zh-CN', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

async function fetchAnimal() {
  loading.value = true
  try {
    const res = await getAnimalById(animalId.value)
    animal.value = res.data
  } catch {
    animal.value = null
  } finally {
    loading.value = false
  }
}

async function fetchDynamics() {
  dynamicsLoading.value = true
  try {
    const res = await getDynamicsByAnimalId(animalId.value, 1, 50)
    dynamics.value = res.data.records
  } catch {
    dynamics.value = []
  } finally {
    dynamicsLoading.value = false
  }
}

async function handleSubmitDynamic() {
  if (!newDynamicContent.value.trim()) return
  submittingDynamic.value = true
  try {
    await createDynamic({
      animalId: animalId.value,
      content: newDynamicContent.value.trim(),
    })
    newDynamicContent.value = ''
    await fetchDynamics()
  } catch (e: any) {
    alert(e.message || '发布失败')
  } finally {
    submittingDynamic.value = false
  }
}

async function handleDelete() {
  if (!confirm('确定要删除这只宠物的档案吗？')) return
  try {
    await deleteAnimal(animalId.value)
    router.push('/')
  } catch (e: any) {
    alert(e.message || '删除失败')
  }
}

async function handleCoverUpload(event: Event) {
  const input = event.target as HTMLInputElement
  if (!input.files?.length) return
  uploadingCover.value = true
  try {
    await uploadCover(animalId.value, input.files[0])
    await fetchAnimal()
  } catch (e: any) {
    alert(e.message || '上传失败')
  } finally {
    uploadingCover.value = false
  }
}

onMounted(() => {
  fetchAnimal()
  fetchDynamics()
})
</script>

<template>
  <div class="detail-page">
    <!-- 加载 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <!-- 未找到 -->
    <div v-else-if="!animal" class="empty-state container">
      <span class="empty-icon">😿</span>
      <h2>找不到这只宠物</h2>
      <RouterLink to="/" class="btn btn-primary">返回首页</RouterLink>
    </div>

    <!-- 详情 -->
    <template v-else>
      <!-- 封面区 -->
      <section class="detail-hero">
        <div class="hero-overlay"></div>
        <div class="hero-image" v-if="animal.coverImage">
          <img :src="animal.coverImage" :alt="animal.name" />
        </div>
        <div class="hero-placeholder" v-else>
          <span class="placeholder-emoji">{{ getTypeInfo(animal.type).emoji }}</span>
        </div>
      </section>

      <div class="detail-body container">
        <div class="detail-layout">
          <!-- 左侧信息 -->
          <div class="detail-info">
            <div class="info-card">
              <div class="info-header">
                <span class="info-type" :class="'type-' + animal.type.toLowerCase()">
                  {{ getTypeInfo(animal.type).emoji }} {{ getTypeInfo(animal.type).label }}
                </span>
                <div v-if="userStore.isAdmin()" class="info-actions">
                  <label class="btn btn-sm btn-secondary upload-btn">
                    {{ uploadingCover ? '上传中...' : '上传封面' }}
                    <input type="file" accept="image/*" hidden @change="handleCoverUpload" :disabled="uploadingCover" />
                  </label>
                  <RouterLink :to="`/admin/animal/edit/${animal.id}`" class="btn btn-sm btn-secondary">编辑</RouterLink>
                  <button class="btn btn-sm btn-secondary delete-btn" @click="handleDelete">删除</button>
                </div>
              </div>

              <h1 class="info-name">{{ animal.name }}</h1>

              <div class="info-meta">
                <span v-if="animal.area" class="meta-item">
                  <span class="meta-icon">📍</span>
                  {{ animal.area }}
                </span>
                <span class="meta-item">
                  <span class="meta-icon">📅</span>
                  {{ formatDate(animal.createTime) }} 入档
                </span>
              </div>

              <p v-if="animal.description" class="info-desc">{{ animal.description }}</p>
            </div>
          </div>

          <!-- 右侧动态 -->
          <div class="detail-dynamics">
            <h2 class="section-title">偶遇打卡</h2>

            <!-- 发布打卡 -->
            <div v-if="userStore.isLoggedIn" class="dynamic-form">
              <textarea
                v-model="newDynamicContent"
                placeholder="分享你与它的偶遇故事..."
                rows="3"
                class="dynamic-input"
              ></textarea>
              <button
                class="btn btn-primary btn-sm"
                :disabled="!newDynamicContent.trim() || submittingDynamic"
                @click="handleSubmitDynamic"
              >
                {{ submittingDynamic ? '发布中...' : '发布打卡' }}
              </button>
            </div>
            <div v-else class="login-hint">
              <RouterLink to="/login">登录</RouterLink> 后可以发布打卡动态
            </div>

            <!-- 动态时间轴 -->
            <div v-if="dynamicsLoading" class="dynamics-loading">
              <div class="loading-spinner small"></div>
            </div>
            <div v-else-if="dynamics.length === 0" class="dynamics-empty">
              <span>🐾</span>
              <p>还没有打卡记录，成为第一个偶遇者吧</p>
            </div>
            <div v-else class="timeline">
              <div v-for="d in dynamics" :key="d.id" class="timeline-item">
                <div class="timeline-dot"></div>
                <div class="timeline-content">
                  <p class="timeline-text">{{ d.content }}</p>
                  <span class="timeline-time">{{ formatDateTime(d.createTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.detail-page {
  padding-top: 68px;
}

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
}

.loading-spinner {
  width: 36px;
  height: 36px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.loading-spinner.small {
  width: 24px;
  height: 24px;
  border-width: 2px;
  margin: 24px auto;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 120px 0;
}

.empty-icon {
  font-size: 3rem;
  display: block;
  margin-bottom: 16px;
}

.empty-state h2 {
  font-family: var(--font-display);
  margin-bottom: 20px;
  color: var(--color-text-secondary);
}

/* 封面区 */
.detail-hero {
  position: relative;
  height: 320px;
  overflow: hidden;
  background: var(--color-primary-bg);
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom, transparent 50%, var(--color-bg));
  z-index: 2;
}

.hero-image {
  width: 100%;
  height: 100%;
}

.hero-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-primary-bg), var(--color-green-bg));
}

.placeholder-emoji {
  font-size: 5rem;
  opacity: 0.5;
}

/* 内容区 */
.detail-body {
  position: relative;
  z-index: 3;
  margin-top: -60px;
  padding-bottom: 80px;
}

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 32px;
  align-items: start;
}

/* 信息卡 */
.info-card {
  background: var(--color-surface);
  border-radius: var(--radius-lg);
  padding: 32px;
  box-shadow: var(--shadow-lg);
  border: 1px solid var(--color-border-light);
}

.info-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.info-type {
  padding: 4px 14px;
  border-radius: 20px;
  font-size: 0.82rem;
  font-weight: 600;
}

.type-cat {
  background: rgba(224, 122, 95, 0.12);
  color: var(--color-accent-dark);
}

.type-dog {
  background: rgba(91, 138, 94, 0.12);
  color: var(--color-green);
}

.info-actions {
  display: flex;
  gap: 8px;
}

.upload-btn {
  cursor: pointer;
}

.delete-btn {
  color: #c0392b !important;
  border-color: #e6d0ce !important;
}

.delete-btn:hover {
  background: #fdf0ef !important;
  border-color: #c0392b !important;
}

.info-name {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 900;
  color: var(--color-text);
  margin-bottom: 16px;
}

.info-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.9rem;
  color: var(--color-text-secondary);
}

.meta-icon {
  font-size: 0.85rem;
}

.info-desc {
  font-size: 0.95rem;
  line-height: 1.8;
  color: var(--color-text-secondary);
  padding-top: 16px;
  border-top: 1px solid var(--color-border-light);
}

/* 动态区 */
.detail-dynamics {
  background: var(--color-surface);
  border-radius: var(--radius-lg);
  padding: 28px;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-border-light);
}

.section-title {
  font-family: var(--font-display);
  font-size: 1.3rem;
  font-weight: 700;
  margin-bottom: 20px;
  color: var(--color-text);
}

.dynamic-form {
  margin-bottom: 24px;
}

.dynamic-input {
  width: 100%;
  padding: 14px 16px;
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-md);
  font-size: 0.92rem;
  color: var(--color-text);
  background: var(--color-bg);
  resize: vertical;
  transition: border-color var(--transition-fast);
  margin-bottom: 12px;
}

.dynamic-input:focus {
  border-color: var(--color-primary);
}

.dynamic-input::placeholder {
  color: var(--color-text-muted);
}

.login-hint {
  padding: 16px;
  text-align: center;
  font-size: 0.9rem;
  color: var(--color-text-muted);
  background: var(--color-primary-bg);
  border-radius: var(--radius-md);
  margin-bottom: 24px;
}

.login-hint a {
  color: var(--color-accent);
  font-weight: 600;
}

.dynamics-loading,
.dynamics-empty {
  text-align: center;
  padding: 32px 0;
  color: var(--color-text-muted);
}

.dynamics-empty span {
  font-size: 2rem;
  display: block;
  margin-bottom: 8px;
}

/* 时间轴 */
.timeline {
  position: relative;
  padding-left: 24px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 6px;
  top: 8px;
  bottom: 8px;
  width: 2px;
  background: var(--color-border);
  border-radius: 1px;
}

.timeline-item {
  position: relative;
  padding-bottom: 24px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -21px;
  top: 6px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--color-primary);
  border: 2px solid var(--color-surface);
  box-shadow: 0 0 0 2px var(--color-primary-light);
}

.timeline-content {
  background: var(--color-primary-bg);
  padding: 14px 18px;
  border-radius: var(--radius-md);
}

.timeline-text {
  font-size: 0.92rem;
  line-height: 1.6;
  color: var(--color-text);
  margin-bottom: 6px;
}

.timeline-time {
  font-size: 0.78rem;
  color: var(--color-text-muted);
}

@media (max-width: 768px) {
  .detail-hero {
    height: 220px;
  }

  .detail-layout {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .info-card {
    padding: 24px;
  }

  .info-name {
    font-size: 1.6rem;
  }
}
</style>
