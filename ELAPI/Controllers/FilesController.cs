using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MongoDB.Bson;
using MongoDB.Driver;
using MongoDB.Driver.GridFS;
using System.Threading.Tasks;
using Microsoft.AspNetCore.Http;

namespace ELAPI.Controllers
{[ApiController]
    [Route("api/files")]
    public class FilesController : ControllerBase
    {
        private readonly IGridFSBucket _gridFsBucket;

        public FilesController(IMongoDatabase database)
        {
            _gridFsBucket = new GridFSBucket(database);
        }

        [HttpPost("upload")]
        [Authorize(Roles = "Admin")]
        public async Task<IActionResult> Upload(IFormFile file)
        {
            if (file == null || file.Length == 0)
            {
                return BadRequest("Không có file nào được chọn.");
            }

            using var stream = file.OpenReadStream();
            var options = new GridFSUploadOptions
            {
                // Thêm cả contentType và filename vào metadata để sử dụng khi download
                Metadata = new BsonDocument
                {
                    { "contentType", file.ContentType },
                    { "originalFilename", file.FileName }
                }
            };

            // Sử dụng file.FileName làm tên file trong GridFS
            var fileId = await _gridFsBucket.UploadFromStreamAsync(file.FileName, stream, options);
            return Ok(new { FileId = fileId.ToString() });
        }

        [HttpGet("{id}")]
        [AllowAnonymous]
        public async Task<IActionResult> Download(string id)
        {
            // Kiểm tra và chuyển đổi chuỗi ID sang ObjectId
            if (!ObjectId.TryParse(id, out var objectId))
            {
                return BadRequest("ID file không hợp lệ.");
            }

            try
            {
                // --- FIX: Sửa lại cách truy vấn GridFS ---
                // Sử dụng FilterDefinitionBuilder để tạo bộ lọc theo trường "_id"
                var filter = Builders<GridFSFileInfo>.Filter.Eq("_id", objectId);
                var cursor = await _gridFsBucket.FindAsync(filter);
                var fileInfo = await cursor.FirstOrDefaultAsync();
                // ---------------------------------------------

                if (fileInfo == null)
                {
                    return NotFound("Không tìm thấy file.");
                }

                // Lấy contentType từ metadata, nếu không có thì dùng giá trị mặc định
                var contentType = fileInfo.Metadata.GetValue("contentType", "application/octet-stream").AsString;

                // Mở stream để download file
                var stream = await _gridFsBucket.OpenDownloadStreamAsync(objectId);

                // Trả về file stream, cho phép trình duyệt hiển thị nội dung (inline) thay vì tự động tải xuống
                // Điều này quan trọng để ảnh và âm thanh hiển thị trực tiếp trên app/web
                Response.Headers.Append("Content-Disposition", new System.Net.Mime.ContentDisposition { Inline = true, FileName = fileInfo.Filename }.ToString());
                
                return new FileStreamResult(stream, contentType);
            }
            catch (GridFSFileNotFoundException)
            {
                // Bắt ngoại lệ cụ thể nếu file không tồn tại trong GridFS
                return NotFound("Không tìm thấy file trong GridFS.");
            }
        }
    }
}
