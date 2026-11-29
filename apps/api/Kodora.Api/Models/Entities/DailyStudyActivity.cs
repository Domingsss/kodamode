// Consolida a atividade diária de estudo por usuário e data para alimentar a sequência e o ritmo semanal.
namespace Kodora.Api.Models.Entities;

public class DailyStudyActivity
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public Guid UserId { get; set; }
    public DateOnly StudyDate { get; set; }
    public int LessonsCompleted { get; set; }
    public int XpEarned { get; set; }

    public User User { get; set; } = null!;
}
