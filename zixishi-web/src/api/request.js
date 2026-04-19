import axios from 'axios';
import router from '@/router';
import { ElMessage } from 'element-plus';

const service = axios.create({
  baseURL: '/api',
  timeout: 10000,
});

service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  },
);

service.interceptors.response.use(
  (response) => {
    const res = response.data;
    
    if (res.code === 403) {
      ElMessage.error(res.msg || '您没有权限执行此操作');
      router.push('/403');
      return Promise.reject(new Error(res.msg || '无权限'));
    }
    
    if (res.code !== 0) {
      return Promise.reject(new Error(res.msg || '请求失败'));
    }
    return res.data;
  },
  (error) => {
    if (error.response) {
      switch (error.response.status) {
        case 403:
          ElMessage.error('您没有权限访问此资源');
          router.push('/403');
          break;
        case 401:
          ElMessage.error('登录已过期，请重新登录');
          localStorage.removeItem('token');
          localStorage.removeItem('userInfo');
          localStorage.removeItem('permissions');
          localStorage.removeItem('menus');
          localStorage.removeItem('roles');
          router.push('/login');
          break;
        case 500:
          ElMessage.error('服务器内部错误');
          break;
        default:
          ElMessage.error(error.message || '请求失败');
      }
    } else {
      ElMessage.error('网络请求失败，请检查网络连接');
    }
    return Promise.reject(error);
  },
);

export default service;
