import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/HomeView.vue'),
    },
    {
      path: '/animal/:id',
      name: 'animal-detail',
      component: () => import('@/views/AnimalDetailView.vue'),
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/RegisterView.vue'),
    },
    {
      path: '/admin/animal/create',
      name: 'animal-create',
      component: () => import('@/views/AnimalEditView.vue'),
    },
    {
      path: '/admin/animal/edit/:id',
      name: 'animal-edit',
      component: () => import('@/views/AnimalEditView.vue'),
    },
  ],
  scrollBehavior() {
    return { top: 0 }
  },
})

export default router
