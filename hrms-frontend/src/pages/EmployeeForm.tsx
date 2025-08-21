import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import { useCreateEmployee } from '../hooks/useEmployees'
import { useDepartments } from '../hooks/useDepartments'
import { useState } from 'react'

type FormValues = {
  firstName: string
  lastName: string
  email: string
  phone?: string
  position: string
  departmentId: number
}

export default function EmployeeForm() {
  const { register, handleSubmit, formState: { errors } } = useForm<FormValues>()
  const navigate = useNavigate()
  const create = useCreateEmployee()
  const { data: departments = [] } = useDepartments()
  const [serverError, setServerError] = useState('')

  return (
    <form className="card space-y-3 max-w-xl" onSubmit={handleSubmit(async (values)=>{
      setServerError('')
      try {
        values.departmentId = Number(values.departmentId)
        await create.mutateAsync(values)
        navigate('/employees')
      } catch (e: any) {
        setServerError(e?.response?.data?.message || e?.message || 'Kayıt başarısız.')
      }
    })}>
      <h1 className="text-2xl font-bold">Yeni Çalışan</h1>

      <div>
        <label className="label">Ad</label>
        <input className="input" {...register('firstName', { required: true })} />
        {errors.firstName && <p className="text-red-600 text-sm">Zorunlu</p>}
      </div>
      <div>
        <label className="label">Soyad</label>
        <input className="input" {...register('lastName', { required: true })} />
        {errors.lastName && <p className="text-red-600 text-sm">Zorunlu</p>}
      </div>
      <div>
        <label className="label">Email</label>
        <input className="input" type="email" {...register('email', { required: true })} />
        {errors.email && <p className="text-red-600 text-sm">Zorunlu</p>}
      </div>
      <div>
        <label className="label">Telefon</label>
        <input className="input" {...register('phone')} />
      </div>
      <div>
        <label className="label">Pozisyon</label>
        <input className="input" {...register('position', { required: true })} />
        {errors.position && <p className="text-red-600 text-sm">Zorunlu</p>}
      </div>
      <div>
        <label className="label">Departman</label>
        <select className="input" {...register('departmentId', { required: true, valueAsNumber: true })}>
          <option value="">Seçiniz…</option>
          {departments.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
        {errors.departmentId && <p className="text-red-600 text-sm">Zorunlu</p>}
      </div>

      {serverError && <div className="text-red-600 text-sm">{serverError}</div>}

      <button className="btn" type="submit" disabled={create.isPending}>
        {create.isPending ? 'Kaydediliyor…' : 'Kaydet'}
      </button>
    </form>
  )
}
