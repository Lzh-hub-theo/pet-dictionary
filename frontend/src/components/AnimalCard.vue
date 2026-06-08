<script setup lang="ts">
import type { Animal } from '@/api/animal'

defineProps<{
  animal: Animal
}>()

const typeMap: Record<string, { label: string; emoji: string; class: string }> = {
  CAT: { label: '猫咪', emoji: '🐱', class: 'type-cat' },
  DOG: { label: '狗狗', emoji: '🐶', class: 'type-dog' },
}

function getTypeInfo(type: string) {
  return typeMap[type] || { label: type, emoji: '🐾', class: 'type-other' }
}
</script>

<template>
  <RouterLink :to="`/animal/${animal.id}`" class="animal-card">
    <div class="card-image">
      <img
        v-if="animal.coverImage"
        :src="animal.coverImage"
        :alt="animal.name"
        loading="lazy"
      />
      <div v-else class="card-placeholder">
        <span class="placeholder-emoji">{{ getTypeInfo(animal.type).emoji }}</span>
      </div>
      <span class="card-type" :class="getTypeInfo(animal.type).class">
        {{ getTypeInfo(animal.type).emoji }} {{ getTypeInfo(animal.type).label }}
      </span>
    </div>
    <div class="card-body">
      <h3 class="card-name">{{ animal.name }}</h3>
      <p v-if="animal.area" class="card-area">
        <span class="area-icon">📍</span>
        {{ animal.area }}
      </p>
      <p v-if="animal.description" class="card-desc">{{ animal.description }}</p>
    </div>
  </RouterLink>
</template>

<style scoped>
.animal-card {
  display: flex;
  flex-direction: column;
  background: var(--color-surface);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-normal);
  border: 1px solid var(--color-border-light);
}

.animal-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: var(--color-primary-light);
}

.card-image {
  position: relative;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: var(--color-primary-bg);
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.animal-card:hover .card-image img {
  transform: scale(1.06);
}

.card-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-primary-bg), var(--color-green-bg));
}

.placeholder-emoji {
  font-size: 3.5rem;
  opacity: 0.6;
}

.card-type {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.78rem;
  font-weight: 600;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.type-cat {
  background: rgba(224, 122, 95, 0.85);
  color: #fff;
}

.type-dog {
  background: rgba(91, 138, 94, 0.85);
  color: #fff;
}

.type-other {
  background: rgba(200, 149, 108, 0.85);
  color: #fff;
}

.card-body {
  padding: 16px 18px 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-name {
  font-family: var(--font-display);
  font-size: 1.2rem;
  font-weight: 700;
  color: var(--color-text);
  margin-bottom: 6px;
}

.card-area {
  font-size: 0.85rem;
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.area-icon {
  font-size: 0.8rem;
}

.card-desc {
  font-size: 0.85rem;
  color: var(--color-text-muted);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
