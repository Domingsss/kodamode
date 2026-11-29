// Controller responsável pelos fluxos de cadastro, login e consulta do usuário autenticado.
using Kodora.Api.Models.Services;
using Kodora.Api.Views;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace Kodora.Api.Controllers;

[ApiController]
[Route("api/[controller]")]
public class AuthController : ControllerBase
{
    private readonly AuthService _authService;

    public AuthController(AuthService authService)
    {
        _authService = authService;
    }

    [HttpPost("register")]
    [ProducesResponseType(typeof(AuthResponse), StatusCodes.Status201Created)]
    [ProducesResponseType(typeof(ApiErrorResponse), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ApiErrorResponse), StatusCodes.Status409Conflict)]
    public async Task<IActionResult> Register(
        [FromBody] RegisterRequest request,
        CancellationToken cancellationToken)
    {
        var result = await _authService.RegisterAsync(request, cancellationToken);
        if (!result.IsSuccess || result.Data is null)
        {
            return StatusCode(
                result.StatusCode,
                new ApiErrorResponse(result.ErrorMessage ?? "Não foi possível cadastrar.", result.StatusCode));
        }

        return CreatedAtAction(nameof(GetCurrentUser), result.Data);
    }

    [HttpPost("login")]
    [ProducesResponseType(typeof(AuthResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ApiErrorResponse), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ApiErrorResponse), StatusCodes.Status401Unauthorized)]
    public async Task<IActionResult> Login(
        [FromBody] LoginRequest request,
        CancellationToken cancellationToken)
    {
        var result = await _authService.LoginAsync(request, cancellationToken);
        if (!result.IsSuccess || result.Data is null)
        {
            return StatusCode(
                result.StatusCode,
                new ApiErrorResponse(result.ErrorMessage ?? "Falha ao autenticar.", result.StatusCode));
        }

        return Ok(result.Data);
    }

    [Authorize]
    [HttpGet("me")]
    [ProducesResponseType(typeof(UserProfileResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(StatusCodes.Status401Unauthorized)]
    public async Task<IActionResult> GetCurrentUser(CancellationToken cancellationToken)
    {
        if (!User.TryGetUserId(out var userId))
        {
            return Unauthorized(new ApiErrorResponse("Token inválido.", StatusCodes.Status401Unauthorized));
        }

        var result = await _authService.GetByIdAsync(userId, cancellationToken);
        if (!result.IsSuccess || result.Data is null)
        {
            return StatusCode(
                result.StatusCode,
                new ApiErrorResponse(result.ErrorMessage ?? "Usuário não encontrado.", result.StatusCode));
        }

        return Ok(result.Data);
    }
}
