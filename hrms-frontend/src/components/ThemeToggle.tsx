import { Moon, Sun } from 'lucide-react'
import { useTheme } from '../lib/theme'

export default function ThemeToggle() {
  const { theme, toggle } = useTheme()
  return (
    <button
      onClick={toggle}
      className="px-3 py-2 rounded-xl hover:bg-gray-100 dark:hover:bg-neutral-800"
      title="Tema değiştir"
      aria-label="Tema değiştir"
    >
      {theme === 'dark' ? <Sun size={18}/> : <Moon size={18}/>}
    </button>
  )
}
