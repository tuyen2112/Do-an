import api from './api';

const serviceService = {
  // Lấy danh sách tất cả dịch vụ (có phân trang)
  getAllServices: async (pageable) => {
    const response = await api.get('/services', { params: pageable });
    return response.data;
  },

  // Lấy chi tiết một dịch vụ theo ID
  getServiceById: async (id) => {
    const response = await api.get(`/services/${id}`);
    return response.data;
  },

  // Tạo dịch vụ mới (admin only)
  createService: async (serviceData) => {
    const response = await api.post('/services', serviceData);
    return response.data;
  },

  // Cập nhật dịch vụ (admin only)
  updateService: async (id, serviceData) => {
    const response = await api.put(`/services/${id}`, serviceData);
    return response.data;
  },

  // Xóa dịch vụ (admin only)
  deleteService: async (id) => {
    const response = await api.delete(`/services/${id}`);
    return response.data;
  },
};

export default serviceService; 