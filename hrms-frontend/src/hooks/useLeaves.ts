import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import api from '../lib/api'

export type Leave = {
  id: number
  startDate: string
  endDate: string
  totalDays: number
  employeeFullName?: string
  employeeId?: number
}

export type Page<T> = { content: T[]; totalElements: number; totalPages: number; size: number; number: number }

export function useLeaves(page: number, size: number) {
  return useQuery({
    queryKey: ['leaves', page, size],
    queryFn: async () => {
      const res = await api.get('/api/leaves')
      const data = res.data
      if (Array.isArray(data)) {
        return { content: data as Leave[], totalElements: data.length, totalPages: 1, size: data.length, number: 0 } as Page<Leave>
      }
      return data as Page<Leave>
    }
  })
}

export function useEmployeeLeaves(employeeId: number) {
  return useQuery({
    queryKey: ['leaves', 'employee', employeeId],
    queryFn: async () => {
      const res = await api.get(`/api/leaves/employee/${employeeId}`)
      return res.data as Leave[]
    }
  })
}

export type Summary = { totalDaysUsed: number; remainingDays: number; periodStart?: string; periodEnd?: string }

export function useLeaveSummary(employeeId: number) {
  return useQuery({
    queryKey: ['leaveSummary', employeeId],
    queryFn: async () => {
      const res = await api.get(`/api/leaves/summary/${employeeId}`)
      return res.data as Summary
    }
  })
}

export function useApplyLeave() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: async (payload: { employeeId: number; startDate: string; endDate: string; requestedDays: number }) => {
      // Service sign: createLeave(Long employeeId, LeaveRequest request)
      const body = { startDate: payload.startDate, endDate: payload.endDate, requestedDays: payload.requestedDays, employeeId: payload.employeeId }
      // two possible mappings: POST /api/leaves/{employeeId} or POST /api/leaves
      try {
        const res = await api.post(`/api/leaves/${payload.employeeId}`, body)
        return res.data as Leave
      } catch {
        const res = await api.post(`/api/leaves`, body)
        return res.data as Leave
      }
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['leaves'] })
  })
}

export function useUpdateLeaveEndDate() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: async ({ leaveId, newEndDate }: { leaveId: number; newEndDate: string }) => {
      const res = await api.patch(`/api/leaves/${leaveId}/end-date`, null, { params: { newEndDate } })
      return res.data as Leave
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['leaves'] })
  })
}

export function useCancelLeave() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: async (leaveId: number) => {
      await api.delete(`/api/leaves/${leaveId}`)
      return true
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['leaves'] })
  })
}



