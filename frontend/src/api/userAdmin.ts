import api from './auth'
import type { User, UserQueryParams, UserCreateRequest, PageResult, Result } from '@/types/user'

export const userAdminApi = {
  listUsers: async (params: UserQueryParams): Promise<Result<PageResult<User>>> => {
    const response = await api.get('/admin/users', { params })
    return response.data
  },

  createUser: async (data: UserCreateRequest): Promise<Result<User>> => {
    const response = await api.post('/admin/users', data)
    return response.data
  },

  deleteUser: async (id: number): Promise<Result<void>> => {
    const response = await api.delete(`/admin/users/${id}`)
    return response.data
  },

  getUserById: async (id: number): Promise<Result<User>> => {
    const response = await api.get(`/admin/users/${id}`)
    return response.data
  }
}
