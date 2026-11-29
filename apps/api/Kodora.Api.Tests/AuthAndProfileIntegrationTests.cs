// Testes de integração para healthcheck, cadastro, login, proteção JWT e atualização de preferências.
using System.Net;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using Kodora.Api.Models;
using Kodora.Api.Views;

namespace Kodora.Api.Tests;

public class AuthAndProfileIntegrationTests
{
    [Fact]
    public async Task HealthEndpoint_ReturnsOk()
    {
        using var factory = new KodoraApiFactory();
        using var client = factory.CreateClient();

        var response = await client.GetAsync("/api/health");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
    }

    [Fact]
    public async Task RegisterLoginAndMe_WorkEndToEndWithJwt()
    {
        using var factory = new KodoraApiFactory();
        using var client = factory.CreateClient();

        var registerRequest = new RegisterRequest(
            Name: "João Silva",
            Email: "JOAO@exemplo.com",
            Password: "Password123!",
            Age: 24,
            Occupation: Occupation.Developer,
            OccupationDetail: "Backend",
            DiscoverySource: DiscoverySource.Community,
            TechArea: TechArea.Backend,
            TargetLanguage: TargetLanguage.CSharp,
            LanguageLevel: LanguageLevel.Intermediate,
            LearningGoal: LearningGoal.CareerGrowth,
            DailyStudyMinutes: 15);

        var registerResponse = await client.PostAsJsonAsync(
            "/api/auth/register",
            registerRequest,
            KodoraApiFactory.JsonOptions);

        Assert.Equal(HttpStatusCode.Created, registerResponse.StatusCode);

        var authPayload = await registerResponse.Content.ReadFromJsonAsync<AuthResponse>(
            KodoraApiFactory.JsonOptions);

        Assert.NotNull(authPayload);
        Assert.False(string.IsNullOrWhiteSpace(authPayload.Token));
        Assert.Equal("joao@exemplo.com", authPayload.User.Email);
        Assert.Equal(TargetLanguage.CSharp, authPayload.User.TargetLanguage);

        // E-mail duplicado deve retornar 409 Conflict.
        var duplicateResponse = await client.PostAsJsonAsync(
            "/api/auth/register",
            registerRequest,
            KodoraApiFactory.JsonOptions);
        Assert.Equal(HttpStatusCode.Conflict, duplicateResponse.StatusCode);

        // Sem token deve retornar 401 Unauthorized.
        var unauthenticatedMe = await client.GetAsync("/api/auth/me");
        Assert.Equal(HttpStatusCode.Unauthorized, unauthenticatedMe.StatusCode);

        // Login com senha inválida deve falhar com 401.
        var badLoginResponse = await client.PostAsJsonAsync(
            "/api/auth/login",
            new LoginRequest("joao@exemplo.com", "SenhaErrada"),
            KodoraApiFactory.JsonOptions);
        Assert.Equal(HttpStatusCode.Unauthorized, badLoginResponse.StatusCode);

        // Login válido emite novo token e libera /api/auth/me.
        var loginResponse = await client.PostAsJsonAsync(
            "/api/auth/login",
            new LoginRequest("joao@exemplo.com", "Password123!"),
            KodoraApiFactory.JsonOptions);
        Assert.Equal(HttpStatusCode.OK, loginResponse.StatusCode);

        var loginPayload = await loginResponse.Content.ReadFromJsonAsync<AuthResponse>(
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(loginPayload);

        client.DefaultRequestHeaders.Authorization =
            new AuthenticationHeaderValue("Bearer", loginPayload.Token);

        var meResponse = await client.GetAsync("/api/auth/me");
        Assert.Equal(HttpStatusCode.OK, meResponse.StatusCode);

        var profile = await meResponse.Content.ReadFromJsonAsync<UserProfileResponse>(
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(profile);
        Assert.Equal(authPayload.User.Id, profile.Id);
    }

    [Fact]
    public async Task UpdatePreferences_ChangesTargetLanguageAndDailyGoal()
    {
        using var factory = new KodoraApiFactory();
        using var client = factory.CreateClient();

        var auth = await RegisterAndAuthenticateAsync(client, "maria@exemplo.com", TargetLanguage.Sql);

        var patchResponse = await client.PatchAsJsonAsync(
            "/api/profile/preferences",
            new UpdatePreferencesRequest(TargetLanguage.CSharp, 30),
            KodoraApiFactory.JsonOptions);

        Assert.Equal(HttpStatusCode.OK, patchResponse.StatusCode);

        var updated = await patchResponse.Content.ReadFromJsonAsync<UserProfileResponse>(
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(updated);
        Assert.Equal(auth.User.Id, updated.Id);
        Assert.Equal(TargetLanguage.CSharp, updated.TargetLanguage);
        Assert.Equal(30, updated.DailyStudyMinutes);

        var persisted = await client.GetFromJsonAsync<UserProfileResponse>(
            "/api/auth/me",
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(persisted);
        Assert.Equal(TargetLanguage.CSharp, persisted.TargetLanguage);
        Assert.Equal(30, persisted.DailyStudyMinutes);
    }

    internal static async Task<AuthResponse> RegisterAndAuthenticateAsync(
        HttpClient client,
        string email,
        TargetLanguage language)
    {
        var request = new RegisterRequest(
            Name: "Maria Silva",
            Email: email,
            Password: "Password123!",
            Age: 23,
            Occupation: Occupation.Student,
            OccupationDetail: null,
            DiscoverySource: DiscoverySource.Youtube,
            TechArea: TechArea.Backend,
            TargetLanguage: language,
            LanguageLevel: LanguageLevel.BeginnerZero,
            LearningGoal: LearningGoal.FirstJob,
            DailyStudyMinutes: 10);

        var response = await client.PostAsJsonAsync(
            "/api/auth/register",
            request,
            KodoraApiFactory.JsonOptions);
        response.EnsureSuccessStatusCode();

        var payload = await response.Content.ReadFromJsonAsync<AuthResponse>(
            KodoraApiFactory.JsonOptions);
        Assert.NotNull(payload);

        client.DefaultRequestHeaders.Authorization =
            new AuthenticationHeaderValue("Bearer", payload.Token);

        return payload;
    }
}
