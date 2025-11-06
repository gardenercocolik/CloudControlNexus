/**
 * 终端管理API
 * 对接后端Terminal模块API
 */
import { request } from '@/utils/request';
import type { Terminal, TerminalGroup, TerminalStatus } from '@/types';

// API响应类型
interface ApiResponse<T = any> {
  code: number;
  message: string;
  data: T;
  timestamp: string;
}

// 分页响应
interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

// 终端注册请求
export interface TerminalRegisterRequest {
  name: string;          // 终端账号
  password: string;      // 密码
  deviceName?: string;   // 设备名称（可选，为空时自动生成）
  devicestatus?: string; // 设备状态
}

// 终端注册响应
export interface TerminalRegisterResponse {
  serialNo: number;
  deviceName: string;
  result: string;
  message: string;
}

// 终端登录请求
export interface TerminalLoginRequest {
  name: string;     // 终端账号
  password: string; // 密码
}

// 终端更新请求
export interface TerminalUpdateRequest {
  ledDescription?: string;
  brightness?: number;
  volume?: number;
  lat?: number;
  lng?: number;
  inputMode?: string;
  program?: string;
  status?: TerminalStatus | string;
}

/**
 * 终端API服务
 */
export const terminalApiService = {
  /**
   * 终端注册
   * POST /api/terminals/auth/register
   */
  async register(data: TerminalRegisterRequest): Promise<TerminalRegisterResponse> {
    const response = await request.post<ApiResponse<TerminalRegisterResponse>>(
      '/terminals/auth/register',
      data
    );
    return response.data;
  },

  /**
   * 终端登录
   * POST /api/terminals/auth/login
   */
  async login(data: TerminalLoginRequest): Promise<Terminal> {
    const response = await request.post<ApiResponse<Terminal>>(
      '/terminals/auth/login',
      data
    );
    return response.data;
  },

  /**
   * 获取所有终端
   * GET /api/terminals
   */
  async getAllTerminals(): Promise<Terminal[]> {
    const response = await request.get<ApiResponse<Terminal[]>>('/terminals');
    return response.data;
  },

  /**
   * 分页查询终端
   * GET /api/terminals/page
   */
  async getTerminalsByPage(params: {
    page?: number;
    size?: number;
    sort?: string;
    direction?: 'asc' | 'desc';
  }): Promise<PageResponse<Terminal>> {
    const response = await request.get<ApiResponse<PageResponse<Terminal>>>(
      '/terminals/page',
      { params }
    );
    return response.data;
  },

  /**
   * 根据ID查询终端
   * GET /api/terminals/:serialNo
   */
  async getTerminalById(serialNo: number): Promise<Terminal> {
    const response = await request.get<ApiResponse<Terminal>>(`/terminals/${serialNo}`);
    return response.data;
  },

  /**
   * 创建终端
   * POST /api/terminals
   */
  async createTerminal(data: {
    deviceName: string;
    accountName: string;
    password: string;
    ledDescription?: string;
  }): Promise<Terminal> {
    const response = await request.post<ApiResponse<Terminal>>('/terminals', data);
    return response.data;
  },

  /**
   * 更新终端
   * PUT /api/terminals/:serialNo
   */
  async updateTerminal(serialNo: number, data: TerminalUpdateRequest): Promise<Terminal> {
    const response = await request.put<ApiResponse<Terminal>>(`/terminals/${serialNo}`, data);
    return response.data;
  },

  /**
   * 删除终端
   * DELETE /api/terminals/:serialNo
   */
  async deleteTerminal(serialNo: number): Promise<void> {
    await request.delete<ApiResponse<void>>(`/terminals/${serialNo}`);
  },

  /**
   * 更新心跳
   * POST /api/terminals/:serialNo/heartbeat
   */
  async updateHeartbeat(serialNo: number): Promise<Terminal> {
    const response = await request.post<ApiResponse<Terminal>>(
      `/terminals/${serialNo}/heartbeat`
    );
    return response.data;
  },

  /**
   * 获取在线终端
   * GET /api/terminals/online
   */
  async getOnlineTerminals(): Promise<Terminal[]> {
    const response = await request.get<ApiResponse<Terminal[]>>('/terminals/online');
    return response.data;
  },

  /**
   * 获取离线终端
   * GET /api/terminals/offline
   */
  async getOfflineTerminals(): Promise<Terminal[]> {
    const response = await request.get<ApiResponse<Terminal[]>>('/terminals/offline');
    return response.data;
  },

  /**
   * 根据终端组查询终端
   * GET /api/terminals/group/:groupId
   */
  async getTerminalsByGroupId(groupId: number): Promise<Terminal[]> {
    const response = await request.get<ApiResponse<Terminal[]>>(`/terminals/group/${groupId}`);
    return response.data;
  },

  // ============= 终端组管理 =============

  /**
   * 创建终端组
   * POST /api/terminals/groups
   */
  async createGroup(data: { name: string; description?: string; sortOrder?: number }): Promise<TerminalGroup> {
    const response = await request.post<ApiResponse<TerminalGroup>>('/terminals/groups', data);
    return response.data;
  },

  /**
   * 获取所有终端组
   * GET /api/terminals/groups
   */
  async getAllGroups(): Promise<TerminalGroup[]> {
    const response = await request.get<ApiResponse<TerminalGroup[]>>('/terminals/groups');
    return response.data;
  },

  /**
   * 获取根终端组
   * GET /api/terminals/groups/root
   */
  async getRootGroups(): Promise<TerminalGroup[]> {
    const response = await request.get<ApiResponse<TerminalGroup[]>>('/terminals/groups/root');
    return response.data;
  },

  /**
   * 根据ID查询终端组
   * GET /api/terminals/groups/:id
   */
  async getGroupById(id: number): Promise<TerminalGroup> {
    const response = await request.get<ApiResponse<TerminalGroup>>(`/terminals/groups/${id}`);
    return response.data;
  },

  /**
   * 更新终端组
   * PUT /api/terminals/groups/:id
   */
  async updateGroup(id: number, data: Partial<TerminalGroup>): Promise<TerminalGroup> {
    const response = await request.put<ApiResponse<TerminalGroup>>(`/terminals/groups/${id}`, data);
    return response.data;
  },

  /**
   * 删除终端组
   * DELETE /api/terminals/groups/:id
   */
  async deleteGroup(id: number): Promise<void> {
    await request.delete<ApiResponse<void>>(`/terminals/groups/${id}`);
  },
};

export default terminalApiService;

