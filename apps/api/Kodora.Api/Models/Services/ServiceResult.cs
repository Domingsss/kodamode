// Padroniza o retorno dos serviços de domínio para que os controllers apenas traduzam o resultado em respostas HTTP.
namespace Kodora.Api.Models.Services;

public record ServiceResult<T>(
    bool IsSuccess,
    T? Data,
    string? ErrorMessage,
    int StatusCode)
{
    public static ServiceResult<T> Ok(T data) => new(true, data, null, 200);

    public static ServiceResult<T> Created(T data) => new(true, data, null, 201);

    public static ServiceResult<T> Fail(string message, int statusCode) =>
        new(false, default, message, statusCode);
}
