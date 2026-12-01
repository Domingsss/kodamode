<p align="center">
  <img src="docs/assets/banner.png" alt="Kodora (kodamode): plataforma open source gamificada de aprendizado em tecnologia com API .NET 8 + PostgreSQL, app Android em Kotlin e protótipo web em React" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/Domingsss/kodamode/actions/workflows/ci.yml"><img alt="CI" src="https://img.shields.io/github/actions/workflow/status/Domingsss/kodamode/ci.yml?branch=main&style=flat-square&label=ci&labelColor=1B2632"></a>
  <img alt=".NET 8" src="https://img.shields.io/badge/.NET_8-ASP.NET_Core_MVC-5A4BD1?style=flat-square&labelColor=1B2632&logo=dotnet&logoColor=white">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/DB-PostgreSQL-3767A8?style=flat-square&labelColor=1B2632&logo=postgresql&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Android-Kotlin_%2B_Compose-2F8A5B?style=flat-square&labelColor=1B2632&logo=kotlin&logoColor=white">
  <img alt="React + TypeScript" src="https://img.shields.io/badge/Web-React_%2B_TS-8A6A3F?style=flat-square&labelColor=1B2632&logo=react&logoColor=white">
</p>

**Plataforma open source gamificada de aprendizado em tecnologia**: acompanhe trilhas de estudo em inglês e japonês, ganhe XP, mantenha *streaks* diários e conclua lições de forma idempotente — com **API Back-end em C# / ASP.NET Core 8 + PostgreSQL**, aplicativo **Android nativo em Kotlin** e protótipo **Web em React + TypeScript**.

```mermaid
flowchart LR
    Android["App Android (Kotlin + Compose)"] -->|HTTP / JWT| API["Kodora API (.NET 8 MVC)"]
    Web["Protótipo Web (React + Vite)"] -->|HTTP / JWT| API
    API -->|EF Core + Npgsql| DB[("PostgreSQL")]
    Content["Cursos (Markdown/YAML)"] -->|Validado por Zod| Schema["@kodora/content-schema"]
```

<p align="center"><sub>Visão simplificada do monorepo. Detalhes da API e dos contratos em <a href="#arquitetura-e-decisões">Arquitetura e Decisões</a>.</sub></p>

## Como rodar

### 1. Back-end (`apps/api`)

Requer **.NET 8 SDK** e uma instância **PostgreSQL** (local ou em nuvem — o repositório não inclui container de banco).

1. Execute o DDL inicial [`apps/api/database/001_initial_schema.sql`](apps/api/database/001_initial_schema.sql) no seu PostgreSQL.
2. Configure `ConnectionStrings__DefaultConnection` e `Jwt__SecretKey` (mínimo 32 caracteres) usando [`apps/api/.env.example`](apps/api/.env.example) como modelo.
3. Suba a API ou rode os testes de integração:

```sh
cd apps/api
dotnet test Kodora.Api.sln
dotnet run --project Kodora.Api
```

Em desenvolvimento, a documentação interativa fica disponível em `/swagger`.

### 2. Workspace Web & Conteúdo

Requer **Node.js 22** e **pnpm**:

```sh
pnpm install     # Instala as dependências do workspace
pnpm dev         # Inicia o servidor de desenvolvimento (@kodora/web)
pnpm lint        # Executa o ESLint em todo o monorepo
pnpm typecheck   # Verifica tipos TypeScript em todos os pacotes
pnpm test        # Executa os testes com Vitest
pnpm build       # Gera o build de produção
```

## Endpoints principais da API

| Método | Rota | Auth | Descrição |
|---|---|---|---|
| `GET` | `/api/health` | Pública | Verifica disponibilidade da API |
| `POST` | `/api/auth/register` | Pública | Cadastro completo (perfil + onboarding) e emissão de JWT |
| `POST` | `/api/auth/login` | Pública | Autenticação com verificação de hash e emissão de JWT |
| `GET` | `/api/auth/me` | Bearer | Retorna o perfil do usuário autenticado |
| `PATCH` | `/api/profile/preferences` | Bearer | Atualiza linguagem alvo e meta diária de estudo |
| `GET` | `/api/progress` | Bearer | Retorna XP, nível, streak, dias ativos e lições concluídas |
| `POST` | `/api/progress/lessons/{lessonId}/complete` | Bearer | Conclui lição de forma **idempotente** (sem XP duplicado) |

Documentação detalhada da API em [`apps/api/README.md`](apps/api/README.md).

## Arquitetura e Decisões

| Responsabilidade | Como funciona | Onde está |
|---|---|---|
| **API MVC & Serviços** | Controllers enxutos delegando regras de autenticação, XP e streak para serviços dedicados (`AuthService`, `ProgressService`, `TokenService`) com retorno padronizado (`ServiceResult`) | [`apps/api/Kodora.Api/Models/Services/`](apps/api/Kodora.Api/Models/Services/) |
| **Idempotência de progresso** | A conclusão de lição verifica persistência prévia antes de creditar XP ou atualizar o streak diário | [`ProgressService.cs`](apps/api/Kodora.Api/Models/Services/ProgressService.cs) |
| **Persistência relacional** | PostgreSQL via EF Core (`Npgsql`) com mapeamento `snake_case` em 3 tabelas (`users`, `completed_lessons`, `daily_study_activities`) e DDL versionado | [`KodoraDbContext.cs`](apps/api/Kodora.Api/Models/Data/KodoraDbContext.cs), [`001_initial_schema.sql`](apps/api/database/001_initial_schema.sql) |
| **Segurança e Auth** | Senhas com `IPasswordHasher<User>` e autenticação stateless via JWT Bearer | [`AuthService.cs`](apps/api/Kodora.Api/Models/Services/AuthService.cs), [`Program.cs`](apps/api/Kodora.Api/Program.cs) |
| **Testes de integração** | Suíte xUnit com `WebApplicationFactory` e `InMemoryDatabase` no ambiente `Testing` | [`apps/api/Kodora.Api.Tests/`](apps/api/Kodora.Api.Tests/) |
| **Validação de conteúdo** | Schemas Zod compartilhados validam cursos e traduções (EN / JA) em `content/` | [`packages/content-schema/`](packages/content-schema/) |
| **Cliente Android & Web** | App nativo em Kotlin + Jetpack Compose e protótipo web em React + Vite + Tailwind CSS | [`apps/android/`](apps/android/), [`apps/web/`](apps/web/) |
| **CI automatizado** | GitHub Actions executa `lint`, `typecheck`, `test` e `build` em todo push/PR na `main` | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) |

## Estrutura do monorepo

```text
.
├── apps/
│   ├── api/                  # API Back-end em C# / .NET 8 (MVC) + PostgreSQL
│   ├── android/              # App Android nativo em Kotlin + Jetpack Compose
│   └── web/                  # Protótipo web em React + Vite + Tailwind CSS
├── packages/
│   └── content-schema/       # Schemas Zod para validação de cursos e traduções
├── content/                  # Cursos em Markdown/YAML (EN e JA)
└── .github/workflows/ci.yml  # Pipeline de CI (lint, typecheck, test, build)
```
