const BASE = '/api'
const TOKEN_KEY = 'pk_admin_token'

interface ApiEnvelope<T> {
  code: number
  message: string
  data: T
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem(TOKEN_KEY) || ''
  let res: Response
  try {
    res = await fetch(BASE + path, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        'X-Admin-Token': token,
        ...(options.headers || {}),
      },
    })
  } catch {
    throw new Error('无法连接后台服务，请确认后端已启动')
  }

  const json = (await res.json().catch(() => ({}))) as ApiEnvelope<T>
  if (!res.ok || json.code !== 0) {
    throw new Error(json.message || `请求失败 (${res.status})`)
  }
  return json.data
}

function query(params: Record<string, string | number | undefined>): string {
  const usp = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== '') usp.set(key, String(value))
  })
  const text = usp.toString()
  return text ? `?${text}` : ''
}

export interface MatchRow {
  match_id: string
  anchor_open_id: string
  anchor_nickname: string
  room_id: string
  red_score: number
  blue_score: number
  pool_score: number
  winner: string
  status: string
  started_at: string
  ended_at: string
}

export interface MatchPlayer {
  openid: string
  nickname: string
  team: string
  score: number
  rank_no: number
}

export interface ViewerRow {
  user_id: string
  nickname: string
  total_gift_count: number
  total_gift_value: number
  total_score: number
  win_points: number
  level: number
  level_name: string
  balance: number
  last_anchor: string
  last_seen_at: string
}

export interface OperationRow {
  id: number
  operator: string
  action: string
  target_user: string
  anchor: string
  detail: string
  created_at: string
}

export interface LeaderboardRow {
  rank: number
  user_id: string
  nickname: string
  points: number
  gift_score: number
  anchor: string
  updated_at: string
}

export interface LeaderboardResult {
  period: string
  period_key: string
  from: string
  to: string
  next_reset_at: string
  limit: number
  items: LeaderboardRow[]
}

export const api = {
  login: (token: string) =>
    request<{ token: string; displayName: string }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ token }),
    }),

  matches: (anchor: string, limit = 50) =>
    request<MatchRow[]>('/matches' + query({ anchor, limit })),

  matchDetail: (matchId: string) =>
    request<MatchRow & { players: MatchPlayer[] }>('/matches/' + encodeURIComponent(matchId)),

  viewers: (params: { keyword?: string; anchor?: string; limit?: number }) =>
    request<ViewerRow[]>('/viewers' + query(params)),

  viewerDetail: (openid: string) =>
    request<Record<string, unknown>>('/viewers/' + encodeURIComponent(openid)),

  pointAccount: (userId: string) =>
    request<Record<string, unknown>>('/points/' + encodeURIComponent(userId)),

  pointHistory: (userId: string, limit = 50) =>
    request<Record<string, unknown>[]>('/points/' + encodeURIComponent(userId) + '/history' + query({ limit })),

  reconcile: (anchor: string, openid: string) =>
    request<Record<string, unknown>>('/admin/reconcile' + query({ anchor, openid })),

  operations: (limit = 50) => request<OperationRow[]>('/admin/operations' + query({ limit })),

  leaderboard: (params: { period?: string; anchor?: string; limit?: number }) =>
    request<LeaderboardResult>('/leaderboard' + query(params)),

  resetLeaderboard: (period: string) =>
    request<{ period: string; period_key: string; removed: number }>(
      '/leaderboard/reset' + query({ period }),
      { method: 'POST' },
    ),

  adjustPoints: (body: Record<string, unknown>) =>
    request<Record<string, unknown>>('/admin/points/adjust', {
      method: 'POST',
      body: JSON.stringify(body),
    }),

  repairGift: (body: Record<string, unknown>) =>
    request<Record<string, unknown>>('/admin/gifts/repair', {
      method: 'POST',
      body: JSON.stringify(body),
    }),
}
