import api from './api';

const bookingService = {
  createBooking: async (bookingData) => {
    const response = await api.post('/bookings', bookingData);
    return response.data;
  },

  getBookingById: async (id) => {
    const response = await api.get(`/bookings/${id}`);
    return response.data;
  },

  getMyBookings: async (pageable) => {
    const response = await api.get('/bookings/my-bookings', { params: pageable });
    return response.data;
  },

  getAllBookings: async (pageable) => {
    const response = await api.get('/bookings', { params: pageable });
    return response.data;
  },

  updateBookingStatus: async (id, status) => {
    const response = await api.put(`/bookings/${id}/status`, { status });
    return response.data;
  },

  updateBooking: async (id, bookingData) => {
    const response = await api.put(`/bookings/${id}`, bookingData);
    return response.data;
  },

  confirmBooking: async (id) => {
    const response = await api.put(`/bookings/${id}/confirm`);
    return response.data;
  },

  completeBooking: async (id) => {
    const response = await api.put(`/bookings/${id}/complete`);
    return response.data;
  },

  cancelBooking: async (id) => {
    const response = await api.put(`/bookings/${id}/cancel`);
    return response.data;
  },

  deleteAllCancelledBookings: async () => {
    const response = await api.delete('/bookings/cancelled');
    return response.data;
  }
};

export default bookingService; 