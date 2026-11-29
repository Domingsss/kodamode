// Regras de negócio para cadastro, login, hash seguro de senha e atualização de preferências do usuário.
using System.Text.RegularExpressions;
using Kodora.Api.Models.Data;
using Kodora.Api.Models.Entities;
using Kodora.Api.Views;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;

namespace Kodora.Api.Models.Services;

public partial class AuthService
{
    private readonly KodoraDbContext _db;
    private readonly IPasswordHasher<User> _passwordHasher;
    private readonly TokenService _tokenService;

    public AuthService(
        KodoraDbContext db,
        IPasswordHasher<User> passwordHasher,
        TokenService tokenService)
    {
        _db = db;
        _passwordHasher = passwordHasher;
        _tokenService = tokenService;
    }

    public async Task<ServiceResult<AuthResponse>> RegisterAsync(
        RegisterRequest request,
        CancellationToken cancellationToken = default)
    {
        var validationError = ValidateRegistration(request);
        if (validationError is not null)
        {
            return ServiceResult<AuthResponse>.Fail(validationError, 400);
        }

        var normalizedEmail = NormalizeEmail(request.Email);
        var emailExists = await _db.Users
            .AsNoTracking()
            .AnyAsync(u => u.Email == normalizedEmail, cancellationToken);

        if (emailExists)
        {
            return ServiceResult<AuthResponse>.Fail(
                "Já existe uma conta cadastrada com este e-mail.",
                409);
        }

        var now = DateTimeOffset.UtcNow;
        var user = new User
        {
            Name = request.Name.Trim(),
            Email = normalizedEmail,
            Age = request.Age,
            Occupation = request.Occupation,
            OccupationDetail = string.IsNullOrWhiteSpace(request.OccupationDetail)
                ? null
                : request.OccupationDetail.Trim(),
            DiscoverySource = request.DiscoverySource,
            TechArea = request.TechArea,
            TargetLanguage = request.TargetLanguage,
            LanguageLevel = request.LanguageLevel,
            LearningGoal = request.LearningGoal,
            DailyStudyMinutes = request.DailyStudyMinutes,
            TotalXp = 0,
            StreakDays = 0,
            CreatedAtUtc = now,
            UpdatedAtUtc = now
        };

        user.PasswordHash = _passwordHasher.HashPassword(user, request.Password);

        _db.Users.Add(user);
        await _db.SaveChangesAsync(cancellationToken);

        var (token, expiresAtUtc) = _tokenService.GenerateToken(user);
        return ServiceResult<AuthResponse>.Created(user.ToAuthResponse(token, expiresAtUtc));
    }

    public async Task<ServiceResult<AuthResponse>> LoginAsync(
        LoginRequest request,
        CancellationToken cancellationToken = default)
    {
        var normalizedEmail = NormalizeEmail(request.Email);
        if (string.IsNullOrWhiteSpace(normalizedEmail) || string.IsNullOrWhiteSpace(request.Password))
        {
            return ServiceResult<AuthResponse>.Fail(
                "Preencha seu e-mail e sua senha para entrar.",
                400);
        }

        var user = await _db.Users
            .FirstOrDefaultAsync(u => u.Email == normalizedEmail, cancellationToken);

        if (user is null)
        {
            return ServiceResult<AuthResponse>.Fail(
                "E-mail ou senha incorretos.",
                401);
        }

        var verification = _passwordHasher.VerifyHashedPassword(user, user.PasswordHash, request.Password);
        if (verification == PasswordVerificationResult.Failed)
        {
            return ServiceResult<AuthResponse>.Fail(
                "E-mail ou senha incorretos.",
                401);
        }

        // Re-hash transparente caso o algoritmo do Identity atualize os parâmetros padrão.
        if (verification == PasswordVerificationResult.SuccessRehashNeeded)
        {
            user.PasswordHash = _passwordHasher.HashPassword(user, request.Password);
            user.UpdatedAtUtc = DateTimeOffset.UtcNow;
            await _db.SaveChangesAsync(cancellationToken);
        }

        var (token, expiresAtUtc) = _tokenService.GenerateToken(user);
        return ServiceResult<AuthResponse>.Ok(user.ToAuthResponse(token, expiresAtUtc));
    }

    public async Task<ServiceResult<UserProfileResponse>> GetByIdAsync(
        Guid userId,
        CancellationToken cancellationToken = default)
    {
        var user = await _db.Users
            .AsNoTracking()
            .FirstOrDefaultAsync(u => u.Id == userId, cancellationToken);

        if (user is null)
        {
            return ServiceResult<UserProfileResponse>.Fail("Usuário não encontrado.", 404);
        }

        return ServiceResult<UserProfileResponse>.Ok(user.ToUserProfileResponse());
    }

    public async Task<ServiceResult<UserProfileResponse>> UpdatePreferencesAsync(
        Guid userId,
        UpdatePreferencesRequest request,
        CancellationToken cancellationToken = default)
    {
        if (request.TargetLanguage is null && request.DailyStudyMinutes is null)
        {
            return ServiceResult<UserProfileResponse>.Fail(
                "Informe ao menos uma preferência para atualizar.",
                400);
        }

        if (request.DailyStudyMinutes is <= 0)
        {
            return ServiceResult<UserProfileResponse>.Fail(
                "A meta diária de estudo deve ser maior que zero.",
                400);
        }

        var user = await _db.Users.FirstOrDefaultAsync(u => u.Id == userId, cancellationToken);
        if (user is null)
        {
            return ServiceResult<UserProfileResponse>.Fail("Usuário não encontrado.", 404);
        }

        if (request.TargetLanguage is not null)
        {
            user.TargetLanguage = request.TargetLanguage.Value;
        }

        if (request.DailyStudyMinutes is not null)
        {
            user.DailyStudyMinutes = request.DailyStudyMinutes.Value;
        }

        user.UpdatedAtUtc = DateTimeOffset.UtcNow;
        await _db.SaveChangesAsync(cancellationToken);

        return ServiceResult<UserProfileResponse>.Ok(user.ToUserProfileResponse());
    }

    private static string? ValidateRegistration(RegisterRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Name) || request.Name.Trim().Length < 2)
        {
            return "Informe seu nome completo (mínimo de 2 caracteres).";
        }

        var normalizedEmail = NormalizeEmail(request.Email);
        if (!EmailRegex().IsMatch(normalizedEmail))
        {
            return "Informe um e-mail válido.";
        }

        if (string.IsNullOrEmpty(request.Password) || request.Password.Length < 6)
        {
            return "A senha deve ter pelo menos 6 caracteres.";
        }

        if (request.Age is < 10 or > 110)
        {
            return "Informe uma idade válida (entre 10 e 110 anos).";
        }

        if (request.DailyStudyMinutes <= 0)
        {
            return "Informe uma meta diária válida em minutos.";
        }

        return null;
    }

    private static string NormalizeEmail(string? email) =>
        (email ?? string.Empty).Trim().ToLowerInvariant();

    [GeneratedRegex(@"^[^\s@]+@[^\s@]+\.[^\s@]+$")]
    private static partial Regex EmailRegex();
}
