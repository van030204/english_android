import api from './api';

const getTests = () => api.get('/Tests');
const getTest = (id) => api.get(`/Tests/${id}`);
const createTest = (data) => api.post('/Tests', data);
const updateTest = (id, data) => api.put(`/Tests/${id}`, data);
const deleteTest = (id) => api.delete(`/Tests/${id}`);

export default { getTests, getTest, createTest, updateTest, deleteTest };
