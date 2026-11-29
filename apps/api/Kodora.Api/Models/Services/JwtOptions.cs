// Configurações tipadas usadas na assinatura e validação dos tokens JWT da API.
namespace Kodora.Api.Models.Services;

public sealed class JwtOptions
{
    public const string SectionName = "Jwt";

    public string Issuer { get; set; } = "Kodora.Api";
    public string Audience { get; set; } = "Kodora.Mobile";
    public string SecretKey { get; set; } = string.Empty;
    public int ExpirationHours { get; set; } = 168;
}
