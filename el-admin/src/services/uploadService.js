// File: src/services/uploadService.js
import api from './api';

const uploadFile = (file, type = 'file') => {
  const form = new FormData();
  form.append('file', file);

  return api.post('/files/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};

const uploadService = { uploadFile };
export default uploadService;