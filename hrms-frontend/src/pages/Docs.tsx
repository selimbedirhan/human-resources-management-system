import { useState } from 'react'
import DocumentUpload from '../components/DocumentUpload'

export default function Docs() {
  const [employeeId, setEmployeeId] = useState<number | ''>('')

  return (
    <div className="space-y-3 max-w-2xl">
      <h1 className="text-2xl font-bold">Documentation</h1>
      <p className="text-gray-600 dark:text-neutral-300 text-sm">
        Çalışan ID girin; bu çalışanın yüklenen dökümanlarını görün ve yeni dosya yükleyin.
      </p>
      <div>
        <label className="label">Çalışan ID</label>
        <input
          className="input"
          type="number"
          value={employeeId}
          onChange={(e)=> setEmployeeId(e.target.value === '' ? '' : Number(e.target.value))}
          placeholder="Örn: 55"
        />
      </div>

      {typeof employeeId === 'number' && employeeId > 0 && (
        <div className="card">
          <h2 className="text-xl font-semibold mb-2">Çalışan #{employeeId}</h2>
          <DocumentUpload employeeId={employeeId} />
        </div>
      )}
    </div>
  )
}


