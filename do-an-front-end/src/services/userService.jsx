import api from './api';

const userService = {
  // Lấy thông tin profile hiện tại
  getCurrentUserProfile: async () => {
    const response = await api.get('/profile/me');
    return response.data;
  },

  // Cập nhật thông tin profile
  updateUserProfile: async (profileData) => {
    const response = await api.put('/profile/me', profileData);
    return response.data;
  },

  // Đổi mật khẩu
  changePassword: async (passwordData) => {
    const response = await api.put('/profile/password', passwordData);
    return response.data;
  },
};

export default userService; 