import React, { useEffect, useState } from 'react';
import { Dialog, DialogTitle, DialogContent, DialogActions, Button, Typography, List, ListItem, ListItemText } from '@mui/material';
import testService from '../services/testService';

export default function TestDetailsDialog({ open, onClose, testId }) {
  const [test, setTest] = useState(null);

  useEffect(() => {
    if (open && testId) {
      testService.getTest(testId)
        .then(r => setTest(r.data))
        .catch(() => setTest(null));
    } else {
      setTest(null);
    }
  }, [open, testId]);

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="md">
      <DialogTitle>Chi tiết Bài test</DialogTitle>
      <DialogContent dividers>
        {test ? (
          <>
            <Typography variant="h6">{test.title}</Typography>
            <Typography variant="body2" sx={{ mb: 2 }}>{test.description}</Typography>

            <List>
              {(test.questions || []).map((q, idx) => (
                <ListItem key={idx} alignItems="flex-start">
                  <ListItemText
                    primary={`${idx + 1}. ${q.questionText}`}
                    secondary={
                      <>
                        <Typography variant="body2" color="textSecondary" sx={{ mb: 0.5 }}>
                          Loại câu hỏi: {q.type === 'mcq' ? 'Trắc nghiệm' : 'Tự luận'}
                        </Typography>
                        {q.type === 'mcq' && (q.options || []).map((opt, i) => (
                          <div key={i} style={{ marginLeft: 8 }}>
                            <strong>{String.fromCharCode(65 + i)}.</strong> {opt} {opt === q.correctAnswer ? <span style={{ color: 'green' }}> (Đáp án đúng)</span> : null}
                          </div>
                        ))}
                        {q.type === 'written' && <div style={{ marginTop: 6 }}>Đáp án mong muốn: <em>{q.correctAnswer}</em></div>}
                      </>
                    }
                  />
                </ListItem>
              ))}
            </List>
          </>
        ) : (
          <Typography>Không có dữ liệu</Typography>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Đóng</Button>
      </DialogActions>
    </Dialog>
  );
}
