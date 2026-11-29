// Endpoint de healthcheck para monitoramento de disponibilidade da API.
using Microsoft.AspNetCore.Mvc;

namespace Kodora.Api.Controllers;

[ApiController]
[Route("api/[controller]")]
public class HealthController : ControllerBase
{
    [HttpGet]
    public IActionResult GetHealth() =>
        Ok(new
        {
            status = "ok",
            service = "kodora-api",
            utcNow = DateTimeOffset.UtcNow
        });
}
