import React from 'react'
import { NavLink, Link } from 'react-router-dom'
import { Users, CalendarClock, FilePlus2, FolderOpenDot } from 'lucide-react'
import ThemeToggle from './ThemeToggle'

export default function Layout({ children }: { children: React.ReactNode }) {
  const tab = (active: boolean) =>
    `px-3 py-2 rounded-xl hover:bg-gray-100 dark:hover:bg-neutral-800 ${
      active ? 'bg-gray-100 dark:bg-neutral-800' : ''
    }`

  return (
    <div className="min-h-screen grid grid-rows-[auto_1fr_auto] bg-gray-50 dark:bg-neutral-950 text-gray-900 dark:text-neutral-100">
      <header className="sticky top-0 z-10 bg-white/80 backdrop-blur dark:bg-neutral-900/80 border-b border-gray-200 dark:border-neutral-800">
        <div className="max-w-6xl mx-auto w-full p-4 flex items-center gap-4">
          <Link to="/" className="font-bold text-lg">HRMS</Link>

          <nav className="flex items-center gap-3">
            <NavLink to="/employees" className={({isActive}) => tab(isActive)}>
              <Users size={16} className="inline mr-2" />
              Çalışanlar
            </NavLink>
            <NavLink to="/leaves" className={({isActive}) => tab(isActive)}>
              <CalendarClock size={16} className="inline mr-2" />
              İzinler
            </NavLink>
            <NavLink to="/leaves/apply" className={({isActive}) => tab(isActive)}>
              <FilePlus2 size={16} className="inline mr-2" />
              İzin Başvurusu
            </NavLink>
          </nav>

          <div className="ml-auto flex items-center gap-2">
            <Link to="/docs" className="px-3 py-2 rounded-xl hover:bg-gray-100 dark:hover:bg-neutral-800">
              <FolderOpenDot size={16} className="inline mr-2" />
              Dosyalar
            </Link>
            <ThemeToggle />
          </div>
        </div>
      </header>

      <main className="max-w-6xl mx-auto w-full p-4">
        {children}
      </main>

      <footer className="border-t border-gray-200 dark:border-neutral-800">
        <div className="max-w-6xl mx-auto w-full p-4 text-sm text-gray-600 dark:text-neutral-400 flex items-center justify-between">
          <span>© {new Date().getFullYear()} HRMS</span>
          <span>
            Created by <strong className="font-semibold">Selim Bedirhan Öztürk</strong>
          </span>
        </div>
      </footer>

    </div>
  )
}
