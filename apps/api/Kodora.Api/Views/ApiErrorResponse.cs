// Contrato padronizado de erro retornado pelos endpoints da API.
namespace Kodora.Api.Views;

public record ApiErrorResponse(string Error, int StatusCode);
