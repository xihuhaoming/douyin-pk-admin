/** 把后端返回的时间戳（秒/毫秒）或日期字符串格式化为 YYYY-MM-DD HH:mm:ss。 */
export function formatTime(value: unknown): string {
  if (value === null || value === undefined || value === '') return '-'

  let date: Date | null = null
  if (value instanceof Date) {
    date = value
  } else if (typeof value === 'number' && Number.isFinite(value)) {
    const ms = value >= 1e14 ? value / 1000 : value < 1e12 ? value * 1000 : value
    date = new Date(ms)
  } else if (typeof value === 'string') {
    const text = value.trim()
    if (!text) return '-'
    if (/^-?\d+(\.\d+)?$/.test(text)) {
      return formatTime(Number(text))
    }
    const normalized = text.includes('T') ? text : text.replace(' ', 'T')
    date = new Date(normalized)
  }

  if (!date || Number.isNaN(date.getTime())) return String(value)

  const pad = (n: number) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ` +
    `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}
