package com.kodora.app.features.home.model

import com.kodora.app.features.auth.model.TargetLanguage

private data class Unit2Seed(
    val title: String,
    val summary: String,
    val codeSnippet: String,
    val learningPoints: List<String>,
    val estimatedMinutes: Int,
)

// Padroniza a sequência 09..12 da Unidade 2 (1 aula, 1 prática, 1 revisão, 1 desafio).
private val UNIT2_KINDS = listOf(
    LessonNodeKind.LESSON to 25,
    LessonNodeKind.PRACTICE to 30,
    LessonNodeKind.REVIEW to 35,
    LessonNodeKind.CHECKPOINT to 60,
)

private fun buildUnit2Lessons(
    slug: String,
    subtitle: String,
    seeds: List<Unit2Seed>,
): Pair<String, List<LessonTemplate>> {
    require(seeds.size == UNIT2_KINDS.size) {
        "A Unidade 2 de $slug deve ter exatamente ${UNIT2_KINDS.size} lições."
    }

    val unit2Title = "Unidade 2 · $subtitle"
    val lessons = seeds.mapIndexed { index, seed ->
        val number = (index + 9).toString().padStart(2, '0')
        val (kind, xpReward) = UNIT2_KINDS[index]
        LessonTemplate(
            id = "$slug-$number",
            number = number,
            title = seed.title,
            summary = seed.summary,
            codeSnippet = seed.codeSnippet,
            learningPoints = seed.learningPoints,
            kind = kind,
            estimatedMinutes = seed.estimatedMinutes,
            xpReward = xpReward,
            unitNumber = 2,
            unitTitle = unit2Title,
        )
    }

    return unit2Title to lessons
}

/**
 * Retorna o título e as 4 lições intermediárias da Unidade 2 para cada uma das 21 linguagens.
 */
internal fun unit2LessonsFor(language: TargetLanguage): Pair<String, List<LessonTemplate>> =
    when (language) {
        TargetLanguage.JAVA -> javaUnit2
        TargetLanguage.CSHARP -> csharpUnit2
        TargetLanguage.PYTHON -> pythonUnit2
        TargetLanguage.NODEJS -> nodejsUnit2
        TargetLanguage.GO -> goUnit2
        TargetLanguage.SQL -> sqlUnit2
        TargetLanguage.PYSPARK -> pysparkUnit2
        TargetLanguage.R -> rUnit2
        TargetLanguage.SCALA -> scalaUnit2
        TargetLanguage.TYPESCRIPT -> typescriptUnit2
        TargetLanguage.JAVASCRIPT -> javascriptUnit2
        TargetLanguage.HTML_CSS -> htmlCssUnit2
        TargetLanguage.REACT -> reactUnit2
        TargetLanguage.KOTLIN -> kotlinUnit2
        TargetLanguage.SWIFT -> swiftUnit2
        TargetLanguage.DART -> dartUnit2
        TargetLanguage.REACT_NATIVE -> reactNativeUnit2
        TargetLanguage.BASH -> bashUnit2
        TargetLanguage.TERRAFORM -> terraformUnit2
        TargetLanguage.CPP -> cppUnit2
        TargetLanguage.JULIA -> juliaUnit2
    }

private val javaUnit2 = buildUnit2Lessons(
    slug = "java",
    subtitle = "Concorrência e APIs",
    seeds = listOf(
        Unit2Seed(
            title = "Agrupando com Collectors",
            summary = "Particione e agrupe coleções por chave declarativamente usando Collectors.groupingBy.",
            codeSnippet = "var porStatus = pedidos.stream()\n    .collect(Collectors.groupingBy(PedidoDTO::pago));",
            learningPoints = listOf(
                "Transformar listas em mapas agrupados sem loops manuais",
                "Combinar method references com coletores padrão",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: CompletableFuture",
            summary = "Encadeie tarefas assíncronas e transformações sem bloquear a thread principal.",
            codeSnippet = "CompletableFuture<String> futuro = CompletableFuture\n    .supplyAsync(() -> buscarNome(id))\n    .thenApply(String::toUpperCase);",
            learningPoints = listOf(
                "Executar chamadas I/O fora da thread chamadora",
                "Transformar resultados futuros com thenApply",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Sealed Interfaces",
            summary = "Modele hierarquias fechadas de resultado para garantir tratamento completo nos fluxos.",
            codeSnippet = "sealed interface Resultado permits Sucesso, Erro {}\nrecord Sucesso(String id) implements Resultado {}\nrecord Erro(String motivo) implements Resultado {}",
            learningPoints = listOf(
                "Restringir implementações válidas com permits",
                "Unir sealed interfaces e records para respostas tipadas",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Agregador Paralelo",
            summary = "Dispare duas consultas independentes em paralelo e sincronize a conclusão com allOf.",
            codeSnippet = "var perfilFuture = CompletableFuture.supplyAsync(() -> carregarPerfil(id));\nvar saldoFuture = CompletableFuture.supplyAsync(() -> carregarSaldo(id));\nCompletableFuture.allOf(perfilFuture, saldoFuture).join();",
            learningPoints = listOf(
                "Reduzir latência combinando tarefas paralelas",
                "Aguardar múltiplas fontes antes de montar a resposta",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val csharpUnit2 = buildUnit2Lessons(
    slug = "csharp",
    subtitle = "Assincronismo e Injeção",
    seeds = listOf(
        Unit2Seed(
            title = "Async, Await e CancellationToken",
            summary = "Escreva métodos assíncronos canceláveis que liberam threads durante operações de I/O.",
            codeSnippet = "public async Task<Produto?> BuscarAsync(string sku, CancellationToken ct)\n{\n    return await _repo.FindBySkuAsync(sku, ct);\n}",
            learningPoints = listOf(
                "Propague CancellationToken até a camada de dados",
                "Retornar Task<T> tipado em serviços assíncronos",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: GroupBy no LINQ",
            summary = "Agrupe pedidos por categoria e projete o faturamento consolidado de cada grupo.",
            codeSnippet = "var resumo = pedidos\n    .GroupBy(p => p.Categoria)\n    .Select(g => new { Categoria = g.Key, Total = g.Sum(x => x.Valor) });",
            learningPoints = listOf(
                "Agrupar coleções por chave com GroupBy",
                "Calcular agregações por grupo usando Sum",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Injeção de Dependência",
            summary = "Registre serviços no container nativo do .NET respeitando o ciclo de vida correto.",
            codeSnippet = "builder.Services.AddScoped<IPedidoRepository, SqlPedidoRepository>();\nbuilder.Services.AddSingleton<IRelogioSistema, RelogioUtc>();",
            learningPoints = listOf(
                "Diferenciar ciclos Scoped e Singleton em APIs web",
                "Programar contra interfaces para facilitar testes",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Endpoint Cancelável",
            summary = "Conecte Minimal API, serviço assíncrono e retorno HTTP adequado para recurso ausente.",
            codeSnippet = "app.MapGet(\"/pedidos/{id}\", async (string id, IPedidoService svc, CancellationToken ct) =>\n{\n    var pedido = await svc.ObterPorIdAsync(id, ct);\n    return pedido is not null ? Results.Ok(pedido) : Results.NotFound();\n});",
            learningPoints = listOf(
                "Injetar serviços e CancellationToken direto na rota",
                "Responder 200 OK ou 404 NotFound de forma clara",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val pythonUnit2 = buildUnit2Lessons(
    slug = "python",
    subtitle = "Decorators e Arquivos",
    seeds = listOf(
        Unit2Seed(
            title = "Context Managers com With",
            summary = "Abra arquivos com codificação explícita garantindo fechamento seguro mesmo em falhas.",
            codeSnippet = "with open(\"eventos.json\", \"r\", encoding=\"utf-8\") as arquivo:\n    conteudo = arquivo.read()",
            learningPoints = listOf(
                "Substituir close() manual por gerenciadores with",
                "Especificar encoding UTF-8 para portabilidade",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Dataclasses Imutáveis",
            summary = "Modele registros de domínio limpos com igualdade automática usando @dataclass(frozen=True).",
            codeSnippet = "@dataclass(frozen=True)\nclass Tarefa:\n    titulo: str\n    concluida: bool = False",
            learningPoints = listOf(
                "Reduzir código repetitivo em classes de dados",
                "Proteger instâncias contra mutação com frozen=True",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Generators com Yield",
            summary = "Processe grandes volumes linha a linha sob demanda sem alocar listas gigantes.",
            codeSnippet = "def ler_erros(linhas: list[str]):\n    for linha in linhas:\n        if \"ERROR\" in linha:\n            yield linha.strip()",
            learningPoints = listOf(
                "Produzir valores sob demanda com yield",
                "Economizar memória ao filtrar fluxos extensos",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Decorator Reutilizável",
            summary = "Envolva funções preservando nome e assinatura original com functools.wraps.",
            codeSnippet = "def medir_tempo(fn):\n    @wraps(fn)\n    def wrapper(*args, **kwargs):\n        return fn(*args, **kwargs)\n    return wrapper",
            learningPoints = listOf(
                "Interceptar chamadas sem alterar a função alvo",
                "Preservar metadados da função decorada com @wraps",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val nodejsUnit2 = buildUnit2Lessons(
    slug = "nodejs",
    subtitle = "Middlewares e Resiliência",
    seeds = listOf(
        Unit2Seed(
            title = "Middleware de Autenticação",
            summary = "Valide cabeçalhos de autorização antes que a requisição alcance as rotas protegidas.",
            codeSnippet = "function exigirToken(req: Request, res: Response, next: NextFunction) {\n  if (!req.headers.authorization) return res.status(401).json({ erro: \"Sem token\" });\n  next();\n}",
            learningPoints = listOf(
                "Centralizar verificações transversais em middlewares",
                "Interromper requisições sem credenciais com status 401",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Timeout com AbortController",
            summary = "Cancele requisições externas lentas para proteger a disponibilidade da API Node.",
            codeSnippet = "const controller = new AbortController();\nconst timer = setTimeout(() => controller.abort(), 3000);\nconst resposta = await fetch(url, { signal: controller.signal });\nclearTimeout(timer);",
            learningPoints = listOf(
                "Propagar sinal de cancelamento para o fetch",
                "Limpar timers pendentes após receber a resposta",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Erros de Domínio",
            summary = "Especialize Error carregando o código HTTP adequado para o handler global.",
            codeSnippet = "class AppError extends Error {\n  constructor(message: string, readonly statusCode = 400) {\n    super(message);\n  }\n}",
            learningPoints = listOf(
                "Distinguir falhas esperadas de bugs internos",
                "Acoplar status HTTP semântico ao erro lançado",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Retry Assíncrono",
            summary = "Reexecute operações de rede idempotentes até o limite de tentativas configurado.",
            codeSnippet = "async function comRetry<T>(fn: () => Promise<T>, tentativas = 3): Promise<T> {\n  try { return await fn(); }\n  catch (err) { return tentativas > 1 ? comRetry(fn, tentativas - 1) : Promise.reject(err); }\n}",
            learningPoints = listOf(
                "Encapsular tolerância a falhas com Generics",
                "Propagar o erro original ao esgotar tentativas",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val goUnit2 = buildUnit2Lessons(
    slug = "go",
    subtitle = "Contexto e Testes",
    seeds = listOf(
        Unit2Seed(
            title = "Interfaces Implícitas",
            summary = "Defina contratos pequenos próximos ao consumidor sem exigir implements explícito.",
            codeSnippet = "type Buscador interface {\n    Buscar(id string) (string, error)\n}",
            learningPoints = listOf(
                "Criar interfaces mínimas e focadas em comportamento",
                "Desacoplar regras de negócio de implementações concretas",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Context com Timeout",
            summary = "Controle prazos máximos de operações externas e libere recursos com defer cancel().",
            codeSnippet = "ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)\ndefer cancel()\nresultado, err := buscarComContexto(ctx, id)",
            learningPoints = listOf(
                "Evitar vazamento de timers chamando defer cancel()",
                "Passar ctx como primeiro argumento das funções",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Select em Canais",
            summary = "Escute múltiplos canais simultaneamente para responder ao resultado ou ao cancelamento.",
            codeSnippet = "select {\ncase msg := <-resCh:\n    fmt.Println(\"Recebido:\", msg)\ncase <-ctx.Done():\n    return ctx.Err()\n}",
            learningPoints = listOf(
                "Evitar deadlocks ao aguardar goroutines",
                "Respeitar sinais de cancelamento via ctx.Done()",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Table-Driven Tests",
            summary = "Valide múltiplos casos de borda em um único loop limpo usando slices de structs.",
            codeSnippet = "casos := []struct { entrada int; esperado int }{{2, 4}, {5, 10}}\nfor _, c := range casos {\n    if got := dobrar(c.entrada); got != c.esperado { t.Fatalf(\"esperado %d, veio %d\", c.esperado, got) }\n}",
            learningPoints = listOf(
                "Escrever testes idiomáticos fáceis de expandir",
                "Reportar entrada esperada e obtida com t.Fatalf",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val sqlUnit2 = buildUnit2Lessons(
    slug = "sql",
    subtitle = "CTEs e Window Functions",
    seeds = listOf(
        Unit2Seed(
            title = "Consultas Modulares com CTE",
            summary = "Organize subconsultas intermediárias em blocos WITH fáceis de ler e manter.",
            codeSnippet = "WITH pedidos_pagos AS (\n    SELECT usuario_id, total FROM pedidos WHERE status = 'PAGO'\n)\nSELECT usuario_id, SUM(total) AS receita FROM pedidos_pagos GROUP BY usuario_id;",
            learningPoints = listOf(
                "Substituir subqueries aninhadas por CTEs nomeadas",
                "Separar filtragem da etapa de agregação final",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Ranking com ROW_NUMBER",
            summary = "Numere registros dentro de cada partição sem perder o nível de detalhe da linha.",
            codeSnippet = "SELECT categoria, nome, preco,\n    ROW_NUMBER() OVER (PARTITION BY categoria ORDER BY preco DESC) AS pos\nFROM produtos;",
            learningPoints = listOf(
                "Diferenciar GROUP BY de funções de janela OVER",
                "Particionar ordenações por categoria",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Segmentação com CASE",
            summary = "Crie faixas de negócio diretamente no SELECT usando expressões condicionais.",
            codeSnippet = "SELECT id,\n    CASE WHEN total >= 500 THEN 'ALTO' ELSE 'PADRAO' END AS faixa\nFROM pedidos;",
            learningPoints = listOf(
                "Derivar rótulos analíticos direto no banco",
                "Garantir ramo ELSE explícito para evitar NULLs",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Top 1 por Categoria",
            summary = "Combine CTE e ROW_NUMBER para retornar exatamente o produto mais caro de cada categoria.",
            codeSnippet = "WITH ranqueados AS (\n    SELECT categoria, nome, ROW_NUMBER() OVER (PARTITION BY categoria ORDER BY preco DESC) AS rk FROM produtos\n)\nSELECT categoria, nome FROM ranqueados WHERE rk = 1;",
            learningPoints = listOf(
                "Filtrar resultados de Window Function via CTE externa",
                "Resolver consultas top-N por grupo em SQL padrão",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val pysparkUnit2 = buildUnit2Lessons(
    slug = "pyspark",
    subtitle = "Janelas e Otimização",
    seeds = listOf(
        Unit2Seed(
            title = "Window Functions no Spark",
            summary = "Calcule rankings particionados mantendo todas as colunas da linha original.",
            codeSnippet = "janela = Window.partitionBy(\"uf\").orderBy(F.desc(\"valor\"))\ndf_rank = df.withColumn(\"rank_uf\", F.row_number().over(janela))",
            learningPoints = listOf(
                "Definir partição e ordenação com Window",
                "Aplicar F.row_number().over() sem colapsar linhas",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Broadcast Join",
            summary = "Otimize junções replicando tabelas pequenas de dimensão para cada executor.",
            codeSnippet = "enriquecido = pedidos.join(\n    F.broadcast(estados), on=\"uf\", how=\"left\"\n)",
            learningPoints = listOf(
                "Reduzir shuffle de rede em joins com dimensões pequenas",
                "Aplicar F.broadcast de forma explícita no plano físico",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Condicionais com F.when",
            summary = "Classifique linhas de forma vetorizada na JVM usando F.when().otherwise().",
            codeSnippet = "df_flag = df.withColumn(\n    \"tier\", F.when(F.col(\"valor\") >= 500, \"VIP\").otherwise(\"PADRAO\")\n)",
            learningPoints = listOf(
                "Evitar UDFs Python lentas em regras condicionais",
                "Tratar valores fora da condição com otherwise()",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Camada Gold Particionada",
            summary = "Deduplique o evento mais recente por janela e grave Parquet particionado por período.",
            codeSnippet = "ultimos = df.withColumn(\"rn\", F.row_number().over(janela)).filter(F.col(\"rn\") == 1)\nultimos.write.mode(\"overwrite\").partitionBy(\"ano_mes\").parquet(\"/gold/pedidos\")",
            learningPoints = listOf(
                "Deduplicar registros com janela e filtro rn == 1",
                "Organizar saída analítica em partições Parquet",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val rUnit2 = buildUnit2Lessons(
    slug = "r",
    subtitle = "Tidy Data e Modelos",
    seeds = listOf(
        Unit2Seed(
            title = "Junções Seguras com left_join",
            summary = "Enriqueça tabelas de fatos preservando todas as observações da tabela principal.",
            codeSnippet = "library(dplyr)\ncompleto <- pedidos |>\n  left_join(clientes, by = \"cliente_id\")",
            learningPoints = listOf(
                "Especificar explicitamente a chave em by",
                "Preservar linhas sem correspondência com left_join",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Pivotagem com tidyr",
            summary = "Converta colunas mensais largas para formato longo tidy pronto para visualização.",
            codeSnippet = "library(tidyr)\nlongo <- tabela |>\n  pivot_longer(cols = c(jan, fev), names_to = \"mes\", values_to = \"valor\")",
            learningPoints = listOf(
                "Aplicar princípios tidy de uma variável por coluna",
                "Transformar séries largas com pivot_longer()",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Iteração com purrr",
            summary = "Substitua loops for por map_dbl para garantir saída vetorial numérica tipada.",
            codeSnippet = "library(purrr)\nmedias <- map_dbl(grupos, ~ mean(.x, na.rm = TRUE))",
            learningPoints = listOf(
                "Garantir tipo de retorno com variantes map_*",
                "Usar fórmulas concisas ~ com argumento .x",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Regressão Linear Base",
            summary = "Ajuste um modelo linear explicativo e inspecione os coeficientes estimados.",
            codeSnippet = "modelo <- lm(receita ~ investimento + cliques, data = campanha)\nresumo <- summary(modelo)\ncoef(resumo)",
            learningPoints = listOf(
                "Escrever fórmulas estatísticas com ~ no R",
                "Extrair estimativas e p-valores do modelo ajustado",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val scalaUnit2 = buildUnit2Lessons(
    slug = "scala",
    subtitle = "Future, Either e Traits",
    seeds = listOf(
        Unit2Seed(
            title = "Erros Tipados com Either",
            summary = "Expresse validações que podem falhar retornando Left para erro e Right para sucesso.",
            codeSnippet = "def validarIdade(idade: Int): Either[String, Int] =\n  if (idade >= 18) Right(idade) else Left(\"Menor de idade\")",
            learningPoints = listOf(
                "Carregar mensagens de erro tipadas no tipo de retorno",
                "Evitar exceções para controle de fluxo esperado",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Sealed Traits e ADTs",
            summary = "Modele estados fechados de pagamento para garantir verificação exaustiva do compilador.",
            codeSnippet = "sealed trait StatusPagamento\ncase object Pendente extends StatusPagamento\ncase class Pago(codigo: String) extends StatusPagamento",
            learningPoints = listOf(
                "Construir Algebraic Data Types idiomáticos em Scala",
                "Combinar case object e case class sob sealed trait",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Composição com Future",
            summary = "Orquestre chamadas assíncronas com for-comprehension iniciando tarefas antes do yield.",
            codeSnippet = "val resumo = for {\n  perfil <- buscarPerfil(id)\n  pontos <- buscarXp(id)\n} yield s\"\${perfil.nome}: \$pontos XP\"",
            learningPoints = listOf(
                "Encadear Futures de forma linear e legível",
                "Combinar resultados assíncronos no bloco yield",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Acúmulo com FoldLeft",
            summary = "Percorra entradas validando com Either e acumule apenas os valores consistentes.",
            codeSnippet = "val somaValida = entradas.foldLeft(0) { (acc, item) =>\n  validarValor(item).fold(_ => acc, valor => acc + valor)\n}",
            learningPoints = listOf(
                "Reduzir coleções mantendo estado imutável no acumulador",
                "Tratar os dois ramos de Either com fold",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val typescriptUnit2 = buildUnit2Lessons(
    slug = "typescript",
    subtitle = "Tipos Avançados e Async",
    seeds = listOf(
        Unit2Seed(
            title = "Mapas Tipados com Record",
            summary = "Garanta cobertura completa de todas as chaves de uma union usando Record<K, V>.",
            codeSnippet = "type Nivel = \"basico\" | \"intermediario\" | \"avancado\";\nconst pesos: Record<Nivel, number> = { basico: 1, intermediario: 2, avancado: 3 };",
            learningPoints = listOf(
                "Exigir todas as chaves da union em objetos de configuração",
                "Evitar indexação livre com string genérica",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Checagem Exaustiva (never)",
            summary = "Use o tipo never no ramo final para detectar casos esquecidos em tempo de compilação.",
            codeSnippet = "function assertNever(valor: never): never {\n  throw new Error(`Caso não tratado: \${String(valor)}`);\n}",
            learningPoints = listOf(
                "Transformar novos casos de union em erro de compilação",
                "Proteger switches e if/else contra omissões futuras",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Keyof e Lookup Seguro",
            summary = "Restrinja parâmetros de propriedade às chaves reais de um objeto genérico com keyof.",
            codeSnippet = "function lerCampo<T, K extends keyof T>(obj: T, chave: K): T[K] {\n  return obj[chave];\n}",
            learningPoints = listOf(
                "Relacionar tipo de retorno ao tipo exato da chave",
                "Impedir acesso a propriedades inexistentes",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Cliente HTTP Genérico",
            summary = "Encapsule chamadas fetch com verificação de status HTTP e retorno tipado por Promise<T>.",
            codeSnippet = "async function fetchJson<T>(url: string): Promise<T> {\n  const res = await fetch(url);\n  if (!res.ok) throw new Error(`HTTP \${res.status}`);\n  return (await res.json()) as T;\n}",
            learningPoints = listOf(
                "Tratar respostas HTTP 4xx/5xx antes do parse JSON",
                "Parametrizar o contrato retornado com Generics",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val javascriptUnit2 = buildUnit2Lessons(
    slug = "javascript",
    subtitle = "Módulos, Map e Concorrência",
    seeds = listOf(
        Unit2Seed(
            title = "Coleções com Set e Map",
            summary = "Remova duplicatas instantaneamente com Set e armazene chaves rápidas em Map.",
            codeSnippet = "const tagsUnicas = [...new Set([\"js\", \"web\", \"js\"])];\nconst cache = new Map([[\"js\", 10], [\"ts\", 20]]);",
            learningPoints = listOf(
                "Deduplicar arrays em uma linha com Set e spread",
                "Usar Map quando chaves são dinâmicas ou frequentes",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Promise.allSettled",
            summary = "Execute chamadas independentes coletando sucessos mesmo quando alguma falha.",
            codeSnippet = "const resultados = await Promise.allSettled([buscarA(), buscarB()]);\nconst sucessos = resultados.filter((r) => r.status === \"fulfilled\");",
            learningPoints = listOf(
                "Evitar que uma Promise rejeitada cancele todo o lote",
                "Inspecionar status fulfilled e rejected no resultado",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: ?. e Nullish Coalescing",
            summary = "Navegue objetos profundos com segurança preservando zeros e falsos legítimos via ??.",
            codeSnippet = "const cidade = usuario?.endereco?.cidade ?? \"Não informada\";\nconst tentativas = config?.retries ?? 3;",
            learningPoints = listOf(
                "Diferenciar ?? de || ao lidar com 0 ou string vazia",
                "Evitar TypeError ao acessar objetos opcionais",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Debounce de Busca",
            summary = "Controle disparos frequentes agendando a execução apenas após pausa na digitação.",
            codeSnippet = "function debounce(fn, espera = 300) {\n  let timer;\n  return (...args) => { clearTimeout(timer); timer = setTimeout(() => fn(...args), espera); };\n}",
            learningPoints = listOf(
                "Aplicar closures para manter referência ao timer",
                "Reduzir chamadas redundantes em campos de filtro",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val htmlCssUnit2 = buildUnit2Lessons(
    slug = "html-css",
    subtitle = "Subgrid, Clamp e Animações",
    seeds = listOf(
        Unit2Seed(
            title = "Tipografia Fluida com clamp()",
            summary = "Defina tamanho mínimo, escala proporcional à viewport e teto máximo em uma linha.",
            codeSnippet = ".hero-title {\n  font-size: clamp(1.5rem, 3vw, 2.5rem);\n  line-height: 1.2;\n}",
            learningPoints = listOf(
                "Escalar títulos suavemente sem saltos entre breakpoints",
                "Garantir legibilidade mínima e máxima em qualquer tela",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Container Queries",
            summary = "Adapte componentes pela largura do próprio bloco pai em vez do tamanho da janela.",
            codeSnippet = ".painel { container-type: inline-size; }\n@container (min-width: 420px) {\n  .card { display: grid; grid-template-columns: 1fr auto; }\n}",
            learningPoints = listOf(
                "Criar componentes verdadeiramente modulares no layout",
                "Declarar contexto container-type: inline-size",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Prefers-Reduced-Motion",
            summary = "Respeite preferências de acessibilidade reduzindo animações para usuários sensíveis.",
            codeSnippet = "@media (prefers-reduced-motion: reduce) {\n  .animado { animation: none; transition: none; }\n}",
            learningPoints = listOf(
                "Adaptar movimento às configurações do sistema operacional",
                "Manter clareza visual mesmo sem transições",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Alinhamento com Subgrid",
            summary = "Compartilhe trilhas de linhas do grid pai para alinhar cabeçalhos e rodapés de cards.",
            codeSnippet = ".card-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }\n.card-item { display: grid; grid-row: span 3; grid-template-rows: subgrid; }",
            learningPoints = listOf(
                "Alinhar múltiplos cards mesmo com textos de tamanhos variados",
                "Combinar grid-row span com grid-template-rows: subgrid",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val reactUnit2 = buildUnit2Lessons(
    slug = "react",
    subtitle = "Reducers, Context e Memo",
    seeds = listOf(
        Unit2Seed(
            title = "Transições com useReducer",
            summary = "Concentra regras de atualização complexas em funções puras fáceis de testar.",
            codeSnippet = "type Action = { type: \"ADD_XP\"; amount: number } | { type: \"RESET\" };\nfunction xpReducer(state: number, action: Action): number {\n  return action.type === \"ADD_XP\" ? state + action.amount : 0;\n}",
            learningPoints = listOf(
                "Modelar eventos explícitos com union actions",
                "Separar lógica de estado do componente visual",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Hook com useMemo",
            summary = "Evite recalcular filtros pesados quando entradas não relacionadas mudam no render.",
            codeSnippet = "function useFilteredLessons(items: Lesson[], query: string) {\n  return useMemo(() => items.filter((l) => l.title.includes(query)), [items, query]);\n}",
            learningPoints = listOf(
                "Memoizar listas derivadas apenas com dependências exatas",
                "Reaproveitar lógica filtrada via custom hook",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Cleanup no useEffect",
            summary = "Aborte requisições pendentes quando o componente desmontar ou a busca mudar.",
            codeSnippet = "useEffect(() => {\n  const controller = new AbortController();\n  fetch(\"/api/tracks\", { signal: controller.signal });\n  return () => controller.abort();\n}, []);",
            learningPoints = listOf(
                "Prevenir race conditions e atualizações após unmount",
                "Retornar função de limpeza dentro do useEffect",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Contexto Tipado Seguro",
            summary = "Crie um hook consumidor que valida a presença do Provider e elimina checagens nulas.",
            codeSnippet = "const ProgressContext = createContext<ProgressState | null>(null);\nfunction useProgress() {\n  const ctx = useContext(ProgressContext);\n  if (!ctx) throw new Error(\"Use dentro de ProgressProvider\");\n  return ctx;\n}",
            learningPoints = listOf(
                "Falhar cedo quando o Provider estiver ausente",
                "Expor API limpa e tipada para componentes filhos",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val kotlinUnit2 = buildUnit2Lessons(
    slug = "kotlin",
    subtitle = "Coroutines e Sealed Types",
    seeds = listOf(
        Unit2Seed(
            title = "Sealed Interfaces para Estados",
            summary = "Represente estados exclusivos de tela para que o compilador valide todos os ramos.",
            codeSnippet = "sealed interface UiResult {\n    data object Loading : UiResult\n    data class Success(val xp: Int) : UiResult\n}",
            learningPoints = listOf(
                "Usar data object para estados sem parâmetros",
                "Garantir exaustividade em expressões when",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Paralelismo com async",
            summary = "Execute chamadas suspensas independentes em paralelo dentro de coroutineScope.",
            codeSnippet = "suspend fun carregarPainel(id: String) = coroutineScope {\n    val perfil = async { repo.buscarPerfil(id) }\n    val meta = async { repo.buscarMeta(id) }\n    perfil.await() to meta.await()\n}",
            learningPoints = listOf(
                "Combinar structured concurrency com coroutineScope",
                "Aguardar múltiplas tarefas com await()",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Operadores de Flow",
            summary = "Filtre e transforme fluxos assíncronos de eventos antes de entregá-los à UI.",
            codeSnippet = "val alertas = eventosFlow\n    .filter { it.critico }\n    .map { it.mensagem }",
            learningPoints = listOf(
                "Encadear operadores declarativos em Flow frio",
                "Manter transformações fora dos Composables",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: StateFlow com stateIn",
            summary = "Converta um Flow contínuo em StateFlow compartilhado e consciente do ciclo de vida.",
            codeSnippet = "val uiState: StateFlow<HomeUiState> = fonteFlow\n    .map { HomeUiState(itens = it) }\n    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())",
            learningPoints = listOf(
                "Economizar recursos usando WhileSubscribed(5000)",
                "Fornecer estado inicial explícito para a UI Compose",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val swiftUnit2 = buildUnit2Lessons(
    slug = "swift",
    subtitle = "Async/Await e Actors",
    seeds = listOf(
        Unit2Seed(
            title = "Chamadas Async e Throws",
            summary = "Escreva requisições de rede sequenciais e decodificação JSON com tratamento de erros.",
            codeSnippet = "func buscarTrilha(id: String) async throws -> Trilha {\n    let (data, _) = try await URLSession.shared.data(from: endpoint(id))\n    return try JSONDecoder().decode(Trilha.self, from: data)\n}",
            learningPoints = listOf(
                "Combinar async e throws em funções assíncronas",
                "Decodificar modelos Codable com JSONDecoder",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Concorrência com async let",
            summary = "Dispare duas chamadas em paralelo e aguarde os dois resultados em uma tupla.",
            codeSnippet = "async let perfil = servico.obterPerfil()\nasync let ranking = servico.obterRanking()\nlet painel = try await (perfil, ranking)",
            learningPoints = listOf(
                "Iniciar tarefas concorrentes sem TaskGroup manual",
                "Aguardar resultados combinados com try await",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Estado Seguro com Actor",
            summary = "Elimine condições de corrida isolando mutações concorrentes dentro de um actor.",
            codeSnippet = "actor PlacarXp {\n    private(set) var total = 0\n    func adicionar(_ pontos: Int) { total += pontos }\n}",
            learningPoints = listOf(
                "Proteger estado mutável com isolamento do compilador",
                "Substituir filas DispatchQueue manuais por actor",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: ViewModel com @MainActor",
            summary = "Garanta atualizações de interface na thread principal usando @MainActor e defer.",
            codeSnippet = "@MainActor\nfinal class TrilhaViewModel: ObservableObject {\n    @Published var carregando = false\n    func recarregar() async { carregando = true; defer { carregando = false } }\n}",
            learningPoints = listOf(
                "Assegurar mutações de @Published na Main Thread",
                "Usar defer para restaurar estado ao sair da função",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val dartUnit2 = buildUnit2Lessons(
    slug = "dart",
    subtitle = "Isolates, Mixins e Estado",
    seeds = listOf(
        Unit2Seed(
            title = "Sealed Classes no Dart 3",
            summary = "Modele estados de tela fechados permitindo exaustividade direta em expressões switch.",
            codeSnippet = "sealed class Estado {}\nclass Carregando extends Estado {}\nclass Pronto extends Estado { final int xp; Pronto(this.xp); }",
            learningPoints = listOf(
                "Construir hierarquias fechadas com sealed class",
                "Deixar o analisador validar todos os subtipos",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Paralelismo com Future.wait",
            summary = "Aguarde múltiplas requisições assíncronas simultâneas reduzindo o tempo de carregamento.",
            codeSnippet = "final resultados = await Future.wait([\n  carregarPerfil(),\n  carregarProgresso(),\n]);",
            learningPoints = listOf(
                "Agrupar Futures independentes em uma lista",
                "Obter resultados ordenados quando todos concluírem",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Mixins Reutilizáveis",
            summary = "Compartilhe regras utilitárias entre classes distintas com mixin sem herança profunda.",
            codeSnippet = "mixin ValidadorTexto {\n  bool naoVazio(String valor) => valor.trim().isNotEmpty;\n}",
            learningPoints = listOf(
                "Compor comportamentos reutilizáveis via with",
                "Manter mixins pequenos e sem estado complexo",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Parse em Isolate",
            summary = "Execute decodificação pesada fora da UI thread usando Isolate.run para manter fluidez.",
            codeSnippet = "Future<List<String>> extrairNomes(String jsonBruto) {\n  return Isolate.run(() => (jsonDecode(jsonBruto) as List).cast<String>());\n}",
            learningPoints = listOf(
                "Evitar engasgos na animação de frames Flutter",
                "Delegar processamento intensivo com Isolate.run",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val reactNativeUnit2 = buildUnit2Lessons(
    slug = "react-native",
    subtitle = "Navegação e Persistência",
    seeds = listOf(
        Unit2Seed(
            title = "Área Segura com SafeAreaView",
            summary = "Respeite recortes de câmera e barras do sistema mantendo o conteúdo visível.",
            codeSnippet = "<SafeAreaView style={styles.container}>\n  <Text style={styles.title}>Trilha Mobile</Text>\n</SafeAreaView>",
            learningPoints = listOf(
                "Proteger bordas superiores e inferiores em iOS e Android",
                "Aplicar flex: 1 no contêiner raiz da tela",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Persistência com AsyncStorage",
            summary = "Grave e recupere o progresso local serializando objetos JSON no armazenamento do app.",
            codeSnippet = "await AsyncStorage.setItem(\"kodora:xp\", JSON.stringify({ xp: 120 }));\nconst raw = await AsyncStorage.getItem(\"kodora:xp\");\nconst saved = raw ? JSON.parse(raw) : { xp: 0 };",
            learningPoints = listOf(
                "Serializar estruturas antes de salvar em chave-valor",
                "Definir estado padrão quando a chave não existir",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Estabilidade com useCallback",
            summary = "Memoize a função renderItem para evitar recriação de referências na FlatList.",
            codeSnippet = "const renderLesson = useCallback(\n  ({ item }: { item: Lesson }) => <LessonCard item={item} />,\n  [],\n);",
            learningPoints = listOf(
                "Manter identidade estável de callbacks em listas",
                "Tipar corretamente o parâmetro item do renderItem",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Pull-to-Refresh Nativo",
            summary = "Integre RefreshControl na FlatList sincronizando o indicador nativo com a atualização.",
            codeSnippet = "<FlatList\n  data={lessons}\n  refreshControl={<RefreshControl refreshing={loading} onRefresh={recarregar} />}\n  renderItem={renderLesson}\n/>",
            learningPoints = listOf(
                "Controlar estado booleano de recarregamento na lista",
                "Oferecer gesto nativo familiar ao usuário mobile",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val bashUnit2 = buildUnit2Lessons(
    slug = "bash",
    subtitle = "Pipelines, Trap e Automação",
    seeds = listOf(
        Unit2Seed(
            title = "Limpeza Garantida com Trap",
            summary = "Remova diretórios temporários automaticamente ao sair do script com trap EXIT.",
            codeSnippet = "TMP_DIR=\"\$(mktemp -d)\"\ntrap 'rm -rf \"\$TMP_DIR\"' EXIT\ncp config.json \"\$TMP_DIR/config.json\"",
            learningPoints = listOf(
                "Criar diretórios temporários seguros com mktemp -d",
                "Executar limpeza mesmo em saídas por erro",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Flags com getopts",
            summary = "Interprete opções de linha de comando como -e e -p de forma padronizada.",
            codeSnippet = "while getopts \"e:p:\" opt; do\n  case \"\$opt\" in\n    e) ENV=\"\$OPTARG\" ;;\n    p) PORT=\"\$OPTARG\" ;;\n  esac\ndone",
            learningPoints = listOf(
                "Aceitar parâmetros curtos com argumentos em scripts",
                "Ler o valor da flag atual pela variável OPTARG",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Arrays e Serviços",
            summary = "Itere sobre listas de serviços protegendo elementos com aspas e expansão [@].",
            codeSnippet = "SERVICOS=(\"auth-api\" \"billing-worker\" \"gateway\")\nfor svc in \"\${SERVICOS[@]}\"; do\n  systemctl is-active --quiet \"\$svc\" && echo \"\$svc ok\"\ndone",
            learningPoints = listOf(
                "Preservar itens inteiros do array com \"\${ARRAY[@]}\"",
                "Verificar status silencioso de daemons no systemd",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Backup e Retenção",
            summary = "Gere arquivos compactados datados e remova backups mais antigos que 7 dias.",
            codeSnippet = "ARQUIVO=\"backup-\$(date +%F).tar.gz\"\ntar -czf \"/backups/\$ARQUIVO\" /var/www/app\nfind /backups -name \"backup-*.tar.gz\" -mtime +7 -delete",
            learningPoints = listOf(
                "Padronizar nomes com data ISO usando date +%F",
                "Automatizar política de retenção com find -mtime",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val terraformUnit2 = buildUnit2Lessons(
    slug = "terraform",
    subtitle = "Módulos e State Remoto",
    seeds = listOf(
        Unit2Seed(
            title = "Backend Remoto em S3",
            summary = "Centralize o arquivo de estado fora da máquina local para trabalhar em equipe.",
            codeSnippet = "terraform {\n  backend \"s3\" {\n    bucket = \"kodora-tfstate-prod\"\n    key    = \"network/terraform.tfstate\"\n    region = \"sa-east-1\"\n  }\n}",
            learningPoints = listOf(
                "Separar chaves de state por camada de infraestrutura",
                "Evitar conflitos locais mantendo estado compartilhado",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Reuso com Módulos",
            summary = "Encapsule redes e recursos recorrentes consumindo módulos com entradas claras.",
            codeSnippet = "module \"vpc_producao\" {\n  source = \"./modules/vpc\"\n  cidr   = \"10.0.0.0/16\"\n  env    = var.env\n}",
            learningPoints = listOf(
                "Reduzir duplicação de código HCL entre ambientes",
                "Parametrizar módulos por variáveis explícitas",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Blocos Dynamic",
            summary = "Gere blocos internos repetidos como regras de entrada a partir de uma lista.",
            codeSnippet = "dynamic \"ingress\" {\n  for_each = var.portas_abertas\n  content {\n    from_port = ingress.value\n    to_port   = ingress.value\n    protocol  = \"tcp\"\n  }\n}",
            learningPoints = listOf(
                "Evitar dezenas de blocos ingress copiados à mão",
                "Iterar sobre valores usando nome_bloco.value",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Validação de Variável",
            summary = "Bloqueie valores inválidos no terraform plan adicionando regras em blocos validation.",
            codeSnippet = "variable \"env\" {\n  type = string\n  validation {\n    condition     = contains([\"staging\", \"prod\"], var.env)\n    error_message = \"Use staging ou prod.\"\n  }\n}",
            learningPoints = listOf(
                "Validar entradas antes de tentar provisionar recursos",
                "Escrever mensagens de erro objetivas para o time",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val cppUnit2 = buildUnit2Lessons(
    slug = "cpp",
    subtitle = "Templates, Move e Threads",
    seeds = listOf(
        Unit2Seed(
            title = "Move Semantics e std::move",
            summary = "Transfira a posse de buffers internos evitando cópias pesadas de memória.",
            codeSnippet = "std::vector<int> origem = {10, 20, 30};\nstd::vector<int> destino = std::move(origem);",
            learningPoints = listOf(
                "Transferir recursos em tempo constante com std::move",
                "Evitar uso do objeto movido sem reinicializá-lo",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Templates com Concepts",
            summary = "Restrinja parâmetros genéricos no C++20 usando concepts da biblioteca padrão.",
            codeSnippet = "template <std::integral T>\nT dobro(T valor) {\n    return valor * 2;\n}",
            learningPoints = listOf(
                "Exigir restrições semânticas direto na assinatura",
                "Obter erros de compilação curtos com concepts",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Busca com find em Mapas",
            summary = "Consulte valores em std::unordered_map sem criar entradas vazias acidentalmente.",
            codeSnippet = "std::unordered_map<std::string, int> xp = {{\"cpp\", 120}};\nif (auto it = xp.find(\"cpp\"); it != xp.end()) {\n    std::cout << it->second << '\\n';\n}",
            learningPoints = listOf(
                "Preferir find() ao operador [] em consultas somente leitura",
                "Limitar o escopo do iterador dentro do if com inicializador",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Mutex com scoped_lock",
            summary = "Proteja regiões críticas entre threads garantindo destravamento automático por RAII.",
            codeSnippet = "std::mutex mtx;\nint total = 0;\n{\n    std::scoped_lock lock(mtx);\n    total += 25;\n}",
            learningPoints = listOf(
                "Nunca chamar lock/unlock manualmente sem RAII",
                "Usar std::scoped_lock para evitar deadlocks",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val juliaUnit2 = buildUnit2Lessons(
    slug = "julia",
    subtitle = "Macros, Paralelismo e Tipos",
    seeds = listOf(
        Unit2Seed(
            title = "Structs Paramétricas",
            summary = "Defina tipos genéricos especializados em código de máquina pelo compilador JIT.",
            codeSnippet = "struct Vetor2D{T <: Real}\n    x::T\n    y::T\nend",
            learningPoints = listOf(
                "Restringir tipos paramétricos com subtipagem <:",
                "Evitar campos abstratos para manter máxima velocidade",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Prática: Fatias com @view",
            summary = "Crie referências sem cópia para submatrizes usando a macro @view.",
            codeSnippet = "matriz = [1.0 2.0 3.0; 4.0 5.0 6.0]\nfatia = @view matriz[:, 2:3]\nsoma = sum(fatia)",
            learningPoints = listOf(
                "Evitar alocações ao fatiar matrizes grandes",
                "Combinar @view com reduções numéricas como sum()",
            ),
            estimatedMinutes = 6,
        ),
        Unit2Seed(
            title = "Revisão: Paralelismo em CPU",
            summary = "Distribua iterações independentes entre múltiplas threads com Threads.@threads.",
            codeSnippet = "resultados = zeros(Float64, 4)\nThreads.@threads for i in 1:4\n    resultados[i] = sqrt(i * 10.0)\nend",
            learningPoints = listOf(
                "Pré-alocar saída tipada antes do loop paralelo",
                "Evitar escrita concorrente no mesmo índice do vetor",
            ),
            estimatedMinutes = 5,
        ),
        Unit2Seed(
            title = "Desafio: Medição com @elapsed",
            summary = "Encapsule cálculos numéricos em funções e meça o tempo real de execução.",
            codeSnippet = "function simular(n::Int)\n    dados = rand(n)\n    return sum(dados .^ 2)\nend\ntempo = @elapsed simular(100_000)",
            learningPoints = listOf(
                "Evitar benchmarking no escopo global em Julia",
                "Medir tempo em segundos usando a macro @elapsed",
            ),
            estimatedMinutes = 7,
        ),
    ),
)
