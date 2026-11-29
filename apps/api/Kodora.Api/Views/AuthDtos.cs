// DTOs de entrada e saída (camada View) usados nos fluxos de autenticação e perfil do aluno.
using Kodora.Api.Models;

namespace Kodora.Api.Views;

public record RegisterRequest(
    string Name,
    string Email,
    string Password,
    int Age,
    Occupation Occupation,
    string? OccupationDetail,
    DiscoverySource DiscoverySource,
    TechArea TechArea,
    TargetLanguage TargetLanguage,
    LanguageLevel LanguageLevel,
    LearningGoal LearningGoal,
    int DailyStudyMinutes);

public record LoginRequest(string Email, string Password);

public record UpdatePreferencesRequest(
    TargetLanguage? TargetLanguage,
    int? DailyStudyMinutes);

public record UserProfileResponse(
    Guid Id,
    string Name,
    string Email,
    int Age,
    Occupation Occupation,
    string? OccupationDetail,
    DiscoverySource DiscoverySource,
    TechArea TechArea,
    TargetLanguage TargetLanguage,
    LanguageLevel LanguageLevel,
    LearningGoal LearningGoal,
    int DailyStudyMinutes,
    int TotalXp,
    int Level,
    int StreakDays,
    DateTimeOffset CreatedAtUtc);

public record AuthResponse(
    string Token,
    DateTimeOffset ExpiresAtUtc,
    UserProfileResponse User);
