/**
 * Axios HTTP客户端配置
 * 统一的请求拦截器、响应拦截器、错误处理
 */
import axios from 'axios';
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios';
import { ElMessage } from 'element-plus';

// API基础URL - 根据环境动态配置
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

/**
 * 创建axios实例
 */
const service: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * 请求拦截器
 */
service.interceptors.request.use(
  (config: any) => {
    // 从localStorage获取token
    const token = localStorage.getItem('token');
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error: AxiosError) => {
    console.error('Request error:', error);
    return Promise.reject(error);
  }
);

/**
 * 响应拦截器
 */
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data;

    // 如果后端返回的是标准格式 {code, message, data, timestamp}
    if (res.code !== undefined) {
      // 成功的情况（code为200）
      if (res.code === 200) {
        return res;
      }

      // 错误的情况
      ElMessage.error(res.message || '请求失败');
      return Promise.reject(new Error(res.message || 'Error'));
    }

    // 如果后端返回的是其他格式，直接返回
    return res;
  },
  (error: AxiosError) => {
    console.error('Response error:', error);

    // 处理不同的HTTP状态码
    if (error.response) {
      const { status, data } = error.response as any;

      switch (status) {
        case 400:
          ElMessage.error(data?.message || '请求参数错误');
          break;
        case 401:
          ElMessage.error('未授权，请重新登录');
          // 清除token并跳转到登录页
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          window.location.href = '/login';
          break;
        case 403:
          ElMessage.error('权限不足');
          break;
        case 404:
          ElMessage.error('请求的资源不存在');
          break;
        case 500:
          ElMessage.error(data?.message || '服务器内部错误');
          break;
        default:
          ElMessage.error(`请求失败: ${status}`);
      }
    } else if (error.request) {
      ElMessage.error('网络连接失败，请检查网络');
    } else {
      ElMessage.error('请求配置错误');
    }

    return Promise.reject(error);
  }
);

/**
 * 封装的请求方法
 */
export const request = {
  get<T = any>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return service.get(url, config);
  },

  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.post(url, data, config);
  },

  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.put(url, data, config);
  },

  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return service.delete(url, config);
  },

  patch<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.patch(url, data, config);
  },
};

export default service;

