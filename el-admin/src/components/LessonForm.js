import React, { useState, useEffect } from 'react';
import {
    Dialog, DialogTitle, DialogContent, DialogActions,
    TextField, Button, Box
} from '@mui/material';
import testService from '../services/testService';
import uploadService from '../services/uploadService';
import LessonPartEditor from './LessonPartEditor';

function LessonForm({ open, onClose, onSubmit, lessonData }) {
    const [title, setTitle] = useState('');
    const [parts, setParts] = useState([]);
    const [tests, setTests] = useState([]);

    const isEditing = lessonData && (lessonData.id || lessonData._id);

    useEffect(() => {
        if (open) {
            testService.getTests()
                .then(response => {
                    const sortedTests = (response.data || []).sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
                    setTests(sortedTests);
                })
                .catch(error => console.error("Lỗi khi lấy danh sách tests:", error));
        }
    }, [open]);

    useEffect(() => {
        if (isEditing && open) {
            setTitle(lessonData.title || '');
            setParts(lessonData.parts || []);
        } else if (!isEditing && open) {
            setTitle('');
            setParts([]);
        }
    }, [lessonData, open, isEditing]);

    // upload helper (kept here and passed down to LessonPartEditor)
    const uploadFile = async (file, type = 'file') => {
        // uploadService.uploadFile returns axios response
        return uploadService.uploadFile(file, type);
    };

    const handleSubmit = async () => {
        const payload = {
            ...lessonData,
            title,
            parts,
        };
        onSubmit(payload);
    };

    return (
        <Dialog open={open} onClose={onClose} fullWidth maxWidth="md">
            <DialogTitle>{isEditing ? 'Sửa bài học' : 'Tạo bài học mới'}</DialogTitle>
            <DialogContent>
                <TextField
                    autoFocus
                    margin="dense"
                    label="Tiêu đề bài học"
                    type="text"
                    fullWidth
                    variant="outlined"
                    value={title}
                    onChange={(e) => setTitle(e.target.value)}
                    sx={{ my: 2 }}
                />

                {/* NOTE: top-level uploads removed per request.
                    Upload controls are available inside each part via LessonPartEditor.
                    uploadFile is passed down for parts to call. */}
                <LessonPartEditor parts={parts} setParts={setParts} tests={tests} uploadFile={uploadFile} />

            </DialogContent>
            <DialogActions>
                <Button onClick={onClose}>Hủy</Button>
                <Button onClick={handleSubmit} variant="contained">Lưu</Button>
            </DialogActions>
        </Dialog>
    );
}

export default LessonForm;