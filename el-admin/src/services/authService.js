import api from './api'; // api là axios instance đã cấu hình baseURL, headers

// Chỉnh endpoint nếu server của bạn dùng đường dẫn khác
const login = (credentials) => {
  // đảm bảo gửi JSON với key email và password
  return api.post('/auth/login', credentials);
};

const logout = () => {
  // xóa localStorage client-side
  localStorage.removeItem('token');
  localStorage.removeItem('user');
};

const authService = { login, logout };
export default authService;