import React, { useState, useEffect, useCallback, useRef } from 'react';
import lessonService from '../services/lessonService';
import LessonForm from '../components/LessonForm';
import LessonDetailsDialog from '../components/LessonDetailsDialog';
import {
    Container, Typography, Button, Box, Table, TableBody, TableCell,
    TableContainer, TableHead, TableRow, Paper, IconButton,
    CircularProgress, Alert, Tooltip
} from '@mui/material';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';
import PauseIcon from '@mui/icons-material/Pause';
import VisibilityIcon from '@mui/icons-material/Visibility';
import CloseIcon from '@mui/icons-material/Close';

const API_BASE_URL = 'http://localhost:5255'; // Cấu hình URL gốc

// Helper format mm:ss
const formatTime = (timeInSeconds) => {
    if (!timeInSeconds || isNaN(timeInSeconds)) return '00:00';
    const minutes = Math.floor(timeInSeconds / 60);
    const seconds = Math.floor(timeInSeconds % 60);
    return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
};

function LessonsPage() {
    // --- State ---
    const [lessons, setLessons] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [openForm, setOpenForm] = useState(false);
    const [editingLesson, setEditingLesson] = useState(null);
    const [openDetails, setOpenDetails] = useState(false);
    const [detailsLessonId, setDetailsLessonId] = useState(null);
    const token = localStorage.getItem('token'); // Lấy token từ localStorage

    // --- Audio State ---
    const audioRef = useRef(new Audio());
    const [currentPlayingId, setCurrentPlayingId] = useState(null);
    const [isPlaying, setIsPlaying] = useState(false);
    const [progress, setProgress] = useState(0);
    const [duration, setDuration] = useState(0);
    const [isSeeking, setIsSeeking] = useState(false);

    // --- Data Fetching ---
    const fetchLessons = useCallback(async () => {
        if (!token) {
            setError("Không tìm thấy token xác thực. Vui lòng đăng nhập lại.");
            setLoading(false);
            return;
        }
        setLoading(true);
        setError('');
        try {
            // FIX: Truyền token vào service
            const data = await lessonService.getLessons(token);
            setLessons(Array.isArray(data) ? data : []);
        } catch (err) {
            setError("Không thể tải danh sách bài học. Vui lòng kiểm tra lại token hoặc kết nối.");
            console.error(err);
        } finally {
            setLoading(false);
        }
    }, [token]);

    useEffect(() => {
        fetchLessons();
    }, [fetchLessons]);

    // --- Audio Logic ---
    useEffect(() => {
        const audio = audioRef.current;
        audio.preload = 'metadata';
        const handleLoadedMetadata = () => setDuration(audio.duration);
        const handleTimeUpdate = () => {
            if (!isSeeking && audio.duration) {
                setProgress((audio.currentTime / audio.duration) * 100);
            }
        };
        const handleEnded = () => { setIsPlaying(false); setProgress(0); };
        audio.addEventListener('loadedmetadata', handleLoadedMetadata);
        audio.addEventListener('timeupdate', handleTimeUpdate);
        audio.addEventListener('ended', handleEnded);
        
        return () => {
            audio.removeEventListener('loadedmetadata', handleLoadedMetadata);
            audio.removeEventListener('timeupdate', handleTimeUpdate);
            audio.removeEventListener('ended', handleEnded);
        };
    }, [isSeeking]);

    const handlePlayAudio = (lesson) => {
        if (!lesson.audioFileId) return;
        const audio = audioRef.current;

        if (currentPlayingId === lesson.id) {
            if (isPlaying) { audio.pause(); } else { audio.play(); }
            setIsPlaying(!isPlaying);
            return;
        }

        audio.src = `${API_BASE_URL}/api/files/${lesson.audioFileId}`;
        audio.currentTime = 0;
        audio.play().catch(err => console.error("Lỗi phát audio:", err));
        setCurrentPlayingId(lesson.id);
        setIsPlaying(true);
    };
    
    // Seek handlers
    const handleSeekStart = () => setIsSeeking(true);
    const handleSeekChange = (e) => setProgress(Number(e.target.value));
    const handleSeekEnd = () => {
        if (audioRef.current?.duration) {
            audioRef.current.currentTime = (progress / 100) * audioRef.current.duration;
        }
        setIsSeeking(false);
    };

    // --- CRUD Handlers ---
    const handleOpenFormForCreate = () => { setEditingLesson(null); setOpenForm(true); };
    const handleOpenFormForEdit = (lesson) => { setEditingLesson(lesson); setOpenForm(true); };
    const handleCloseForm = () => { setOpenForm(false); setEditingLesson(null); };

    const handleSubmitForm = async (lessonData) => {
        try {
            setLoading(true);
            // FIX: Truyền token vào service
            if (editingLesson && editingLesson.id) {
                await lessonService.updateLesson(editingLesson.id, lessonData, token);
            } else {
                await lessonService.createLesson(lessonData, token);
            }
            handleCloseForm();
            await fetchLessons();
        } catch (err) {
            alert("Lưu bài học thất bại!");
            console.error(err);
            setLoading(false);
        }
    };

    const handleDeleteLesson = async (lessonId) => {
        if (!lessonId || !window.confirm("Bạn có chắc chắn muốn xóa?")) return;
        try {
            setLoading(true);
            // FIX: Truyền token vào service
            await lessonService.deleteLesson(lessonId, token);
            await fetchLessons();
        } catch {
            alert("Xóa bài học thất bại!");
            setLoading(false);
        }
    };
    
    const handleViewDetails = (lesson) => { setDetailsLessonId(lesson.id); setOpenDetails(true); };

    return (
        <Container sx={{ mt: 4, mb: 4 }}>
            <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
                <Typography variant="h4" fontWeight="bold">Quản lý Bài học</Typography>
                <Button variant="contained" color="primary" onClick={handleOpenFormForCreate} disabled={loading}>
                    Thêm bài học mới
                </Button>
            </Box>

            {loading && <Box display="flex" justifyContent="center" mt={5}><CircularProgress /></Box>}
            {error && !loading && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

            {!loading && !error && (
                <TableContainer component={Paper} elevation={3}>
                    <Table>
                        <TableHead>
                            <TableRow sx={{ backgroundColor: '#f0f0f0' }}>
                                <TableCell sx={{ fontWeight: 'bold' }}>Tiêu đề</TableCell>
                                <TableCell sx={{ fontWeight: 'bold' }}>Loại kỹ năng</TableCell>
                                <TableCell sx={{ fontWeight: 'bold' }}>Ngày tạo</TableCell>
                                <TableCell align="right" sx={{ fontWeight: 'bold' }}>Hành động</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {lessons.length === 0 ? (
                                <TableRow><TableCell colSpan={4} align="center">Chưa có bài học nào.</TableCell></TableRow>
                            ) : lessons.map(lesson => (
                                <TableRow key={lesson.id} hover>
                                    <TableCell>{lesson.title}</TableCell>
                                    <TableCell>{lesson.skillType}</TableCell>
                                    <TableCell>{lesson.createdAt ? new Date(lesson.createdAt).toLocaleDateString('vi-VN') : 'N/A'}</TableCell>
                                    <TableCell align="right">
                                        {lesson.audioFileId && (
                                            <Tooltip title="Phát Audio">
                                                <span>
                                                    <IconButton size="small" color="success" sx={{ mr: 0.5 }} onClick={() => handlePlayAudio(lesson)}>
                                                        {currentPlayingId === lesson.id && isPlaying ? <PauseIcon /> : <PlayArrowIcon />}
                                                    </IconButton>
                                                </span>
                                            </Tooltip>
                                        )}
                                        <Tooltip title="Xem chi tiết">
                                            <IconButton size="small" color="info" sx={{ mr: 0.5 }} onClick={() => handleViewDetails(lesson)}>
                                                <VisibilityIcon />
                                            </IconButton>
                                        </Tooltip>
                                        <Tooltip title="Chỉnh sửa">
                                            <IconButton size="small" color="primary" sx={{ mr: 0.5 }} onClick={() => handleOpenFormForEdit(lesson)}>
                                                <EditIcon />
                                            </IconButton>
                                        </Tooltip>
                                        <Tooltip title="Xóa">
                                            <IconButton size="small" color="error" onClick={() => handleDeleteLesson(lesson.id)}>
                                                <DeleteIcon />
                                            </IconButton>
                                        </Tooltip>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
            )}

            {/* Mini Player */}
            {currentPlayingId && (
                <Box sx={{
                    position: 'fixed', bottom: 20, right: 20, width: 360,
                    backgroundColor: '#fff', border: '1px solid #ccc', borderRadius: 2,
                    padding: '12px 20px', boxShadow: 3, zIndex: 9999
                }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1 }}>
                        <Typography variant="body2" sx={{ fontWeight: 'bold', textAlign: 'center', flexGrow: 1 }}>
                            🎧 {lessons.find(l => l.id === currentPlayingId)?.title}
                        </Typography>
                        <IconButton size="small" onClick={() => {
                            audioRef.current.pause();
                            setCurrentPlayingId(null);
                        }}>
                            <CloseIcon />
                        </IconButton>
                    </Box>
                    <Box sx={{ display: 'flex', alignItems: 'center' }}>
                        <Typography variant="caption" sx={{ mr: 1 }}>
                            {formatTime(audioRef.current?.currentTime)}
                        </Typography>
                        <input
                            type="range"
                            min="0" max="100"
                            value={progress}
                            onChange={handleSeekChange}
                            onPointerDown={handleSeekStart}
                            onPointerUp={handleSeekEnd}
                            style={{ flexGrow: 1, cursor: 'pointer', accentColor: '#1976d2' }}
                        />
                        <Typography variant="caption" sx={{ ml: 1 }}>
                            {formatTime(duration)}
                        </Typography>
                    </Box>
                </Box>
            )}

            {openForm && <LessonForm open={openForm} onClose={handleCloseForm} onSubmit={handleSubmitForm} lessonData={editingLesson} />}
            {openDetails && <LessonDetailsDialog open={openDetails} onClose={() => { setOpenDetails(false); setDetailsLessonId(null) }} lessonId={detailsLessonId} />}
        </Container>
    );
}

export default LessonsPage;
