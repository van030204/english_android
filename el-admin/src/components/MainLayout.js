import React from 'react';
import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { 
    Box, Drawer, List, ListItem, ListItemButton, ListItemIcon, 
    ListItemText, AppBar, Toolbar, Typography, CssBaseline, Button 
} from '@mui/material';
import ClassIcon from '@mui/icons-material/Class';
import AssignmentIcon from '@mui/icons-material/Assignment';
import LogoutIcon from '@mui/icons-material/Logout';

const drawerWidth = 240;

const menuItems = [
    { text: 'Quản lý Bài học', icon: <ClassIcon />, path: '/lessons' },
    { text: 'Quản lý Bài test', icon: <AssignmentIcon />, path: '/tests' },
];

function MainLayout() {
    const navigate = useNavigate();

    const handleLogout = () => {
        // Xóa token khỏi localStorage
             localStorage.removeItem('token');
             localStorage.removeItem('user');
        // Chuyển hướng về trang đăng nhập
        navigate('/login');
    };

    return (
        <Box sx={{ display: 'flex' }}>
            <CssBaseline />
            <AppBar position="fixed" sx={{ zIndex: (theme) => theme.zIndex.drawer + 1 }}>
                <Toolbar>
                    <Typography variant="h6" noWrap component="div" sx={{ flexGrow: 1 }}>
                        EL Admin Panel
                    </Typography>
                    <Button color="inherit" startIcon={<LogoutIcon />} onClick={handleLogout}>
                        Đăng xuất
                    </Button>
                </Toolbar>
            </AppBar>
            <Drawer
                variant="permanent"
                sx={{
                    width: drawerWidth,
                    flexShrink: 0,
                    [`& .MuiDrawer-paper`]: { width: drawerWidth, boxSizing: 'border-box' },
                }}
            >
                <Toolbar />
                <Box sx={{ overflow: 'auto' }}>
                    <List>
                        {menuItems.map((item) => (
                            <ListItem key={item.text} disablePadding>
                                <ListItemButton 
                                    component={NavLink} 
                                    to={item.path}
                                    // Style cho menu item được chọn
                                    sx={{
                                        '&.active': {
                                            backgroundColor: 'rgba(0, 0, 0, 0.08)',
                                        },
                                    }}
                                >
                                    <ListItemIcon>{item.icon}</ListItemIcon>
                                    <ListItemText primary={item.text} />
                                </ListItemButton>
                            </ListItem>
                        ))}
                    </List>
                </Box>
            </Drawer>
            <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
                <Toolbar />
                {/* Đây là nơi nội dung của các trang con sẽ được hiển thị */}
                <Outlet />
            </Box>
        </Box>
    );
}

export default MainLayout;
