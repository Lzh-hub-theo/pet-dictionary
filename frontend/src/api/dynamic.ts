import request from './request'

export interface DynamicCreate {
  animalId: number
  content: string
}

export interface AnimalDynamic {
  id: number
  animalId: number
  userId: number
  content: string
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

// 发布打卡动态
export function createDynamic(data: DynamicCreate) {
  return request.post<any, ApiResult<AnimalDynamic>>('/dynamics', data)
}

// 查询动物动态时间轴
export function getDynamicsByAnimalId(animalId: number, pageNum = 1, pageSize = 10) {
  return request.get<any, ApiResult<PageResult<AnimalDynamic>>>(`/dynamics/animal/${animalId}`, {
    params: { pageNum, pageSize },
  })
}
