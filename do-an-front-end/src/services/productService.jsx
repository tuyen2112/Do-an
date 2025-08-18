import api from './api';

const productService = {
  // Lấy danh sách tất cả sản phẩm (có phân trang)
  getAllProducts: async (pageable) => {
    const response = await api.get('/products', { params: pageable });
    return response.data;
  },

  // Lấy chi tiết một sản phẩm theo ID
  getProductById: async (id) => {
    const response = await api.get(`/products/${id}`);
    return response.data;
  },

  // Tạo sản phẩm mới (admin only)
  createProduct: async (productData) => {
    const response = await api.post('/products', productData);
    return response.data;
  },

  // Cập nhật sản phẩm (admin only)
  updateProduct: async (id, productData) => {
    const response = await api.put(`/products/${id}`, productData);
    return response.data;
  },

  // Xóa sản phẩm (admin only)
  deleteProduct: async (id) => {
    const response = await api.delete(`/products/${id}`);
    return response.data;
  },
};

export default productService; 