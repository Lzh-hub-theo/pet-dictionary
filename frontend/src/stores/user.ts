import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { User } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const user = ref<User | null>(null)
  const isLoggedIn = ref(false)

  function setUser(u: User) {
    user.value = u
    isLoggedIn.value = true
  }

  function clearUser() {
    user.value = null
    isLoggedIn.value = false
  }

  function isAdmin() {
    return user.value?.role === 'ADMIN'
  }

  return { user, isLoggedIn, setUser, clearUser, isAdmin }
})
