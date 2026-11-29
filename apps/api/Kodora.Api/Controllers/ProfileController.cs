// Controller responsável por atualizar as preferências do plano de estudos do usuário autenticado.
using Kodora.Api.Models.Services;
using Kodora.Api.Views;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace Kodora.Api.Controllers;

[ApiController]
[Authorize]
[Route("api/[controller]")]
public class ProfileController : ControllerBase
{
    private readonly AuthService _authService;

    public ProfileController(AuthService authService)
    {
        _authService = authService;
    }

    [HttpPatch("preferences")]
    [ProducesResponseType(typeof(UserProfileResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ApiErrorResponse), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(StatusCodes.Status401Unauthorized)]
    public async Task<IActionResult> UpdatePreferences(
        [FromBody] UpdatePreferencesRequest request,
        CancellationToken cancellationToken)
    {
        if (!User.TryGetUserId(out var userId))
        {
            return Unauthorized(new ApiErrorResponse("Token inválido.", StatusCodes.Status401Unauthorized));
        }

        var result = await _authService.UpdatePreferencesAsync(userId, request, cancellationToken);
        if (!result.IsSuccess || result.Data is null)
        {
            return StatusCode(
                result.StatusCode,
                new ApiErrorResponse(result.ErrorMessage ?? "Erro ao atualizar preferências.", result.StatusCode));
        }

        return Ok(result.Data);
    }
}
