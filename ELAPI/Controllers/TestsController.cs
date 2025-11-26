using ELAPI.Dtos;
using ELAPI.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MongoDB.Bson; // Đảm bảo đã import
using MongoDB.Driver;

namespace ELAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class TestsController : ControllerBase
{
    private readonly IMongoCollection<Test> _testsCollection;

    public TestsController(IMongoDatabase database)
    {
        _testsCollection = database.GetCollection<Test>("tests");
    }

    [HttpGet]
    public async Task<ActionResult<List<Test>>> GetAllTests()
    {
        return await _testsCollection.Find(_ => true).ToListAsync();
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<Test>> GetTestById(string id)
    {
        var test = await _testsCollection.Find(t => t.Id == id).FirstOrDefaultAsync();
        if (test == null)
        {
            return NotFound("Không tìm thấy bài test.");
        }
        return Ok(test);
    }

    [HttpPost]
    [Authorize(Roles = "Admin")]
    public async Task<IActionResult> CreateTest([FromBody] CreateTestDto createTestDto)
    {
        // FIX: Tự tạo ID cho mỗi câu hỏi trước khi lưu
        foreach (var question in createTestDto.Questions)
        {
            if (string.IsNullOrEmpty(question.Id))
            {
                question.Id = ObjectId.GenerateNewId().ToString();
            }
        }
        // ----------------------------------------------------

        var newTest = new Test
        {
            Title = createTestDto.Title,
            Description = createTestDto.Description,
            Questions = createTestDto.Questions, // Bây giờ các câu hỏi đã có ID
            CreatedAt = DateTime.UtcNow
        };

        await _testsCollection.InsertOneAsync(newTest);
        return CreatedAtAction(nameof(GetTestById), new { id = newTest.Id }, newTest);
    }

   [HttpPut("{id}")]
[Authorize(Roles = "Admin")]
public async Task<IActionResult> UpdateTest(string id, [FromBody] Test updatedTest)
{
    // --- LOGIC FIX: Tự động tạo ID cho câu hỏi nếu bị thiếu ---
    if (updatedTest.Questions != null)
    {
        foreach (var question in updatedTest.Questions)
        {
            if (string.IsNullOrEmpty(question.Id))
            {
                question.Id = ObjectId.GenerateNewId().ToString();
            }
        }
    }
    // ---------------------------------------------------------

    // Đảm bảo ID của bài test không bị thay đổi (an toàn dữ liệu)
    updatedTest.Id = id; 

    var result = await _testsCollection.ReplaceOneAsync(t => t.Id == id, updatedTest);
    
    if (result.MatchedCount == 0)
    {
        return NotFound("Không tìm thấy bài test để cập nhật.");
    }
    return NoContent();
}


    [HttpDelete("{id}")]
    [Authorize(Roles = "Admin")]
    public async Task<IActionResult> DeleteTest(string id)
    {
        var result = await _testsCollection.DeleteOneAsync(t => t.Id == id);
        if (result.DeletedCount == 0)
        {
            return NotFound("Không tìm thấy bài test để xóa.");
        }
        return NoContent();
    }
}