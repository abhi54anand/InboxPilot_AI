import api from './api'

export const emailService = {
  getEmails: (page = 0, size = 10, search = '', priority = '') =>
    api.get('/api/emails', { params: { page, size, search, priority } }),
  getEmail: (id) => api.get(`/api/emails/${id}`),
  markAsRead: (id) => api.put(`/api/emails/${id}/read`),
  deleteEmail: (id) => api.delete(`/api/emails/${id}`),
}
