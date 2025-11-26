import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Container, Box, TextField, Button, Typography, Paper } from '@mui/material';
import authService from '../services/authService';

function tryDecodeJwt(jwt) {
  try {
    const payload = jwt.split('.')[1];
    const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
    return JSON.parse(decodeURIComponent(escape(json)));
  } catch {
    return null;
  }
}

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const normalizeRole = (r) => {
    if (!r) return '';
    if (typeof r === 'string') return r.trim().toLowerCase();
    if (Array.isArray(r) && r.length) return String(r[0]).trim().toLowerCase();
    if (typeof r === 'object') return (r.name || r.role || '').toString().trim().toLowerCase();
    return '';
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!email || !password) {
      window.alert('Vui lòng nhập email và mật khẩu');
      return;
    }

    setLoading(true);
    try {
      const res = await authService.login({ email, password });
      const data = res?.data || {};
      const token = data.token || data.accessToken || data.access_token || null;

      let user = data.user || data.userInfo || data.data || null;
      if (!user && token) {
        const payload = tryDecodeJwt(token);
        if (payload) user = payload.user || payload || null;
      }

      if (!user && typeof authService.getProfile === 'function') {
        try {
          const prof = await authService.getProfile();
          user = prof?.data || null;
        } catch {}
      }

      const roleString = normalizeRole(user?.role || user?.roles || user?.roleName || null);

      if (roleString !== 'admin') {
        // ensure nothing persisted client-side
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.alert('Bạn không có quyền truy cập vào trang quản trị');
        setLoading(false);
        return;
      }

      // only save AFTER confirmed admin
      if (token) localStorage.setItem('token', token);
      if (user) localStorage.setItem('user', JSON.stringify(user));

      // Redirect to management area (Lessons). Nếu muốn về Dashboard đổi '/lessons' -> '/dashboard'
      navigate('/', { replace: true });
    } catch (err) {
      const serverMsg = err?.response?.data?.message || err?.response?.data || err.message;
      window.alert(`Đăng nhập thất bại: ${serverMsg}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container maxWidth="sm" sx={{ mt: 8 }}>
      <Paper sx={{ p: 4 }}>
        <Typography variant="h5" mb={2}>Đăng nhập Admin</Typography>
        <Box component="form" onSubmit={handleSubmit} noValidate>
          <TextField label="Email" value={email} onChange={(e) => setEmail(e.target.value)} fullWidth margin="normal" required />
          <TextField label="Mật khẩu" type="password" value={password} onChange={(e) => setPassword(e.target.value)} fullWidth margin="normal" required />
          <Box mt={2} display="flex" justifyContent="flex-end">
            <Button type="submit" variant="contained" disabled={loading}>
              {loading ? 'Đang đăng nhập...' : 'Đăng nhập'}
            </Button>
          </Box>
        </Box>
      </Paper>
    </Container>
  );
}