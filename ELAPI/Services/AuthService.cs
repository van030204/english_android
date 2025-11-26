using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using ELAPI.Dtos;
using ELAPI.Models;
using Microsoft.IdentityModel.Tokens;
using MongoDB.Driver;

namespace ELAPI.Services;

public class AuthService : IAuthService
{
    private readonly IMongoCollection<User> _usersCollection;
    private readonly IConfiguration _configuration;

    public AuthService(IMongoDatabase database, IConfiguration configuration)
    {
        _usersCollection = database.GetCollection<User>("users");
        _configuration = configuration;
    }

    public async Task<User?> RegisterAsync(RegisterDto registerDto)
    {
        var existingUser = await _usersCollection.Find(u => u.Email == registerDto.Email).FirstOrDefaultAsync();
        if (existingUser != null)
        {
            return null; // Email đã tồn tại
        }

        var passwordHash = BCrypt.Net.BCrypt.HashPassword(registerDto.Password);
        var newUser = new User
        {
            Email = registerDto.Email,
            FullName = registerDto.FullName,
            PasswordHash = passwordHash,
            Role = "User",
            // Khởi tạo các giá trị mặc định nếu cần
            // Level = 1, 
            // AverageStars = 0
        };

        await _usersCollection.InsertOneAsync(newUser);
        return newUser;
    }

    public async Task<string?> LoginAsync(LoginDto loginDto)
    {
        var user = await _usersCollection.Find(u => u.Email == loginDto.Email).FirstOrDefaultAsync();
        if (user == null || !BCrypt.Net.BCrypt.Verify(loginDto.Password, user.PasswordHash))
        {
            return null; // Đăng nhập thất bại
        }

        return GenerateJwtToken(user);
    }

    // --- HÀM MỚI: ĐỔI MẬT KHẨU ---
    public async Task<bool> ChangePasswordAsync(string userId, string oldPassword, string newPassword)
    {
        // 1. Tìm user theo ID
        var user = await _usersCollection.Find(u => u.Id == userId).FirstOrDefaultAsync();
        if (user == null)
        {
            return false; // User không tồn tại
        }

        // 2. Kiểm tra mật khẩu cũ (So sánh hash)
        if (!BCrypt.Net.BCrypt.Verify(oldPassword, user.PasswordHash))
        {
            return false; // Mật khẩu cũ không đúng
        }

        // 3. Hash mật khẩu mới
        var newPasswordHash = BCrypt.Net.BCrypt.HashPassword(newPassword);

        // 4. Cập nhật vào Database
        var update = Builders<User>.Update.Set(u => u.PasswordHash, newPasswordHash);
        var result = await _usersCollection.UpdateOneAsync(u => u.Id == userId, update);

        return result.ModifiedCount > 0;
    }

    private string GenerateJwtToken(User user)
    {
        var jwtSettings = _configuration.GetSection("JwtSettings");
        var secretKey = jwtSettings["Secret"];
        var tokenHandler = new JwtSecurityTokenHandler();
        var key = Encoding.ASCII.GetBytes(secretKey!);
        var claims = new List<Claim>
        {
            new Claim(ClaimTypes.NameIdentifier, user.Id!),
            new Claim(ClaimTypes.Email, user.Email),
            new Claim(ClaimTypes.Role, user.Role)
        };
        var tokenDescriptor = new SecurityTokenDescriptor
        {
            Subject = new ClaimsIdentity(claims),
            Expires = DateTime.UtcNow.AddDays(7),
            Issuer = jwtSettings["Issuer"],
            Audience = jwtSettings["Audience"],
            SigningCredentials = new SigningCredentials(new SymmetricSecurityKey(key), SecurityAlgorithms.HmacSha256Signature)
        };
        var token = tokenHandler.CreateToken(tokenDescriptor);
        return tokenHandler.WriteToken(token);
    }
}