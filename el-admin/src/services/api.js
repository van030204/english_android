// src/services/api.js
import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:5255/api',
});

// Đây là phần quan trọng: Interceptor
// Nó sẽ chạy trước mỗi request được gửi đi từ instance 'api' này
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('admin_token');
        if (token) {
            // Nếu có token, thêm vào header Authorization
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

export default api;