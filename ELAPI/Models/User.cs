using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;

namespace ELAPI.Models;

public class User
{
    [BsonId]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? Id { get; set; } // Tương đương UserId (PK) [cite: 24]

    [BsonElement("email")]
    public string Email { get; set; } = string.Empty; // [cite: 25]

    [BsonElement("passwordHash")]
    public string PasswordHash { get; set; } = string.Empty; // [cite: 26]

    [BsonElement("role")]
    public string Role { get; set; } = "User"; // Giá trị có thể là "Admin" hoặc "User" [cite: 27]

    [BsonElement("fullName")]
    public string FullName { get; set; } = string.Empty; // Họ và tên [cite: 28]

    [BsonElement("avatarUrl")]
    public string? AvatarUrl { get; set; } // Ảnh đại diện, có thể là null [cite: 29]

    [BsonElement("level")]
    public int Level { get; set; } = 1; // Cấp độ người học, mặc định là 1 [cite: 31]

    [BsonElement("createdAt")]
    public DateTime CreatedAt { get; set; } = DateTime.UtcNow; // Ngày tạo tài khoản [cite: 30]

    
}