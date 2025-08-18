import api from './api';

const authService = {
  // Đăng nhập
  login: async (credentials) => {
    const response = await api.post('/auth/login', credentials);
    return response.data;
  },

  // Đăng ký
  register: async (userData) => {
    const response = await api.post('/auth/signup', userData);
    return response.data;
  },

  // Đăng xuất
  logout: async () => {
    // Xóa token khỏi localStorage
    localStorage.removeItem('token');
    return { message: 'Logged out successfully' };
  },

  // Kiểm tra token có hợp lệ không
  validateToken: async () => {
    try {
      const response = await api.get('/profile/me');
      return response.data;
    } catch (error) {
      throw error;
    }
  },
};

export default authService; 