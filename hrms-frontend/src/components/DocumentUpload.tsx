import { useEffect, useState } from 'react'
import api from '../lib/api'

const MAX_SIZE = 10 * 1024 * 1024 // 10MB
const ALLOWED = [
  'application/pdf',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  'image/jpeg',
  'image/png'
]

type Doc = { id: number; fileName: string; fileType: string; fileUrl: string }

export default function DocumentUpload({ employeeId }: { employeeId: number }) {
  const [file, setFile] = useState<File | null>(null)
  const [message, setMessage] = useState<string>('')
  const [docs, setDocs] = useState<Doc[]>([])

  async function fetchList() {
    const res = await api.get(`/api/files/employee/${employeeId}`)
    setDocs(res.data as Doc[])
  }
  useEffect(()=>{ fetchList() }, [employeeId])

  function validate(f: File) {
    if (!ALLOWED.includes(f.type)) throw new Error('Yalnız PDF, DOCX, JPG, PNG')
    if (f.size > MAX_SIZE) throw new Error('Maksimum 10MB')
  }

  async function upload() {
    if (!file) return
    try {
      validate(file)
      const fd = new FormData()
      fd.append('file', file)

      // Try common mappings
      let ok = false
      try {
        await api.post(`/api/files/${employeeId}`, fd, { headers: { 'Content-Type': 'multipart/form-data' } })
        ok = true
      } catch {
        const try2 = await api.post(`/api/files/upload/${employeeId}`, fd, { headers: { 'Content-Type': 'multipart/form-data' } })
        if (try2.status >= 200 && try2.status < 300) ok = true
      }

      if (ok) {
        setMessage('Yüklendi.')
        setFile(null)
        await fetchList()
      } else {
        setMessage('Yüklenemedi.')
      }
    } catch (e:any) {
      setMessage(e?.message || 'Yükleme hatası')
    }
  }

  async function remove(id:number) {
    await api.delete(`/api/files/${id}`)
    await fetchList()
  }

  return (
    <div className="space-y-3">
      <div className="space-y-2">
        <input
          type="file"
          onChange={(e)=>setFile(e.target.files?.[0] ?? null)}
          className="block w-full text-sm file:mr-4 file:py-2 file:px-4 file:rounded-xl file:border-0 file:font-semibold file:bg-sky-50 file:text-sky-700 hover:file:bg-sky-100"
        />
        {file && <div className="text-sm text-gray-600 dark:text-neutral-300">{file.name} • {(file.size/1024/1024).toFixed(2)} MB</div>}
        <button className="btn" onClick={upload}>Yükle</button>
        {message && <div className="text-sm">{message}</div>}
      </div>

      <div className="border rounded-xl p-3">
        <div className="font-semibold mb-2">Yüklenen Dosyalar</div>
        <ul className="space-y-2">
          {docs.map(d => (
            <li key={d.id} className="flex items-center justify-between gap-2">
              <span className="truncate">{d.fileName}</span>
              <div className="flex gap-2">
                <a className="btn" href={d.fileUrl} target="_blank" rel="noreferrer">İndir</a>
                <button className="btn" onClick={()=>remove(d.id)}>Sil</button>
              </div>
            </li>
          ))}
          {docs.length===0 && <div className="text-sm text-gray-500">Henüz dosya yok.</div>}
        </ul>
      </div>
    </div>
  )
}
