import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';

export default function ProtectedRoute({ children }) {
  const location = useLocation();
  const token = localStorage.getItem('token');
  const userStr = localStorage.getItem('user');

  if (!token || !userStr) {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  let user = null;
  try {
    user = JSON.parse(userStr);
  } catch {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    return <Navigate to="/login" replace />;
  }

  const role = (user?.role || user?.roles || '').toString().toLowerCase();
  if (role !== 'admin') {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.alert('Bạn không có quyền truy cập vào trang quản trị');
    return <Navigate to="/login" replace />;
  }

  return children;
}