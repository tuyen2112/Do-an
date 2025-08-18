import api from './api';

const notificationService = {
  // Lấy danh sách thông báo của user
  getMyNotifications: async (pageable) => {
    const response = await api.get('/notifications/me', { params: pageable });
    return response.data;
  },

  // Lấy số lượng thông báo chưa đọc
  getUnreadCount: async () => {
    const response = await api.get('/notifications/me/unread-count');
    return response.data;
  },

  // Đánh dấu một thông báo là đã đọc
  markAsRead: async (id) => {
    const response = await api.patch(`/notifications/${id}/read`);
    return response.data;
  },

  // Đánh dấu tất cả thông báo là đã đọc
  markAllAsRead: async () => {
    const response = await api.post('/notifications/me/read-all');
    return response.data;
  },
};

export default notificationService; 