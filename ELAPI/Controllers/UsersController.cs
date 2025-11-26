// ELAPI/Controllers/UsersController.cs
using ELAPI.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MongoDB.Driver;

namespace ELAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize(Roles = "Admin")] // Chỉ Admin mới được truy cập controller này
public class UsersController : ControllerBase
{
    private readonly IMongoCollection<User> _usersCollection;

    public UsersController(IMongoDatabase database)
    {
        _usersCollection = database.GetCollection<User>("users");
    }

    // GET: api/users
    [HttpGet]
    public async Task<ActionResult<List<User>>> GetAllUsers()
    {
        // Lấy tất cả user nhưng không bao gồm trường PasswordHash để bảo mật
        var users = await _usersCollection.Find(_ => true)
                                          .Project<User>(Builders<User>.Projection.Exclude(u => u.PasswordHash))
                                          .ToListAsync();
        return Ok(users);
    }
}