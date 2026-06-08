<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createAnimal, updateAnimal, getAnimalById, uploadCover } from '@/api/animal'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => route.name === 'animal-edit')
const animalId = computed(() => Number(route.params.id))
const pageTitle = computed(() => isEdit.value ? '编辑宠物档案' : '录入新宠物')

const form = ref({
  name: '',
  type: 'CAT',
  area: '',
  description: '',
})
const coverFile = ref<File | null>(null)
const coverPreview = ref('')
const loading = ref(false)
const fetching = ref(false)
const error = ref('')

const typeOptions = [
  { label: '🐱 猫咪', value: 'CAT' },
  { label: '🐶 狗狗', value: 'DOG' },
]

onMounted(async () => {
  if (isEdit.value && animalId.value) {
    fetching.value = true
    try {
      const res = await getAnimalById(animalId.value)
      form.value = {
        name: res.data.name,
        type: res.data.type,
        area: res.data.area,
        description: res.data.description,
      }
      if (res.data.coverImage) {
        coverPreview.value = res.data.coverImage
      }
    } catch (e: any) {
      error.value = '获取宠物信息失败'
    } finally {
      fetching.value = false
    }
  }
})

function handleFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  if (!input.files?.length) return
  coverFile.value = input.files[0]
  const reader = new FileReader()
  reader.onload = (e) => {
    coverPreview.value = e.target?.result as string
  }
  reader.readAsDataURL(coverFile.value)
}

async function handleSubmit() {
  if (!form.value.name || !form.value.type) {
    error.value = '请填写宠物名字和类型'
    return
  }
  loading.value = true
  error.value = ''
  try {
    let res
    if (isEdit.value) {
      res = await updateAnimal(animalId.value, form.value)
    } else {
      res = await createAnimal(form.value)
    }

    // 上传封面
    if (coverFile.value) {
      const id = isEdit.value ? animalId.value : res.data.id
      await uploadCover(id, coverFile.value)
    }

    router.push(isEdit.value ? `/animal/${animalId.value}` : '/')
  } catch (e: any) {
    error.value = e.message || '操作失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="edit-page">
    <div class="edit-card container">
      <div class="edit-header">
        <button class="back-btn" @click="router.back()">
          <span class="back-arrow">←</span> 返回
        </button>
        <h1 class="edit-title">{{ pageTitle }}</h1>
      </div>

      <div v-if="fetching" class="loading-state">
        <div class="loading-spinner"></div>
      </div>

      <form v-else class="edit-form" @submit.prevent="handleSubmit">
        <!-- 封面上传 -->
        <div class="cover-upload">
          <div class="cover-preview" :class="{ 'has-image': coverPreview }">
            <img v-if="coverPreview" :src="coverPreview" alt="封面预览" />
            <span v-else class="cover-placeholder">📷</span>
          </div>
          <label class="cover-btn btn btn-secondary btn-sm">
            选择封面图片
            <input type="file" accept="image/*" hidden @change="handleFileChange" />
          </label>
        </div>

        <div class="form-group">
          <label class="form-label">宠物名字 <span class="required">*</span></label>
          <input
            v-model="form.name"
            type="text"
            class="form-input"
            placeholder="给这只小可爱取个名字"
          />
        </div>

        <div class="form-group">
          <label class="form-label">宠物类型 <span class="required">*</span></label>
          <div class="type-selector">
            <button
              v-for="opt in typeOptions"
              :key="opt.value"
              type="button"
              class="type-option"
              :class="{ active: form.type === opt.value }"
              @click="form.type = opt.value"
            >
              {{ opt.label }}
            </button>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">常驻区域</label>
          <input
            v-model="form.area"
            type="text"
            class="form-input"
            placeholder="例如：图书馆草坪、西区食堂"
          />
        </div>

        <div class="form-group">
          <label class="form-label">描述信息</label>
          <textarea
            v-model="form.description"
            class="form-input form-textarea"
            placeholder="描述一下这只宠物的特征、性格..."
            rows="4"
          ></textarea>
        </div>

        <p v-if="error" class="form-error">{{ error }}</p>

        <div class="form-actions">
          <button type="button" class="btn btn-secondary" @click="router.back()">取消</button>
          <button type="submit" class="btn btn-primary" :disabled="loading">
            {{ loading ? '提交中...' : (isEdit ? '保存修改' : '录入宠物') }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.edit-page {
  padding: 100px 0 80px;
  min-height: 100vh;
}

.edit-card {
  max-width: 600px;
  margin: 0 auto;
}

.edit-header {
  margin-bottom: 32px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  background: none;
  font-size: 0.9rem;
  color: var(--color-text-secondary);
  margin-bottom: 12px;
  transition: color var(--transition-fast);
}

.back-btn:hover {
  color: var(--color-text);
}

.back-arrow {
  font-size: 1.1rem;
}

.edit-title {
  font-family: var(--font-display);
  font-size: 1.8rem;
  font-weight: 900;
  color: var(--color-text);
}

.loading-state {
  display: flex;
  justify-content: center;
  padding: 60px 0;
}

.loading-spinner {
  width: 36px;
  height: 36px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.edit-form {
  background: var(--color-surface);
  border-radius: var(--radius-lg);
  padding: 32px;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-border-light);
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 封面上传 */
.cover-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.cover-preview {
  width: 100px;
  height: 100px;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-primary-bg);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px dashed var(--color-border);
  flex-shrink: 0;
}

.cover-preview.has-image {
  border-style: solid;
  border-color: var(--color-primary-light);
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  font-size: 2rem;
  opacity: 0.5;
}

.cover-btn {
  cursor: pointer;
}

/* 表单 */
.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--color-text);
}

.required {
  color: var(--color-accent);
}

.form-input {
  padding: 12px 16px;
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-md);
  font-size: 0.95rem;
  color: var(--color-text);
  background: var(--color-bg);
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.form-input:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(200, 149, 108, 0.15);
}

.form-input::placeholder {
  color: var(--color-text-muted);
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

.type-selector {
  display: flex;
  gap: 10px;
}

.type-option {
  flex: 1;
  padding: 12px 16px;
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-md);
  font-size: 0.95rem;
  font-weight: 500;
  background: var(--color-bg);
  color: var(--color-text-secondary);
  transition: all var(--transition-fast);
}

.type-option:hover {
  border-color: var(--color-primary-light);
}

.type-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
  color: var(--color-primary-dark);
}

.form-error {
  font-size: 0.85rem;
  color: #c0392b;
  background: #fdf0ef;
  padding: 8px 14px;
  border-radius: var(--radius-sm);
}

.form-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding-top: 8px;
}

@media (max-width: 480px) {
  .edit-form {
    padding: 24px 20px;
  }

  .type-selector {
    flex-direction: column;
  }
}
</style>
