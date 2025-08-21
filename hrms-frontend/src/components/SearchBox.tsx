export default function SearchBox({ value, onChange, placeholder='Ara...' }: { value: string; onChange: (s:string)=>void; placeholder?: string }) {
  return (
    <div className="card mb-3">
      <input
        className="input"
        placeholder={placeholder}
        value={value}
        onChange={(e)=>onChange(e.target.value)}
      />
    </div>
  )
}