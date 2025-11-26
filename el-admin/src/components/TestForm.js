// ...existing code...
import React, { useState, useEffect } from 'react';
import { Dialog, DialogTitle, DialogContent, DialogActions, Button, TextField } from '@mui/material';
import TestQuestionEditor from './TestQuestionEditor';
import { v4 as uuidv4 } from 'uuid';

export default function TestForm({ open, onClose, onSubmit, initialData }) {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [questions, setQuestions] = useState([]);

  useEffect(() => {
    if (initialData) {
      setTitle(initialData.title || '');
      setDescription(initialData.description || '');
      // Clone deep để tránh tham chiếu ngược
      setQuestions(initialData.questions?.map(q => ({ ...q })) || []);
    } else {
      setTitle('');
      setDescription('');
      setQuestions([]);
    }
  }, [initialData, open]);

  const addQuestion = () =>
    setQuestions(prev => [
      ...prev,
      {
        // id phía client để key / quản lý UI; không bắt buộc gửi lên server
        id: uuidv4(),
        questionText: '',
        type: 'mcq',
        options: ['', '', '', ''],
        correctAnswer: '',
        imageId: null,
        audioId: null
      }
    ]);

  const updateQuestion = (idx, newQ) => setQuestions(prev => prev.map((p, i) => (i === idx ? newQ : p)));
  const deleteQuestion = (idx) => setQuestions(prev => prev.filter((_, i) => i !== idx));

  const isMongoId = (id) => typeof id === 'string' && /^[0-9a-fA-F]{24}$/.test(id);

  const handleSave = () => {
    const payload = {
      title,
      description,
      questions: questions.map(q => {
        // Determine server-side id if present
        const serverId = isMongoId(q._id) ? q._id : isMongoId(q.id) ? q.id : undefined;

        const questionData = {
          // only include server _id when it's a valid ObjectId
          ...(serverId ? { _id: serverId } : {}),
          questionText: q.questionText || '',
          type: q.type || 'mcq',
          correctAnswer: q.correctAnswer || '',
          imageId: q.imageId || null,
          audioId: q.audioId || null
        };

        if ((q.type || 'mcq') === 'mcq') {
          questionData.options = q.options?.length ? q.options : ['', '', '', ''];
        } else {
          questionData.options = [];
        }

        return questionData;
      })
    };

    onSubmit(payload);
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="md">
      <DialogTitle>{initialData ? 'Sửa Bài test' : 'Tạo Bài test mới'}</DialogTitle>
      <DialogContent>
        <TextField
          label="Tiêu đề (hiển thị khi xem tổng quát)"
          fullWidth
          value={title}
          onChange={e => setTitle(e.target.value)}
          sx={{ mb: 2, mt: 1 }}
        />
        <TextField
          label="Mô tả (nội dung chung)"
          fullWidth
          multiline
          rows={2}
          value={description}
          onChange={e => setDescription(e.target.value)}
          sx={{ mb: 2 }}
        />

        {questions.map((q, idx) => (
          <TestQuestionEditor
            key={q.id || idx}
            q={q}
            index={idx}
            onChange={updateQuestion}
            onDelete={deleteQuestion}
          />
        ))}

        <Button variant="outlined" onClick={addQuestion} sx={{ mt: 1 }}>
          + Thêm câu hỏi
        </Button>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Hủy</Button>
        <Button variant="contained" onClick={handleSave}>
          Lưu
        </Button>
      </DialogActions>
    </Dialog>
  );
}
// ...existing code...