import request from './request'

export interface AnimalQuery {
  name?: string
  type?: string
  pageNum?: number
  pageSize?: number
}

export interface AnimalCreate {
  name: string
  type: string
  area?: string
  description?: string
}

export interface AnimalUpdate {
  name?: string
  type?: string
  area?: string
  description?: string
}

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
export function getAnimals(params: AnimalQuery) {
  return request.get<any, ApiResult<PageResult<Animal>>>('/animals', { params })
}

// 查询动物详情
export function getAnimalById(id: number) {
  return request.get<any, ApiResult<Animal>>(`/animals/${id}`)
}

// 录入动物档案
export function createAnimal(data: AnimalCreate) {
  return request.post<any, ApiResult<Animal>>('/animals', data)
}

// 更新动物档案
export function updateAnimal(id: number, data: AnimalUpdate) {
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
