// File: /Controllers/LessonsController.cs
// PHIÊN BẢN SỬA LỖI BUILD HOÀN CHỈNH
using ELAPI.DTOs;
using ELAPI.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MongoDB.Bson;
using MongoDB.Driver;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace ELAPI.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class LessonsController : ControllerBase
    {
        private readonly IMongoCollection<Lesson> _lessonsCollection;

        public LessonsController(IMongoDatabase database)
        {
            _lessonsCollection = database.GetCollection<Lesson>("lessons");
        }

        // GET: api/lessons (Giữ nguyên)
        [HttpGet]
        public async Task<ActionResult<List<Lesson>>> GetAll()
        {
            return await _lessonsCollection.Find(_ => true)
                                         .SortBy(l => l.CreatedAt)
                                         .ToListAsync();
        }

        // GET: api/lessons/{id} (Giữ nguyên)
        [HttpGet("{id}")]
        public async Task<ActionResult<Lesson>> GetById(string id)
        {
            if (!ObjectId.TryParse(id, out _))
            {
                return BadRequest("ID không hợp lệ.");
            }
            var lesson = await _lessonsCollection.Find(l => l.Id == id).FirstOrDefaultAsync();
            if (lesson == null)
            {
                return NotFound("Không tìm thấy bài học.");
            }
            return Ok(lesson);
        }

        // POST: api/lessons
        [HttpPost]
        [Authorize(Roles = "Admin")]
        public async Task<IActionResult> Create([FromBody] LessonDto lessonDto)
        {
            var newLesson = new Lesson
            {
                Title = lessonDto.Title, // Chỉ còn Title
                Parts = lessonDto.Parts.Select(p => new LessonPart
                {
                    Type = p.Type,
                    TextContent = p.TextContent,
                    ImageId = p.ImageId,
                    AudioId = p.AudioId,
                    FinalTestId = p.FinalTestId,
                    // << SỬA LỖI BUILD: Map đối tượng QuickQuiz từ DTO >>
                    QuickQuiz = p.QuickQuiz != null ? new QuickQuizData
                    {
                        QuizType = p.QuickQuiz.QuizType,
                        QuestionText = p.QuickQuiz.QuestionText,
                        Options = p.QuickQuiz.Options,
                        CorrectAnswer = p.QuickQuiz.CorrectAnswer,

                        ImageId = p.QuickQuiz.ImageId, 
                        AudioId = p.QuickQuiz.AudioId
                    } : null
                }).ToList()
            };
            await _lessonsCollection.InsertOneAsync(newLesson);
            return CreatedAtAction(nameof(GetById), new { id = newLesson.Id }, newLesson);
        }

        // PUT: api/lessons/{id}
        [HttpPut("{id}")]
        [Authorize(Roles = "Admin")]
        public async Task<IActionResult> Update(string id, [FromBody] LessonDto updatedDto)
        {
            if (!ObjectId.TryParse(id, out _))
            {
                return BadRequest("ID không hợp lệ.");
            }
            var existing = await _lessonsCollection.Find(l => l.Id == id).FirstOrDefaultAsync();
            if (existing == null)
                return NotFound("Không tìm thấy bài học để cập nhật.");

            var updatedLesson = new Lesson
            {
                Id = existing.Id,
                CreatedAt = existing.CreatedAt,
                Title = updatedDto.Title, // Cập nhật Title
                Parts = updatedDto.Parts.Select(p => new LessonPart // Cập nhật Parts
                {
                    Type = p.Type,
                    TextContent = p.TextContent,
                    ImageId = p.ImageId,
                    AudioId = p.AudioId,
                    FinalTestId = p.FinalTestId,
                    // Trong cả hàm Create() và Update() của LessonsController.cs
                    QuickQuiz = p.QuickQuiz != null ? new QuickQuizData
                    {
                        QuizType = p.QuickQuiz.QuizType,
                        QuestionText = p.QuickQuiz.QuestionText,
                        Options = p.QuickQuiz.Options,
                        CorrectAnswer = p.QuickQuiz.CorrectAnswer,
                        // --- THÊM 2 DÒNG NÀY ---
                        ImageId = p.QuickQuiz.ImageId, 
                        AudioId = p.QuickQuiz.AudioId
                    } : null
                }).ToList()
            };

            await _lessonsCollection.ReplaceOneAsync(l => l.Id == id, updatedLesson);
            return NoContent();
        }

        // DELETE: api/lessons/{id} (Giữ nguyên)
        [HttpDelete("{id}")]
        [Authorize(Roles = "Admin")]
        public async Task<IActionResult> Delete(string id)
        {
            if (!ObjectId.TryParse(id, out _))
            {
                return BadRequest("ID không hợp lệ.");
            }
            var result = await _lessonsCollection.DeleteOneAsync(l => l.Id == id);
            if (result.DeletedCount == 0)
            {
                return NotFound("Không tìm thấy bài học để xóa.");
            }
            return NoContent();
        }
    }
}