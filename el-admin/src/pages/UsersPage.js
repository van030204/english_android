import React from 'react';
import { Container, Typography } from '@mui/material';

export default function UsersPage() {
  return (
    <Container sx={{ mt: 4 }}>
      <Typography variant="h4">Quản lý Người dùng</Typography>
      <Typography variant="body2" sx={{ mt: 2 }}>
        Danh sách người dùng sẽ hiển thị ở đây.
      </Typography>
    </Container>
  );
}