# Kodora (nome provisório)

Plataforma open source e gamificada de aprendizado de tecnologia, com **API Back-end em C# + ASP.NET Core 8 (MVC) e PostgreSQL**, aplicativo Android nativo e protótipo web.

## Stack principal

- **Back-end (`apps/api`)**: C# / .NET 8, ASP.NET Core MVC, **PostgreSQL** (`Npgsql` + Entity Framework Core), autenticação JWT, Swagger/OpenAPI e testes de integração com xUnit (`InMemoryDatabase` no ambiente `Testing`).
- **Banco de dados**: **PostgreSQL** — script DDL inicial versionado em [`apps/api/database/001_initial_schema.sql`](apps/api/database/001_initial_schema.sql). O repositório não inclui container de banco de dados; para rodar localmente, aponte a string de conexão para sua instância PostgreSQL (local ou em nuvem).
- **Mobile (`apps/android`)**: Android nativo em Kotlin + Jetpack Compose.
- **Web (`apps/web`)**: Protótipo em React + Vite + Tailwind CSS.

## Estrutura do monorepo

```text
.
├── apps/
│   ├── api/                  # API Back-end em C# + .NET 8 (MVC) + PostgreSQL
│   ├── android/              # Aplicação Android nativa em Kotlin + Jetpack Compose
│   └── web/                  # Protótipo web React + Vite + Tailwind (referência)
├── packages/
│   └── content-schema/       # Schemas Zod compartilhados para validar cursos e traduções
├── content/                  # Conteúdo dos cursos (Markdown/YAML) em EN e JA
└── .github/workflows/ci.yml  # Pipeline de CI
```

## Como rodar o Back-end (C# .NET 8 + PostgreSQL)

1. Crie um banco **PostgreSQL** e execute o script [`apps/api/database/001_initial_schema.sql`](apps/api/database/001_initial_schema.sql).
2. Configure as variáveis de ambiente usando [`apps/api/.env.example`](apps/api/.env.example) como modelo (`ConnectionStrings__DefaultConnection` e `Jwt__SecretKey`).
3. Execute a API ou os testes a partir de `apps/api`:

```bash
dotnet test Kodora.Api.sln
dotnet run --project Kodora.Api
```

Consulte detalhes completos dos endpoints em [`apps/api/README.md`](apps/api/README.md).

## Scripts do workspace web/conteúdo

```bash
pnpm install     # Instala as dependências do workspace
pnpm dev         # Inicia o servidor de desenvolvimento (@kodora/web)
pnpm lint        # Executa o ESLint em todo o monorepo
pnpm typecheck   # Verifica tipos TypeScript em todos os pacotes
pnpm test        # Executa os testes com Vitest
pnpm build       # Gera o build de produção
```
