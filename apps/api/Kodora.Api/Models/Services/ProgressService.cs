// Regras de negócio para cálculo de XP, nível, sequência diária (streak) e registro idempotente de lições.
using Kodora.Api.Models.Data;
using Kodora.Api.Models.Entities;
using Kodora.Api.Views;
using Microsoft.EntityFrameworkCore;

namespace Kodora.Api.Models.Services;

public class ProgressService
{
    private readonly KodoraDbContext _db;

    public ProgressService(KodoraDbContext db)
    {
        _db = db;
    }

    public async Task<ServiceResult<UserProgressResponse>> GetProgressAsync(
        Guid userId,
        CancellationToken cancellationToken = default)
    {
        var user = await _db.Users
            .AsNoTracking()
            .FirstOrDefaultAsync(u => u.Id == userId, cancellationToken);

        if (user is null)
        {
            return ServiceResult<UserProgressResponse>.Fail("Usuário não encontrado.", 404);
        }

        var response = await BuildProgressResponseAsync(user, cancellationToken);
        return ServiceResult<UserProgressResponse>.Ok(response);
    }

    public async Task<ServiceResult<CompleteLessonResponse>> CompleteLessonAsync(
        Guid userId,
        string lessonId,
        CompleteLessonRequest request,
        CancellationToken cancellationToken = default)
    {
        var normalizedLessonId = lessonId.Trim();
        if (string.IsNullOrWhiteSpace(normalizedLessonId))
        {
            return ServiceResult<CompleteLessonResponse>.Fail("O identificador da lição é obrigatório.", 400);
        }

        if (request.XpReward <= 0)
        {
            return ServiceResult<CompleteLessonResponse>.Fail("A recompensa de XP deve ser maior que zero.", 400);
        }

        if (request.AccuracyPercent is < 0 or > 100)
        {
            return ServiceResult<CompleteLessonResponse>.Fail("A precisão deve estar entre 0 e 100.", 400);
        }

        var user = await _db.Users.FirstOrDefaultAsync(u => u.Id == userId, cancellationToken);
        if (user is null)
        {
            return ServiceResult<CompleteLessonResponse>.Fail("Usuário não encontrado.", 404);
        }

        // Garante idempotência: revisar uma lição já concluída não concede XP duplicado.
        var alreadyCompleted = await _db.CompletedLessons
            .AsNoTracking()
            .AnyAsync(
                c => c.UserId == userId && c.LessonId == normalizedLessonId,
                cancellationToken);

        if (alreadyCompleted)
        {
            var currentProgress = await BuildProgressResponseAsync(user, cancellationToken);
            return ServiceResult<CompleteLessonResponse>.Ok(
                new CompleteLessonResponse(
                    AlreadyCompleted: true,
                    XpAwarded: 0,
                    Progress: currentProgress));
        }

        var nowUtc = DateTimeOffset.UtcNow;
        var todayUtc = DateOnly.FromDateTime(nowUtc.UtcDateTime);

        var completion = new CompletedLesson
        {
            UserId = userId,
            Language = request.Language,
            LessonId = normalizedLessonId,
            XpEarned = request.XpReward,
            AccuracyPercent = request.AccuracyPercent,
            CompletedAtUtc = nowUtc
        };
        _db.CompletedLessons.Add(completion);

        user.TotalXp += request.XpReward;
        user.StreakDays = CalculateNextStreak(user.LastStudyDateUtc, user.StreakDays, todayUtc);
        user.LastStudyDateUtc = todayUtc;
        user.UpdatedAtUtc = nowUtc;

        var dailyActivity = await _db.DailyStudyActivities
            .FirstOrDefaultAsync(
                d => d.UserId == userId && d.StudyDate == todayUtc,
                cancellationToken);

        if (dailyActivity is null)
        {
            _db.DailyStudyActivities.Add(new DailyStudyActivity
            {
                UserId = userId,
                StudyDate = todayUtc,
                LessonsCompleted = 1,
                XpEarned = request.XpReward
            });
        }
        else
        {
            dailyActivity.LessonsCompleted += 1;
            dailyActivity.XpEarned += request.XpReward;
        }

        await _db.SaveChangesAsync(cancellationToken);

        var updatedProgress = await BuildProgressResponseAsync(user, cancellationToken);
        return ServiceResult<CompleteLessonResponse>.Ok(
            new CompleteLessonResponse(
                AlreadyCompleted: false,
                XpAwarded: request.XpReward,
                Progress: updatedProgress));
    }

    private async Task<UserProgressResponse> BuildProgressResponseAsync(
        User user,
        CancellationToken cancellationToken)
    {
        var completedLessons = await _db.CompletedLessons
            .AsNoTracking()
            .Where(c => c.UserId == user.Id)
            .ToListAsync(cancellationToken);

        var todayUtc = DateOnly.FromDateTime(DateTime.UtcNow);
        var weekStart = todayUtc.AddDays(-ToMondayBasedIndex(todayUtc.DayOfWeek));
        var weekEnd = weekStart.AddDays(6);

        var activeDates = await _db.DailyStudyActivities
            .AsNoTracking()
            .Where(d => d.UserId == user.Id && d.StudyDate >= weekStart && d.StudyDate <= weekEnd)
            .Select(d => d.StudyDate)
            .ToListAsync(cancellationToken);

        var activeWeekDays = activeDates
            .Select(date => ToMondayBasedIndex(date.DayOfWeek))
            .Distinct()
            .OrderBy(day => day)
            .ToList();

        var groupedByLanguage = completedLessons
            .GroupBy(c => c.Language.ToString())
            .ToDictionary(
                g => g.Key,
                g => (IReadOnlyList<string>)g
                    .OrderBy(c => c.LessonId, StringComparer.Ordinal)
                    .Select(c => c.LessonId)
                    .ToList());

        var recentCompletions = completedLessons
            .OrderByDescending(c => c.CompletedAtUtc)
            .Take(10)
            .Select(c => new CompletedLessonResponse(
                LessonId: c.LessonId,
                Language: c.Language,
                XpEarned: c.XpEarned,
                AccuracyPercent: c.AccuracyPercent,
                CompletedAtUtc: c.CompletedAtUtc))
            .ToList();

        return new UserProgressResponse(
            TotalXp: user.TotalXp,
            Level: user.CalculateLevel(),
            StreakDays: user.StreakDays,
            ActiveWeekDays: activeWeekDays,
            CompletedLessonsByLanguage: groupedByLanguage,
            RecentCompletions: recentCompletions);
    }

    private static int CalculateNextStreak(DateOnly? lastStudyDate, int currentStreak, DateOnly todayUtc)
    {
        if (lastStudyDate == todayUtc)
        {
            return Math.Max(1, currentStreak);
        }

        if (lastStudyDate == todayUtc.AddDays(-1))
        {
            return currentStreak + 1;
        }

        return 1;
    }

    // Converte DayOfWeek (Domingo=0) para o índice do calendário semanal do app (Segunda=0 .. Domingo=6).
    private static int ToMondayBasedIndex(DayOfWeek dayOfWeek) => ((int)dayOfWeek + 6) % 7;
}
