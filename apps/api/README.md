# Kodora API (C# + ASP.NET Core 8 + PostgreSQL)

API REST do projeto **Kodora**, organizada no padrão **MVC** (`Models/`, `Views/`, `Controllers/`), com autenticação JWT, hash seguro de senha (`IPasswordHasher<User>`), persistência relacional no **PostgreSQL** via Entity Framework Core (`Npgsql`), documentação interativa via Swagger e testes de integração com xUnit.

## Estrutura MVC

```text
apps/api/
├── Kodora.Api/
│   ├── Models/
│   │   ├── DomainEnums.cs            # Áreas, linguagens (21), níveis e objetivos
│   │   ├── Entities/                 # User, CompletedLesson, DailyStudyActivity
│   │   ├── Data/KodoraDbContext.cs   # Mapeamento EF Core (snake_case) para PostgreSQL
│   │   └── Services/                 # AuthService, ProgressService, TokenService
│   ├── Views/                        # DTOs de entrada/saída e ResponseMapper
│   ├── Controllers/                  # AuthController, ProfileController, ProgressController, HealthController
│   └── Program.cs                    # DI, Auth JWT Bearer, Swagger e EF Core Npgsql
├── Kodora.Api.Tests/                 # Testes de integração HTTP com WebApplicationFactory
└── database/
    └── 001_initial_schema.sql        # DDL inicial PostgreSQL
```

## Endpoints Principais

- `GET /api/health` — Status da API
- `POST /api/auth/register` — Cadastro completo (dados pessoais + onboarding) e emissão do JWT
- `POST /api/auth/login` — Login com verificação de senha e emissão do JWT
- `GET /api/auth/me` *(Bearer)* — Retorna o perfil do usuário autenticado
- `PATCH /api/profile/preferences` *(Bearer)* — Atualiza linguagem alvo e/ou meta diária
- `GET /api/progress` *(Bearer)* — Retorna XP, nível, streak, dias ativos da semana e lições concluídas
- `POST /api/progress/lessons/{lessonId}/complete` *(Bearer)* — Conclui lição de forma idempotente (sem XP duplicado)

## Como Rodar

### 1. Banco de dados (PostgreSQL)
O repositório não inclui container Docker de banco de dados. Para rodar a API conectada a um banco real:
1. Crie um banco **PostgreSQL** (local ou em nuvem, como Neon / Supabase) e execute o script [`database/001_initial_schema.sql`](database/001_initial_schema.sql).
2. Configure as variáveis de ambiente (use [`.env.example`](.env.example) como modelo):
   - `ConnectionStrings__DefaultConnection` (string de conexão PostgreSQL)
   - `Jwt__SecretKey` (chave secreta com pelo menos 32 caracteres)

### 2. Executar a API
```powershell
cd apps\api\Kodora.Api
dotnet run
```
Swagger UI disponível em desenvolvimento em `/swagger`.

### 3. Executar os Testes Automatizados
```powershell
cd apps\api
dotnet test Kodora.Api.sln
```
