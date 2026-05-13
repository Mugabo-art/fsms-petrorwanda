import axios from 'axios';

// Create a centralized Axios instance
// This follows the DRY (Don't Repeat Yourself) principle from your course best practices
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 5000, // Production-ready timeout
});

// Add interceptors for error handling and logging (matching course requirements for robust code)
api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);

export default api;
