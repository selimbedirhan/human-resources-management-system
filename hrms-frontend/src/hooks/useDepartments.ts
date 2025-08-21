import { useQuery } from '@tanstack/react-query' //veri getirme ve cache işlemleri
import api from '../lib/api' 

export type Department = { id: number; name: string }

export function useDepartments() {
  return useQuery({
    queryKey: ['departments'], //cache anahtarı. Aynı key ile yapılan çağrılar cache’i paylaşıyor. 
    queryFn: async () => { //veriyi nasıl alacağını anlatan fonksiyon
      const res = await api.get('/api/departments')
      return res.data as Department[]
    }
  })
}
