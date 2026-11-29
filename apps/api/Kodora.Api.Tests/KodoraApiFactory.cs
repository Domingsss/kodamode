// Fábrica de testes de integração que sobe a API real em ambiente "Testing" usando EF Core InMemory isolado.
using System.Text.Json;
using System.Text.Json.Serialization;
using Kodora.Api.Models.Data;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;

namespace Kodora.Api.Tests;

public sealed class KodoraApiFactory : WebApplicationFactory<Program>
{
    private readonly string _databaseName = $"kodora-test-{Guid.NewGuid():N}";

    public static readonly JsonSerializerOptions JsonOptions = new(JsonSerializerDefaults.Web)
    {
        Converters = { new JsonStringEnumConverter() }
    };

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.UseEnvironment("Testing");
        builder.UseSetting("Jwt:SecretKey", "kodora-integration-tests-signing-key-32-bytes");

        builder.ConfigureServices(services =>
        {
            services.AddDbContext<KodoraDbContext>(options =>
                options.UseInMemoryDatabase(_databaseName));
        });
    }
}
