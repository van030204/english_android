// File: DTOs/LessonPartDto.cs
// PHIÊN BẢN ĐÃ CẬP NHẬT
using System.ComponentModel.DataAnnotations;

namespace ELAPI.DTOs
{
    public class LessonPartDto
    {
        [Required]        public string Type { get; set; } = null!;

        public string? TextContent { get; set; }
        
        public string? ImageId { get; set; }
        
        public string? AudioId { get; set; }

        // << THÊM: Thuộc tính để nhận dữ liệu Quiz từ Frontend >>
        public QuickQuizDataDto? QuickQuiz { get; set; }

        public string? FinalTestId { get; set; }
    }
}