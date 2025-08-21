export default function Pagination({ page, totalPages, onPageChange }: { page: number; totalPages: number; onPageChange: (p:number)=>void }) {
  return (
    <div className="flex items-center justify-end gap-2 mt-3">
      <button className="btn" disabled={page<=0} onClick={()=>onPageChange(page-1)}>Önceki</button>
      <span className="px-3 py-2">Sayfa {page+1} / {totalPages}</span>
      <button className="btn" disabled={page>=totalPages-1} onClick={()=>onPageChange(page+1)}>Sonraki</button>
    </div>
  )
}