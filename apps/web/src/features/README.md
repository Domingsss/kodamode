# Arquitetura MVC por Domínio (`src/features/`)

Cada domínio da aplicação (por exemplo: `tracks`, `lessons`, `progress`, `i18n`) segue a mesma organização interna em três camadas:

```text
features/<dominio>/
├── model/       # Tipos, entidades, regras de negócio puras e repositórios/acesso a dados (sem React)
├── controller/  # Orquestração de casos de uso em TypeScript puro + hook fino para conectar à View
└── view/        # Componentes React focados apenas em renderização e eventos de UI
```

## Regras de dependência

- `model/` não importa `controller/` nem `view/`, e não depende de React.
- `controller/` conhece `model/` e não depende de componentes visuais; sua lógica principal fica em TypeScript puro para facilitar testes unitários com Vitest.
- `view/` consome o `controller/` (via hook fino) e exibe dados do `model/`, sem regra de negócio embutida.
