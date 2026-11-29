// Registra cada lição concluída pelo aluno, garantindo unicidade por (UserId, LessonId).
namespace Kodora.Api.Models.Entities;

public class CompletedLesson
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid UserId { get; set; }
    public TargetLanguage Language { get; set; }
    public string LessonId { get; set; } = string.Empty;
    public int XpEarned { get; set; }
    public int AccuracyPercent { get; set; } = 100;
    public DateTimeOffset CompletedAtUtc { get; set; } = DateTimeOffset.UtcNow;

    public User User { get; set; } = null!;
}
