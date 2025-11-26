using ELAPI.Dtos;
using ELAPI.Models;

namespace ELAPI.Services;

public interface IAuthService
{
    Task<User?> RegisterAsync(RegisterDto registerDto);
    Task<string?> LoginAsync(LoginDto loginDto);
    
    // --- THÊM DÒNG NÀY ---
    Task<bool> ChangePasswordAsync(string userId, string oldPassword, string newPassword);
}