using System.Security.Claims;
using ELAPI.Dtos;
using ELAPI.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MongoDB.Driver;

namespace ELAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class ResultsController : ControllerBase
{
    private readonly IMongoCollection<UserResult> _resultsCollection;
    private readonly IMongoCollection<Test> _testsCollection;

    public ResultsController(IMongoDatabase database)
    {
        _resultsCollection = database.GetCollection<UserResult>("results");
        _testsCollection = database.GetCollection<Test>("tests");
    }

    [HttpPost("submit")]
    public async Task<IActionResult> SubmitTest([FromBody] SubmitTestDto submissionDto)
    {
        var userId = User.FindFirstValue(ClaimTypes.NameIdentifier);
        if (userId == null) return Unauthorized();

        var test = await _testsCollection.Find(t => t.Id == submissionDto.TestId).FirstOrDefaultAsync();
        if (test == null) return NotFound("Bài test không tồn tại.");

        double correctAnswers = 0;
        if (submissionDto.Answers != null)
        {
            foreach (var userAnswer in submissionDto.Answers)
            {
                var question = test.Questions.FirstOrDefault(q => q.Id == userAnswer.QuestionId);
                if (question != null && userAnswer.SelectedAnswer != null &&
                    question.CorrectAnswer.Trim().Equals(userAnswer.SelectedAnswer.Trim(), StringComparison.OrdinalIgnoreCase))
                {
                    correctAnswers++;
                }
            }
        }
        
        var newScore = test.Questions.Any() ? Math.Round((correctAnswers / test.Questions.Count) * 100, 2) : 0.0;
        
        var existingResult = await _resultsCollection
            .Find(r => r.UserId == userId && r.TestId == submissionDto.TestId)
            .FirstOrDefaultAsync();
        
        // FIX: Xử lý null cho submissionDto.Answers để hết cảnh báo
        var answersToSave = submissionDto.Answers ?? new List<UserAnswer>();

        if (existingResult != null)
        {
            if (newScore > existingResult.Score)
            {
                var update = Builders<UserResult>.Update
                    .Set(r => r.Score, newScore)
                    .Set(r => r.Answers, answersToSave) 
                    .Set(r => r.TakenAt, DateTime.UtcNow);
                await _resultsCollection.UpdateOneAsync(r => r.Id == existingResult.Id, update);
            }
            
            var currentAttemptResult = new UserResult
            {
                Id = existingResult.Id,
                UserId = existingResult.UserId,
                TestId = existingResult.TestId,
                Answers = answersToSave,
                Score = newScore, 
                TakenAt = DateTime.UtcNow
            };
            return Ok(currentAttemptResult);
        }
        else
        {
            var newResult = new UserResult
            {
                UserId = userId,
                TestId = submissionDto.TestId,
                Answers = answersToSave,
                Score = newScore,
                TakenAt = DateTime.UtcNow
            };
            await _resultsCollection.InsertOneAsync(newResult);
            return Ok(newResult);
        }
    }

    [HttpGet("my-results")]
    public async Task<ActionResult<List<UserResult>>> GetMyResults()
    {
        var userId = User.FindFirstValue(ClaimTypes.NameIdentifier);
        if (userId == null) return Unauthorized();
        
        var results = await _resultsCollection.Find(r => r.UserId == userId).ToListAsync();
        return Ok(results);
    }
    
    [HttpGet("user/{userId}")]
    [Authorize(Roles="Admin")]
    public async Task<ActionResult<List<UserResult>>> GetResultsForUser(string userId)
    {
         var results = await _resultsCollection.Find(r => r.UserId == userId).ToListAsync();
        return Ok(results);
    }
}