import { useState } from 'react'
import Table from '../components/Table'
import Pagination from '../components/Pagination'
import { useLeaves, useCancelLeave, useUpdateLeaveEndDate } from '../hooks/useLeaves'

export default function LeavesList() {
  const [page, setPage] = useState(0)
  const [size] = useState(10)
  const { data, isLoading, isError } = useLeaves(page, size)
  const cancel = useCancelLeave()
  const updateEnd = useUpdateLeaveEndDate()

  return (
    <div className="space-y-3">
      <h1 className="text-2xl font-bold">İzinler</h1>
      {isLoading && <div className="card">Yükleniyor...</div>}
      {isError && <div className="card text-red-600">Veri alınamadı.</div>}
      {data && (
        <>
          <Table headers={['Çalışan', 'Başlangıç', 'Bitiş', 'Gün', 'Durum', 'İşlem']}>
            {data.content.map((lv:any) => (
              <tr key={lv.id} className="hover:bg-gray-50">
                <td>{lv.employeeFullName ?? lv.employeeId}</td>
                <td>{lv.startDate}</td>
                <td>{lv.endDate}</td>
                <td>{lv.totalDays}</td>
                <td>{lv.status}</td>
                <td className="space-x-2">
                  <button className="btn" onClick={() => {
                    const nd = prompt('Yeni bitiş tarihi (YYYY-MM-DD):', lv.endDate)
                    if (nd) updateEnd.mutate({ leaveId: lv.id, newEndDate: nd })
                  }}>Bitişi Güncelle</button>
                  
                  <button className="btn" onClick={() => {
                    if (confirm('İptal etmek istediğine emin misin?')) cancel.mutate(lv.id)
                  }}>İptal</button>
                </td>
              </tr>
            ))}
          </Table>
          <Pagination page={data.number} totalPages={data.totalPages} onPageChange={setPage} />
        </>
      )}
    </div>
  )
}