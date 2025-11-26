using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;

namespace ELAPI.Models;

public class PasswordResetToken
{
    [BsonId]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? Id { get; set; } // Khóa chính [cite: 69]

    [BsonElement("userId")]
    [BsonRepresentation(BsonType.ObjectId)]
    public string UserId { get; set; } = string.Empty; // Khóa ngoại tới Users.UserId [cite: 70]

    [BsonElement("token")]
    public string Token { get; set; } = string.Empty; // [cite: 71]

    [BsonElement("expiryDate")]
    public DateTime ExpiryDate { get; set; } // [cite: 72]
}