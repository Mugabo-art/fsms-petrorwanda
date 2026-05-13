import axios from 'axios';

// Centralised Axios instance — DRY principle: base URL and config defined once.
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
  // Send session cookies with every request so Spring Security
  // can authenticate protected endpoints after login.
  withCredentials: true,
  timeout: 5000,
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    // Redirect to login if the session has expired or is invalid
    if (error.response?.status === 401 && window.location.pathname !== '/login') {
      window.location.href = '/login';
    }
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);

export default api;
