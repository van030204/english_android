// File: src/services/lessonService.js
import api from './api';

/**
 * Lấy tất cả bài học.
 * @param {string} token - Token xác thực của Admin.
 */
const getLessons = async (token) => {const response = await api.get('/lessons', {
        headers: { 'Authorization': `Bearer ${token}` }
    });
    return response.data;
};

/**
 * Lấy chi tiết một bài học.
 * @param {string} id - ID của bài học.
 * @param {string} token - Token xác thực của Admin.
 */
const getLesson = async (id, token) => {
    const response = await api.get(`/lessons/${id}`, {
        headers: { 'Authorization': `Bearer ${token}` }
    });
    return response.data;
};

/**
 * Tạo một bài học mới.
 * @param {object} data - Dữ liệu bài học mới (với cấu trúc 'parts').
 * @param {string} token - Token xác thực của Admin.
 */
const createLesson = async (data, token) => {
    const response = await api.post('/lessons', data, {
        headers: { 'Authorization': `Bearer ${token}` }
    });
    return response.data;
};

/**
 * Cập nhật một bài học.
 * @param {string} id - ID của bài học.
 * @param {object} data - Dữ liệu cập nhật (với cấu trúc 'parts').
 * @param {string} token - Token xác thực của Admin.
 */
const updateLesson = async (id, data, token) => {
    await api.put(`/lessons/${id}`, data, {
        headers: { 'Authorization': `Bearer ${token}` }
    });
};

/**
 * Xóa một bài học.
 * @param {string} id - ID của bài học.
 * @param {string} token - Token xác thực của Admin.
 */
const deleteLesson = async (id, token) => {
    await api.delete(`/lessons/${id}`, {
        headers: { 'Authorization': `Bearer ${token}` }
    });
};

const lessonService = {
    getLessons,
    getLesson,
    createLesson,
    updateLesson,
    deleteLesson
};

export default lessonService;