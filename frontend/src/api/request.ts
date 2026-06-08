import axios from 'axios'

const request = axios.create({
  baseURL: 'http://localhost:8123/api',
  timeout: 10000,
  withCredentials: true,
})

request.interceptors.response.use(
  (response) => {
    const { data } = response
    if (data.code !== 0 && data.code !== 200) {
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return data
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default request
