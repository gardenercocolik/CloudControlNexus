// 用户相关类型定义
export interface User {
  id: number
  username: string
  email: string
  firstName?: string
  lastName?: string
  phone?: string
  enabled: boolean
  roles: Role[]
  createdAt: string
  updatedAt: string
}

export interface Role {
  id: number
  name: string
  description?: string
  createdAt: string
  updatedAt: string
}

// API响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: string
}

// 分页响应类型
export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
  numberOfElements: number
}

// 终端相关类型
export interface Terminal {
  id: number
  name: string
  code: string
  status: 'ONLINE' | 'OFFLINE' | 'BUSY' | 'ERROR'
  ipAddress: string
  location?: string
  description?: string
  lastHeartbeat: string
  createdAt: string
  updatedAt: string
}

// 节目相关类型
export interface Program {
  id: number
  name: string
  description?: string
  type: string
  duration: number
  status: 'ACTIVE' | 'INACTIVE'
  mediaFiles: MediaFile[]
  schedules: Schedule[]
  createdAt: string
  updatedAt: string
}

// 媒体文件类型
export interface MediaFile {
  id: number
  name: string
  originalName: string
  type: 'IMAGE' | 'VIDEO' | 'AUDIO' | 'DOCUMENT'
  size: number
  duration?: number
  resolution?: string
  url: string
  thumbnailUrl?: string
  createdAt: string
  updatedAt: string
}

// 排程类型
export interface Schedule {
  id: number
  name: string
  description?: string
  startTime: string
  endTime: string
  status: 'ACTIVE' | 'INACTIVE' | 'COMPLETED'
  programId: number
  terminalIds: number[]
  repeatType: 'NONE' | 'DAILY' | 'WEEKLY' | 'MONTHLY'
  createdAt: string
  updatedAt: string
}

// 命令类型
export interface Command {
  id: number
  name: string
  type: string
  content: string
  parameters: Record<string, any>
  status: 'PENDING' | 'EXECUTING' | 'COMPLETED' | 'FAILED' | 'TIMEOUT'
  terminalIds: number[]
  createdBy: number
  executedAt?: string
  completedAt?: string
  result?: string
  errorMessage?: string
  createdAt: string
  updatedAt: string
}

// WebSocket消息类型
export interface WebSocketMessage {
  type: string
  payload: any
  timestamp: string
}

// 登录请求类型
export interface LoginRequest {
  usernameOrEmail: string
  password: string
}

// 登录响应类型
export interface LoginResponse {
  token: string
  refreshToken: string
  user: User
}

// 文件上传类型
export interface UploadFile {
  file: File
  name: string
  size: number
  type: string
  progress: number
}
