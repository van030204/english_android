import api from './api'; // Giả sử bạn có file api.js để cấu hình base URL

/**
 * Tải một file lên server và trả về ID của file đó.
 * @param {File} file - File được chọn từ input.
 * @param {string} token - Token xác thực của Admin.
 * @returns {Promise<string>} ID của file đã được upload.
 */
export const uploadFile = async (file, token) => {
    const formData = new FormData();
    formData.append('file', file);

    const response = await api.post('/files/upload', formData, {
        headers: {
            'Content-Type': 'multipart/form-data',
            'Authorization': `Bearer ${token}`
        }
    });

    return response.data.fileId; // Trả về fileId từ API
};