// Contexto do Entity Framework Core responsável pelo mapeamento das entidades no PostgreSQL.
using Kodora.Api.Models.Entities;
using Microsoft.EntityFrameworkCore;

namespace Kodora.Api.Models.Data;

public class KodoraDbContext : DbContext
{
    public KodoraDbContext(DbContextOptions<KodoraDbContext> options) : base(options)
    {
    }

    public DbSet<User> Users => Set<User>();
    public DbSet<CompletedLesson> CompletedLessons => Set<CompletedLesson>();
    public DbSet<DailyStudyActivity> DailyStudyActivities => Set<DailyStudyActivity>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        base.OnModelCreating(modelBuilder);

        // Mapeamento em snake_case para manter o padrão idiomático de bancos PostgreSQL.
        modelBuilder.Entity<User>(entity =>
        {
            entity.ToTable("users");
            entity.HasKey(u => u.Id);

            entity.Property(u => u.Id).HasColumnName("id");
            entity.Property(u => u.Name).HasColumnName("name").HasMaxLength(120).IsRequired();
            entity.Property(u => u.Email).HasColumnName("email").HasMaxLength(180).IsRequired();
            entity.Property(u => u.PasswordHash).HasColumnName("password_hash").IsRequired();
            entity.Property(u => u.Age).HasColumnName("age");
            entity.Property(u => u.Occupation).HasColumnName("occupation").HasConversion<string>().HasMaxLength(40);
            entity.Property(u => u.OccupationDetail).HasColumnName("occupation_detail").HasMaxLength(120);
            entity.Property(u => u.DiscoverySource).HasColumnName("discovery_source").HasConversion<string>().HasMaxLength(40);
            entity.Property(u => u.TechArea).HasColumnName("tech_area").HasConversion<string>().HasMaxLength(40);
            entity.Property(u => u.TargetLanguage).HasColumnName("target_language").HasConversion<string>().HasMaxLength(40);
            entity.Property(u => u.LanguageLevel).HasColumnName("language_level").HasConversion<string>().HasMaxLength(40);
            entity.Property(u => u.LearningGoal).HasColumnName("learning_goal").HasConversion<string>().HasMaxLength(40);
            entity.Property(u => u.DailyStudyMinutes).HasColumnName("daily_study_minutes");
            entity.Property(u => u.TotalXp).HasColumnName("total_xp");
            entity.Property(u => u.StreakDays).HasColumnName("streak_days");
            entity.Property(u => u.LastStudyDateUtc).HasColumnName("last_study_date_utc");
            entity.Property(u => u.CreatedAtUtc).HasColumnName("created_at_utc");
            entity.Property(u => u.UpdatedAtUtc).HasColumnName("updated_at_utc");

            entity.HasIndex(u => u.Email).IsUnique();
        });

        modelBuilder.Entity<CompletedLesson>(entity =>
        {
            entity.ToTable("completed_lessons");
            entity.HasKey(c => c.Id);

            entity.Property(c => c.Id).HasColumnName("id");
            entity.Property(c => c.UserId).HasColumnName("user_id");
            entity.Property(c => c.Language).HasColumnName("language").HasConversion<string>().HasMaxLength(40);
            entity.Property(c => c.LessonId).HasColumnName("lesson_id").HasMaxLength(80).IsRequired();
            entity.Property(c => c.XpEarned).HasColumnName("xp_earned");
            entity.Property(c => c.AccuracyPercent).HasColumnName("accuracy_percent");
            entity.Property(c => c.CompletedAtUtc).HasColumnName("completed_at_utc");

            entity.HasIndex(c => new { c.UserId, c.LessonId }).IsUnique();

            entity.HasOne(c => c.User)
                .WithMany(u => u.CompletedLessons)
                .HasForeignKey(c => c.UserId)
                .OnDelete(DeleteBehavior.Cascade);
        });

        modelBuilder.Entity<DailyStudyActivity>(entity =>
        {
            entity.ToTable("daily_study_activities");
            entity.HasKey(d => d.Id);

            entity.Property(d => d.Id).HasColumnName("id");
            entity.Property(d => d.UserId).HasColumnName("user_id");
            entity.Property(d => d.StudyDate).HasColumnName("study_date");
            entity.Property(d => d.LessonsCompleted).HasColumnName("lessons_completed");
            entity.Property(d => d.XpEarned).HasColumnName("xp_earned");

            entity.HasIndex(d => new { d.UserId, d.StudyDate }).IsUnique();

            entity.HasOne(d => d.User)
                .WithMany(u => u.DailyActivities)
                .HasForeignKey(d => d.UserId)
                .OnDelete(DeleteBehavior.Cascade);
        });
    }
}
