import axios from 'axios';
import { notification } from 'react-notifications';

const api = axios.create({
  baseURL: 'http://localhost:8181/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

api.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.code === 'ERR_NETWORK') {
      notification.error({
        message: 'Lỗi kết nối',
        description: 'Không thể kết nối đến máy chủ. Vui lòng kiểm tra kết nối hoặc thử lại sau.',
      });
    return Promise.reject(error);
  }

    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
      notification.error({
        message: 'Phiên đăng nhập hết hạn',
        description: 'Vui lòng đăng nhập lại.',
      });
    }

    if (error.response?.status === 403) {
      notification.error({
        message: 'Truy cập bị từ chối',
        description: 'Bạn không có quyền thực hiện hành động này.',
      });
    }

    if (error.response?.status === 500) {
      notification.error({
        message: 'Lỗi máy chủ',
        description: 'Đã xảy ra lỗi từ phía máy chủ. Vui lòng thử lại sau.',
      });
    }

    return Promise.reject(error);
  }
);

export default api; 