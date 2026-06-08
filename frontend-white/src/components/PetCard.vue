<script setup lang="ts">
import type { Animal } from '@/api'

defineProps<{
  animal: Animal
  index?: number
}>()

const getTypeLabel = (type: string) => {
  return type === 'CAT' ? '猫咪' : type === 'DOG' ? '狗狗' : type
}

const getTypeClass = (type: string) => {
  return type === 'CAT' ? 'type-cat' : type === 'DOG' ? 'type-dog' : ''
}

const getDefaultCover = (type: string) => {
  return type === 'CAT'
    ? 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20orange%20cat%20sitting%20on%20grass%20campus%20warm%20sunlight%20soft%20illustration%20style&image_size=square'
    : 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20golden%20retriever%20sitting%20on%20campus%20lawn%20warm%20sunlight%20soft%20illustration%20style&image_size=square'
}
</script>

<template>
  <router-link :to="`/pet/${animal.id}`" class="pet-card" :style="{ animationDelay: `${(index || 0) * 0.06}s` }">
    <div class="card-image">
      <img
        v-if="animal.coverImage"
        :src="animal.coverImage"
        :alt="animal.name"
        loading="lazy"
      />
      <img
        v-else
        :src="getDefaultCover(animal.type)"
        :alt="animal.name"
        loading="lazy"
      />
      <span :class="['type-badge', getTypeClass(animal.type)]">
        {{ getTypeLabel(animal.type) }}
      </span>
    </div>
    <div class="card-body">
      <h3 class="card-name">{{ animal.name }}</h3>
      <p v-if="animal.area" class="card-area">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
          <circle cx="12" cy="10" r="3"/>
        </svg>
        {{ animal.area }}
      </p>
      <p v-if="animal.description" class="card-desc">{{ animal.description }}</p>
    </div>
  </router-link>
</template>

<style scoped>
.pet-card {
  display: flex;
  flex-direction: column;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-normal);
  animation: fadeUp 0.45s var(--transition-slow) both;
  cursor: pointer;
  text-decoration: none;
  color: inherit;
  border: 1px solid var(--border-light);
}

.pet-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card-hover);
  border-color: var(--accent-light);
}

.card-image {
  position: relative;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: var(--bg-input);
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}

.pet-card:hover .card-image img {
  transform: scale(1.05);
}

.type-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 0.75rem;
  font-weight: 600;
  padding: 3px 10px;
  border-radius: var(--radius-full);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.type-cat {
  color: var(--tag-cat);
  background: var(--tag-cat-bg);
}

.type-dog {
  color: var(--tag-dog);
  background: var(--tag-dog-bg);
}

.card-body {
  padding: var(--space-md);
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  flex: 1;
}

.card-name {
  font-family: var(--font-display);
  font-size: 1.15rem;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.3;
}

.card-area {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.card-desc {
  font-size: 0.82rem;
  color: var(--text-secondary);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-top: 2px;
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
