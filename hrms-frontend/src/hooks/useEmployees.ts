import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query'
import api from '../lib/api'

export type Employee = {
  id: number
  firstName: string
  lastName: string
  email: string
  phone?: string
  position?: string
  status?: string
  departmentName?: string
  createdAt?: string
  remainingLeaveDays?: number
  departmentId: number
}

export type Page<T> = {
  content: T[]
  number: number
  totalPages: number
  totalElements: number
}

export function useEmployees(page = 0, size = 10, q = '') {
  return useQuery<Page<Employee>>({
    queryKey: ['employees', page, size, q],
    queryFn: async () => {
      const res = await api.get('/api/employees', { params: { page, size, q } })
      const data = res.data
      if (Array.isArray(data)) {
        return { content: data, number: 0, totalPages: 1, totalElements: data.length }
      }
      return data
    },
    placeholderData: keepPreviousData, 
  })
}

export function useTerminatedEmployees(enabled = true) {
  return useQuery<Page<Employee>>({
    queryKey: ['terminatedList'],
    queryFn: async () => {
      const res = await api.get('/api/employees/terminatedList'); 
      const data = res.data;
      if (Array.isArray(data)) {
        return { content: data, number: 0, totalPages: 1, totalElements: data.length };
      }
      return data;
    },
    enabled,                    
    placeholderData: keepPreviousData,
  });
}

export function useEmployee(id: number) {
  return useQuery<Employee>({
    queryKey: ['employee', id],
    queryFn: async () => (await api.get(`/api/employees/${id}`)).data,
    enabled: !!id,
    placeholderData: keepPreviousData,
  })
}

export function useCreateEmployee() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: async (payload: Partial<Employee>) => (await api.post('/api/employees', payload)).data as Employee,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['employees'] })
    },
  })
}

export function useUpdateEmployee() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: async ({ id, payload }: { id: number; payload: Partial<Employee> }) =>
      (await api.put(`/api/employees/${id}`, payload)).data as Employee,
    onSuccess: (_, vars) => {
      qc.invalidateQueries({ queryKey: ['employees'] })
      qc.invalidateQueries({ queryKey: ['employee', vars.id] })
    },
  })
}

export function useUpdateStatus() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: async ({ id, status, reason }: { id: number; status: string; reason?: string }) =>
      (await api.patch(`/api/employees/${id}/status`, null, { params: { status, reason } })).data as Employee,
    onSuccess: (_, vars) => {
      console.log('Status güncellendi:', vars.status)
      qc.invalidateQueries({ queryKey: ['employees'] })
      qc.invalidateQueries({ queryKey: ['employee', vars.id] })
    },
  })
}

export function useDeleteEmployee() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: async (id: number) => {
      await api.delete(`/api/employees/${id}`)
      return true
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['employees'] })
    },
  })
}
