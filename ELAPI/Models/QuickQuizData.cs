// File: Models/QuickQuizData.cs
using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;
using System.Collections.Generic;

namespace ELAPI.Models
{
    [BsonIgnoreExtraElements]
    public class QuickQuizData
    {
        [BsonElement("quizType")]
        public string QuizType { get; set; } = "MULTIPLE_CHOICE";

        [BsonElement("questionText")]
        public string QuestionText { get; set; } = null!;

        [BsonElement("options")]
        [BsonIgnoreIfNull]
        public List<string>? Options { get; set; }

        [BsonElement("correctAnswer")]
        public string CorrectAnswer { get; set; } = null!;

        // --- PHẦN BỔ SUNG ĐỂ SỬA LỖI ---
        
        [BsonElement("imageId")]
        [BsonIgnoreIfNull]
        [BsonRepresentation(BsonType.ObjectId)] 
        public string? ImageId { get; set; }

        [BsonElement("audioId")]
        [BsonIgnoreIfNull]
        [BsonRepresentation(BsonType.ObjectId)]
        public string? AudioId { get; set; }
    }
}