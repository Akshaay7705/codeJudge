import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Auth API
export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
};

// User API
export const userApi = {
  getProfile: (id) => api.get(`/users/${id}/profile`),
};

// Problem API
export const problemApi = {
  getAll: (params) => api.get('/problems', { params }),
  getById: (id) => api.get(`/problems/${id}`),
};

// Submission API
export const submissionApi = {
  submit: (data) => api.post('/submissions', data),
  getById: (id) => api.get(`/submissions/${id}`),
  getByUser: (userId) => api.get(`/submissions/user/${userId}`),
};

// Leaderboard API
export const leaderboardApi = {
  getTop: () => api.get('/leaderboard'),
  getUser: (userId) => api.get(`/leaderboard/user/${userId}`),
};

export default api;
