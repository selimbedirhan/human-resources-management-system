import { useEffect, useMemo, useState } from 'react'
import { useApplyLeave} from '../hooks/useLeaves'
import { businessDaysBetween } from '../lib/dateUtils'

export default function LeaveApplyForm() {
  const [employeeId, setEmployeeId] = useState<number>(1) // demo için sabit; gerçek uygulamada oturumdan gelmeli
  const [startDate, setStartDate] = useState<string>('')
  const [endDate, setEndDate] = useState<string>('')
  const [type, setType] = useState<string>('ANNUAL')
  const [note, setNote] = useState<string>('')
  const year = useMemo(()=> (startDate ? Number(startDate.slice(0,4)) : new Date().getFullYear()), [startDate])

  const apply = useApplyLeave()

  const days = useMemo(()=> {
    if (!startDate || !endDate) return 0
    if (endDate < startDate) return 0
    return businessDaysBetween(startDate, endDate)
  }, [startDate, endDate])

  useEffect(()=>{
    // Eğer endDate startDate'den önce seçildiyse resetle
    if (endDate && startDate && endDate < startDate) setEndDate(startDate)
  }, [startDate, endDate])

  return (
    <form className="card space-y-3 max-w-xl" onSubmit={(e)=>{
      e.preventDefault()
      // Backend: LeaveRequest requires startDate, endDate, requestedDays, employeeId
      apply.mutate({ employeeId, startDate, endDate, requestedDays: days })
    }}>
      <h2 className="text-xl font-semibold">İzin Başvurusu</h2>
      <div>
        <label className="label">Çalışan ID</label>
        <input className="input" type="number" value={employeeId} onChange={e=>setEmployeeId(Number(e.target.value))} />
      </div>
      <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
        <div>
          <label className="label">Başlangıç</label>
          <input className="input" type="date" value={startDate} onChange={e=>setStartDate(e.target.value)} />
        </div>
        <div>
          <label className="label">Bitiş</label>
          <input className="input" type="date" value={endDate} onChange={e=>setEndDate(e.target.value)} />
        </div>
      </div>
      <div>
        <label className="label">Tür</label>
        <select className="input" value={type} onChange={e=>setType(e.target.value)}>
          <option value="ANNUAL">Yıllık</option>
          <option value="SICK">Hastalık</option>
          <option value="UNPAID">Ücretsiz</option>
        </select>
      </div>
      <div>
        <label className="label">Not</label>
        <textarea className="input" value={note} onChange={e=>setNote(e.target.value)} />
      </div>

      <div className="p-3 bg-gray-50 rounded-xl border text-sm">
        <div>Hafta sonu ve resmi tatiller düşülmüş iş günü: <b>{days}</b></div>
      </div>

      <button className="btn" type="submit" disabled={!startDate || !endDate || days<=0}>
        Gönder
      </button>
      {apply.isError && <div className="text-red-600 text-sm">Başvuru başarısız.</div>}
      {apply.isSuccess && <div className="text-green-600 text-sm">Başvuru alındı.</div>}
    </form>
  )
}