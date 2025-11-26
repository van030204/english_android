using ELAPI.Models; // Cần dùng đến model Question và UserAnswer

namespace ELAPI.Dtos;

public class CreateTestDto
{
    public string Title { get; set; } = string.Empty;
    public string Description { get; set; } = string.Empty;
    public List<Question> Questions { get; set; } = new List<Question>();
}

public class SubmitTestDto
{
    public string TestId { get; set; } = string.Empty;
    public List<UserAnswer> Answers { get; set; } = new List<UserAnswer>();
}