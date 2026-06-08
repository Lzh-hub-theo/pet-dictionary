import { reactive, computed } from 'vue'

interface UserInfo {
  id: number
  username: string
  nickname: string
  role: string
  avatar: string
}

const state = reactive({
  user: loadUser(),
})

function loadUser(): UserInfo | null {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch {
    return null
  }
}

export function useUserStore() {
  const isLoggedIn = computed(() => !!state.user)
  const userInfo = computed(() => state.user)

  const setUser = (user: UserInfo | null) => {
    state.user = user
    if (user) {
      localStorage.setItem('user', JSON.stringify(user))
    } else {
      localStorage.removeItem('user')
    }
  }

  const clearUser = () => {
    setUser(null)
  }

  return { isLoggedIn, userInfo, setUser, clearUser }
}
