import { useParams } from 'react-router-dom'
import { useEmployee, useUpdateEmployee, useUpdateStatus } from '../hooks/useEmployees'
import DocumentUpload from '../components/DocumentUpload'
import { useEffect } from 'react'
import { useForm } from 'react-hook-form' //form doldurturur

export default function EmployeeDetail() {
  const { id } = useParams()
  const empId = Number(id)
  const { data, isLoading, isError } = useEmployee(empId)
  const update = useUpdateEmployee()
  const updateStatus = useUpdateStatus()
  const { register, handleSubmit, reset } = useForm<any>()

  useEffect(()=>{ if (data) reset(data) }, [data, reset])

  const onSubmit = (form:any) => {
    update.mutate({ id: empId, payload: form }) //kaydet
  }

  return (
    <div className="space-y-3">
      <h1 className="text-2xl font-bold">{data?.firstName} {data?.lastName}</h1>
      {isLoading && <div>Yükleniyor…</div>}
      {isError && <div className="text-red-600">Hata oluştu.</div>}
      {data && (
        <>
          <form className="card space-y-3" onSubmit={handleSubmit(onSubmit)}>
            <div className="grid md:grid-cols-2 gap-3">
              <label className="label">Ad<input className="input" {...register('firstName')} /></label>
              <label className="label">Soyad<input className="input" {...register('lastName')} /></label>
              <label className="label">Email<input className="input" {...register('email')} /></label>
              <label className="label">Telefon<input className="input" {...register('phone')} /></label>
              <label className="label">Pozisyon<input className="input" {...register('position')} /></label>
              <label style={{display:"none"}}  className="label">Department Id<input className="input" {...register('departmentId')} /></label>
            </div>
            <div className="flex gap-2 items-end">
              <button className="btn" type="submit" disabled={update.isPending}>Kaydet</button>
              <div className="flex items-center gap-2">
                <select className="input" defaultValue={data.status} onChange={(e)=>{
                  updateStatus.mutate({ id: empId, status: e.target.value })
                }}>
                  {['ACTIVE','INACTIVE','TERMINATED'].map(s=>(

                    <option key={s} value={s}>{s}</option>
                  ))}
                </select>
                <span className="text-sm text-gray-500">Durum</span>
              </div>
            </div>
          </form>
          <div className="card">
            <h2 className="text-xl font-semibold mb-2">Dokümanlar</h2>
            <DocumentUpload employeeId={empId} />
          </div>
        </>
      )}
    </div>
  )
}
