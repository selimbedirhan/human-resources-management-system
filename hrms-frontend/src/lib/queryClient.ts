import { QueryClient } from '@tanstack/react-query'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
})

export default queryClient

//pencereye geri dönünce otomatik refetch kapalı, hata durumda 1 kez yeniden dene.
// bir kez yeniden dene, sonra hata ver. bazı internet hatalarını için.
//Geçici bağlantı sorunlarında kullanıcıyı kurtarır; sınırsız denemeyi engeller.