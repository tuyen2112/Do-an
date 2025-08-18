import api from './api';

const staffService = {
  // Lấy danh sách tất cả nhân viên (có phân trang)
  getAllStaff: async (pageable) => {
    const response = await api.get('/staff', { params: pageable });
    return response.data;
  },

  // Lấy chi tiết một nhân viên theo ID
  getStaffById: async (id) => {
    const response = await api.get(`/staff/${id}`);
    return response.data;
  },

  // Tạo nhân viên mới (admin only)
  createStaff: async (staffData) => {
    const response = await api.post('/staff', staffData);
    return response.data;
  },

  // Cập nhật nhân viên (admin only)
  updateStaff: async (id, staffData) => {
    const response = await api.put(`/staff/${id}`, staffData);
    return response.data;
  },

  // Xóa nhân viên (admin only)
  deleteStaff: async (id) => {
    const response = await api.delete(`/staff/${id}`);
    return response.data;
  },
};

export default staffService; 