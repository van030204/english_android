// File: src/components/LessonPartEditor.js
import React, { useState } from 'react';
import {
    Box, Button, TextField, Select, MenuItem,
    FormControl, InputLabel, IconButton, Typography, Grid,
    CircularProgress, InputAdornment
} from '@mui/material';
import DeleteIcon from '@mui/icons-material/Delete';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';

// Component xử lý Upload File (Ảnh/Audio)
const FileUploader = ({ label, value, onIdChange, uploadApiFunction, type }) => {
    const [uploading, setUploading] = useState(false);
    const [localFileName, setLocalFileName] = useState('');

    const handleFileSelect = async (e) => {
        const file = e.target.files[0];
        if (!file) return;

        setUploading(true);
        setLocalFileName(file.name);

        try {
            const response = await uploadApiFunction(file, type);
            const data = response.data || {};
            const fileId = data.FileId || data.fileId || data.id;

            if (fileId) {
                onIdChange(fileId);
            } else {
                alert(`Upload thành công nhưng không nhận được ID. Response: ${JSON.stringify(data)}`);
            }
        } catch (error) {
            console.error(`Lỗi upload ${type}:`, error);
            alert("Có lỗi xảy ra khi upload file.");
            setLocalFileName('');
        } finally {
            setUploading(false);
        }
    };

    return (
        <Box sx={{ mt: 2, mb: 1 }}>
            <Typography variant="caption" sx={{ fontWeight: 'bold', color: '#555' }}>{label}</Typography>
            <Box sx={{ display: 'flex', gap: 1, alignItems: 'flex-start', mt: 0.5 }}>
                <TextField
                    size="small"
                    fullWidth
                    value={value || ''}
                    placeholder="ID file sẽ hiện ở đây sau khi upload"
                    InputProps={{
                        readOnly: true,
                        startAdornment: value ? (
                            <InputAdornment position="start">
                                <CheckCircleIcon color="success" fontSize="small" />
                            </InputAdornment>
                        ) : null,
                    }}
                    helperText={localFileName ? `File vừa chọn: ${localFileName}` : "Chưa chọn file mới"}
                />
                <Button
                    variant="contained"
                    component="label"
                    disabled={uploading}
                    startIcon={uploading ? <CircularProgress size={20} color="inherit" /> : <CloudUploadIcon />}
                    sx={{ minWidth: '130px', height: '40px' }}
                >
                    {uploading ? 'Đang tải' : 'Chọn File'}
                    <input
                        type="file"
                        hidden
                        accept={type === 'image' ? "image/*" : "audio/*"}
                        onChange={handleFileSelect}
                    />
                </Button>
            </Box>
        </Box>
    );
};

const LessonPartEditor = ({ parts, setParts, tests = [], uploadFile }) => {

    const handlePartChange = (index, field, value) => {
        const newParts = [...parts];
        newParts[index][field] = value;
        setParts(newParts);
    };

    const handleQuizChange = (partIndex, field, value) => {
        const newParts = [...parts];
        // Đảm bảo object quickQuiz tồn tại và có đủ trường
        if (!newParts[partIndex].quickQuiz) {
            newParts[partIndex].quickQuiz = { 
                quizType: 'MULTIPLE_CHOICE', 
                questionText: '', 
                options: ['', '', '', ''], 
                correctAnswer: '',
                imageId: null, // Thêm trường imageId
                audioId: null  // Thêm trường audioId
            };
        }
        newParts[partIndex].quickQuiz[field] = value;
        setParts(newParts);
    };
    
    const handleOptionChange = (partIndex, optionIndex, value) => {
        const newParts = [...parts];
        newParts[partIndex].quickQuiz.options[optionIndex] = value;
        setParts(newParts);
    };

    const handleTypeChange = (index, newType) => {
        const newParts = [...parts];
        newParts[index].type = newType;
        if (newType === 'QUICK_QUIZ' && !newParts[index].quickQuiz) {
            newParts[index].quickQuiz = { 
                quizType: 'MULTIPLE_CHOICE', 
                questionText: '', 
                options: ['', '', '', ''], 
                correctAnswer: '',
                imageId: null,
                audioId: null
            };
        }
        setParts(newParts);
    };

    const addPart = () => {
        setParts([...parts, { type: 'GRAMMAR', textContent: '', imageId: null, audioId: null, finalTestId: null, quickQuiz: null }]);
    };

    const removePart = (index) => {
        const newParts = parts.filter((_, i) => i !== index);
        setParts(newParts);
    };

    const renderQuizEditor = (part, index) => (
        <Box sx={{ border: '1px solid #cce5ff', backgroundColor: '#f7faff', p: 2, mt: 2, borderRadius: 1 }}>
            <TextField
                margin="dense" label="Câu hỏi" fullWidth multiline
                variant="outlined" value={part.quickQuiz?.questionText || ''}
                onChange={(e) => handleQuizChange(index, 'questionText', e.target.value)}
            />

            {/* --- UPDATE: Thêm Upload cho Quick Quiz --- */}
            <FileUploader 
                label="Ảnh minh họa cho câu hỏi (Upload)"
                value={part.quickQuiz?.imageId}
                onIdChange={(newId) => handleQuizChange(index, 'imageId', newId)}
                uploadApiFunction={uploadFile}
                type="image"
            />

            <FileUploader 
                label="Audio đính kèm cho câu hỏi (Upload)"
                value={part.quickQuiz?.audioId}
                onIdChange={(newId) => handleQuizChange(index, 'audioId', newId)}
                uploadApiFunction={uploadFile}
                type="audio"
            />
            {/* ---------------------------------------- */}

            <FormControl fullWidth sx={{ my: 1 }}>
                <InputLabel>Loại Quiz</InputLabel>
                <Select
                    value={part.quickQuiz?.quizType || 'MULTIPLE_CHOICE'}
                    label="Loại Quiz"
                    onChange={(e) => handleQuizChange(index, 'quizType', e.target.value)}
                >
                    <MenuItem value="MULTIPLE_CHOICE">Trắc nghiệm (Multiple Choice)</MenuItem>
                    <MenuItem value="FILL_IN_THE_BLANK">Điền vào chỗ trống (Fill-in-the-blank)</MenuItem>
                </Select>
            </FormControl>

            {part.quickQuiz?.quizType === 'MULTIPLE_CHOICE' && (
                <Grid container spacing={2} sx={{ mt: 1 }}>
                    {['A', 'B', 'C', 'D'].map((label, optionIndex) => (
                        <Grid item xs={6} key={label}>
                            <TextField
                                label={`Lựa chọn ${label}`} fullWidth variant="outlined"
                                value={part.quickQuiz.options?.[optionIndex] || ''}
                                onChange={(e) => handleOptionChange(index, optionIndex, e.target.value)}
                            />
                        </Grid>
                    ))}
                </Grid>
            )}

            <TextField
                margin="dense" label="Đáp án đúng" fullWidth variant="outlined"
                value={part.quickQuiz?.correctAnswer || ''}
                onChange={(e) => handleQuizChange(index, 'correctAnswer', e.target.value)}
                sx={{ mt: 2 }}
                helperText={part.quickQuiz?.quizType === 'MULTIPLE_CHOICE' ? "Nhập A, B, C, hoặc D" : "Nhập đáp án chính xác"}
            />
        </Box>
    );

    return (
        <Box sx={{ border: '1px solid #ddd', p: 2, mt: 3, borderRadius: 2 }}>
            <Typography variant="h6" gutterBottom>Các chặng của bài học</Typography>
            {parts.map((part, index) => (
                <Box key={index} sx={{ border: '1px solid #eee', p: 2, mb: 2, borderRadius: 1, position: 'relative' }}>
                    <IconButton
                        aria-label="delete" onClick={() => removePart(index)}
                        sx={{ position: 'absolute', top: 8, right: 8, color: 'red' }}
                    >
                        <DeleteIcon />
                    </IconButton>
                    <Typography variant="subtitle1" gutterBottom sx={{fontWeight: 'bold', color: '#1976d2'}}>
                        Chặng {index + 1}
                    </Typography>

                    <FormControl fullWidth sx={{ my: 1 }}>
                        <InputLabel>Loại chặng</InputLabel>
                        <Select
                            value={part.type || 'GRAMMAR'}
                            label="Loại chặng"
                            onChange={(e) => handleTypeChange(index, e.target.value)}
                        >
                            <MenuItem value="VOCABULARY">Từ vựng (Vocabulary)</MenuItem>
                            <MenuItem value="GRAMMAR">Ngữ pháp (Grammar)</MenuItem>
                            <MenuItem value="READING">Bài đọc (Reading)</MenuItem>
                            <MenuItem value="LISTENING">Bài nghe (Listening)</MenuItem>
                            <MenuItem value="EXAMPLE">Ví dụ (Example)</MenuItem>
                            <MenuItem value="QUICK_QUIZ">Kiểm tra nhanh (Quick Quiz)</MenuItem>
                            <MenuItem value="FINAL_TEST">Kiểm tra cuối bài (Final Test)</MenuItem>
                        </Select>
                    </FormControl>

                    {part.type === 'QUICK_QUIZ' ? (
                        renderQuizEditor(part, index)
                    ) : (
                        <>
                            <TextField
                                margin="dense" label="Nội dung chữ" fullWidth multiline rows={4}
                                variant="outlined" value={part.textContent || ''}
                                onChange={(e) => handlePartChange(index, 'textContent', e.target.value)}
                            />
                            
                            {/* Upload cho chặng thường */}
                            <FileUploader 
                                label="Ảnh minh họa (Upload)"
                                value={part.imageId}
                                onIdChange={(newId) => handlePartChange(index, 'imageId', newId)}
                                uploadApiFunction={uploadFile}
                                type="image"
                            />

                            <FileUploader 
                                label="Audio đính kèm (Upload)"
                                value={part.audioId}
                                onIdChange={(newId) => handlePartChange(index, 'audioId', newId)}
                                uploadApiFunction={uploadFile}
                                type="audio"
                            />
                        </>
                    )}
                    
                    {part.type === 'FINAL_TEST' && (
                        <FormControl fullWidth sx={{ mt: 2 }}>
                            <InputLabel>Bài test cuối bài</InputLabel>
                            <Select
                                value={part.finalTestId || ''}
                                label="Bài test cuối bài"
                                onChange={(e) => handlePartChange(index, 'finalTestId', e.target.value)}
                            >
                                <MenuItem value={''}><em>Không có</em></MenuItem>
                                {tests.map(test => (
                                    <MenuItem key={test.id} value={test.id}>{test.title}</MenuItem>
                                ))}
                            </Select>
                        </FormControl>
                    )}
                </Box>
            ))}
            <Button onClick={addPart} variant="outlined" sx={{mt: 1}}>
                + Thêm chặng mới
            </Button>
        </Box>
    );
};

export default LessonPartEditor;