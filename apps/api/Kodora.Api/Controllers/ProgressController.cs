// Controller responsável por consultar o progresso consolidado e registrar conclusões de lições.
using Kodora.Api.Models.Services;
using Kodora.Api.Views;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace Kodora.Api.Controllers;

[ApiController]
[Authorize]
[Route("api/[controller]")]
public class ProgressController : ControllerBase
{
    private readonly ProgressService _progressService;

    public ProgressController(ProgressService progressService)
    {
        _progressService = progressService;
    }

    [HttpGet]
    [ProducesResponseType(typeof(UserProgressResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(StatusCodes.Status401Unauthorized)]
    public async Task<IActionResult> GetProgress(CancellationToken cancellationToken)
    {
        if (!User.TryGetUserId(out var userId))
        {
            return Unauthorized(new ApiErrorResponse("Token inválido.", StatusCodes.Status401Unauthorized));
        }

        var result = await _progressService.GetProgressAsync(userId, cancellationToken);
        if (!result.IsSuccess || result.Data is null)
        {
            return StatusCode(
                result.StatusCode,
                new ApiErrorResponse(result.ErrorMessage ?? "Erro ao buscar progresso.", result.StatusCode));
        }

        return Ok(result.Data);
    }

    [HttpPost("lessons/{lessonId}/complete")]
    [ProducesResponseType(typeof(CompleteLessonResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ApiErrorResponse), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status401Unauthorized)]
    public async Task<IActionResult> CompleteLesson(
        [FromRoute] string lessonId,
        [FromBody] CompleteLessonRequest request,
        CancellationToken cancellationToken)
    {
        if (!User.TryGetUserId(out var userId))
        {
            return Unauthorized(new ApiErrorResponse("Token inválido.", StatusCodes.Status401Unauthorized));
        }

        var result = await _progressService.CompleteLessonAsync(userId, lessonId, request, cancellationToken);
        if (!result.IsSuccess || result.Data is null)
        {
            return StatusCode(
                result.StatusCode,
                new ApiErrorResponse(result.ErrorMessage ?? "Erro ao concluir lição.", result.StatusCode));
        }

        return Ok(result.Data);
    }
}
