import request from './request'

// 动物图鉴管理

export interface Animal {
  id: number
  name: string
  type: string
  area: string
  coverImage: string
  description: string
  createTime: string
  updateTime: string
  deleted: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

// 分页查询动物
export function getAnimals(params: {
  name?: string
  type?: string
  pageNum?: number
  pageSize?: number
}) {
  return request.get<any, ApiResult<PageResult<Animal>>>('/animals', { params })
}

// 查询动物详情
export function getAnimalById(id: number) {
  return request.get<any, ApiResult<Animal>>(`/animals/${id}`)
}

// 录入动物档案
export function createAnimal(data: {
  name: string
  type: string
  area?: string
  description?: string
}) {
  return request.post<any, ApiResult<Animal>>('/animals', data)
}

// 更新动物档案
export function updateAnimal(id: number, data: {
  name?: string
  type?: string
  area?: string
  description?: string
}) {
  return request.put<any, ApiResult<Animal>>(`/animals/${id}`, data)
}

// 删除动物档案
export function deleteAnimal(id: number) {
  return request.delete<any, ApiResult<void>>(`/animals/${id}`)
}

// 上传封面照片
export function uploadCover(id: number, file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<any, ApiResult<void>>(`/animals/${id}/cover`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

// 偶遇打卡动态

export interface AnimalDynamic {
  id: number
  animalId: number
  userId: number
  content: string
  createTime: string
  updateTime: string
  deleted: number
}

// 发布打卡动态
export function createDynamic(data: {
  animalId: number
  content: string
}) {
  return request.post<any, ApiResult<AnimalDynamic>>('/dynamics', data)
}

// 查询动物动态时间轴
export function getDynamicsByAnimalId(animalId: number, params?: {
  pageNum?: number
  pageSize?: number
}) {
  return request.get<any, ApiResult<PageResult<AnimalDynamic>>>(`/dynamics/animal/${animalId}`, { params })
}

// 用户管理

export interface User {
  id: number
  username: string
  password?: string
  nickname: string
  role: string
  avatar: string
  createTime: string
  updateTime: string
  deleted: number
}

// 用户登录
export function login(data: {
  username: string
  password: string
}) {
  return request.post<any, ApiResult<User>>('/users/login', data)
}

// 用户注册
export function register(data: {
  username: string
  password: string
  nickname?: string
}) {
  return request.post<any, ApiResult<User>>('/users/register', data)
}

// 用户登出
export function logout() {
  return request.post<any, ApiResult<void>>('/users/logout')
}

// 查询用户信息
export function getUserById(id: number) {
  return request.get<any, ApiResult<User>>(`/users/${id}`)
}
