import React, { useEffect, useState } from 'react';
import testService from '../services/testService';
import TestForm from '../components/TestForm';
import TestDetailsDialog from '../components/TestDetailsDialog';
import {
    Container, Typography, Button, Box,
    Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Paper, IconButton
} from '@mui/material';
import VisibilityIcon from '@mui/icons-material/Visibility';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';

function TestsPage() {
    const [tests, setTests] = useState([]);
    const [openForm, setOpenForm] = useState(false);
    const [editingTest, setEditingTest] = useState(null);
    const [detailsId, setDetailsId] = useState(null);
    const [openDetails, setOpenDetails] = useState(false);

    const fetchTests = async () => {
        try {
            const res = await testService.getTests();
            setTests(res.data);
        } catch (err) {
            console.error(err);
        }
    };

    useEffect(() => { fetchTests(); }, []);

    const handleCreate = () => { setEditingTest(null); setOpenForm(true); };
    const handleEdit = (t) => { setEditingTest(t); setOpenForm(true); };
    const handleView = (id) => { setDetailsId(id); setOpenDetails(true); };

    const handleSubmit = async (data) => {
        try {
            if (editingTest) {
                await testService.updateTest(editingTest.id, { ...data, id: editingTest.id });
            } else {
                await testService.createTest(data);
            }
            setOpenForm(false);
            fetchTests();
        } catch (err) {
            console.error(err);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Bạn có chắc muốn xóa bài test này?')) return;
        try {
            await testService.deleteTest(id);
            fetchTests();
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <Container sx={{ mt: 4 }}>
            <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h4">Trang Quản lý Bài test</Typography>
                <Button variant="contained" onClick={handleCreate}>Thêm Bài test</Button>
            </Box>

            <TableContainer component={Paper}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>Tiêu đề</TableCell>
                            <TableCell>Ngày tạo</TableCell>
                            <TableCell align="right">Hành động</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {tests.map(t => (
                            <TableRow key={t.id}>
                                <TableCell>{t.title}</TableCell>
                                <TableCell>{t.createdAt ? new Date(t.createdAt).toLocaleDateString() : ''}</TableCell>
                                <TableCell align="right">
                                    <IconButton size="small" color="primary" onClick={() => handleView(t.id)}><VisibilityIcon/></IconButton>
                                    <IconButton size="small" color="primary" onClick={() => handleEdit(t)}><EditIcon/></IconButton>
                                    <IconButton size="small" color="error" onClick={() => handleDelete(t.id)}><DeleteIcon/></IconButton>
                                </TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </TableContainer>

            {/* Form sửa / tạo bài test */}
            <TestForm 
                open={openForm} 
                onClose={() => setOpenForm(false)} 
                onSubmit={handleSubmit} 
                initialData={editingTest} 
            />

            {/* Dialog xem chi tiết */}
            <TestDetailsDialog 
                open={openDetails} 
                onClose={() => setOpenDetails(false)} 
                testId={detailsId} 
            />
        </Container>
    );
}

export default TestsPage;
