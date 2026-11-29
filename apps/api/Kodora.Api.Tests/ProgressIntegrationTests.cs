// Testes de integração para consulta de progresso, idempotência de lições, XP, nível e ritmo semanal.
using System.Net;
using System.Net.Http.Json;
using Kodora.Api.Models;
using Kodora.Api.Views;

namespace Kodora.Api.Tests;

public class ProgressIntegrationTests
{
    [Fact]
    public async Task CompleteLesson_UpdatesXpLevelStreakAndPreventsDuplicateXp()
    {
        using var factory = new KodoraApiFactory();
        using var client = factory.CreateClient();

        await AuthAndProfileIntegrationTests.RegisterAndAuthenticateAsync(
            client,
            "dev.progress@exemplo.com",
            TargetLanguage.CSharp);

        var initial = await client.GetFromJsonAsync<UserProgressResponse>(
            "/api/progress",
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(initial);
        Assert.Equal(0, initial.TotalXp);
        Assert.Equal(1, initial.Level);
        Assert.Equal(0, initial.StreakDays);
        Assert.Empty(initial.CompletedLessonsByLanguage);

        // Primeira conclusão concede XP, inicia streak = 1 e registra o dia atual na semana.
        var firstResponse = await client.PostAsJsonAsync(
            "/api/progress/lessons/csharp-01/complete",
            new CompleteLessonRequest(TargetLanguage.CSharp, XpReward: 60, AccuracyPercent: 100),
            KodoraApiFactory.JsonOptions);
        Assert.Equal(HttpStatusCode.OK, firstResponse.StatusCode);

        var firstPayload = await firstResponse.Content.ReadFromJsonAsync<CompleteLessonResponse>(
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(firstPayload);
        Assert.False(firstPayload.AlreadyCompleted);
        Assert.Equal(60, firstPayload.XpAwarded);
        Assert.Equal(60, firstPayload.Progress.TotalXp);
        Assert.Equal(1, firstPayload.Progress.Level);
        Assert.Equal(1, firstPayload.Progress.StreakDays);
        Assert.Single(firstPayload.Progress.ActiveWeekDays);
        Assert.Contains("csharp-01", firstPayload.Progress.CompletedLessonsByLanguage["CSharp"]);

        // Concluir a mesma lição novamente é idempotente: não duplica XP.
        var duplicateResponse = await client.PostAsJsonAsync(
            "/api/progress/lessons/csharp-01/complete",
            new CompleteLessonRequest(TargetLanguage.CSharp, XpReward: 60, AccuracyPercent: 100),
            KodoraApiFactory.JsonOptions);
        Assert.Equal(HttpStatusCode.OK, duplicateResponse.StatusCode);

        var duplicatePayload = await duplicateResponse.Content.ReadFromJsonAsync<CompleteLessonResponse>(
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(duplicatePayload);
        Assert.True(duplicatePayload.AlreadyCompleted);
        Assert.Equal(0, duplicatePayload.XpAwarded);
        Assert.Equal(60, duplicatePayload.Progress.TotalXp);

        // Segunda lição soma 50 XP -> total 110 XP -> sobe para o Nível 2.
        var secondResponse = await client.PostAsJsonAsync(
            "/api/progress/lessons/csharp-02/complete",
            new CompleteLessonRequest(TargetLanguage.CSharp, XpReward: 50, AccuracyPercent: 90),
            KodoraApiFactory.JsonOptions);
        Assert.Equal(HttpStatusCode.OK, secondResponse.StatusCode);

        var secondPayload = await secondResponse.Content.ReadFromJsonAsync<CompleteLessonResponse>(
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(secondPayload);
        Assert.False(secondPayload.AlreadyCompleted);
        Assert.Equal(110, secondPayload.Progress.TotalXp);
        Assert.Equal(2, secondPayload.Progress.Level);
        Assert.Equal(2, secondPayload.Progress.CompletedLessonsByLanguage["CSharp"].Count);
    }
}
