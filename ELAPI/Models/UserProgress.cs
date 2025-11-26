using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;

namespace ELAPI.Models;

public class UserProgress
{
    [BsonId]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? Id { get; set; } // Tương đương ProgressId [cite: 33]

    [BsonElement("userId")]
    [BsonRepresentation(BsonType.ObjectId)]
    public string UserId { get; set; } = string.Empty; // Khóa ngoại tới Users [cite: 34]

    [BsonElement("lessonId")]
    [BsonRepresentation(BsonType.ObjectId)]
    public string LessonId { get; set; } = string.Empty; // Bài học đã hoàn thành [cite: 35]

    [BsonElement("completedAt")]
    public DateTime CompletedAt { get; set; } = DateTime.UtcNow; // Ngày hoàn thành [cite: 36]
    
    // Ghi chú: Thuộc tính CurrentLevel nên nằm trong model User để thể hiện cấp độ tổng thể của người dùng [cite: 37]
}