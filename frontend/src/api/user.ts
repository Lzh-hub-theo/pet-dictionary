import request from './request'

export interface UserLogin {
  username: string
  password: string
}

export interface UserRegister {
  username: string
  password: string
  nickname?: string
}

export interface User {
  id: number
  username: string
  password: string
  nickname: string
  role: string
  avatar: string
  createTime: string
  updateTime: string
  deleted: number
}

export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

// 用户登录
export function login(data: UserLogin) {
  return request.post<any, ApiResult<User>>('/users/login', data)
}

// 用户登出
export function logout() {
  return request.post<any, ApiResult<void>>('/users/logout')
}

// 用户注册
export function register(data: UserRegister) {
  return request.post<any, ApiResult<User>>('/users/register', data)
}

// 查询用户信息
export function getUserById(id: number) {
  return request.get<any, ApiResult<User>>(`/users/${id}`)
}
