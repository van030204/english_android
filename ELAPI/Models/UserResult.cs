using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;

namespace ELAPI.Models;

public class UserResult
{
    [BsonId]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? Id { get; set; } // Tương đương UserResultId [cite: 61]

    [BsonElement("userId")]
    [BsonRepresentation(BsonType.ObjectId)]
    public string UserId { get; set; } = string.Empty; // Khóa ngoại tới bảng Users [cite: 62]

    [BsonElement("testId")]
    [BsonRepresentation(BsonType.ObjectId)]
    public string TestId { get; set; } = string.Empty; // Khóa ngoại tới bảng Tests [cite: 63]

    [BsonElement("score")]
    public double Score { get; set; } // Điểm số [cite: 64]

    [BsonElement("takenAt")]
    public DateTime TakenAt { get; set; } = DateTime.UtcNow; // Thời gian nộp bài [cite: 65]

    // Thay vì lưu JSON, ta tạo một đối tượng để lưu câu trả lời của người dùng [cite: 66]
    [BsonElement("answers")]
    public List<UserAnswer> Answers { get; set; } = new List<UserAnswer>();
}

public class UserAnswer
{
    [BsonRepresentation(BsonType.ObjectId)]
    public string QuestionId { get; set; } = string.Empty;
    
    public string SelectedAnswer { get; set; } = string.Empty;
}