// 基础类型定义
export interface BaseEntity {
  id?: number;
  createdAt?: string;
  created_at?: string;
  updatedAt?: string;
  updated_at?: string;
}

// ============= 用户相关类型 =============
export interface User extends BaseEntity {
  username: string;
  email: string;
  role: UserRole | string;
  roles?: string[];
  status: UserStatus | string;
  nickname?: string;
  lastLogin?: string;
  enabled?: boolean;
}

export enum UserRole {
  MANAGER = 'MANAGER',
  EDITOR = 'EDITOR',
  OPERATOR = 'OPERATOR',
  ADMIN = 'ADMIN',
  USER = 'USER'
}

export enum UserStatus {
  ACTIVE = 'ACTIVE',
  BANNED = 'BANNED',
  INACTIVE = 'INACTIVE',
  SUSPENDED = 'SUSPENDED'
}

export interface UserCreateRequest {
  username: string;
  email: string;
  password: string;
  role: UserRole | string;
}

export interface UserUpdateRequest {
  username?: string;
  email?: string;
  role?: UserRole | string;
  status?: UserStatus | string;
}

export interface UserLoginRequest {
  log: string;  // 用户名或邮箱
  pwd: string;  // 密码
  username?: string;
  password?: string;
}

export interface UserLoginResponse {
  token: string;
  user: User;
  expiresIn?: number;
  expires_in?: number;
}

// ============= 终端相关类型 =============
export interface Terminal extends BaseEntity {
  serialNo?: number;
  serial_no?: number;
  deviceName?: string;
  device_name?: string;
  accountName?: string;
  account_name?: string;
  password?: string;
  terminalGroupId?: number;
  terminal_group_id?: number;
  ledDescription?: string;
  led_description?: string;
  description?: string;
  lastHeartbeat?: string;
  last_heartbeat?: string;
  status: TerminalStatus | string;
  powerStatus?: number;
  power_status?: number;
  brightness?: number;
  colortemp?: number;
  volume?: number;
  inputMode?: string;
  input_mode?: string;
  language?: string;
  country?: string;
  timezoneId?: string;
  timezone_id?: string;
  timezone?: number;
  isAutoTime?: number;
  is_auto_time?: number;
  program?: string;
  programType?: string;
  program_type?: string;
  gpsReportInterval?: number;
  gps_report_interval?: number;
  sensorReportInterval?: number;
  sensor_report_interval?: number;
  contentReportStatus?: number;
  content_report_status?: number;
  logReport?: string;
  log_report?: string;
  rotateProgramVsnsReport?: string;
  rotate_program_vsns_report?: string;
  extra?: string;
  lat?: number;
  lng?: number;
  // 兼容旧类型
  name?: string;
  code?: string;
  ipAddress?: string;
  location?: string;
}

export enum TerminalStatus {
  ONLINE = 'ONLINE',
  OFFLINE = 'OFFLINE',
  SLEEP = 'SLEEP',
  REBOOTING = 'REBOOTING',
  MAINTENANCE = 'MAINTENANCE',
  ERROR = 'ERROR',
  BUSY = 'BUSY',
  UNKNOWN = 'UNKNOWN'
}

export interface TerminalCreateRequest {
  deviceName: string;
  device_name?: string;
  password: string;
  accountName?: string;
  account_name?: string;
  terminalGroupId?: number;
  terminal_group_id?: number;
  ledDescription?: string;
  led_description?: string;
}

export interface TerminalUpdateRequest {
  deviceName?: string;
  device_name?: string;
  terminalGroupId?: number;
  terminal_group_id?: number;
  ledDescription?: string;
  led_description?: string;
  status?: TerminalStatus | string;
  brightness?: number;
  volume?: number;
  lat?: number;
  lng?: number;
  inputMode?: string;
  program?: string;
}

// 终端组相关类型
export interface TerminalGroup extends BaseEntity {
  name: string;
  description?: string;
  parentId?: number;
  parent_id?: number;
  sortOrder?: number;
  sort_order?: number;
  enabled?: boolean;
}

export interface TerminalGroupCreateRequest {
  name: string;
  description?: string;
  sortOrder?: number;
  enabled?: boolean;
}

// 终端标签相关类型
export interface TerminalTag extends BaseEntity {
  tag_id?: number;
  tagId?: number;
  tag_name?: string;
  tagName?: string;
  name?: string;
}

export interface TerminalTagRelation extends BaseEntity {
  relation_id?: number;
  relationId?: number;
  terminal_id?: number;
  terminalId?: number;
  tag_id?: number;
  tagId?: number;
}

// ============= 节目相关类型 =============
export interface Program extends BaseEntity {
  title: string;
  status: ProgramStatus;
  program_info?: string;
  programs_data?: string;
  author?: number;
  slug?: string;
  vsn_name?: string;
}

export enum ProgramStatus {
  DRAFT = 'DRAFT',
  PUBLISHED = 'PUBLISHED',
  ARCHIVED = 'ARCHIVED'
}

export interface ProgramCreateRequest {
  title: string;
  program_info?: string;
  programs_data?: string;
}

export interface ProgramUpdateRequest {
  title?: string;
  status?: ProgramStatus;
  program_info?: string;
  programs_data?: string;
}

export interface ProgramTerminalRelation extends BaseEntity {
  relation_id?: number;
  program_id?: number;
  terminal_id?: number;
  publish_status?: string;
  publish_time?: string;
}

// ============= 媒体相关类型 =============
export interface Media extends BaseEntity {
  title_raw?: string;
  description?: string;
  file_type?: string;
  mime_type?: string;
  media_type?: string;
  attachment_filesize?: number;
  file_path?: string;
  thumbnail_path?: string;
  width?: number;
  height?: number;
  duration?: number;
  author?: number;
  guid?: string;
  slug?: string;
  source_url?: string;
  src?: string;
  post_status?: string;
  comment_status?: string;
  ping_status?: string;
  parent?: number;
}

export interface MediaUploadRequest {
  file: File;
  title?: string;
  description?: string;
}

// ============= 排程相关类型 =============
export interface Schedule extends BaseEntity {
  terminal_id?: number;
  terminalId?: number;
  program_id?: number;
  programId?: number;
  start_time?: string;
  startTime?: string;
  end_time?: string;
  endTime?: string;
  status: ScheduleStatus | string;
  priority?: number;
}

export enum ScheduleStatus {
  PENDING = 'PENDING',
  ACTIVE = 'ACTIVE',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED'
}

export interface ScheduleCreateRequest {
  terminal_id?: number;
  terminalId?: number;
  program_id?: number;
  programId?: number;
  start_time?: string;
  startTime?: string;
  end_time?: string;
  endTime?: string;
  priority?: number;
}

// ============= 命令/指令相关类型 =============
export interface Command extends BaseEntity {
  terminalId?: number;
  terminal_id?: number;
  terminalIds?: number[];
  cmdNum?: number;
  cmd_num?: number;
  cmdType?: string;
  cmd_type?: string;
  commandType?: CommandType | string;
  command_type?: string;
  commandMethod?: CommandMethod | string;
  command_method?: string;
  method?: string;
  status: CommandStatus | string;
  payload?: string;
  requestUrl?: string;
  request_url?: string;
  requestBody?: string;
  request_body?: string;
  responseBody?: string;
  response_body?: string;
  responseCode?: number;
  response_code?: number;
  executedAt?: string;
  executed_at?: string;
  userId?: number;
  user_id?: number;
  // 兼容旧类型
  name?: string;
  type?: string;
  content?: string;
  parameters?: Record<string, any>;
}

export enum CommandType {
  WAKEUP = 'WAKEUP',
  SLEEP = 'SLEEP',
  RESTART = 'RESTART',
  SCREENSHOT = 'SCREENSHOT',
  CLEAR_CACHE = 'CLEAR_CACHE',
  BRIGHTNESS = 'BRIGHTNESS',
  COLORTEMP = 'COLORTEMP',
  VOLUME = 'VOLUME',
  INPUT_MODE = 'INPUT_MODE',
  RELAY_CONTROL = 'RELAY_CONTROL',
  SYSTEM_UPGRADE = 'SYSTEM_UPGRADE',
  GPS_REPORT = 'GPS_REPORT',
  SENSOR_REPORT = 'SENSOR_REPORT',
  PROGRAM_UPDATE = 'PROGRAM_UPDATE',
  PROGRAM_SWITCH = 'PROGRAM_SWITCH',
  PROGRAM_CLEAR = 'PROGRAM_CLEAR',
  PROGRAM_DELETE = 'PROGRAM_DELETE',
  LOG_REPORT = 'LOG_REPORT',
  NETWORK_INFO = 'NETWORK_INFO'
}

export enum CommandMethod {
  GET = 'GET',
  POST = 'POST'
}

export enum CommandStatus {
  PENDING = 'PENDING',
  SENT = 'SENT',
  EXECUTING = 'EXECUTING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  TIMEOUT = 'TIMEOUT'
}

export interface CommandResult extends BaseEntity {
  command_id?: number;
  commandId?: number;
  exit_code?: number;
  exitCode?: number;
  stdout?: string;
  stderr?: string;
  started_at?: string;
  startedAt?: string;
  finished_at?: string;
  finishedAt?: string;
  duration_ms?: number;
  durationMs?: number;
  error_message?: string;
  errorMessage?: string;
  environment?: string;
}

export interface CommandCreateRequest {
  terminal_id?: number;
  terminalId?: number;
  command_type?: CommandType | string;
  commandType?: CommandType | string;
  command_method?: CommandMethod | string;
  commandMethod?: CommandMethod | string;
  cmdNum?: number;
  method?: string;
  requestBody?: string;
  payload?: string;
}

// ============= TUS上传相关类型 =============
export interface TusUpload extends BaseEntity {
  upload_id?: string;
  filename?: string;
  file_type?: string;
  mime_type?: string;
  file_size?: number;
  upload_offset?: number;
  checksum?: string;
  file_path?: string;
  status: TusUploadStatus | string;
}

export enum TusUploadStatus {
  PENDING = 'PENDING',
  UPLOADING = 'UPLOADING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED'
}

// ============= API响应类型 =============
export interface ApiResponse<T = any> {
  success?: boolean;
  code?: number;
  data?: T;
  message?: string;
  error?: string;
  timestamp?: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  total_elements?: number;
  totalElements?: number;
  total_pages?: number;
  totalPages?: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

// 分页请求参数
export interface PageRequest {
  page?: number;
  size?: number;
  sort?: string;
  direction?: 'ASC' | 'DESC' | 'asc' | 'desc';
}

// 搜索请求参数
export interface SearchRequest extends PageRequest {
  keyword?: string;
  filters?: Record<string, any>;
}

// 认证相关类型
export interface AuthState {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  loading: boolean;
}

// WebSocket消息类型
export interface WebSocketMessage {
  type: string;
  data: any;
  timestamp: string;
}

export interface TerminalStatusMessage {
  terminal_id?: number;
  terminalId?: number;
  status: TerminalStatus | string;
  last_heartbeat?: string;
  lastHeartbeat?: string;
  power_status?: number;
  powerStatus?: number;
  brightness?: number;
  volume?: number;
}

export interface CommandResponseMessage {
  command_id?: number;
  commandId?: number;
  terminal_id?: number;
  terminalId?: number;
  status: CommandStatus | string;
  result?: CommandResult;
}
