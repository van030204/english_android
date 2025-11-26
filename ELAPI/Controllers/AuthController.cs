using ELAPI.Dtos;
using ELAPI.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using System.Security.Claims;

namespace ELAPI.Controllers;

[Route("api/[controller]")]
[ApiController]
public class AuthController : ControllerBase
{
    private readonly IAuthService _authService;

    public AuthController(IAuthService authService)
    {
        _authService = authService;
    }

    [HttpPost("register")]
    public async Task<IActionResult> Register([FromBody] RegisterDto dto)
    {
        var user = await _authService.RegisterAsync(dto);
        if (user == null) return BadRequest(new { message = "Email already exists" });
        return Ok(new { message = "User registered successfully" });
    }

    [HttpPost("login")]
    public async Task<IActionResult> Login([FromBody] LoginDto dto)
    {
        var token = await _authService.LoginAsync(dto);
        if (token == null) return Unauthorized(new { message = "Invalid email or password" });
        return Ok(new { token });
    }

    // --- ENDPOINT MỚI: ĐỔI MẬT KHẨU ---
    // URL: POST /api/auth/change-password
    [HttpPost("change-password")]
    [Authorize] // Yêu cầu phải có Token (Header Authorization: Bearer ...)
    public async Task<IActionResult> ChangePassword([FromBody] ChangePasswordDto dto)
    {
        // Lấy UserId từ Token
        var userId = User.FindFirst(ClaimTypes.NameIdentifier)?.Value;
        if (string.IsNullOrEmpty(userId))
        {
            return Unauthorized(new { message = "User ID not found in token" });
        }

        var result = await _authService.ChangePasswordAsync(userId, dto.OldPassword, dto.NewPassword);

        if (result)
        {
            return Ok(new { message = "Đổi mật khẩu thành công" });
        }

        return BadRequest(new { message = "Mật khẩu cũ không chính xác hoặc lỗi cập nhật" });
    }
}