// File: Models/LessonPart.cs
using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;

namespace ELAPI.Models
{
    [BsonIgnoreExtraElements]
    public class LessonPart
    {
        [BsonElement("type")]
        public string Type { get; set; } = null!;

        [BsonElement("textContent")]
        [BsonIgnoreIfNull]
        public string? TextContent { get; set; }

        [BsonElement("imageId")]
        [BsonIgnoreIfNull]
        [BsonRepresentation(BsonType.ObjectId)]
        public string? ImageId { get; set; }

        [BsonElement("audioId")]
        [BsonIgnoreIfNull]
        [BsonRepresentation(BsonType.ObjectId)]
        public string? AudioId { get; set; }

        // SỬA ĐỔI: Nhúng trực tiếp dữ liệu quiz vào đây
        [BsonElement("quickQuiz")]
        [BsonIgnoreIfNull]
        public QuickQuizData? QuickQuiz { get; set; }

        [BsonElement("finalTestId")]
        [BsonIgnoreIfNull]
        [BsonRepresentation(BsonType.ObjectId)]
        public string? FinalTestId { get; set; }
    }
}