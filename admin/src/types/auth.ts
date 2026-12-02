export interface UserInfo {
  id: number
  username: string
  displayName: string
  role: string
  merchantName: string
  permissions: string[]
}

export interface LoginPayload {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  user: UserInfo
}
