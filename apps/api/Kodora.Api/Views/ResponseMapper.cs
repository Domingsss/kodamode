// Converte entidades de domínio (Model) para DTOs de resposta (View), evitando expor campos sensíveis como PasswordHash.
using Kodora.Api.Models.Entities;

namespace Kodora.Api.Views;

public static class ResponseMapper
{
    public static UserProfileResponse ToUserProfileResponse(this User user) =>
        new(
            Id: user.Id,
            Name: user.Name,
            Email: user.Email,
            Age: user.Age,
            Occupation: user.Occupation,
            OccupationDetail: user.OccupationDetail,
            DiscoverySource: user.DiscoverySource,
            TechArea: user.TechArea,
            TargetLanguage: user.TargetLanguage,
            LanguageLevel: user.LanguageLevel,
            LearningGoal: user.LearningGoal,
            DailyStudyMinutes: user.DailyStudyMinutes,
            TotalXp: user.TotalXp,
            Level: user.CalculateLevel(),
            StreakDays: user.StreakDays,
            CreatedAtUtc: user.CreatedAtUtc);

    public static AuthResponse ToAuthResponse(
        this User user,
        string token,
        DateTimeOffset expiresAtUtc) =>
        new(token, expiresAtUtc, user.ToUserProfileResponse());
}
