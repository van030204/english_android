// File: DTOs/LessonDto.cs
// PHIÊN BẢN ĐÃ ĐƠN GIẢN HÓA
using System.Collections.Generic;
using System.ComponentModel.DataAnnotations;

namespace ELAPI.DTOs
{
    public class LessonDto{
        [Required]
        public string Title { get; set; } = null!;

        // Xóa bỏ SkillType, ImageId...
        
        public List<LessonPartDto> Parts { get; set; } = new List<LessonPartDto>();
    }
}
