/**
 * 用户认证API
 * 对接后端用户模块API
 */
import { request } from '@/utils/request';
import type { User } from '@/types';

// API响应类型（匹配后端返回格式）
interface ApiResponse<T = any> {
  code: number;
  message: string;
  data: T;
  timestamp: string;
}

// 登录请求
export interface LoginRequest {
  log: string;  // 用户名或邮箱
  pwd: string;  // 密码
}

// 登录响应
export interface LoginResponse {
  token: string;
  user: User;
  expiresIn: number;
}

// 注册请求
export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  role?: string;
}

// 注册响应
export interface RegisterResponse {
  id: number;
  result: string;
  code: string;
}

/**
 * 用户认证API服务
 */
export const authApiService = {
  /**
   * 用户登录
   * POST /api/users/auth/login
   */
  async login(credentials: LoginRequest): Promise<LoginResponse> {
    const response = await request.post<ApiResponse<LoginResponse>>(
      '/users/auth/login',
      credentials
    );
    return response.data;
  },

  /**
   * 用户注册
   * POST /api/users/auth/register
   */
  async register(userData: RegisterRequest): Promise<RegisterResponse> {
    const response = await request.post<ApiResponse<RegisterResponse>>(
      '/users/auth/register',
      userData
    );
    return response.data;
  },

  /**
   * 刷新Token
   * POST /api/users/auth/refresh
   */
  async refreshToken(): Promise<{ token: string; expiresIn: number }> {
    const response = await request.post<ApiResponse<{ token: string; expiresIn: number }>>(
      '/users/auth/refresh'
    );
    return response.data;
  },

  /**
   * 获取当前用户信息
   * GET /api/users/me
   */
  async getCurrentUser(): Promise<User> {
    const response = await request.get<ApiResponse<User>>('/users/me');
    return response.data;
  },

  /**
   * 用户登出（客户端处理）
   */
  async logout(): Promise<void> {
    // 清除本地存储
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  /**
   * 获取所有用户（需要管理员权限）
   * GET /api/users
   */
  async getAllUsers(params?: { page?: number; size?: number }): Promise<any> {
    const response = await request.get<ApiResponse<any>>('/users', { params });
    return response.data;
  },

  /**
   * 根据ID获取用户
   * GET /api/users/:id
   */
  async getUserById(id: number): Promise<User> {
    const response = await request.get<ApiResponse<User>>(`/users/${id}`);
    return response.data;
  },

  /**
   * 创建用户（需要管理员权限）
   * POST /api/users
   */
  async createUser(userData: RegisterRequest): Promise<User> {
    const response = await request.post<ApiResponse<User>>('/users', userData);
    return response.data;
  },

  /**
   * 更新用户信息（需要管理员权限）
   * PUT /api/users/:id
   */
  async updateUser(id: number, userData: Partial<User>): Promise<User> {
    const response = await request.put<ApiResponse<User>>(`/users/${id}`, userData);
    return response.data;
  },

  /**
   * 删除用户（需要管理员权限）
   * DELETE /api/users/:id
   */
  async deleteUser(id: number): Promise<void> {
    await request.delete<ApiResponse<void>>(`/users/${id}`);
  },

  /**
   * 重置用户密码（需要管理员权限）
   * POST /api/users/:id/reset-password
   */
  async resetPassword(id: number, newPassword: string): Promise<void> {
    await request.post<ApiResponse<void>>(`/users/${id}/reset-password`, { newPassword });
  },

  /**
   * 切换用户状态（需要管理员权限）
   * POST /api/users/:id/toggle-status
   */
  async toggleUserStatus(id: number): Promise<User> {
    const response = await request.post<ApiResponse<User>>(`/users/${id}/toggle-status`);
    return response.data;
  },
};

export default authApiService;

