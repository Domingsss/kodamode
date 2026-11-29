// DTOs de entrada e saída (camada View) para consulta e atualização do progresso de estudos.
using Kodora.Api.Models;

namespace Kodora.Api.Views;

public record CompleteLessonRequest(
    TargetLanguage Language,
    int XpReward,
    int AccuracyPercent = 100);

public record CompletedLessonResponse(
    string LessonId,
    TargetLanguage Language,
    int XpEarned,
    int AccuracyPercent,
    DateTimeOffset CompletedAtUtc);

public record UserProgressResponse(
    int TotalXp,
    int Level,
    int StreakDays,
    IReadOnlyList<int> ActiveWeekDays,
    IReadOnlyDictionary<string, IReadOnlyList<string>> CompletedLessonsByLanguage,
    IReadOnlyList<CompletedLessonResponse> RecentCompletions);

public record CompleteLessonResponse(
    bool AlreadyCompleted,
    int XpAwarded,
    UserProgressResponse Progress);
