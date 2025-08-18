import api from './api';

const orderService = {
  // Tạo đơn hàng mới
  createOrder: async (orderData) => {
    const response = await api.post('/orders', orderData);
    return response.data;
  },

  // Lấy chi tiết đơn hàng theo ID
  getOrderById: async (id) => {
    const response = await api.get(`/orders/${id}`);
    return response.data;
  },

  // Lấy danh sách đơn hàng của user hiện tại
  getMyOrders: async (pageable) => {
    const response = await api.get('/orders/my-orders', { params: pageable });
    return response.data;
  },

  // Hoàn tất đơn hàng
  completeOrder: async (id) => {
    const response = await api.put(`/orders/${id}/complete`);
    return response.data;
  },

  // Hủy đơn hàng
  cancelOrder: async (id) => {
    const response = await api.put(`/orders/${id}/cancel`);
    return response.data;
  },

  // Áp dụng mã giảm giá
  applyDiscount: async (orderId, discountCode) => {
    const response = await api.post(`/orders/${orderId}/apply-discount`, { code: discountCode });
    return response.data;
  },
};

export default orderService; 