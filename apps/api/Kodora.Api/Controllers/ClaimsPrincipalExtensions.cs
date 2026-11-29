// Helper para extrair o ID do usuário autenticado a partir das claims do token JWT.
using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;

namespace Kodora.Api.Controllers;

public static class ClaimsPrincipalExtensions
{
    public static bool TryGetUserId(this ClaimsPrincipal principal, out Guid userId)
    {
        // Suporta tanto o mapeamento padrão do ASP.NET Core quanto a claim "sub" original.
        var rawId = principal.FindFirstValue(ClaimTypes.NameIdentifier)
            ?? principal.FindFirstValue(JwtRegisteredClaimNames.Sub);

        return Guid.TryParse(rawId, out userId);
    }
}
