// File: DTOs/QuickQuizDataDto.cs
using System.Collections.Generic;using System.ComponentModel.DataAnnotations;

namespace ELAPI.DTOs
{
    public class QuickQuizDataDto
    {
        [Required]
        public string QuizType { get; set; } = "MULTIPLE_CHOICE";

        [Required]
        public string QuestionText { get; set; } = null!;

        public List<string>? Options { get; set; }

        [Required]
        public string CorrectAnswer { get; set; } = null!;

        // --- THÊM 2 DÒNG NÀY ---
        public string? ImageId { get; set; }
        public string? AudioId { get; set; }
    }
}