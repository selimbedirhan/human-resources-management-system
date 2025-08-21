import { addDays, isBefore, isAfter, eachDayOfInterval, isWeekend, formatISO, parseISO } from 'date-fns'

export function businessDaysBetween(startISO: string, endISO: string) {
  const start = parseISO(startISO)
  const end = parseISO(endISO)
  let count = 0
  for (const d of eachDayOfInterval({ start, end })) {
    const iso = d.toISOString().slice(0,10)
    if (!isWeekend(d)) count++
  }
  return count
}