package com.kodora.app.features.home.model

import com.kodora.app.features.auth.model.TargetLanguage

/**
 * Modelo estático de uma lição no catálogo de trilhas do Kodora.
 */
data class LessonTemplate(
    val id: String,
    val number: String,
    val title: String,
    val summary: String,
    val codeSnippet: String,
    val learningPoints: List<String>,
    val kind: LessonNodeKind,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val unitNumber: Int = 1,
    val unitTitle: String = "",
)

/**
 * Representa a trilha completa de uma linguagem com suas 12 lições em duas unidades.
 */
data class LanguageTrack(
    val language: TargetLanguage,
    val unitTitle: String,
    val unitTagline: String,
    val lessons: List<LessonTemplate>,
)

/**
 * Catálogo central com as trilhas práticas em português para todas as 21 linguagens suportadas.
 */
object CourseCatalog {

    fun trackFor(language: TargetLanguage): LanguageTrack = when (language) {
        TargetLanguage.JAVA -> javaTrack
        TargetLanguage.CSHARP -> csharpTrack
        TargetLanguage.PYTHON -> pythonTrack
        TargetLanguage.NODEJS -> nodejsTrack
        TargetLanguage.GO -> goTrack
        TargetLanguage.SQL -> sqlTrack
        TargetLanguage.PYSPARK -> pysparkTrack
        TargetLanguage.R -> rTrack
        TargetLanguage.SCALA -> scalaTrack
        TargetLanguage.TYPESCRIPT -> typescriptTrack
        TargetLanguage.JAVASCRIPT -> javascriptTrack
        TargetLanguage.HTML_CSS -> htmlCssTrack
        TargetLanguage.REACT -> reactTrack
        TargetLanguage.KOTLIN -> kotlinTrack
        TargetLanguage.SWIFT -> swiftTrack
        TargetLanguage.DART -> dartTrack
        TargetLanguage.REACT_NATIVE -> reactNativeTrack
        TargetLanguage.BASH -> bashTrack
        TargetLanguage.TERRAFORM -> terraformTrack
        TargetLanguage.CPP -> cppTrack
        TargetLanguage.JULIA -> juliaTrack
    }

    fun allTracks(): List<LanguageTrack> = TargetLanguage.entries.map(::trackFor)
}

private data class LessonSeed(
    val title: String,
    val summary: String,
    val codeSnippet: String,
    val learningPoints: List<String>,
    val estimatedMinutes: Int,
)

// Padroniza a sequência 01..08 (2 aulas, 1 prática, 2 aulas, 1 prática, 1 revisão, 1 desafio) em todas as trilhas.
private val STANDARD_KINDS = listOf(
    LessonNodeKind.LESSON to 20,
    LessonNodeKind.LESSON to 20,
    LessonNodeKind.PRACTICE to 25,
    LessonNodeKind.LESSON to 20,
    LessonNodeKind.LESSON to 20,
    LessonNodeKind.PRACTICE to 25,
    LessonNodeKind.REVIEW to 30,
    LessonNodeKind.CHECKPOINT to 50,
)

private fun buildTrack(
    language: TargetLanguage,
    slug: String,
    unitTitle: String,
    unitTagline: String,
    seeds: List<LessonSeed>,
): LanguageTrack {
    require(seeds.size == STANDARD_KINDS.size) {
        "A trilha $slug deve ter exatamente ${STANDARD_KINDS.size} lições."
    }

    val unit1Title = "Unidade 1 · $unitTitle"
    val unit1Lessons = seeds.mapIndexed { index, seed ->
        val number = (index + 1).toString().padStart(2, '0')
        val (kind, xpReward) = STANDARD_KINDS[index]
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
            unitNumber = 1,
            unitTitle = unit1Title,
        )
    }

    val (_, unit2Lessons) = unit2LessonsFor(language)

    return LanguageTrack(
        language = language,
        unitTitle = unitTitle,
        unitTagline = unitTagline,
        lessons = unit1Lessons + unit2Lessons,
    )
}

private val javaTrack = buildTrack(
    language = TargetLanguage.JAVA,
    slug = "java",
    unitTitle = "Fundamentos Java & APIs",
    unitTagline = "Tipagem forte, records imutáveis, coleções e Streams no dia a dia de backend.",
    seeds = listOf(
        LessonSeed(
            title = "Variáveis e Tipos Fortes",
            summary = "Declare constantes locais com final e inferência var mantendo a legibilidade do código.",
            codeSnippet = "final String servico = \"pagamentos\";\nfinal int tentativasMax = 3;\nfinal var ativo = true;",
            learningPoints = listOf(
                "Diferenciar final de variáveis reatribuíveis",
                "Aplicar inferência com var apenas quando o tipo é óbvio",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Records para DTOs Imutáveis",
            summary = "Modele objetos de transferência de dados enxutos sem escrever getters ou equals na mão.",
            codeSnippet = "public record PedidoDTO(\n    String id,\n    double total,\n    boolean pago\n) {}",
            learningPoints = listOf(
                "Substituir classes verbosas por record",
                "Garantir imutabilidade entre camadas da API",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Validação de Entrada",
            summary = "Proteja regras de negócio usando retorno antecipado e exceções claras antes de processar.",
            codeSnippet = "if (pedido.total() <= 0) {\n    throw new IllegalArgumentException(\"Total inválido\");\n}\nreturn \"Pedido aceito\";",
            learningPoints = listOf(
                "Validar pré-condições no início do método",
                "Lançar exceções semânticas com mensagens úteis",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Listas e Mapas Imutáveis",
            summary = "Inicialize rotas e configurações rapidamente usando List.of e Map.of sem mutação acidental.",
            codeSnippet = "var rotas = List.of(\"/health\", \"/orders\");\nvar portas = Map.of(\"http\", 8080, \"admin\", 9090);",
            learningPoints = listOf(
                "Criar coleções seguras com fábricas modernas do Java",
                "Consultar valores em mapas por chave sem loops",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Streams para Filtragem e Soma",
            summary = "Transforme e agregue listas de pedidos de forma declarativa usando a Stream API.",
            codeSnippet = "double receita = pedidos.stream()\n    .filter(PedidoDTO::pago)\n    .mapToDouble(PedidoDTO::total)\n    .sum();",
            learningPoints = listOf(
                "Encadear filter e mapToDouble sem variáveis temporárias",
                "Usar method references para deixar o pipeline limpo",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Tratamento com Optional",
            summary = "Evite NullPointerException ao buscar entidades que podem não existir no banco.",
            codeSnippet = "String nome = buscarCliente(id)\n    .map(Cliente::nome)\n    .orElse(\"Visitante\");",
            learningPoints = listOf(
                "Transformar valores opcionais com map",
                "Definir valores padrão seguros com orElse",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Records e Streams",
            summary = "Revise como combinar modelos imutáveis, coleções seguras e pipelines de filtragem.",
            codeSnippet = "var idsPagos = pedidos.stream()\n    .filter(PedidoDTO::pago)\n    .map(PedidoDTO::id)\n    .toList();",
            learningPoints = listOf(
                "Consolidar o uso de toList() no Java moderno",
                "Identificar quando usar Optional em retornos de repositório",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Resumo de Faturamento",
            summary = "Calcule o total faturado e a quantidade de pedidos aprovados em um fluxo completo.",
            codeSnippet = "var pagos = pedidos.stream().filter(p -> p.pago() && p.total() > 0).toList();\ndouble total = pagos.stream().mapToDouble(PedidoDTO::total).sum();\nSystem.out.println(pagos.size() + \" pedidos: R$ \" + total);",
            learningPoints = listOf(
                "Combinar múltiplos predicados em um filtro claro",
                "Produzir métricas resumidas sem alterar a lista original",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val csharpTrack = buildTrack(
    language = TargetLanguage.CSHARP,
    slug = "csharp",
    unitTitle = "C# Moderno & .NET",
    unitTagline = "Records, LINQ, null-safety e endpoints minimalistas no ecossistema .NET.",
    seeds = listOf(
        LessonSeed(
            title = "Variáveis e Interpolação",
            summary = "Declare constantes e utilize strings interpoladas para montar mensagens e logs limpos.",
            codeSnippet = "const string ambiente = \"Producao\";\nvar porta = 5000;\nConsole.WriteLine(\$\"API {ambiente} na porta {porta}\");",
            learningPoints = listOf(
                "Aplicar const para valores conhecidos em compilação",
                "Formatar texto com interpolação \$",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Records e Modelos de Domínio",
            summary = "Crie entidades imutáveis em uma única linha com igualdade por valor no C#.",
            codeSnippet = "public record Produto(\n    string Sku,\n    decimal Preco\n);",
            learningPoints = listOf(
                "Definir records posicionais concisos",
                "Usar decimal para valores monetários sem erro de arredondamento",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Switch Expression",
            summary = "Mapeie estados de pagamento sem blocos switch verbosos usando expressões diretas.",
            codeSnippet = "var mensagem = status switch {\n    \"PAGO\" => \"Aprovado\",\n    \"PENDENTE\" => \"Aguardando\",\n    _ => \"Desconhecido\"\n};",
            learningPoints = listOf(
                "Usar pattern matching moderno no C#",
                "Garantir fallback explícito com o descarte _",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Consultas com LINQ",
            summary = "Filtre e projete coleções em memória usando Where, OrderBy e Select.",
            codeSnippet = "var emails = usuarios\n    .Where(u => u.Ativo)\n    .Select(u => u.Email)\n    .ToList();",
            learningPoints = listOf(
                "Escrever consultas legíveis em coleções com LINQ",
                "Materializar resultados com ToList()",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Null-Safety na Prática",
            summary = "Controle referências anuláveis com ? e forneça fallback com o operador ??.",
            codeSnippet = "string? apelido = usuario.Apelido;\nstring exibicao = apelido ?? usuario.Nome;",
            learningPoints = listOf(
                "Sinalizar campos opcionais com nullable reference types",
                "Simplificar valores padrão usando coalescência nula",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Rota em Minimal API",
            summary = "Exponha um endpoint HTTP GET limpo retornando JSON tipado no ASP.NET Core.",
            codeSnippet = "app.MapGet(\"/saude\", () =>\n    Results.Ok(new { status = \"online\" })\n);",
            learningPoints = listOf(
                "Configurar rotas enxutas com MapGet",
                "Retornar códigos HTTP explícitos via Results",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: LINQ e Records",
            summary = "Consolide consultas declarativas e modelagem segura com tipos numéricos corretos.",
            codeSnippet = "decimal soma = itens\n    .Where(i => i.Preco > 10m)\n    .Sum(i => i.Preco);",
            learningPoints = listOf(
                "Combinar filtragem e agregação numérica no LINQ",
                "Evitar mutação de listas durante transformações",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Vitrine Ordenada",
            summary = "Filtre produtos por faixa de preço, ordene do menor ao maior e formate a saída.",
            codeSnippet = "var vitrine = produtos\n    .Where(p => p.Preco <= 200m)\n    .OrderBy(p => p.Preco)\n    .Select(p => \$\"{p.Sku}: R\$ {p.Preco}\");",
            learningPoints = listOf(
                "Encadear filtro, ordenação e projeção com LINQ",
                "Formatar saída amigável para resposta de API",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val pythonTrack = buildTrack(
    language = TargetLanguage.PYTHON,
    slug = "python",
    unitTitle = "Python Prático & Dados",
    unitTagline = "Sintaxe expressiva, coleções, type hints e automação limpa.",
    seeds = listOf(
        LessonSeed(
            title = "Variáveis e F-Strings",
            summary = "Crie variáveis claras e formate mensagens dinâmicas com f-strings idiomáticas.",
            codeSnippet = "projeto = \"kodora-api\"\nversao = 2\nprint(f\"{projeto} v{versao} pronto\")",
            learningPoints = listOf(
                "Nomear variáveis no padrão snake_case",
                "Interpolar expressões diretamente em f-strings",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Listas e List Comprehension",
            summary = "Filtre e transforme listas em uma única expressão legível sem laços longos.",
            codeSnippet = "precos = [100, 250, 80]\ncom_desconto = [p * 0.9 for p in precos if p >= 100]",
            learningPoints = listOf(
                "Substituir loops simples por list comprehension",
                "Aplicar condição de filtro dentro da compreensão",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Dicionários Seguros",
            summary = "Leia chaves opcionais com .get() para evitar KeyError ao processar payloads JSON.",
            codeSnippet = "config = {\"timeout\": 30, \"retries\": 3}\nmodo = config.get(\"modo\", \"padrao\")",
            learningPoints = listOf(
                "Estruturar dados chave-valor em dicionários",
                "Fornecer valor padrão na leitura com .get()",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Funções com Type Hints",
            summary = "Documente entradas e saídas das funções com anotações de tipo e valores padrão.",
            codeSnippet = "def calcular_taxa(valor: float, aliquota: float = 0.05) -> float:\n    return round(valor * aliquota, 2)",
            learningPoints = listOf(
                "Anotar parâmetros e tipo de retorno em funções",
                "Definir argumentos opcionais com valor padrão",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Tratamento de Exceções",
            summary = "Capture falhas esperadas de conversão usando blocos try/except específicos.",
            codeSnippet = "try:\n    porta = int(entrada)\nexcept ValueError:\n    porta = 8080",
            learningPoints = listOf(
                "Evitar except genérico capturando o tipo específico",
                "Manter fluxo previsível quando a entrada falha",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Contagem de Logs",
            summary = "Agrupe códigos HTTP em um dicionário de contagem para resumir tráfego de API.",
            codeSnippet = "contagem: dict[int, int] = {}\nfor code in [200, 404, 200]:\n    contagem[code] = contagem.get(code, 0) + 1",
            learningPoints = listOf(
                "Acumular ocorrências usando dicionários",
                "Inicializar contadores com segurança em um passo",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Código Pythonico",
            summary = "Integre compreensões de lista, dicionários e f-strings em consultas em memória.",
            codeSnippet = "ativos = [u[\"nome\"] for u in usuarios if u.get(\"ativo\")]\nprint(f\"{len(ativos)} usuários ativos\")",
            learningPoints = listOf(
                "Combinar filtragem e projeção em compreensões",
                "Verificar chaves booleanas com segurança",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Relatório de Vendas",
            summary = "Escreva uma função tipada que filtra pedidos pagos e soma o faturamento líquido.",
            codeSnippet = "def faturamento(pedidos: list[dict]) -> float:\n    validos = [p[\"valor\"] for p in pedidos if p.get(\"pago\")]\n    return round(sum(validos), 2)",
            learningPoints = listOf(
                "Processar coleções de dicionários com clareza",
                "Retornar resultado numérico agregado com precisão",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val nodejsTrack = buildTrack(
    language = TargetLanguage.NODEJS,
    slug = "nodejs",
    unitTitle = "Node.js com TypeScript",
    unitTagline = "APIs assíncronas, tipagem de payloads e tratamento confiável de requisições.",
    seeds = listOf(
        LessonSeed(
            title = "Interfaces de Payload",
            summary = "Defina contratos de entrada explícitos para validar e documentar rotas da API.",
            codeSnippet = "interface CreateUserInput {\n  name: string;\n  email: string;\n}",
            learningPoints = listOf(
                "Modelar corpos de requisição com interface",
                "Evitar propriedades implícitas ou uso de any",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Fluxo Assíncrono com Async/Await",
            summary = "Consulte bancos e serviços mantendo a leitura linear e sem callbacks aninhados.",
            codeSnippet = "async function fetchProfile(id: string) {\n  const user = await repo.findById(id);\n  return user ?? null;\n}",
            learningPoints = listOf(
                "Usar async/await sobre Promises",
                "Tratar ausência de registro com retorno explícito",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Validação de Entrada",
            summary = "Normalize texto de entrada e interrompa o fluxo cedo diante de dados inválidos.",
            codeSnippet = "const email = input.email.trim().toLowerCase();\nif (!email.includes(\"@\")) {\n  throw new Error(\"E-mail inválido\");\n}",
            learningPoints = listOf(
                "Sanitizar strings antes de persistir",
                "Aplicar fail-fast em regras de validação",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Consultas em Paralelo",
            summary = "Reduza o tempo de resposta disparando chamadas independentes com Promise.all.",
            codeSnippet = "const [perfil, pedidos] = await Promise.all([\n  buscarPerfil(userId),\n  listarPedidos(userId),\n]);",
            learningPoints = listOf(
                "Evitar await sequencial quando não há dependência",
                "Desestruturar resultados paralelos com segurança de tipos",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Tratamento de Erros HTTP",
            summary = "Mapeie exceções em respostas JSON consistentes com status HTTP adequados.",
            codeSnippet = "try {\n  return res.status(200).json(dados);\n} catch {\n  return res.status(500).json({ error: \"Falha interna\" });\n}",
            learningPoints = listOf(
                "Padronizar corpo de erro da API",
                "Separar códigos 4xx de falhas inesperadas 500",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Health Check da API",
            summary = "Construa um endpoint leve de monitoramento retornando disponibilidade e uptime.",
            codeSnippet = "app.get(\"/health\", (_req, res) => {\n  res.json({ ok: true, uptime: Math.round(process.uptime()) });\n});",
            learningPoints = listOf(
                "Expor métricas básicas de saúde do processo Node",
                "Nomear parâmetros não usados com prefixo _",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Rotas Tipadas",
            summary = "Revise como combinar validação de entrada, concorrência e resposta tipada.",
            codeSnippet = "const itens = await repo.listActive();\nreturn { total: itens.length, itens };",
            learningPoints = listOf(
                "Estruturar respostas previsíveis para clientes mobile/web",
                "Manter camadas de rota e repositório separadas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Serviço de Checkout",
            summary = "Carregue todos os itens do carrinho em paralelo e calcule o total do pedido.",
            codeSnippet = "async function fecharPedido(ids: string[]): Promise<number> {\n  const produtos = await Promise.all(ids.map(buscarProduto));\n  return produtos.reduce((acc, p) => acc + p.preco, 0);\n}",
            learningPoints = listOf(
                "Orquestrar múltiplas Promises tipadas",
                "Agregar resultados assíncronos com reduce",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val goTrack = buildTrack(
    language = TargetLanguage.GO,
    slug = "go",
    unitTitle = "Go Essencial & Concorrência",
    unitTagline = "Structs simples, retorno explícito de erros e concorrência com goroutines.",
    seeds = listOf(
        LessonSeed(
            title = "Variáveis e Declaração Curta",
            summary = "Use inferência com := em funções locais e constantes para valores fixos.",
            codeSnippet = "const porta = \":8080\"\nservico := \"auth-service\"\nfmt.Println(servico, porta)",
            learningPoints = listOf(
                "Diferenciar const de atribuição curta :=",
                "Manter pacotes e funções enxutos desde o início",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Structs e Métodos",
            summary = "Agrupe dados coesos em structs e associe comportamento com value receivers.",
            codeSnippet = "type Conta struct { Titular string; Saldo float64 }\nfunc (c Conta) Ativa() bool { return c.Saldo >= 0 }",
            learningPoints = listOf(
                "Modelar entidades sem herança de classes",
                "Definir métodos diretamente sobre structs",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Retorno de Erros",
            summary = "Trate falhas logo após a chamada seguindo o padrão idiomático (valor, err).",
            codeSnippet = "valor, err := strconv.Atoi(entrada)\nif err != nil {\n    return 0, fmt.Errorf(\"número inválido: %w\", err)\n}",
            learningPoints = listOf(
                "Verificar err != nil imediatamente após a operação",
                "Enriquecer contexto de erro usando %w",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Slices e Maps",
            summary = "Expanda slices com append e verifique presença de chave em mapas com ok.",
            codeSnippet = "rotas := []string{\"/health\", \"/metrics\"}\nrotas = append(rotas, \"/orders\")\ncodigo, ok := statusMap[\"api\"]",
            learningPoints = listOf(
                "Trabalhar com slices dinâmicos em Go",
                "Evitar leituras ambíguas de zero-value com idiom comma-ok",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Goroutines e Channels",
            summary = "Execute trabalho paralelo com go e sincronize resultados sem travas manuais.",
            codeSnippet = "ch := make(chan string, 1)\ngo func() { ch <- \"concluido\" }()\nresultado := <-ch",
            learningPoints = listOf(
                "Disparar funções concorrentes leves com go",
                "Comunicar goroutines usando canais tipados",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Handler HTTP Nativo",
            summary = "Suba um endpoint web usando apenas a biblioteca padrão net/http.",
            codeSnippet = "http.HandleFunc(\"/ping\", func(w http.ResponseWriter, r *http.Request) {\n    w.Write([]byte(\"pong\"))\n})",
            learningPoints = listOf(
                "Escrever handlers HTTP sem frameworks externos",
                "Enviar respostas diretamente no ResponseWriter",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Idiomas de Go",
            summary = "Reforce retornos antecipados, validação de slices e clareza na assinatura das funções.",
            codeSnippet = "if len(itens) == 0 {\n    return errors.New(\"lista vazia\")\n}",
            learningPoints = listOf(
                "Aplicar early return para evitar blocos aninhados",
                "Criar erros claros com o pacote errors",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Processamento Paralelo",
            summary = "Processe uma lista de tarefas em goroutines e colete os resultados pelo canal.",
            codeSnippet = "jobs := []int{1, 2, 3}\nch := make(chan int, len(jobs))\nfor _, j := range jobs { go func(n int) { ch <- n * 2 }(j) }",
            learningPoints = listOf(
                "Dimensionar canal com buffer para evitar bloqueio",
                "Passar parâmetro explícito para closures concorrentes",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val sqlTrack = buildTrack(
    language = TargetLanguage.SQL,
    slug = "sql",
    unitTitle = "Fundamentos de SQL",
    unitTagline = "Consultas precisas, filtros, agregações e junções em bancos relacionais.",
    seeds = listOf(
        LessonSeed(
            title = "Consultas com SELECT",
            summary = "Busque apenas as colunas necessárias para reduzir tráfego e deixar a query legível.",
            codeSnippet = "SELECT nome, email\nFROM usuarios\nLIMIT 20;",
            learningPoints = listOf(
                "Selecionar colunas explícitas em vez de SELECT *",
                "Limitar volume retornado com LIMIT",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Aliases e Ordenação",
            summary = "Renomeie colunas na saída com AS e ordene registros recentes primeiro.",
            codeSnippet = "SELECT nome AS cliente, criado_em\nFROM usuarios\nORDER BY criado_em DESC;",
            learningPoints = listOf(
                "Padronizar nomes de saída com aliases",
                "Classificar resultados em ordem ascendente ou descendente",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Filtro com WHERE",
            summary = "Combine condições lógicas para localizar pedidos aprovados acima de um valor.",
            codeSnippet = "SELECT id, total\nFROM pedidos\nWHERE status = 'PAGO' AND total >= 100;",
            learningPoints = listOf(
                "Filtrar linhas antes da ordenação ou agregação",
                "Combinar operadores AND, OR e comparações numéricas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Agrupando com GROUP BY",
            summary = "Resuma tabelas por categoria utilizando COUNT, SUM e AVG.",
            codeSnippet = "SELECT categoria, COUNT(*) AS qtd, SUM(preco) AS total\nFROM produtos\nGROUP BY categoria;",
            learningPoints = listOf(
                "Calcular métricas agregadas por grupo",
                "Alinhar colunas do SELECT com o GROUP BY",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Combinando Tabelas com JOIN",
            summary = "Conecte pedidos e clientes através da chave estrangeira mantendo a integridade.",
            codeSnippet = "SELECT p.id, u.nome, p.total\nFROM pedidos p\nINNER JOIN usuarios u ON u.id = p.usuario_id;",
            learningPoints = listOf(
                "Usar aliases curtos de tabela para clareza",
                "Relacionar registros com INNER JOIN",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Filtrando Grupos com HAVING",
            summary = "Separe WHERE de HAVING para filtrar resultados depois da contagem por usuário.",
            codeSnippet = "SELECT usuario_id, COUNT(*) AS compras\nFROM pedidos\nGROUP BY usuario_id\nHAVING COUNT(*) >= 3;",
            learningPoints = listOf(
                "Entender a diferença entre WHERE e HAVING",
                "Identificar clientes recorrentes em relatórios",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: SELECT, WHERE e JOIN",
            summary = "Revise LEFT JOIN para incluir usuários mesmo quando ainda não fizeram pedidos.",
            codeSnippet = "SELECT u.nome, COUNT(p.id) AS pedidos\nFROM usuarios u\nLEFT JOIN pedidos p ON p.usuario_id = u.id\nGROUP BY u.nome;",
            learningPoints = listOf(
                "Preservar registros sem correspondência com LEFT JOIN",
                "Contar coluna específica para não contar NULLs",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Ranking de Receita",
            summary = "Monte um relatório dos 5 clientes com maior gasto total em pedidos pagos.",
            codeSnippet = "SELECT u.nome, SUM(p.total) AS gasto_total\nFROM pedidos p\nJOIN usuarios u ON u.id = p.usuario_id\nWHERE p.status = 'PAGO'\nGROUP BY u.nome ORDER BY gasto_total DESC LIMIT 5;",
            learningPoints = listOf(
                "Integrar filtro, junção, agregação e ranking",
                "Ordenar por métrica agregada com limite superior",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val pysparkTrack = buildTrack(
    language = TargetLanguage.PYSPARK,
    slug = "pyspark",
    unitTitle = "PySpark & Big Data",
    unitTagline = "DataFrames distribuídos, transformações lazy e agregações em grande escala.",
    seeds = listOf(
        LessonSeed(
            title = "Iniciando a SparkSession",
            summary = "Crie o ponto de entrada padrão para ler e transformar grandes conjuntos de dados.",
            codeSnippet = "from pyspark.sql import SparkSession\nspark = SparkSession.builder.appName(\"vendas\").getOrCreate()",
            learningPoints = listOf(
                "Configurar uma sessão Spark com nome claro",
                "Reaproveitar sessão ativa com getOrCreate()",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Leitura Parquet e Projeção",
            summary = "Leia arquivos colunares Parquet selecionando apenas os campos necessários.",
            codeSnippet = "df = spark.read.parquet(\"/dados/pedidos\")\nresumo = df.select(\"id\", \"valor\", \"uf\")",
            learningPoints = listOf(
                "Aproveitar poda de colunas em arquivos Parquet",
                "Projetar colunas específicas antes de transformar",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Filtros com F.col",
            summary = "Construa expressões distribuídas usando pyspark.sql.functions sem UDFs lentas.",
            codeSnippet = "from pyspark.sql import functions as F\naltos = df.filter((F.col(\"valor\") > 500) & (F.col(\"status\") == \"PAGO\"))",
            learningPoints = listOf(
                "Combinar condições com & e parênteses corretos",
                "Evitar collect() prematuro em bases grandes",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Novas Colunas com withColumn",
            summary = "Derive métricas líquidas criando novas colunas imutáveis no DataFrame.",
            codeSnippet = "df_limpo = df.withColumn(\n    \"valor_liquido\", F.col(\"valor\") * 0.92\n)",
            learningPoints = listOf(
                "Aplicar operações vetorizadas nativas do Spark",
                "Manter DataFrames imutáveis entre etapas do ETL",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Agregações Distribuídas",
            summary = "Calcule contagem e soma por chave agrupada usando groupBy e agg.",
            codeSnippet = "por_uf = df.groupBy(\"uf\").agg(\n    F.count(\"*\").alias(\"pedidos\"),\n    F.sum(\"valor\").alias(\"receita\")\n)",
            learningPoints = listOf(
                "Nomear métricas agregadas com alias",
                "Entender o custo de shuffle em agrupamentos",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Join entre DataFrames",
            summary = "Enriqueça fatos de pedidos com dados cadastrais evitando colunas duplicadas.",
            codeSnippet = "completo = pedidos.join(\n    clientes, on=\"cliente_id\", how=\"inner\"\n)",
            learningPoints = listOf(
                "Passar on=\"chave\" para não duplicar a coluna de junção",
                "Escolher o tipo de join adequado para o pipeline",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Execução Preguiçosa",
            summary = "Observe como o plano lógico acumula transformações até uma ação como show ou write.",
            codeSnippet = "resultado = df.filter(F.col(\"ativo\")).groupBy(\"plano\").count()\nresultado.show()",
            learningPoints = listOf(
                "Distinguir transformações de ações no Spark",
                "Permitir otimizações do Catalyst antes da execução",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Pipeline por Estado",
            summary = "Filtre vendas pagas, some o faturamento por UF e ordene do maior para o menor.",
            codeSnippet = "top_ufs = (df.filter(F.col(\"status\") == \"PAGO\")\n    .groupBy(\"uf\").agg(F.sum(\"valor\").alias(\"total\"))\n    .orderBy(F.desc(\"total\")))",
            learningPoints = listOf(
                "Encadear etapas limpas de ETL em PySpark",
                "Ordenar métricas agregadas com F.desc",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val rTrack = buildTrack(
    language = TargetLanguage.R,
    slug = "r",
    unitTitle = "Análise de Dados com R",
    unitTagline = "Vetores, data frames e manipulação estatística expressiva com dplyr.",
    seeds = listOf(
        LessonSeed(
            title = "Vetores e Operações Diretas",
            summary = "Crie vetores numéricos e aplique filtros booleanos sem escrever loops.",
            codeSnippet = "notas <- c(8.5, 7.0, 9.2, 6.8)\nmedia <- mean(notas)\naprovados <- notas[notas >= 7.0]",
            learningPoints = listOf(
                "Utilizar o operador <- e a função c() para vetores",
                "Indexar vetores usando condições lógicas",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Data Frames Tabulares",
            summary = "Estruture tabelas em memória e inspecione resumos estatísticos de colunas.",
            codeSnippet = "vendas <- data.frame(mes = c(\"Jan\", \"Fev\"), total = c(1200, 1540))\nsummary(vendas\$total)",
            learningPoints = listOf(
                "Acessar colunas diretamente com \$",
                "Obter quartis e média rapidamente com summary()",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Filtro com dplyr",
            summary = "Escreva pipelines claros usando o pipe nativo |> com filter e select.",
            codeSnippet = "library(dplyr)\nfiltrados <- vendas |> filter(total > 1300) |> select(mes, total)",
            learningPoints = listOf(
                "Encadear transformações com o pipe nativo |>",
                "Selecionar subconjuntos de linhas e colunas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Novas Colunas com mutate",
            summary = "Calcule valores líquidos e indicadores percentuais dentro da tabela.",
            codeSnippet = "vendas_liq <- vendas |>\n  mutate(liquido = total * 0.85)",
            learningPoints = listOf(
                "Adicionar colunas derivadas com mutate()",
                "Manter o data frame original intacto",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Resumo por Grupo",
            summary = "Agrupe categorias com group_by e calcule média e tamanho de amostra.",
            codeSnippet = "resumo <- pedidos |>\n  group_by(canal) |>\n  summarise(media = mean(valor), n = n())",
            learningPoints = listOf(
                "Calcular métricas descritivas por segmento",
                "Contar observações em cada grupo com n()",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Lidando com NA",
            summary = "Evite propagação de valores ausentes NA em funções estatísticas usando na.rm.",
            codeSnippet = "valores <- c(10, NA, 25, 15)\nmedia_valida <- mean(valores, na.rm = TRUE)",
            learningPoints = listOf(
                "Reconhecer como R propaga NA por padrão",
                "Remover valores ausentes explicitamente no cálculo",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Fluxo Exploratório",
            summary = "Revise limpeza de NA, criação de colunas e filtragem em um pipeline curto.",
            codeSnippet = "relatorio <- dados |>\n  filter(!is.na(valor)) |>\n  mutate(dobro = valor * 2)",
            learningPoints = listOf(
                "Filtrar registros válidos com !is.na()",
                "Manter leitura de cima para baixo nos scripts analíticos",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Desempenho por Canal",
            summary = "Combine filtro de cliques válidos com ticket médio e receita total por canal.",
            codeSnippet = "campanha |>\n  filter(cliques > 0) |>\n  group_by(canal) |>\n  summarise(ticket = mean(receita), total = sum(receita))",
            learningPoints = listOf(
                "Estruturar análise completa de ponta a ponta com dplyr",
                "Gerar tabela resumida pronta para visualização",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val scalaTrack = buildTrack(
    language = TargetLanguage.SCALA,
    slug = "scala",
    unitTitle = "Scala Funcional & Dados",
    unitTagline = "Imutabilidade, case classes, pattern matching e coleções funcionais.",
    seeds = listOf(
        LessonSeed(
            title = "Val, Var e Expressões",
            summary = "Prefira referências imutáveis val e blocos condicionais que retornam valor.",
            codeSnippet = "val servico = \"etl-diario\"\nval limite = 500\nval status = if (limite > 0) \"ativo\" else \"pausado\"",
            learningPoints = listOf(
                "Priorizar val sobre var para código previsível",
                "Usar if/else como expressão direta",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Case Classes Imutáveis",
            summary = "Modele eventos de domínio com igualdade estrutural e método copy automáticos.",
            codeSnippet = "case class Evento(id: String, origem: String, valor: Double)\nval ev = Evento(\"e1\", \"checkout\", 99.9)",
            learningPoints = listOf(
                "Definir modelos concisos com case class",
                "Evitar boilerplate de construtores e toString",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Pattern Matching",
            summary = "Desestruture casos de negócio com clareza e segurança usando match.",
            codeSnippet = "val rotulo = ev.origem match {\n  case \"checkout\" => \"Compra\"\n  case \"signup\"   => \"Cadastro\"\n  case outro      => s\"Outro: \$outro\"\n}",
            learningPoints = listOf(
                "Mapear valores com match expressivo",
                "Capturar casos restantes com variável nomeada",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Segurança com Option",
            summary = "Substitua referências nulas por Option[T] para explicitar valores ausentes.",
            codeSnippet = "val desconto: Option[Double] = Some(0.10)\nval aplicado = desconto.getOrElse(0.0)",
            learningPoints = listOf(
                "Distinguir Some e None em tempo de compilação",
                "Fornecer fallback limpo com getOrElse",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Coleções Funcionais",
            summary = "Filtre, transforme e reduza listas imutáveis com funções de alta ordem.",
            codeSnippet = "val valores = List(50.0, 120.0, 30.0)\nval somaAlta = valores.filter(_ >= 50.0).sum",
            learningPoints = listOf(
                "Usar placeholder _ em lambdas curtas",
                "Encadear operações puras sem efeitos colaterais",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: For-Comprehension",
            summary = "Combine múltiplos valores Option em sequência sem aninhar flatMap manualmente.",
            codeSnippet = "val total = for {\n  preco <- Some(100.0)\n  taxa  <- Some(0.15)\n} yield preco * (1 + taxa)",
            learningPoints = listOf(
                "Simplificar composição de Options com for/yield",
                "Propagar None automaticamente em caso de ausência",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Collect e Case Classes",
            summary = "Combine filtragem e desestruturação em um só passo usando collect.",
            codeSnippet = "val idsCompra = eventos.collect {\n  case Evento(id, \"checkout\", _) => id\n}",
            learningPoints = listOf(
                "Aplicar funções parciais com collect",
                "Extrair apenas os campos relevantes de um evento",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Agregador de Eventos",
            summary = "Filtre eventos válidos e calcule a soma financeira por origem.",
            codeSnippet = "val porOrigem = eventos\n  .filter(_.valor > 0)\n  .groupBy(_.origem)\n  .view.mapValues(_.map(_.valor).sum).toMap",
            learningPoints = listOf(
                "Agrupar coleções imutáveis com groupBy",
                "Transformar valores de mapa de forma preguiçosa com view",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val typescriptTrack = buildTrack(
    language = TargetLanguage.TYPESCRIPT,
    slug = "typescript",
    unitTitle = "TypeScript Seguro na Web",
    unitTagline = "Interfaces, union types, generics e narrowing para código escalável.",
    seeds = listOf(
        LessonSeed(
            title = "Tipos Básicos e Inferência",
            summary = "Combine inferência automática com anotações explícitas onde o contrato exige clareza.",
            codeSnippet = "const curso: string = \"TypeScript\";\nlet concluidas = 3;\nconst ativo = true;",
            learningPoints = listOf(
                "Deixar o compilador inferir tipos óbvios",
                "Evitar o tipo any desde as primeiras linhas",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Interfaces e Readonly",
            summary = "Descreva a estrutura exata de entidades protegendo identificadores contra alteração.",
            codeSnippet = "interface Aluno {\n  readonly id: string;\n  nome: string;\n  xp: number;\n}",
            learningPoints = listOf(
                "Documentar objetos de domínio com interface",
                "Marcar chaves imutáveis com readonly",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Union Types e Narrowing",
            summary = "Restrinja estados possíveis com literal unions e estreite valores com segurança.",
            codeSnippet = "type Estado = \"idle\" | \"loading\" | \"error\";\nfunction label(s: Estado): string {\n  return s === \"loading\" ? \"Carregando...\" : \"Pronto\";\n}",
            learningPoints = listOf(
                "Modelar máquinas de estado finitas com union types",
                "Garantir cobertura exata nos condicionais",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Generics Reutilizáveis",
            summary = "Crie wrappers e funções genéricas que preservam o tipo exato dos dados.",
            codeSnippet = "interface ApiResult<T> { ok: boolean; data: T; }\nfunction wrap<T>(data: T): ApiResult<T> {\n  return { ok: true, data };\n}",
            learningPoints = listOf(
                "Parametrizar interfaces com <T>",
                "Evitar duplicação de envelopes de resposta",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Utility Types na Prática",
            summary = "Derive tipos de edição parcial usando Pick e Partial a partir da interface base.",
            codeSnippet = "type UpdateAluno = Partial<Pick<Aluno, \"nome\" | \"xp\">>;\nconst patch: UpdateAluno = { xp: 150 };",
            learningPoints = listOf(
                "Reaproveitar modelos existentes com Pick e Partial",
                "Impedir alteração acidental do id em atualizações",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Type Guard Customizado",
            summary = "Valide payloads desconhecidos vindos da rede antes de acessá-los no código.",
            codeSnippet = "function isAluno(val: unknown): val is Aluno {\n  return typeof val === \"object\" && val !== null && \"id\" in val;\n}",
            learningPoints = listOf(
                "Receber dados externos como unknown em vez de any",
                "Escrever predicados val is Tipo para narrowing seguro",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Contratos Estritos",
            summary = "Consolide mapas e arrays tipados para eliminar erros de propriedade indefinida.",
            codeSnippet = "const nomes: string[] = alunos\n  .filter((a) => a.xp > 0)\n  .map((a) => a.nome);",
            learningPoints = listOf(
                "Confiar na inferência dentro de callbacks de array",
                "Manter transformação de listas 100% tipada",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Cupom Discriminado",
            summary = "Implemente cálculo de desconto usando discriminated unions para cada regra.",
            codeSnippet = "type Cupom = { tipo: \"FIXO\"; valor: number } | { tipo: \"PCT\"; pct: number };\nfunction aplicar(total: number, c: Cupom): number {\n  return c.tipo === \"FIXO\" ? total - c.valor : total * (1 - c.pct);\n}",
            learningPoints = listOf(
                "Usar campo discriminador para separar variantes",
                "Garantir que cada ramo acesse apenas suas próprias propriedades",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val javascriptTrack = buildTrack(
    language = TargetLanguage.JAVASCRIPT,
    slug = "javascript",
    unitTitle = "JavaScript Moderno (ES+)",
    unitTagline = "Escopo previsível, funções arrow, arrays imutáveis e código assíncrono.",
    seeds = listOf(
        LessonSeed(
            title = "Const, Let e Template Strings",
            summary = "Declare referências seguras com const e interpole variáveis sem concatenações frágeis.",
            codeSnippet = "const linguagem = \"JavaScript\";\nlet pontuacao = 40;\nconsole.log(`\${linguagem}: \${pontuacao} pts`);",
            learningPoints = listOf(
                "Usar const por padrão e let apenas quando houver reatribuição",
                "Montar strings dinâmicas com template literals",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Arrow Functions e Defaults",
            summary = "Escreva funções curtas com retorno implícito e parâmetros com valor padrão.",
            codeSnippet = "const saudar = (nome = \"dev\") => `Olá, \${nome}!`;\nsaudar(\"Ana\");",
            learningPoints = listOf(
                "Simplificar callbacks com arrow functions",
                "Definir valores padrão direto na assinatura",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Desestruturação e Spread",
            summary = "Extraia campos de objetos e crie novos arrays sem mutar o estado anterior.",
            codeSnippet = "const { nome, nivel } = usuario;\nconst novos = [...itens, { id: 4, ativo: true }];",
            learningPoints = listOf(
                "Desestruturar objetos com nomes claros",
                "Copiar e estender arrays usando ...",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Filter, Map e Reduce",
            summary = "Calcule totais e filtre coleções encadeando métodos funcionais de array.",
            codeSnippet = "const total = carrinho\n  .filter((item) => item.ativo)\n  .reduce((soma, item) => soma + item.preco, 0);",
            learningPoints = listOf(
                "Substituir acumuladores manuais por reduce",
                "Preservar o array original durante as transformações",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Requisições com Fetch",
            summary = "Consuma APIs REST no navegador usando async/await e conversão JSON.",
            codeSnippet = "async function carregarUsuario(id) {\n  const res = await fetch(`/api/users/\${id}`);\n  return res.json();\n}",
            learningPoints = listOf(
                "Trabalhar com Promises via async/await",
                "Ler o corpo JSON da resposta HTTP",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Eventos no DOM",
            summary = "Reaja a cliques do usuário atualizando elementos da página dinamicamente.",
            codeSnippet = "botao.addEventListener(\"click\", () => {\n  const atual = Number(contador.textContent);\n  contador.textContent = String(atual + 1);\n});",
            learningPoints = listOf(
                "Registrar listeners com addEventListener",
                "Converter texto do DOM antes de somar",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Imutabilidade em Arrays",
            summary = "Combine filtro e projeção para extrair apenas títulos de aulas concluídas.",
            codeSnippet = "const titulos = aulas\n  .filter((a) => a.concluida)\n  .map((a) => a.titulo);",
            learningPoints = listOf(
                "Encadear filter e map com leitura fluida",
                "Evitar efeitos colaterais em listas compartilhadas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Busca de Tarefas",
            summary = "Implemente um filtro case-insensitive que retorna apenas tarefas ainda pendentes.",
            codeSnippet = "const filtrarPendentes = (tarefas, termo) =>\n  tarefas.filter((t) =>\n    !t.feita && t.titulo.toLowerCase().includes(termo.toLowerCase())\n  );",
            learningPoints = listOf(
                "Normalizar strings antes de comparar buscas",
                "Combinar múltiplos critérios no mesmo predicado",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val htmlCssTrack = buildTrack(
    language = TargetLanguage.HTML_CSS,
    slug = "html-css",
    unitTitle = "HTML Semântico & CSS Moderno",
    unitTagline = "Marcação acessível, Flexbox, Grid responsivo e tokens CSS reutilizáveis.",
    seeds = listOf(
        LessonSeed(
            title = "HTML Semântico Essencial",
            summary = "Estruture documentos com tags significativas para leitores de tela e buscadores.",
            codeSnippet = "<main>\n  <article class=\"card\"><h1>Kodora</h1></article>\n</main>",
            learningPoints = listOf(
                "Preferir main, header, section e article a divs genéricas",
                "Manter hierarquia lógica de títulos (h1..h3)",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Variáveis CSS e Box Model",
            summary = "Centralize cores em :root e controle bordas e espaçamentos com previsibilidade.",
            codeSnippet = ":root { --accent: #f25f4c; }\n.card { padding: 16px; border: 1px solid var(--accent); }",
            learningPoints = listOf(
                "Definir design tokens nativos com Custom Properties",
                "Controlar padding, borda e largura real com box-sizing",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Alinhamento Flexbox",
            summary = "Distribua cabeçalhos e barras de ação com alinhamento vertical e espaçamento uniforme.",
            codeSnippet = ".toolbar {\n  display: flex;\n  align-items: center;\n  justify-content: space-between; gap: 12px;\n}",
            learningPoints = listOf(
                "Alinhar itens no eixo principal e transversal",
                "Substituir margens manuais por gap",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Grade Fluida com CSS Grid",
            summary = "Crie grids responsivos que ajustam colunas automaticamente conforme a largura.",
            codeSnippet = ".grade {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));\n  gap: 16px;\n}",
            learningPoints = listOf(
                "Usar repeat(auto-fit, minmax(...)) para cards fluidos",
                "Controlar linhas e colunas em layouts bidimensionais",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Responsividade Mobile-First",
            summary = "Construa a base para telas menores e expanda contêineres em telas largas.",
            codeSnippet = "@media (min-width: 768px) {\n  .container { max-width: 960px; margin: 0 auto; }\n}",
            learningPoints = listOf(
                "Escrever media queries progressivas com min-width",
                "Limitar largura máxima de leitura no desktop",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Foco e Acessibilidade",
            summary = "Garanta feedback visual claro ao navegar por teclado usando :focus-visible.",
            codeSnippet = ".btn { transition: transform 150ms ease; }\n.btn:focus-visible { outline: 2px solid #f25f4c; outline-offset: 2px; }",
            learningPoints = listOf(
                "Preservar anel de foco apenas para navegação por teclado",
                "Aplicar transições curtas e suaves em interações",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Estrutura de Página",
            summary = "Combine Grid no esqueleto da página com Flexbox nos blocos internos.",
            codeSnippet = ".page {\n  display: grid;\n  grid-template-rows: auto 1fr auto;\n  min-height: 100vh;\n}",
            learningPoints = listOf(
                "Manter rodapé sempre ancorado em páginas curtas",
                "Escolher entre Grid e Flexbox sem conflitos",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Card de Curso Acessível",
            summary = "Combine HTML semântico, cabeçalho flexível e rótulo acessível em um componente completo.",
            codeSnippet = "<section class=\"card\" aria-label=\"Resumo do curso\">\n  <header class=\"toolbar\"><h2>CSS Grid</h2><span>10 min</span></header>\n</section>",
            learningPoints = listOf(
                "Integrar semântica HTML com classes utilitárias CSS",
                "Fornecer contexto acessível com aria-label",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val reactTrack = buildTrack(
    language = TargetLanguage.REACT,
    slug = "react",
    unitTitle = "React Moderno com TSX",
    unitTagline = "Componentes tipados, estado local, listas e composição reativa de UI.",
    seeds = listOf(
        LessonSeed(
            title = "Componentes e Props Tipadas",
            summary = "Construa blocos reutilizáveis definindo tipos explícitos para cada propriedade.",
            codeSnippet = "type BadgeProps = { label: string; active?: boolean };\nexport function Badge({ label, active = false }: BadgeProps) {\n  return <span data-active={active}>{label}</span>;\n}",
            learningPoints = listOf(
                "Desestruturar props com valores padrão",
                "Expor propriedades opcionais com TypeScript",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Estado Local com useState",
            summary = "Atualize contadores e controles de interface usando atualização funcional segura.",
            codeSnippet = "const [count, setCount] = useState(0);\nreturn <button onClick={() => setCount((c) => c + 1)}>{count}</button>;",
            learningPoints = listOf(
                "Usar callback em setState quando depende do valor anterior",
                "Evitar mutação direta do estado no React",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Renderização de Listas",
            summary = "Mapeie coleções em elementos JSX atribuindo keys únicas e estáveis.",
            codeSnippet = "<ul>\n  {lessons.map((item) => (\n    <li key={item.id}>{item.title}</li>\n  ))}\n</ul>",
            learningPoints = listOf(
                "Usar IDs estáveis como key em vez do índice do array",
                "Manter JSX de itens conciso e legível",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Inputs Controlados",
            summary = "Conecte campos de busca e formulários ao estado React como fonte única de verdade.",
            codeSnippet = "<input\n  value={query}\n  onChange={(e) => setQuery(e.target.value)}\n  placeholder=\"Filtrar lições\"\n/>",
            learningPoints = listOf(
                "Controlar valor e evento onChange no mesmo componente",
                "Facilitar validação instantânea enquanto o usuário digita",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Sincronização com useEffect",
            summary = "Execute efeitos colaterais fora do render declarando exatamente suas dependências.",
            codeSnippet = "useEffect(() => {\n  document.title = `Kodora · \${curso}`;\n}, [curso]);",
            learningPoints = listOf(
                "Informar todas as dependências usadas no efeito",
                "Separar efeitos externos do cálculo de UI",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Estado Derivado",
            summary = "Calcule listas filtradas no próprio render em vez de duplicar arrays no useState.",
            codeSnippet = "const visiveis = items.filter((i) =>\n  i.nome.toLowerCase().includes(busca.toLowerCase())\n);",
            learningPoints = listOf(
                "Evitar estados redundantes que podem dessincronizar",
                "Derivar filtros e contagens direto dos dados originais",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Fluxo Unidirecional",
            summary = "Passe dados para baixo via props e dispare ações para cima por callbacks.",
            codeSnippet = "<LessonCard\n  lesson={atual}\n  onComplete={() => concluir(atual.id)}\n/>",
            learningPoints = listOf(
                "Manter componentes filhos desacoplados da fonte de dados",
                "Nomear callbacks de evento com prefixo on",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Barra de Progresso TSX",
            summary = "Calcule lições concluídas e exiba o resumo dinâmico dentro de um componente React.",
            codeSnippet = "const concluidos = steps.filter((s) => s.done).length;\nconst pct = steps.length ? Math.round((concluidos * 100) / steps.length) : 0;\nreturn <p>{concluidos}/{steps.length} ({pct}%)</p>;",
            learningPoints = listOf(
                "Proteger cálculos percentuais contra lista vazia",
                "Renderizar métricas derivadas em JSX limpo",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val kotlinTrack = buildTrack(
    language = TargetLanguage.KOTLIN,
    slug = "kotlin",
    unitTitle = "Kotlin & Android Moderno",
    unitTagline = "Null-safety, data classes, coleções funcionais e StateFlow para Jetpack Compose.",
    seeds = listOf(
        LessonSeed(
            title = "Val, Var e Null-Safety",
            summary = "Evite NullPointerException em tempo de compilação usando tipos anuláveis e operador Elvis.",
            codeSnippet = "val linguagem = \"Kotlin\"\nval apelido: String? = null\nval exibicao = apelido ?: \"Desenvolvedor\"",
            learningPoints = listOf(
                "Priorizar val para referências imutáveis",
                "Fornecer valor alternativo com ?:",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Data Classes e Copy",
            summary = "Modele estados imutáveis de UI e gere novas versões facilmente com copy().",
            codeSnippet = "data class Licao(val id: String, val concluida: Boolean = false)\nval feita = Licao(\"kt-01\").copy(concluida = true)",
            learningPoints = listOf(
                "Definir modelos concisos com data class",
                "Atualizar propriedades sem mutar o objeto original",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: When como Expressão",
            summary = "Substitua cadeias longas de if/else por um when claro e exaustivo.",
            codeSnippet = "val faixa = when (nivel) {\n    1 -> \"Iniciante\"\n    2 -> \"Intermediário\"\n    else -> \"Avançado\"\n}",
            learningPoints = listOf(
                "Retornar valores diretamente de blocos when",
                "Garantir tratamento completo de todas as opções",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Coleções e Lambdas",
            summary = "Transforme e some coleções com filter, map e sumOf na biblioteca padrão.",
            codeSnippet = "val xpTotal = licoes\n    .filter { it.concluida }\n    .sumOf { 20 }",
            learningPoints = listOf(
                "Usar lambdas fora dos parênteses no estilo Kotlin",
                "Somar propriedades numéricas diretamente com sumOf",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Funções de Extensão",
            summary = "Adicione utilitários expressivos a tipos como String sem criar classes utilitárias estáticas.",
            codeSnippet = "fun String.normalizarEmail(): String = trim().lowercase()\nval limpo = \" Ana@Kodora.dev \".normalizarEmail()",
            learningPoints = listOf(
                "Estender tipos padrão com clareza semântica",
                "Manter funções de extensão pequenas e puras",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Estado com StateFlow",
            summary = "Exponha estado reativo imutável do ViewModel para telas Jetpack Compose.",
            codeSnippet = "private val _xp = MutableStateFlow(0)\nval xp: StateFlow<Int> = _xp.asStateFlow()\nfun ganharXp(pontos: Int) { _xp.update { it + pontos } }",
            learningPoints = listOf(
                "Encapsular MutableStateFlow privado com asStateFlow()",
                "Atualizar estado de forma atômica com update",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Expressividade Kotlin",
            summary = "Combine busca segura com firstOrNull e data classes no controle da trilha.",
            codeSnippet = "val proxima = licoes.firstOrNull { !it.concluida }\n    ?: licoes.last()",
            learningPoints = listOf(
                "Substituir índices manuais por firstOrNull",
                "Tratar caso de trilha 100% concluída sem exceções",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Progresso da Unidade",
            summary = "Calcule quantas lições foram concluídas e o percentual inteiro de progresso.",
            codeSnippet = "val feitas = licoes.count { it.concluida }\nval pct = if (licoes.isEmpty()) 0 else (feitas * 100) / licoes.size",
            learningPoints = listOf(
                "Proteger divisões inteiras contra lista vazia",
                "Calcular métricas derivadas de estado em uma função pura",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val swiftTrack = buildTrack(
    language = TargetLanguage.SWIFT,
    slug = "swift",
    unitTitle = "Swift & iOS Expressivo",
    unitTagline = "Optionals seguros com guard, structs por valor e interfaces SwiftUI.",
    seeds = listOf(
        LessonSeed(
            title = "Let, Var e Inferência",
            summary = "Priorize constantes let e interpole valores de forma legível nas strings Swift.",
            codeSnippet = "let plataforma = \"iOS\"\nvar sequenciaDias = 1\nprint(\"\\(plataforma) · dia \\(sequenciaDias)\")",
            learningPoints = listOf(
                "Usar let sempre que o valor não precisar mudar",
                "Interpolar variáveis com \\(valor)",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Optionals com Guard Let",
            summary = "Valide e desembrulhe valores opcionais com saída antecipada usando guard.",
            codeSnippet = "func saudar(_ nome: String?) -> String {\n    guard let nome, !nome.isEmpty else { return \"Olá!\" }\n    return \"Olá, \\(nome)!\"\n}",
            learningPoints = listOf(
                "Manter o caminho feliz sem indentação extra",
                "Combinar desembrulho e condição booleana no guard",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Structs e Enums",
            summary = "Modele dados imutáveis por valor e estados fechados de tela com enum.",
            codeSnippet = "struct Trilha { let titulo: String; var xp: Int }\nenum Status { case concluida, atual, bloqueada }",
            learningPoints = listOf(
                "Preferir struct para modelos de dados leves no Swift",
                "Representar estados mutuamente exclusivos via enum",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Map, Filter e CompactMap",
            summary = "Converta coleções descartando valores nil automaticamente com compactMap.",
            codeSnippet = "let entradas = [\"10\", \"abc\", \"25\"]\nlet numeros = entradas.compactMap(Int.init)",
            learningPoints = listOf(
                "Transformar e remover opcionais nulos em uma passagem",
                "Passar inicializadores como função em Swift",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Protocolos e Extensões",
            summary = "Defina contratos enxutos com protocol e adicione conformidade via extension.",
            codeSnippet = "protocol Pontuavel { var xp: Int { get } }\nextension Trilha: Pontuavel {}",
            learningPoints = listOf(
                "Desacoplar código com programação orientada a protocolos",
                "Organizar conformidades em extensões separadas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Estado no SwiftUI",
            summary = "Construa uma View declarativa que reage instantaneamente a toques com @State.",
            codeSnippet = "struct ContadorView: View {\n    @State private var cliques = 0\n    var body: some View { Button(\"XP: \\(cliques)\") { cliques += 1 } }\n}",
            learningPoints = listOf(
                "Gerenciar estado local privado da View com @State",
                "Descrever interface declarativa em body",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Coleções e Closures",
            summary = "Consolide argumentos abreviados \$0 e redução funcional em arrays Swift.",
            codeSnippet = "let total = numeros\n    .filter { \$0 >= 10 }\n    .reduce(0, +)",
            learningPoints = listOf(
                "Simplificar operações numéricas passando + para reduce",
                "Manter encadeamentos limpos e tipados",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: XP das Concluídas",
            summary = "Filtre lições finalizadas e acumule o XP ganho pelo aluno no módulo iOS.",
            codeSnippet = "let xpGanho = licoes\n    .filter { \$0.concluida }\n    .reduce(0) { \$0 + \$1.xp }",
            learningPoints = listOf(
                "Combinar predicados e acumuladores em structs",
                "Calcular métricas de progresso sem estado mutável",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val dartTrack = buildTrack(
    language = TargetLanguage.DART,
    slug = "dart",
    unitTitle = "Dart & Flutter na Prática",
    unitTagline = "Null-safety sólido, classes const, assincronismo e widgets declarativos.",
    seeds = listOf(
        LessonSeed(
            title = "Final, Const e Null-Safety",
            summary = "Garanta constantes em tempo de compilação e trate valores nulos com ??.",
            codeSnippet = "const curso = 'Flutter';\nString? subtitulo;\nprint(subtitulo ?? 'Sem subtítulo');",
            learningPoints = listOf(
                "Diferenciar const de final em Dart",
                "Usar operador de coalescência nula ??",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Classes e Construtores Nomeados",
            summary = "Crie modelos imutáveis legíveis com parâmetros obrigatórios e valores padrão.",
            codeSnippet = "class Licao {\n  final String titulo;\n  final int minutos;\n  const Licao({required this.titulo, this.minutos = 4});\n}",
            learningPoints = listOf(
                "Usar parâmetros nomeados com required",
                "Marcar construtores imutáveis como const",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Collection-If em Listas",
            summary = "Construa listas de widgets ou menus dinamicamente sem chamadas imperativas.",
            codeSnippet = "final itens = [\n  'Início',\n  if (logado) 'Perfil',\n];",
            learningPoints = listOf(
                "Inserir itens condicionalmente dentro de literais de lista",
                "Deixar árvores de UI Flutter mais enxutas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Futures e Async/Await",
            summary = "Execute operações assíncronas aguardando resultados sem bloquear a interface.",
            codeSnippet = "Future<String> buscarMeta() async {\n  await Future.delayed(const Duration(milliseconds: 50));\n  return '10 min/dia';\n}",
            learningPoints = listOf(
                "Tipar retornos assíncronos com Future<T>",
                "Escrever fluxos assíncronos sequenciais com await",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Streams de Eventos",
            summary = "Filtre fluxos contínuos de dados usando where e map sobre Streams.",
            codeSnippet = "final contagem = Stream.fromIterable([1, 2, 3, 4]);\nfinal pares = contagem.where((n) => n.isEven);",
            learningPoints = listOf(
                "Diferenciar Future único de Stream contínuo",
                "Transformar eventos antes de exibi-los na UI",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Widget Stateless",
            summary = "Construa um badge reutilizável em Flutter com construtor const e Key.",
            codeSnippet = "class XpBadge extends StatelessWidget {\n  final int xp;\n  const XpBadge({super.key, required this.xp});\n  @override Widget build(BuildContext context) => Text('\$xp XP');\n}",
            learningPoints = listOf(
                "Encaminhar super.key em widgets personalizados",
                "Permitir otimização de rebuild com widgets const",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Coleções com Fold",
            summary = "Some tempos de estudo e propriedades de objetos usando fold tipado.",
            codeSnippet = "final totalMin = licoes.fold<int>(0, (acc, l) => acc + l.minutos);",
            learningPoints = listOf(
                "Tipar acumuladores em fold<T>",
                "Extrair métricas de listas imutáveis de modelos",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Tempo Restante",
            summary = "Filtre as lições pendentes da unidade e calcule quantos minutos faltam para concluir.",
            codeSnippet = "final pendentes = licoes.where((l) => !l.concluida);\nfinal tempo = pendentes.fold<int>(0, (soma, l) => soma + l.minutos);",
            learningPoints = listOf(
                "Combinar where preguiçoso com fold",
                "Calcular estimativas reais para o plano de estudo",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val reactNativeTrack = buildTrack(
    language = TargetLanguage.REACT_NATIVE,
    slug = "react-native",
    unitTitle = "React Native & Mobile TS",
    unitTagline = "Primitivas nativas, StyleSheet, FlatList performática e hooks tipados.",
    seeds = listOf(
        LessonSeed(
            title = "Primitivas View, Text e Pressable",
            summary = "Construa interfaces móveis usando componentes nativos em vez de tags HTML.",
            codeSnippet = "<Pressable onPress={onOpen}>\n  <View><Text>{titulo}</Text></View>\n</Pressable>",
            learningPoints = listOf(
                "Envolver textos sempre dentro do componente Text",
                "Preferir Pressable para feedback tátil consistente",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Estilos com StyleSheet",
            summary = "Centralize espaçamentos, bordas e Flexbox mobile usando StyleSheet.create.",
            codeSnippet = "const styles = StyleSheet.create({\n  card: { padding: 16, borderRadius: 14, gap: 8 },\n});",
            learningPoints = listOf(
                "Validar propriedades de estilo fora do render",
                "Lembrar que flexDirection padrão é column no mobile",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Card Nativo Tipado",
            summary = "Crie um componente de cartão reutilizável com propriedades TypeScript claras.",
            codeSnippet = "type CardProps = { title: string; onPress: () => void };\nexport const Card = ({ title, onPress }: CardProps) => (\n  <Pressable onPress={onPress}><Text>{title}</Text></Pressable>\n);",
            learningPoints = listOf(
                "Tipar callbacks de toque na interface mobile",
                "Manter componentes visuais pequenos e reutilizáveis",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Listas com FlatList",
            summary = "Renderize catálogos longos sem travar a tela reciclando itens fora da viewport.",
            codeSnippet = "<FlatList\n  data={tracks}\n  keyExtractor={(item) => item.id}\n  renderItem={({ item }) => <Text>{item.title}</Text>}\n/>",
            learningPoints = listOf(
                "Substituir ScrollView + map por FlatList em listas longas",
                "Fornecer keyExtractor estável por ID",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Adaptação por Plataforma",
            summary = "Ajuste detalhes específicos entre Android e iOS consultando Platform.OS.",
            codeSnippet = "const topSpacing = Platform.OS === \"ios\" ? 12 : 8;\nconst isAndroid = Platform.OS === \"android\";",
            learningPoints = listOf(
                "Respeitar diferenças sutis entre iOS e Android",
                "Evitar duplicação de telas inteiras para pequenos ajustes",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Hook de Progresso",
            summary = "Encapsule estado e percentual concluído em um hook personalizado reutilizável.",
            codeSnippet = "function useProgress(total: number) {\n  const [done, setDone] = useState(0);\n  return { done, percent: Math.round((done / total) * 100), setDone };\n}",
            learningPoints = listOf(
                "Isolar lógica de estado em custom hooks",
                "Retornar apenas os dados e ações necessários",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Fluxo Mobile Limpo",
            summary = "Revise filtragem de nós ativos antes de alimentar listas nativas.",
            codeSnippet = "const abertas = lessons.filter((l) => l.status !== \"LOCKED\");",
            learningPoints = listOf(
                "Manter dados prontos antes de passar para FlatList",
                "Evitar cálculos pesados dentro de renderItem",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Meta Diária Mobile",
            summary = "Calcule e limite em 100% o avanço diário de minutos estudados no app.",
            codeSnippet = "const pct = meta > 0 ? Math.min(100, Math.round((minutos * 100) / meta)) : 0;\nreturn <Text>{pct}% da meta diária</Text>;",
            learningPoints = listOf(
                "Limitar teto percentual com Math.min",
                "Exibir feedback imediato ao usuário no componente Text",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val bashTrack = buildTrack(
    language = TargetLanguage.BASH,
    slug = "bash",
    unitTitle = "Bash & Automação Linux",
    unitTagline = "Scripts seguros, expansão protegida, texto com grep/awk e automação de deploy.",
    seeds = listOf(
        LessonSeed(
            title = "Shebang e Modo Estrito",
            summary = "Inicie scripts com set -euo pipefail para interromper execuções logo na primeira falha.",
            codeSnippet = "#!/usr/bin/env bash\nset -euo pipefail\necho \"Iniciando deploy...\"",
            learningPoints = listOf(
                "Garantir execução portável com /usr/bin/env bash",
                "Falhar imediatamente diante de erro ou variável indefinida",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Variáveis e Valores Padrão",
            summary = "Proteja variáveis com aspas duplas e defina valores padrão com \${VAR:-padrao}.",
            codeSnippet = "APP_ENV=\"producao\"\nPORTA=\"\${PORTA:-8080}\"\necho \"Subindo em \$APP_ENV na porta \$PORTA\"",
            learningPoints = listOf(
                "Evitar quebra por espaços envolvendo expansões em aspas",
                "Aplicar fallback limpo para variáveis de ambiente",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Checagem de Arquivos",
            summary = "Valide pré-requisitos como arquivo .env antes de iniciar rotinas de publicação.",
            codeSnippet = "if [[ ! -f \".env\" ]]; then\n  echo \"Arquivo .env ausente\" >&2\n  exit 1\nfi",
            learningPoints = listOf(
                "Usar colchetes duplos [[ ]] para testes seguros no Bash",
                "Direcionar mensagens de erro para stderr (>&2)",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Laços sobre Artefatos",
            summary = "Percorra arquivos gerados em builds sem precisar analisar saída do comando ls.",
            codeSnippet = "for arquivo in dist/*.js; do\n  echo \"Verificando \$arquivo\"\ndone",
            learningPoints = listOf(
                "Usar globbing nativo do shell em loops for",
                "Automatizar checagens em lote no pipeline",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Filtros com Grep e Awk",
            summary = "Extraia linhas de erro e colunas específicas de logs diretamente no terminal.",
            codeSnippet = "grep \"ERROR\" app.log | awk '{print \$1, \$4}' | tail -n 10",
            learningPoints = listOf(
                "Combinar utilitários Unix pequenos via pipe |",
                "Inspecionar apenas os eventos mais recentes com tail",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Funções e Parâmetros",
            summary = "Modularize logs e comandos repetitivos em funções Bash com argumentos posicionais.",
            codeSnippet = "log_info() {\n  printf \"[INFO] %s\\n\" \"\$1\"\n}\nlog_info \"Build concluído\"",
            learningPoints = listOf(
                "Preferir printf a echo para formatação consistente",
                "Ler parâmetros passados via \$1, \$2",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Dependências de Ambiente",
            summary = "Verifique se binários como docker existem no PATH antes de rodar o script.",
            codeSnippet = "command -v docker >/dev/null || {\n  echo \"Instale Docker antes de continuar\" >&2; exit 1\n}",
            learningPoints = listOf(
                "Checar ferramentas com o builtin command -v",
                "Retornar códigos de saída diferentes de zero em falhas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Script de Health Check",
            summary = "Teste um endpoint HTTP com curl -fsS e sinalize sucesso ou erro para o CI.",
            codeSnippet = "if curl -fsS http://localhost:8080/health >/dev/null; then\n  echo \"Serviço saudável\"\nelse\n  echo \"Falha no health check\" >&2; exit 1\nfi",
            learningPoints = listOf(
                "Usar flags -fsS do curl para falhar em HTTP 4xx/5xx",
                "Integrar verificação automatizada a pipelines de deploy",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val terraformTrack = buildTrack(
    language = TargetLanguage.TERRAFORM,
    slug = "terraform",
    unitTitle = "Terraform & Infra as Code",
    unitTagline = "Providers versionados, recursos declarativos, variáveis HCL e outputs.",
    seeds = listOf(
        LessonSeed(
            title = "Bloco Terraform e Provider",
            summary = "Fixe a versão mínima do Terraform e configure a região principal da nuvem.",
            codeSnippet = "terraform {\n  required_version = \">= 1.6.0\"\n}\nprovider \"aws\" { region = \"sa-east-1\" }",
            learningPoints = listOf(
                "Garantir reprodutibilidade fixando versões",
                "Configurar o provider alvo em HCL",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Declarando Recursos",
            summary = "Descreva o estado desejado de um bucket de armazenamento sem scripts imperativos.",
            codeSnippet = "resource \"aws_s3_bucket\" \"assets\" {\n  bucket = \"kodora-assets-prod\"\n}",
            learningPoints = listOf(
                "Identificar tipo de recurso e nome lógico local",
                "Entender o modelo declarativo do Terraform",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Variáveis Tipadas",
            summary = "Parametrize o nome do ambiente para reutilizar o mesmo código em staging e produção.",
            codeSnippet = "variable \"env\" {\n  type    = string\n  default = \"staging\"\n}",
            learningPoints = listOf(
                "Definir tipos explícitos em blocos variable",
                "Fornecer defaults seguros para desenvolvimento",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Locals e Tags Comuns",
            summary = "Centralize metadados de custo e equipe em locals para aplicar em todos os recursos.",
            codeSnippet = "locals {\n  common_tags = { Project = \"kodora\", Env = var.env }\n}",
            learningPoints = listOf(
                "Evitar repetição de tags entre recursos",
                "Referenciar variáveis dentro de expressões locais",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Data Sources e Outputs",
            summary = "Consulte dados da conta ativa com data e exponha atributos úteis via output.",
            codeSnippet = "data \"aws_caller_identity\" \"atual\" {}\noutput \"conta_id\" {\n  value = data.aws_caller_identity.atual.account_id\n}",
            learningPoints = listOf(
                "Diferenciar resource gerenciado de data somente leitura",
                "Exportar valores de referência com output",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Múltiplos Recursos com for_each",
            summary = "Crie filas ou recursos em lote por chave nomeada evitando recriações por índice.",
            codeSnippet = "resource \"aws_sqs_queue\" \"filas\" {\n  for_each = toset([\"emails\", \"webhooks\"])\n  name     = \"kodora-\${each.key}\"\n}",
            learningPoints = listOf(
                "Preferir for_each sobre count em coleções dinâmicas",
                "Acessar cada item via each.key",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Fluxo Plan e Apply",
            summary = "Conecte dependências implícitas entre recursos referenciando atributos como ARN.",
            codeSnippet = "output \"bucket_arn\" {\n  value = aws_s3_bucket.assets.arn\n}",
            learningPoints = listOf(
                "Revisar mudanças previstas com terraform plan antes de aplicar",
                "Usar referências simbólicas para gerar grafo de dependências",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Stack Parametrizada",
            summary = "Una variáveis, interpolação de nome e tags centralizadas em um recurso completo.",
            codeSnippet = "resource \"aws_s3_bucket\" \"logs\" {\n  bucket = \"kodora-logs-\${var.env}\"\n  tags   = local.common_tags\n}",
            learningPoints = listOf(
                "Padronizar nomes por ambiente via interpolação",
                "Garantir governança aplicando local.common_tags",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val cppTrack = buildTrack(
    language = TargetLanguage.CPP,
    slug = "cpp",
    unitTitle = "C++ Moderno & Performance",
    unitTagline = "Referências const, contêineres STL, algoritmos e posse segura com RAII.",
    seeds = listOf(
        LessonSeed(
            title = "Auto, Const e Referências",
            summary = "Evite cópias caras de strings e objetos passando parâmetros por const&.",
            codeSnippet = "const std::string& nome = \"Kodora\";\nauto versao = 20;\nstd::cout << nome << \" C++\" << versao << '\\n';",
            learningPoints = listOf(
                "Usar const& para leitura sem alocação extra",
                "Aplicar auto quando o tipo está claro",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Vetores Contíguos (std::vector)",
            summary = "Prefira std::vector a arrays brutos estilo C para memória contígua segura.",
            codeSnippet = "std::vector<int> notas = {8, 9, 10};\nnotas.push_back(7);",
            learningPoints = listOf(
                "Aproveitar localidade de cache com std::vector",
                "Gerenciar crescimento dinâmico sem malloc/free",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Range-Based For",
            summary = "Percorra coleções da STL sem erros de índice usando laços baseados em intervalo.",
            codeSnippet = "int soma = 0;\nfor (const int n : notas) {\n    soma += n;\n}",
            learningPoints = listOf(
                "Eliminar bugs de off-by-one em iterações",
                "Declarar elementos de leitura como const",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Algoritmos da STL",
            summary = "Substitua laços repetitivos por algoritmos testados como std::count_if.",
            codeSnippet = "int altos = std::count_if(notas.begin(), notas.end(),\n    [](int n) { return n >= 8; });",
            learningPoints = listOf(
                "Combinar iteradores begin/end com lambdas C++",
                "Expressar a intenção diretamente pelo nome do algoritmo",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Smart Pointers e RAII",
            summary = "Gerencie alocação dinâmica automaticamente com std::unique_ptr sem delete manual.",
            codeSnippet = "auto motor = std::make_unique<Engine>();\nmotor->iniciar();",
            learningPoints = listOf(
                "Eliminar vazamentos de memória com RAII",
                "Preferir std::make_unique em vez de new",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Retorno com std::optional",
            summary = "Sinalize resultados ausentes sem recorrer a ponteiros nulos ou valores mágicos como -1.",
            codeSnippet = "std::optional<int> validarPositivo(int v) {\n    if (v <= 0) return std::nullopt;\n    return v;\n}",
            learningPoints = listOf(
                "Explicitar na assinatura quando um valor pode faltar",
                "Retornar std::nullopt em casos inválidos",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: STL Idiomática",
            summary = "Revise ordenação in-place de vetores e uso seguro de iteradores na biblioteca padrão.",
            codeSnippet = "std::sort(notas.begin(), notas.end());",
            learningPoints = listOf(
                "Aplicar algoritmos padrão diretamente sobre contêineres",
                "Manter código moderno livre de gerenciamento manual",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Média de Telemetria",
            summary = "Filtre leituras positivas em um std::vector e calcule a média protegendo contra zero.",
            codeSnippet = "double soma = 0.0; int qtd = 0;\nfor (double v : leituras) { if (v > 0.0) { soma += v; ++qtd; } }\ndouble media = qtd > 0 ? soma / qtd : 0.0;",
            learningPoints = listOf(
                "Evitar divisão por zero quando nenhuma amostra é válida",
                "Processar séries numéricas em passagem única de memória",
            ),
            estimatedMinutes = 7,
        ),
    ),
)

private val juliaTrack = buildTrack(
    language = TargetLanguage.JULIA,
    slug = "julia",
    unitTitle = "Julia & Computação Numérica",
    unitTagline = "Broadcasting rápido, multiple dispatch e modelagem científica limpa.",
    seeds = listOf(
        LessonSeed(
            title = "Vetores e Indexação 1-Based",
            summary = "Crie vetores numéricos e calcule métricas básicas lembrando que índices começam em 1.",
            codeSnippet = "temperaturas = [22.5, 24.0, 21.8]\nmedia = sum(temperaturas) / length(temperaturas)",
            learningPoints = listOf(
                "Trabalhar com arrays indexados a partir de 1",
                "Usar sum() e length() nativos sem pacotes extras",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Broadcasting com Ponto (.)",
            summary = "Aplique operações elemento a elemento em vetores com a sintaxe pontuada de Julia.",
            codeSnippet = "valores = [10.0, 20.0, 30.0]\nnormalizados = valores ./ maximum(valores)",
            learningPoints = listOf(
                "Usar ./ e .* para operar elemento a elemento",
                "Evitar alocações intermediárias com fusão de loops",
            ),
            estimatedMinutes = 4,
        ),
        LessonSeed(
            title = "Prática: Funções Numéricas",
            summary = "Escreva fórmulas concisas em uma linha com anotações de tipo opcionais.",
            codeSnippet = "energia(m::Float64, v::Float64) = 0.5 * m * v^2\nenergia(2.0, 3.0)",
            learningPoints = listOf(
                "Definir funções matemáticas curtas com =",
                "Anotar tipos numéricos para documentar contratos",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Multiple Dispatch na Prática",
            summary = "Defina métodos especializados para diferentes combinações de tipos de entrada.",
            codeSnippet = "area(r::Float64) = pi * r^2\narea(largura::Float64, altura::Float64) = largura * altura",
            learningPoints = listOf(
                "Escolher implementações em tempo de compilação pelos argumentos",
                "Manter APIs científicas consistentes sob um mesmo nome",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Structs Imutáveis",
            summary = "Agrupe coordenadas e parâmetros físicos em structs concretos de alta performance.",
            codeSnippet = "struct Ponto2D\n    x::Float64\n    y::Float64\nend",
            learningPoints = listOf(
                "Declarar campos com tipos concretos dentro de struct",
                "Permitir armazenamento eficiente na stack pelo compilador",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Prática: Compreensões Filtradas",
            summary = "Gere novos vetores numéricos filtrando valores válidos com compreensões.",
            codeSnippet = "amostras = [1.2, -0.5, 3.4, 0.0]\npositivas = [x^2 for x in amostras if x > 0]",
            learningPoints = listOf(
                "Escrever compreensões legíveis próximas à notação matemática",
                "Aplicar filtros condicionais inline",
            ),
            estimatedMinutes = 6,
        ),
        LessonSeed(
            title = "Revisão: Fusão de Broadcasting",
            summary = "Combine operadores pontuados para calcular desvios absolutos sem alocar vetores extras.",
            codeSnippet = "erros = abs.(observado .- previsto)",
            learningPoints = listOf(
                "Fazer broadcast de funções escalares como abs.()",
                "Manter operações vetoriais rápidas e concisas",
            ),
            estimatedMinutes = 5,
        ),
        LessonSeed(
            title = "Desafio: Erro Quadrático Médio",
            summary = "Implemente o cálculo vetorizado de RMSE comparando valores reais e preditos.",
            codeSnippet = "function rmse(y_true, y_pred)\n    return sqrt(sum((y_true .- y_pred) .^ 2) / length(y_true))\nend",
            learningPoints = listOf(
                "Integrar broadcasting .- e .^ 2 em métricas de erro",
                "Escrever código numérico genérico para qualquer tamanho de vetor",
            ),
            estimatedMinutes = 7,
        ),
    ),
)
