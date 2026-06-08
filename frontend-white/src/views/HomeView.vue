<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { getAnimals } from '@/api'
import type { Animal } from '@/api'
import PetCard from '@/components/PetCard.vue'

const animals = ref<Animal[]>([])
const loading = ref(true)
const searchName = ref('')
const filterType = ref('')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const totalPages = ref(0)

const fetchAnimals = async () => {
  loading.value = true
  try {
    const res = await getAnimals({
      name: searchName.value || undefined,
      type: filterType.value || undefined,
      pageNum: currentPage.value,
      pageSize: pageSize.value,
    })
    animals.value = res.data?.records || []
    total.value = res.data?.total || 0
    totalPages.value = res.data?.pages || 0
  } catch (e) {
    console.error('获取动物列表失败', e)
    animals.value = []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchAnimals()
}

const handleTypeFilter = (type: string) => {
  filterType.value = filterType.value === type ? '' : type
  currentPage.value = 1
  fetchAnimals()
}

const goToPage = (page: number) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  fetchAnimals()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(fetchAnimals)

watch([searchName], () => {
  // debounce handled by button click
})
</script>

<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-inner container">
        <div class="hero-text">
          <h1 class="hero-title">
            发现校园里的<br />
            <span class="hero-accent">毛茸茸伙伴</span>
          </h1>
          <p class="hero-subtitle">
            记录校园中每一只流浪动物的故事，分享你与它们的温暖邂逅
          </p>
        </div>
        <div class="hero-decoration">
          <div class="paw paw-1">
            <svg width="48" height="48" viewBox="0 0 48 48" fill="none" opacity="0.12">
              <circle cx="24" cy="30" r="10" fill="currentColor"/>
              <circle cx="15" cy="18" r="5" fill="currentColor"/>
              <circle cx="33" cy="18" r="5" fill="currentColor"/>
              <circle cx="10" cy="27" r="4" fill="currentColor"/>
              <circle cx="38" cy="27" r="4" fill="currentColor"/>
            </svg>
          </div>
          <div class="paw paw-2">
            <svg width="36" height="36" viewBox="0 0 48 48" fill="none" opacity="0.08">
              <circle cx="24" cy="30" r="10" fill="currentColor"/>
              <circle cx="15" cy="18" r="5" fill="currentColor"/>
              <circle cx="33" cy="18" r="5" fill="currentColor"/>
              <circle cx="10" cy="27" r="4" fill="currentColor"/>
              <circle cx="38" cy="27" r="4" fill="currentColor"/>
            </svg>
          </div>
        </div>
      </div>
    </section>

    <!-- Search & Filter -->
    <section class="filter-section container">
      <div class="filter-bar">
        <div class="search-box">
          <svg class="search-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="11" cy="11" r="8"/>
            <line x1="21" y1="21" x2="16.65" y2="16.65"/>
          </svg>
          <input
            v-model="searchName"
            type="text"
            placeholder="搜索宠物名字..."
            class="search-input"
            @keyup.enter="handleSearch"
          />
          <button class="search-btn" @click="handleSearch">搜索</button>
        </div>
        <div class="type-filters">
          <button
            :class="['filter-chip', { active: filterType === '' }]"
            @click="handleTypeFilter('')"
          >
            全部
          </button>
          <button
            :class="['filter-chip', 'chip-cat', { active: filterType === 'CAT' }]"
            @click="handleTypeFilter('CAT')"
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10 10-4.5 10-10S17.5 2 12 2zm-2 7c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm4 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm-2 6c-2.33 0-4.31-1.46-5.11-3.5h10.22c-.8 2.04-2.78 3.5-5.11 3.5z"/></svg>
            猫咪
          </button>
          <button
            :class="['filter-chip', 'chip-dog', { active: filterType === 'DOG' }]"
            @click="handleTypeFilter('DOG')"
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M4.5 9.5C3 9.5 2 8 2 6.5S3.5 3 4.5 3 7 4 7 6.5 6 9.5 4.5 9.5zm5-3C8 6.5 7 5 7 3.5S8.5.5 9.5.5 12 1.5 12 3.5 11 6.5 9.5 6.5zm5 0C13 6.5 12 5 12 3.5S13.5.5 14.5.5 17 1.5 17 3.5 16 6.5 14.5 6.5zm5 3C18 9.5 17 8 17 6.5S18.5 3 19.5 3 22 4 22 6.5 21 9.5 19.5 9.5zM21 14c0 4-3.5 9-9 9s-9-5-9-9c0-2 1.5-3 3-3h12c1.5 0 3 1 3 3z"/></svg>
            狗狗
          </button>
        </div>
      </div>
    </section>

    <!-- Pet Grid -->
    <section class="pet-grid-section container">
      <!-- Loading -->
      <div v-if="loading" class="pet-grid">
        <div v-for="i in 6" :key="i" class="skeleton-card">
          <div class="skeleton" style="aspect-ratio: 4/3; border-radius: var(--radius-lg) var(--radius-lg) 0 0;"></div>
          <div style="padding: 16px; display: flex; flex-direction: column; gap: 8px;">
            <div class="skeleton" style="height: 20px; width: 60%;"></div>
            <div class="skeleton" style="height: 14px; width: 40%;"></div>
            <div class="skeleton" style="height: 14px; width: 80%;"></div>
          </div>
        </div>
      </div>

      <!-- Empty -->
      <div v-else-if="animals.length === 0" class="empty-state">
        <svg width="64" height="64" viewBox="0 0 64 64" fill="none" opacity="0.3">
          <circle cx="32" cy="36" r="16" stroke="currentColor" stroke-width="2"/>
          <circle cx="26" cy="32" r="2" fill="currentColor"/>
          <circle cx="38" cy="32" r="2" fill="currentColor"/>
          <path d="M27 39c2 2.5 8 2.5 10 0" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
        </svg>
        <p class="empty-text">还没有宠物档案，快来录入第一只吧</p>
      </div>

      <!-- Grid -->
      <div v-else class="pet-grid">
        <PetCard
          v-for="(animal, index) in animals"
          :key="animal.id"
          :animal="animal"
          :index="index"
        />
      </div>

      <!-- Pagination -->
      <div v-if="totalPages > 1" class="pagination">
        <button
          :disabled="currentPage <= 1"
          class="page-btn"
          @click="goToPage(currentPage - 1)"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
        </button>
        <template v-for="page in totalPages" :key="page">
          <button
            v-if="page === 1 || page === totalPages || Math.abs(page - currentPage) <= 1"
            :class="['page-btn', { active: page === currentPage }]"
            @click="goToPage(page)"
          >
            {{ page }}
          </button>
          <span v-else-if="Math.abs(page - currentPage) === 2" class="page-dots">...</span>
        </template>
        <button
          :disabled="currentPage >= totalPages"
          class="page-btn"
          @click="goToPage(currentPage + 1)"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
        </button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home {
  padding-bottom: var(--space-3xl);
}

/* Hero */
.hero {
  padding: var(--space-3xl) 0 var(--space-2xl);
  position: relative;
  overflow: hidden;
}

.hero-inner {
  position: relative;
}

.hero-text {
  max-width: 520px;
  position: relative;
  z-index: 1;
}

.hero-title {
  font-family: var(--font-display);
  font-size: clamp(2rem, 5vw, 3rem);
  line-height: 1.2;
  color: var(--text-primary);
  margin-bottom: var(--space-md);
}

.hero-accent {
  color: var(--accent-primary);
  position: relative;
}

.hero-accent::after {
  content: '';
  position: absolute;
  bottom: 2px;
  left: 0;
  width: 100%;
  height: 3px;
  background: var(--accent-light);
  border-radius: 2px;
}

.hero-subtitle {
  font-size: 1.05rem;
  color: var(--text-secondary);
  line-height: 1.7;
  max-width: 420px;
}

.hero-decoration {
  position: absolute;
  top: -20px;
  right: 0;
  pointer-events: none;
}

.paw {
  color: var(--accent-primary);
}

.paw-1 {
  position: absolute;
  top: 0;
  right: 60px;
  transform: rotate(-15deg);
}

.paw-2 {
  position: absolute;
  top: 60px;
  right: 0;
  transform: rotate(20deg);
}

/* Filter */
.filter-section {
  margin-bottom: var(--space-xl);
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  flex-wrap: wrap;
}

.search-box {
  display: flex;
  align-items: center;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-full);
  padding: 4px 4px 4px 16px;
  flex: 1;
  max-width: 400px;
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.search-box:focus-within {
  border-color: var(--accent-primary);
  box-shadow: 0 0 0 3px rgba(58, 123, 213, 0.1);
}

.search-icon {
  color: var(--text-placeholder);
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  padding: 8px 12px;
  font-size: 0.9rem;
  color: var(--text-primary);
  background: transparent;
  min-width: 0;
}

.search-input::placeholder {
  color: var(--text-placeholder);
}

.search-btn {
  padding: 8px 20px;
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--text-inverse);
  background: var(--accent-primary);
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
  white-space: nowrap;
}

.search-btn:hover {
  background: var(--accent-hover);
}

.type-filters {
  display: flex;
  gap: var(--space-sm);
}

.filter-chip {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 7px 16px;
  font-size: 0.85rem;
  font-weight: 500;
  color: var(--text-secondary);
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.filter-chip:hover {
  border-color: var(--border-medium);
  color: var(--text-primary);
}

.filter-chip.active {
  background: var(--accent-primary);
  color: var(--text-inverse);
  border-color: var(--accent-primary);
}

.chip-cat.active {
  background: var(--tag-cat);
  border-color: var(--tag-cat);
}

.chip-dog.active {
  background: var(--tag-dog);
  border-color: var(--tag-dog);
}

/* Pet Grid */
.pet-grid-section {
  min-height: 300px;
}

.pet-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: var(--space-lg);
}

.skeleton-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-light);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-3xl);
  color: var(--text-secondary);
}

.empty-text {
  margin-top: var(--space-md);
  font-size: 0.95rem;
}

/* Pagination */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-sm);
  margin-top: var(--space-2xl);
}

.page-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 36px;
  height: 36px;
  padding: 0 8px;
  font-size: 0.85rem;
  font-weight: 500;
  color: var(--text-secondary);
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.page-btn:hover:not(:disabled) {
  border-color: var(--accent-primary);
  color: var(--accent-primary);
}

.page-btn.active {
  background: var(--accent-primary);
  color: var(--text-inverse);
  border-color: var(--accent-primary);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-dots {
  color: var(--text-placeholder);
  font-size: 0.85rem;
  padding: 0 4px;
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box {
    max-width: 100%;
  }

  .type-filters {
    justify-content: center;
  }

  .pet-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: var(--space-md);
  }
}
</style>
