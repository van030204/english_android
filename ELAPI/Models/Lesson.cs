// File: Models/Lesson.cs
using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;
using System.Collections.Generic;

namespace ELAPI.Models
{
    [BsonIgnoreExtraElements]
    public class Lesson
    {
        private List<LessonPart> _parts = new List<LessonPart>();

        [BsonId]
        [BsonRepresentation(BsonType.ObjectId)]
        public string Id { get; set; } = null!;

        [BsonElement("title")]
        public string Title { get; set; } = null!;

        // XÓA BỎ: imageId, skillType, audioFileId ở cấp độ bài học

        [BsonElement("parts")]
        public List<LessonPart> Parts
        {
            get { return _parts; }
            set { _parts = value ?? new List<LessonPart>(); }
        }

        [BsonElement("createdAt")]
        [BsonDateTimeOptions(Kind = System.DateTimeKind.Utc)]
        public System.DateTime CreatedAt { get; set; } = System.DateTime.UtcNow;
    }
}