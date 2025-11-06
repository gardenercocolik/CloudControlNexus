/**
 * 指令管理API
 * 对接后端Command模块API
 */
import { request } from '@/utils/request';
import type { Command, CommandResult, CommandStatus } from '@/types';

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

// 指令类型信息
export interface CommandTypeInfo {
  cmdNum: number;
  cmdType: string;
  karma: number;
  authorUrl: string;
  desc: string;
}

// 创建指令请求
export interface CommandCreateRequest {
  terminalId: number;  // 终端ID（必填）
  cmdNum: number;      // 指令类型编号（必填）
  value?: any;         // 指令参数值（可选，根据指令类型而定）
}

// 执行指令请求
export interface CommandExecuteRequest {
  commandIds: number[];
}

/**
 * 指令API服务
 */
export const commandApiService = {
  /**
   * 获取所有指令类型
   * GET /api/commands/types
   */
  async getCommandTypes(): Promise<CommandTypeInfo[]> {
    const response = await request.get<ApiResponse<CommandTypeInfo[]>>('/commands/types');
    return response.data;
  },

  /**
   * 创建指令
   * POST /api/commands
   */
  async createCommand(data: CommandCreateRequest): Promise<Command> {
    const response = await request.post<ApiResponse<Command>>('/commands', data);
    return response.data;
  },

  /**
   * 批量创建指令
   * POST /api/commands/batch
   */
  async createBatchCommands(commands: CommandCreateRequest[]): Promise<Command[]> {
    const response = await request.post<ApiResponse<Command[]>>('/commands/batch', commands);
    return response.data;
  },

  /**
   * 获取所有指令
   * GET /api/commands
   */
  async getAllCommands(): Promise<Command[]> {
    const response = await request.get<ApiResponse<Command[]>>('/commands');
    return response.data;
  },

  /**
   * 分页查询指令
   * GET /api/commands/page
   */
  async getCommandsByPage(params: {
    page?: number;
    size?: number;
    sort?: string;
    direction?: 'asc' | 'desc';
  }): Promise<PageResponse<Command>> {
    const response = await request.get<ApiResponse<PageResponse<Command>>>(
      '/commands/page',
      { params }
    );
    return response.data;
  },

  /**
   * 根据ID查询指令
   * GET /api/commands/:id
   */
  async getCommandById(id: number): Promise<Command> {
    const response = await request.get<ApiResponse<Command>>(`/commands/${id}`);
    return response.data;
  },

  /**
   * 根据终端ID查询指令
   * GET /api/commands/terminal/:terminalId
   */
  async getCommandsByTerminalId(terminalId: number): Promise<Command[]> {
    const response = await request.get<ApiResponse<Command[]>>(`/commands/terminal/${terminalId}`);
    return response.data;
  },

  /**
   * 根据状态查询指令
   * GET /api/commands/status/:status
   */
  async getCommandsByStatus(status: CommandStatus | string): Promise<Command[]> {
    const response = await request.get<ApiResponse<Command[]>>(`/commands/status/${status}`);
    return response.data;
  },

  /**
   * 执行指令
   * POST /api/commands/:id/execute
   */
  async executeCommand(id: number): Promise<Command> {
    const response = await request.post<ApiResponse<Command>>(`/commands/${id}/execute`);
    return response.data;
  },

  /**
   * 取消指令
   * POST /api/commands/:id/cancel
   */
  async cancelCommand(id: number): Promise<Command> {
    const response = await request.post<ApiResponse<Command>>(`/commands/${id}/cancel`);
    return response.data;
  },

  /**
   * 统计指令数量（按状态）
   * GET /api/commands/count/status/:status
   */
  async countByStatus(status: CommandStatus | string): Promise<number> {
    const response = await request.get<ApiResponse<number>>(`/commands/count/status/${status}`);
    return response.data;
  },

  /**
   * 统计指令数量（按终端）
   * GET /api/commands/count/terminal/:terminalId
   */
  async countByTerminalId(terminalId: number): Promise<number> {
    const response = await request.get<ApiResponse<number>>(`/commands/count/terminal/${terminalId}`);
    return response.data;
  },

  /**
   * 获取待处理指令
   * GET /api/commands/pending
   */
  async getPendingCommands(): Promise<Command[]> {
    const response = await request.get<ApiResponse<Command[]>>('/commands/pending');
    return response.data;
  },

  /**
   * 删除指令
   * DELETE /api/commands/:id
   */
  async deleteCommand(id: number): Promise<void> {
    await request.delete<ApiResponse<void>>(`/commands/${id}`);
  },

  // ============= 指令结果管理 =============

  /**
   * 创建指令结果
   * POST /api/commands/results
   */
  async createCommandResult(data: Partial<CommandResult>): Promise<CommandResult> {
    const response = await request.post<ApiResponse<CommandResult>>('/commands/results', data);
    return response.data;
  },

  /**
   * 根据指令ID查询结果
   * GET /api/commands/:commandId/result
   */
  async getResultByCommandId(commandId: number): Promise<CommandResult | null> {
    try {
      const response = await request.get<ApiResponse<CommandResult>>(`/commands/${commandId}/result`);
      return response.data;
    } catch (error) {
      return null;
    }
  },

  /**
   * 获取所有指令结果
   * GET /api/commands/results
   */
  async getAllResults(): Promise<CommandResult[]> {
    const response = await request.get<ApiResponse<CommandResult[]>>('/commands/results');
    return response.data;
  },

  /**
   * 分页查询指令结果
   * GET /api/commands/results/page
   */
  async getResultsByPage(params: {
    page?: number;
    size?: number;
    sort?: string;
    direction?: 'asc' | 'desc';
  }): Promise<PageResponse<CommandResult>> {
    const response = await request.get<ApiResponse<PageResponse<CommandResult>>>(
      '/commands/results/page',
      { params }
    );
    return response.data;
  },
};

export default commandApiService;

