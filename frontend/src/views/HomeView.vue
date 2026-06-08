<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { getAnimals } from '@/api/animal'
import type { Animal } from '@/api/animal'
import AnimalCard from '@/components/AnimalCard.vue'

const animals = ref<Animal[]>([])
const loading = ref(true)
const currentType = ref<string>('')
const searchName = ref('')
const currentPage = ref(1)
const totalPages = ref(0)
const total = ref(0)
const pageSize = 12

const typeFilters = [
  { label: '全部', value: '' },
  { label: '🐱 猫咪', value: 'CAT' },
  { label: '🐶 狗狗', value: 'DOG' },
]

async function fetchAnimals() {
  loading.value = true
  try {
    const res = await getAnimals({
      name: searchName.value || undefined,
      type: currentType.value || undefined,
      pageNum: currentPage.value,
      pageSize,
    })
    animals.value = res.data.records
    total.value = res.data.total
    totalPages.value = res.data.pages
  } catch {
    animals.value = []
  } finally {
    loading.value = false
  }
}

function setType(type: string) {
  currentType.value = type
  currentPage.value = 1
  fetchAnimals()
}

let searchTimer: ReturnType<typeof setTimeout>
function onSearchInput() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    fetchAnimals()
  }, 400)
}

function changePage(page: number) {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  fetchAnimals()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(fetchAnimals)
</script>

<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-bg">
        <div class="hero-circle hero-circle-1"></div>
        <div class="hero-circle hero-circle-2"></div>
        <div class="hero-circle hero-circle-3"></div>
      </div>
      <div class="hero-content container">
        <h1 class="hero-title">
          <span class="title-line">发现校园里的</span>
          <span class="title-highlight">毛茸茸伙伴</span>
        </h1>
        <p class="hero-subtitle">记录每一只校园流浪动物的故事，分享你与它们的偶遇时刻</p>
        <div class="hero-search">
          <span class="search-icon">🔍</span>
          <input
            v-model="searchName"
            type="text"
            placeholder="搜索宠物名字..."
            class="search-input"
            @input="onSearchInput"
          />
        </div>
      </div>
    </section>

    <!-- 筛选 & 列表 -->
    <section class="list-section container">
      <div class="list-header">
        <div class="type-filters">
          <button
            v-for="f in typeFilters"
            :key="f.value"
            class="filter-btn"
            :class="{ active: currentType === f.value }"
            @click="setType(f.value)"
          >
            {{ f.label }}
          </button>
        </div>
        <span class="list-count">共 {{ total }} 只</span>
      </div>

      <!-- 加载 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>正在加载...</p>
      </div>

      <!-- 空状态 -->
      <div v-else-if="animals.length === 0" class="empty-state">
        <span class="empty-icon">🐾</span>
        <p>还没有找到相关宠物</p>
        <button class="btn btn-secondary" @click="setType('')">查看全部</button>
      </div>

      <!-- 卡片网格 -->
      <div v-else class="animal-grid">
        <AnimalCard
          v-for="animal in animals"
          :key="animal.id"
          :animal="animal"
        />
      </div>

      <!-- 分页 -->
      <div v-if="totalPages > 1" class="pagination">
        <button
          class="page-btn"
          :disabled="currentPage <= 1"
          @click="changePage(currentPage - 1)"
        >
          上一页
        </button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button
          class="page-btn"
          :disabled="currentPage >= totalPages"
          @click="changePage(currentPage + 1)"
        >
          下一页
        </button>
      </div>
    </section>
  </div>
</template>

<style scoped>
/* Hero */
.hero {
  position: relative;
  padding: 140px 0 60px;
  overflow: hidden;
  min-height: 420px;
  display: flex;
  align-items: center;
}

.hero-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.hero-circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.5;
}

.hero-circle-1 {
  width: 400px;
  height: 400px;
  background: var(--color-primary-light);
  top: -100px;
  right: -50px;
  animation: float1 8s ease-in-out infinite;
}

.hero-circle-2 {
  width: 300px;
  height: 300px;
  background: var(--color-green-light);
  bottom: -80px;
  left: -60px;
  animation: float2 10s ease-in-out infinite;
}

.hero-circle-3 {
  width: 200px;
  height: 200px;
  background: var(--color-accent-light);
  top: 40%;
  left: 50%;
  animation: float3 12s ease-in-out infinite;
}

@keyframes float1 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-30px, 20px); }
}

@keyframes float2 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(20px, -30px); }
}

@keyframes float3 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-20px, -20px); }
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
}

.hero-title {
  font-family: var(--font-display);
  margin-bottom: 16px;
}

.title-line {
  display: block;
  font-size: 1.4rem;
  font-weight: 400;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.title-highlight {
  display: block;
  font-size: 2.8rem;
  font-weight: 900;
  background: linear-gradient(135deg, var(--color-accent), var(--color-primary-dark));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 1.05rem;
  color: var(--color-text-secondary);
  max-width: 480px;
  margin: 0 auto 32px;
  line-height: 1.7;
}

.hero-search {
  display: flex;
  align-items: center;
  max-width: 440px;
  margin: 0 auto;
  background: var(--color-surface);
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: 6px 20px;
  box-shadow: var(--shadow-md);
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.hero-search:focus-within {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-lg), 0 0 0 3px rgba(200, 149, 108, 0.15);
}

.search-icon {
  font-size: 1.1rem;
  margin-right: 10px;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  font-size: 1rem;
  padding: 10px 0;
  color: var(--color-text);
}

.search-input::placeholder {
  color: var(--color-text-muted);
}

/* 列表区 */
.list-section {
  padding: 40px 24px 80px;
}

.list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;
  flex-wrap: wrap;
  gap: 12px;
}

.type-filters {
  display: flex;
  gap: 8px;
}

.filter-btn {
  padding: 8px 20px;
  border-radius: 24px;
  font-size: 0.9rem;
  font-weight: 500;
  background: var(--color-surface);
  color: var(--color-text-secondary);
  border: 1.5px solid var(--color-border);
  transition: all var(--transition-fast);
}

.filter-btn:hover {
  border-color: var(--color-primary-light);
  color: var(--color-primary-dark);
}

.filter-btn.active {
  background: var(--color-primary);
  color: #fff;
  border-color: var(--color-primary);
}

.list-count {
  font-size: 0.88rem;
  color: var(--color-text-muted);
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 80px 0;
  color: var(--color-text-muted);
}

.loading-spinner {
  width: 36px;
  height: 36px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  margin: 0 auto 16px;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 0;
}

.empty-icon {
  font-size: 3rem;
  display: block;
  margin-bottom: 16px;
}

.empty-state p {
  color: var(--color-text-muted);
  margin-bottom: 20px;
}

/* 卡片网格 */
.animal-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(270px, 1fr));
  gap: 24px;
}

/* 分页 */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-top: 48px;
}

.page-btn {
  padding: 8px 20px;
  border-radius: var(--radius-md);
  font-size: 0.9rem;
  font-weight: 500;
  background: var(--color-surface);
  color: var(--color-text);
  border: 1.5px solid var(--color-border);
  transition: all var(--transition-fast);
}

.page-btn:hover:not(:disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary-dark);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 0.9rem;
  color: var(--color-text-secondary);
  font-weight: 500;
}

@media (max-width: 768px) {
  .hero {
    padding: 120px 0 40px;
    min-height: 340px;
  }

  .title-highlight {
    font-size: 2rem;
  }

  .hero-subtitle {
    font-size: 0.95rem;
  }

  .animal-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 16px;
  }
}
</style>
