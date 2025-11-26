import React, { useState, useEffect } from 'react';
import { Dialog, DialogTitle, DialogContent, DialogActions, Button, Typography, Divider, Box } from '@mui/material';
import lessonService from '../services/lessonService';

export default function LessonDetailsDialog({ open, onClose, lessonId }) {
  const [lesson, setLesson] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!open || !lessonId) {
      setLesson(null);
      return;
    }
    let mounted = true;
    setLoading(true);

    lessonService.getLesson(lessonId)
      .then(res => { if (mounted) setLesson(res.data || null); })
      .catch(err => { console.error('getLesson error', err); if (mounted) setLesson(null); })
      .finally(() => { if (mounted) setLoading(false); });

    return () => { mounted = false; };
  }, [open, lessonId]);

  // Helper format nội dung: tách dòng, các mục rõ ràng
  const renderContent = (content) => {
    if (!content) return null;

    // Nếu content là mảng, nối thành string
    let text = '';
    if (Array.isArray(content)) text = content.join('\n');
    else if (typeof content === 'string') text = content;
    else return null; // không hợp lệ

    return text.split('\n').map((line, idx) => {
      const trimmed = line.trim();
      if (!trimmed) return <br key={idx} />;
      return (
        <Typography key={idx} variant="body2" sx={{ mb: 0.5 }}>
          {trimmed}
        </Typography>
      );
    });
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="md">
      <DialogTitle>Chi tiết Bài học</DialogTitle>
      <DialogContent dividers>
        {loading && <Typography>Đang tải...</Typography>}

        {!loading && lesson && (
          <>
            <Typography variant="h5" gutterBottom sx={{ fontWeight: 'bold' }}>
              {lesson.title}
            </Typography>

            {lesson.description && (
              <Typography variant="body1" sx={{ mb: 2 }}>
                {lesson.description}
              </Typography>
            )}

            <Divider sx={{ my: 2 }} />

            {lesson.content && (
              <Box sx={{ mb: 2 }}>
                <Typography variant="subtitle1" sx={{ fontWeight: 'bold', mb: 1 }}>
                  Nội dung
                </Typography>
                {renderContent(lesson.content)}
              </Box>
            )}

            {lesson.sections && Array.isArray(lesson.sections) && lesson.sections.length > 0 && (
              <Box sx={{ mb: 2 }}>
                <Typography variant="subtitle1" sx={{ fontWeight: 'bold', mb: 1 }}>
                  Các phần
                </Typography>
                {lesson.sections.map((section, idx) => (
                  <Box key={idx} sx={{ mb: 2 }}>
                    <Typography variant="body1" sx={{ fontWeight: 'bold', mb: 0.5 }}>
                      {section.title}
                    </Typography>
                    {renderContent(section.content)}
                  </Box>
                ))}
              </Box>
            )}

            {lesson.audioFileId && (
              <Box sx={{ mt: 2 }}>
                <audio controls style={{ width: '100%' }}>
                  <source
                    src={`http://localhost:5255/api/Files/${lesson.audioFileId}`}
                    type="audio/mpeg"
                  />
                  Trình duyệt không hỗ trợ phát âm thanh.
                </audio>
              </Box>
            )}
          </>
        )}

        {!loading && !lesson && <Typography>Không có dữ liệu</Typography>}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Đóng</Button>
      </DialogActions>
    </Dialog>
  );
}
