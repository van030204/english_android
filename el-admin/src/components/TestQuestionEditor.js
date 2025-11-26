import React, { useState } from 'react';
import { 
  Box, TextField, Select, MenuItem, IconButton, Radio, 
  FormControlLabel, RadioGroup, Button, Typography, 
  InputAdornment, CircularProgress 
} from '@mui/material';
import DeleteIcon from '@mui/icons-material/Delete';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import uploadService from '../services/uploadService'; // Import service upload

// Component con để xử lý upload file (Image/Audio)
const FileUploader = ({ label, value, onIdChange, type }) => {
  const [uploading, setUploading] = useState(false);
  const [localFileName, setLocalFileName] = useState('');

  const handleFileSelect = async (e) => {
      const file = e.target.files[0];
      if (!file) return;

      setUploading(true);
      setLocalFileName(file.name);

      try {
          // Gọi API upload thông qua service
          const response = await uploadService.uploadFile(file, type);
          const data = response.data || {};
          // Hỗ trợ cả định dạng trả về FileId (C#) hoặc id thường
          const fileId = data.FileId || data.fileId || data.id;

          if (fileId) {
              onIdChange(fileId);
          } else {
              alert(`Upload thành công nhưng không nhận được ID. API Response: ${JSON.stringify(data)}`);
          }
      } catch (error) {
          console.error(`Lỗi upload ${type}:`, error);
          alert("Có lỗi xảy ra khi upload file. Vui lòng thử lại.");
          setLocalFileName('');
      } finally {
          setUploading(false);
      }
  };

  return (
      <Box sx={{ mt: 1, mb: 2, p: 1, bgcolor: '#f9f9f9', borderRadius: 1, border: '1px dashed #ccc' }}>
          <Typography variant="caption" sx={{ fontWeight: 'bold', color: '#555' }}>{label}</Typography>
          <Box sx={{ display: 'flex', gap: 1, alignItems: 'center', mt: 0.5 }}>
              <TextField
                  size="small"
                  fullWidth
                  value={value || ''}
                  placeholder="Chưa có file..."
                  InputProps={{
                      readOnly: true,
                      startAdornment: value ? (
                          <InputAdornment position="start">
                              <CheckCircleIcon color="success" fontSize="small" />
                          </InputAdornment>
                      ) : null,
                  }}
                  helperText={localFileName ? `File vừa tải lên: ${localFileName}` : null}
              />
              <Button
                  variant="outlined"
                  component="label"
                  disabled={uploading}
                  startIcon={uploading ? <CircularProgress size={20} color="inherit" /> : <CloudUploadIcon />}
                  size="medium"
                  sx={{ minWidth: '120px' }}
              >
                  {uploading ? '...' : 'Upload'}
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

export default function TestQuestionEditor({ q, index, onChange, onDelete }) {
  const handleField = (field, value) => onChange(index, { ...q, [field]: value });

  return (
    <Box mb={2} p={2} border="1px solid #eee" borderRadius={2} boxShadow={1} bgcolor="white">
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <Typography variant="subtitle1" fontWeight="bold" color="primary">Câu hỏi số {index + 1}</Typography>
        <IconButton size="small" color="error" onClick={() => onDelete(index)}><DeleteIcon/></IconButton>
      </Box>

      <TextField 
        fullWidth 
        label="Nội dung câu hỏi" 
        multiline
        rows={2}
        value={q.questionText || ''} 
        onChange={e => handleField('questionText', e.target.value)} 
        sx={{ mb: 2 }} 
      />

      {/* --- TÍNH NĂNG MỚI: Upload Ảnh & Audio --- */}
      <Box display="flex" gap={2}>
        <Box flex={1}>
            <FileUploader 
                label="Ảnh minh họa (Tùy chọn)"
                value={q.imageId}
                onIdChange={(newId) => handleField('imageId', newId)}
                type="image"
            />
        </Box>
        <Box flex={1}>
            <FileUploader 
                label="Audio đính kèm (Tùy chọn)"
                value={q.audioId}
                onIdChange={(newId) => handleField('audioId', newId)}
                type="audio"
            />
        </Box>
      </Box>
      {/* ----------------------------------------- */}

      <Select 
        value={q.type || 'mcq'} 
        onChange={e => handleField('type', e.target.value)} 
        sx={{ mb: 2 }} 
        fullWidth
        size="small"
      >
        <MenuItem value="mcq">Trắc nghiệm (Chọn đáp án)</MenuItem>
        <MenuItem value="written">Tự luận (Điền đáp án)</MenuItem>
      </Select>

      {q.type === 'mcq' && (
        <Box sx={{ ml: 1, borderLeft: '2px solid #ddd', pl: 2 }}>
          {Array.from({length:4}).map((_, i) => (
            <TextField 
                key={i} 
                fullWidth 
                size="small"
                label={`Lựa chọn ${String.fromCharCode(65+i)}`} 
                value={q.options?.[i] || ''} 
                onChange={e => {
                    const newOpts = [...(q.options || ['','','',''])];
                    newOpts[i] = e.target.value;
                    handleField('options', newOpts);
                }} 
                sx={{ mb: 1 }} 
            />
          ))}

          <Box mt={1}>
            <Typography variant="caption" color="textSecondary">Chọn đáp án đúng:</Typography>
            <RadioGroup row value={q.correctAnswer || ''} onChange={e => handleField('correctAnswer', e.target.value)}>
              {(q.options || ['','','','']).map((opt, i) => (
                <FormControlLabel key={i} value={opt || ''} control={<Radio size="small"/>} label={String.fromCharCode(65+i)} />
              ))}
            </RadioGroup>
          </Box>
        </Box>
      )}

      {q.type === 'written' && (
        <TextField 
            fullWidth 
            multiline 
            rows={2} 
            label="Đáp án mẫu (Dùng để so khớp)" 
            value={q.correctAnswer || ''} 
            onChange={e => handleField('correctAnswer', e.target.value)} 
        />
      )}

    </Box>
  );
}