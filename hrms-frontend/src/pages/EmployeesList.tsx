import { useState, useMemo, useEffect } from 'react'
import { Link } from 'react-router-dom'
import Table from '../components/Table'
import Pagination from '../components/Pagination'
import SearchBox from '../components/SearchBox'
import { Employee, useEmployees, useTerminatedEmployees } from '../hooks/useEmployees'

type StatusFilter = 'ALL' | 'TERMINATED'

export default function EmployeesList() {
  const [page, setPage] = useState(0)
  const [size] = useState(10)
  const [q, setQ] = useState('')
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('ALL')

  const { data, isLoading, isError } = useEmployees(page, size, q);
const rows = useMemo(() => data?.content ?? [], [data]);

// terminated hook'u: başlangıçta fetch etmesin
const {
  data: termData,
  refetch: refetchTerminated,
  isFetching: isFetchingTerminated,
  isError: isTerminatedError,
} = useTerminatedEmployees(false);

// Filtre TERMINATED olduğunda veriyi çek
useEffect(() => {
  if (statusFilter === 'TERMINATED') {
    refetchTerminated();
  }
}, [statusFilter, refetchTerminated]);

// Render edilecek veri setini tek yerde seç
const tableData =
  statusFilter === 'TERMINATED'
    ? (termData?.content ?? [])
    : rows;

  // Loading ve error durumunu filtreye göre seç
const loading = statusFilter === 'TERMINATED' ? isFetchingTerminated : isLoading;
const error   = statusFilter === 'TERMINATED' ? isTerminatedError     : isError;

if (loading) return <p>Yükleniyor…</p>;
if (error)   return <p>Bir hata oluştu.</p>;

const headers = ['ID','Ad Soyad','Email','Telefon','Pozisyon','Departman','Durum','Kalan izin','İşlem'];


  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-semibold">Çalışanlar</h1>
        <div className="inline-flex rounded-full bg-gray-100 p-1">
          <button
            onClick={()=>setStatusFilter('ALL')}
            className={`px-4 py-2 rounded-full text-sm font-medium ${statusFilter==='ALL' ? 'bg-white shadow' : 'text-gray-600 hover:text-gray-900'}`}
          >
            Tümü
          </button>
          <button
            onClick={()=>setStatusFilter('TERMINATED')}
            className={`px-4 py-2 rounded-full text-sm font-medium ${statusFilter==='TERMINATED' ? 'bg-white shadow' : 'text-gray-600 hover:text-gray-900'}`}
          >
            Ayrılmış Çalışanlar
          </button>
        </div>
      </div>

      <SearchBox value={q} onChange={setQ} placeholder="ID, ad, soyad, email, pozisyon" />

      {isLoading && <div>Yükleniyor…</div>}
      {isError && <div className="text-red-600">Bir hata oluştu.</div>}
      {data && (
        <div style={{ width: '100%' }}>
         
            <Table headers={headers}>
            {tableData.map((emp:any)=>(
              <tr key={emp.id}>
                <td>{emp.id}</td>
                <td>{emp.firstName} {emp.lastName}</td>
                <td>{emp.email}</td>
                <td>{emp.phone ?? '-'}</td>
                <td>{emp.position ?? '-'}</td>
                <td>{emp.departmentName ?? '-'}</td>
                <td>{emp.status ?? '-'}</td>
                <td>{emp.remainingLeaveDays ?? '-'}</td>
                <td className="py-2">
                  <Link className="btn" to={`/employees/${emp.id}`}>Detay</Link>
                </td>
              </tr>
            ))}
          </Table>
          
          <Pagination page={data.number} totalPages={data.totalPages} onPageChange={setPage} />
        </div>
      )}
    </div>
  )
}
