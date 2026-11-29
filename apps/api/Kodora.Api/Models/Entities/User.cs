// Entidade principal de usuário armazenada na tabela "users" do PostgreSQL.
namespace Kodora.Api.Models.Entities;

public class User
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public string Name { get; set; } = string.Empty;
    public string Email { get; set; } = string.Empty;
    public string PasswordHash { get; set; } = string.Empty;

    public int Age { get; set; }
    public Occupation Occupation { get; set; }
    public string? OccupationDetail { get; set; }
    public DiscoverySource DiscoverySource { get; set; }
    public TechArea TechArea { get; set; }
    public TargetLanguage TargetLanguage { get; set; }
    public LanguageLevel LanguageLevel { get; set; }
    public LearningGoal LearningGoal { get; set; }
    public int DailyStudyMinutes { get; set; } = 10;

    // Métricas agregadas de gamificação atualizadas a cada conclusão de lição.
    public int TotalXp { get; set; }
    public int StreakDays { get; set; }
    public DateOnly? LastStudyDateUtc { get; set; }

    public DateTimeOffset CreatedAtUtc { get; set; } = DateTimeOffset.UtcNow;
    public DateTimeOffset UpdatedAtUtc { get; set; } = DateTimeOffset.UtcNow;

    public ICollection<CompletedLesson> CompletedLessons { get; set; } = new List<CompletedLesson>();
    public ICollection<DailyStudyActivity> DailyActivities { get; set; } = new List<DailyStudyActivity>();

    /// <summary>
    /// Calcula o nível atual a partir do XP acumulado (mesma regra do app mobile: 100 XP por nível).
    /// </summary>
    public int CalculateLevel() => 1 + (TotalXp / 100);
}
