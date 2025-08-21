import axios from 'axios'

const base = import.meta.env.VITE_API_BASE_URL || ''

const api = axios.create({
  baseURL: base,
})

// Hataları konsola görünür yaz
api.interceptors.response.use(
  (r) => r,
  (err) => {
    console.error('API error:', err?.response?.status, err?.response?.data ?? err.message)
    throw err
  }
)

export default api
