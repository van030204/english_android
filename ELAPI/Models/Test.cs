using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;

namespace ELAPI.Models;

public class Test{
    [BsonId]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? Id { get; set; }

    [BsonElement("title")]
    public string Title { get; set; } = string.Empty;

    [BsonElement("description")]
    public string Description { get; set; } = string.Empty;

    [BsonElement("createdAt")]
    public DateTime CreatedAt { get; set; } = DateTime.UtcNow;

    [BsonElement("questions")]
    public List<Question> Questions { get; set; } = new List<Question>();
}

public class Question
{
    [BsonId]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? Id { get; set; }

    [BsonElement("questionText")]
    public string QuestionText { get; set; } = string.Empty;

    // --- CẬP NHẬT MỚI: Thêm AudioId và giữ ImageId ---
    [BsonElement("imageId")]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? ImageId { get; set; }

    [BsonElement("audioId")]
    [BsonRepresentation(BsonType.ObjectId)]
    public string? AudioId { get; set; }
    // -----------------------------------------------

    [BsonElement("options")]
    public List<string> Options { get; set; } = new List<string>();

    [BsonElement("correctAnswer")]
    public string CorrectAnswer { get; set; } = string.Empty;

    [BsonElement("type")]
    public string Type { get; set; } = "mcq"; 


}