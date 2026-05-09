import api from './api'

export const aiService = {
  generateReplies: (emailId) => api.post(`/api/ai/replies/${emailId}`),
  summarizeEmail: (emailId) => api.post(`/api/ai/summarize/${emailId}`),
  classifyPriority: (emailId) => api.post(`/api/ai/classify/${emailId}`),
}
