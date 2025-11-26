using System.ComponentModel.DataAnnotations;

namespace ELAPI.Dtos // <-- Chú ý Namespace phải đúng là ELAPI.Dtos
{
    public class LoginDto
    {
        [Required, EmailAddress]
        public string Email { get; set; } = string.Empty;
        [Required]        public string Password { get; set; } = string.Empty;
    }

    public class RegisterDto
    {
        [Required]
        public string FullName { get; set; } = string.Empty;
        [Required, EmailAddress]
        public string Email { get; set; } = string.Empty;
        [Required, MinLength(6)]
        public string Password { get; set; } = string.Empty;
    }

    // --- ĐÂY LÀ CLASS BẠN ĐANG THIẾU HOẶC VIẾT SAI CHỖ ---
    public class ChangePasswordDto
    {
        public string OldPassword { get; set; }
        public string NewPassword { get; set; }
    }
}