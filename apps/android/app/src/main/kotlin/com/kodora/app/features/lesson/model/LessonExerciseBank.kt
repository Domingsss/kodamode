package com.kodora.app.features.lesson.model

import com.kodora.app.features.auth.model.TargetLanguage
import com.kodora.app.features.home.model.CourseCatalog
import com.kodora.app.features.home.model.LessonNode
import kotlin.random.Random

/**
 * Banco híbrido de exercícios por lição: combina lições flagship curadas manualmente
 * com um gerador determinístico sensível à sintaxe para todas as 21 linguagens.
 */
object LessonExerciseBank {

    fun exercisesFor(
        lesson: LessonNode,
        language: TargetLanguage,
    ): List<LessonExercise> {
        val concept = LessonExercise.Concept(
            id = "${lesson.id}-concept",
            prompt = lesson.title,
            explanation = lesson.summary,
            codeSnippet = lesson.codeSnippet,
            bulletPoints = lesson.learningPoints.ifEmpty {
                listOf("Pratique a sintaxe essencial de ${language.label}.")
            },
        )

        val curated = curatedExercisesFor(lesson)
        if (curated != null) {
            return listOf(concept, curated.fillBlank, curated.orderCode, curated.multipleChoice)
        }

        return listOf(
            concept,
            generateFillBlank(lesson, language),
            generateOrderCode(lesson, language),
            generateMultipleChoice(lesson, language),
        )
    }

    private data class CuratedInteractiveSet(
        val fillBlank: LessonExercise.FillBlank,
        val orderCode: LessonExercise.OrderCode,
        val multipleChoice: LessonExercise.MultipleChoice,
    )

    private fun curatedExercisesFor(lesson: LessonNode): CuratedInteractiveSet? = when (lesson.id) {
        "kotlin-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Complete o operador Elvis para definir um valor padrão quando `apelido` for nulo:",
                codeWithBlank = "val apelido: String? = null\nval exibicao = apelido _____ \"Desenvolvedor\"",
                options = listOf("!!", "?.", "?:", "=>"),
                correctOption = "?:",
                explanation = "O operador Elvis (`?:`) avalia e retorna o fallback à direita apenas quando o lado esquerdo é null.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os tokens para declarar uma referência imutável com fallback seguro:",
                shuffledTokens = listOf("?:", "val", "\"Dev\"", "=", "apelido", "exibicao"),
                correctOrder = listOf("val", "exibicao", "=", "apelido", "?:", "\"Dev\""),
                explanation = "Em Kotlin, `val nome = opcional ?: padrao` garante segurança contra nulos sem `if` verboso.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "O que acontece quando `apelido` é `null` no trecho abaixo?",
                codeSnippet = "val apelido: String? = null\nval exibicao = apelido ?: \"Desenvolvedor\"",
                options = listOf(
                    "O app lança NullPointerException em tempo de execução",
                    "`exibicao` recebe \"Desenvolvedor\" com segurança",
                    "O compilador exige um bloco try/catch obrigatório",
                    "`exibicao` permanece com tipo String? e valor null",
                ),
                correctIndex = 1,
                explanation = "Como `apelido` é null, o operador Elvis retorna \"Desenvolvedor\" e `exibicao` assume tipo `String` não nulo.",
            ),
        )

        "sql-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Qual cláusula limita o resultado SQL para retornar no máximo 20 linhas?",
                codeWithBlank = "SELECT nome, email\nFROM usuarios\n_____ 20;",
                options = listOf("WHERE", "LIMIT", "GROUP BY", "HAVING"),
                correctOption = "LIMIT",
                explanation = "`LIMIT 20` restringe a quantidade máxima de registros retornados pela consulta.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Organize os blocos para montar a consulta SQL válida:",
                shuffledTokens = listOf("FROM", "LIMIT 20;", "SELECT", "usuarios", "nome, email"),
                correctOrder = listOf("SELECT", "nome, email", "FROM", "usuarios", "LIMIT 20;"),
                explanation = "A estrutura básica SQL começa com `SELECT` (colunas), segue com `FROM` (tabela) e finaliza com `LIMIT`.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Por que devemos listar colunas específicas em `SELECT nome, email` em vez de `SELECT *`?",
                codeSnippet = "SELECT nome, email\nFROM usuarios\nLIMIT 20;",
                options = listOf(
                    "Porque `SELECT *` não aceita a cláusula LIMIT",
                    "Para reduzir leitura em disco e tráfego de colunas desnecessárias",
                    "Porque `SELECT *` ordena automaticamente por chave primária",
                    "Para impedir que registros duplicados apareçam no retorno",
                ),
                correctIndex = 1,
                explanation = "Projetar apenas as colunas necessárias melhora performance de I/O, rede e clareza da consulta.",
            ),
        )

        "python-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Qual prefixo habilita a interpolação direta de variáveis em strings Python?",
                codeWithBlank = "projeto = \"kodora-api\"\nversao = 2\nprint(_____\"{projeto} v{versao} pronto\")",
                options = listOf("var", "f", "str", "fmt"),
                correctOption = "f",
                explanation = "O prefixo `f` cria uma f-string, avaliando expressões dentro de `{}` em tempo de execução.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Monte a chamada Python para imprimir a mensagem formatada:",
                shuffledTokens = listOf("(", "print", ")", "f\"{projeto} v{versao}\""),
                correctOrder = listOf("print", "(", "f\"{projeto} v{versao}\"", ")"),
                explanation = "Em Python 3, `print(...)` é uma função e recebe a f-string como argumento.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Qual será a saída exibida no terminal pelo código abaixo?",
                codeSnippet = "projeto = \"kodora-api\"\nversao = 2\nprint(f\"{projeto} v{versao} pronto\")",
                options = listOf(
                    "{projeto} v{versao} pronto",
                    "kodora-api v2 pronto",
                    "Erro de tipo ao misturar str e int",
                    "projeto versao pronto",
                ),
                correctIndex = 1,
                explanation = "A f-string interpola `{projeto}` e converte o inteiro `versao` automaticamente para texto.",
            ),
        )

        "java-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Complete com a palavra-chave que impede a reatribuição de `tentativasMax`:",
                codeWithBlank = "final String servico = \"pagamentos\";\n_____ int tentativasMax = 3;\nfinal var ativo = true;",
                options = listOf("const", "let", "final", "static"),
                correctOption = "final",
                explanation = "Em Java, o modificador `final` garante que uma variável local seja atribuída apenas uma vez.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os tokens para declarar uma constante tipada em Java:",
                shuffledTokens = listOf("String", "\"pagamentos\";", "final", "=", "servico"),
                correctOrder = listOf("final", "String", "servico", "=", "\"pagamentos\";"),
                explanation = "A declaração segue `final` + tipo (`String`) + nome (`servico`) + valor inicial.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Quando é recomendado usar `var` em variáveis locais no Java moderno?",
                codeSnippet = "final var ativo = true;",
                options = listOf(
                    "Para permitir que a variável troque de tipo durante a execução",
                    "Apenas quando o tipo já está evidente pela expressão à direita",
                    "Somente em parâmetros de métodos e atributos de classe",
                    "Para substituir tipos primitivos por Object automaticamente",
                ),
                correctIndex = 1,
                explanation = "`var` mantém tipagem estática em compilação e deixa o código mais limpo quando o tipo é óbvio.",
            ),
        )

        "typescript-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Complete a anotação com o tipo primitivo de texto correto em TypeScript:",
                codeWithBlank = "const curso: _____ = \"TypeScript\";\nlet concluidas = 3;\nconst ativo = true;",
                options = listOf("text", "String", "string", "any"),
                correctOption = "string",
                explanation = "Em TypeScript, o tipo primitivo para texto é `string` em letras minúsculas.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os tokens para declarar a constante tipada em TypeScript:",
                shuffledTokens = listOf("string", "=", "const", "\"TypeScript\";", "curso:"),
                correctOrder = listOf("const", "curso:", "string", "=", "\"TypeScript\";"),
                explanation = "A anotação de tipo em TypeScript é escrita logo após o nome da variável separada por `:`.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Por que devemos evitar o tipo `any` logo no início de um projeto TypeScript?",
                codeSnippet = "const curso: string = \"TypeScript\";\nlet concluidas = 3;",
                options = listOf(
                    "Porque `any` só compila em arquivos JavaScript puros",
                    "Porque `any` transforma números em strings em runtime",
                    "Porque `any` desliga a checagem de tipos e esconde bugs até a execução",
                    "Porque o navegador bloqueia funções que usam `any`",
                ),
                correctIndex = 2,
                explanation = "Usar `any` anula a proteção do compilador; prefira tipos explícitos ou inferência estática.",
            ),
        )

        "go-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Complete o operador idiomático de declaração curta com inferência em Go:",
                codeWithBlank = "const porta = \":8080\"\nservico _____ \"auth-service\"\nfmt.Println(servico, porta)",
                options = listOf("var", ":=", "=>", "=="),
                correctOption = ":=",
                explanation = "Em Go, `:=` declara e inicializa uma variável local inferindo o tipo automaticamente.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os blocos para declarar e imprimir em Go:",
                shuffledTokens = listOf("\"auth-service\"", "servico", ":="),
                correctOrder = listOf("servico", ":=", "\"auth-service\""),
                explanation = "Dentro de funções Go, `nome := valor` cria a variável com o tipo da expressão à direita.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Qual é a diferença entre `const porta = \":8080\"` e `servico := \"auth-service\"` em Go?",
                codeSnippet = "const porta = \":8080\"\nservico := \"auth-service\"",
                options = listOf(
                    "`const` cria um valor fixo em compilação e `:=` declara variável local",
                    "`:=` só funciona para números inteiros em Go",
                    "`const` permite reatribuir o valor dentro de goroutines",
                    "Não há diferença prática entre os dois operadores",
                ),
                correctIndex = 0,
                explanation = "Constantes com `const` são imutáveis em tempo de compilação, enquanto `:=` declara variáveis locais mutáveis.",
            ),
        )

        "javascript-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Complete a declaração usando a palavra-chave recomendada para referências que não mudam:",
                codeWithBlank = "_____ linguagem = \"JavaScript\";\nlet pontuacao = 40;",
                options = listOf("var", "const", "val", "final"),
                correctOption = "const",
                explanation = "No JavaScript moderno, usamos `const` por padrão e reservamos `let` apenas quando há reatribuição.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os tokens da declaração segura em JavaScript:",
                shuffledTokens = listOf("=", "const", "\"JavaScript\";", "linguagem"),
                correctOrder = listOf("const", "linguagem", "=", "\"JavaScript\";"),
                explanation = "`const` impede que a variável receba outra referência acidentalmente no escopo de bloco.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Qual é o formato correto para interpolar variáveis em uma template string JS?",
                codeSnippet = "const linguagem = \"JavaScript\";\nlet pontuacao = 40;",
                options = listOf(
                    "Usando aspas simples e #{variavel}",
                    "Usando crases e \${variavel}",
                    "Usando aspas duplas e f\"{variavel}\"",
                    "Usando colchetes [[variavel]]",
                ),
                correctIndex = 1,
                explanation = "Template literals usam crases (`` ` ``) e placeholders `\${expressao}` para interpolação limpa.",
            ),
        )

        "react-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Complete a assinatura de `BadgeProps` marcando `active` como propriedade opcional:",
                codeWithBlank = "type BadgeProps = { label: string; active_____: boolean };",
                options = listOf("!", "?", "*", "&"),
                correctOption = "?",
                explanation = "Em TypeScript, `?` após o nome da prop indica que ela é opcional ao instanciar o componente.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os tokens do retorno JSX do componente `Badge`:",
                shuffledTokens = listOf("{label}", "<span data-active={active}>", "return", "</span>;"),
                correctOrder = listOf("return", "<span data-active={active}>", "{label}", "</span>;"),
                explanation = "Componentes React retornam elementos JSX que combinam atributos dinâmicos e conteúdo entre chaves.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Qual a vantagem de desestruturar props com valor padrão em `{ label, active = false }`?",
                codeSnippet = "export function Badge({ label, active = false }: BadgeProps) {\n  return <span data-active={active}>{label}</span>;\n}",
                options = listOf(
                    "Impede que o componente receba `label` como texto",
                    "Garante comportamento previsível mesmo quando `active` não é informado",
                    "Transforma automaticamente todas as props em estado global",
                    "Elimina a necessidade de tipar as propriedades com TypeScript",
                ),
                correctIndex = 1,
                explanation = "Valores padrão na desestruturação evitam `undefined` quando props opcionais são omitidas.",
            ),
        )

        "csharp-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Qual modificador define uma constante avaliada em compilação no C#?",
                codeWithBlank = "_____ string ambiente = \"Producao\";\nvar porta = 5000;",
                options = listOf("val", "const", "final", "let"),
                correctOption = "const",
                explanation = "Em C#, `const` declara valores imutáveis conhecidos em tempo de compilação.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os tokens para declarar e inicializar `porta` com inferência em C#:",
                shuffledTokens = listOf("5000;", "var", "=", "porta"),
                correctOrder = listOf("var", "porta", "=", "5000;"),
                explanation = "`var` no C# infere o tipo estático (`int`) diretamente do literal à direita.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Para que serve o prefixo `\$` antes das aspas em `\$\"API {ambiente} na porta {porta}\"`?",
                codeSnippet = "Console.WriteLine(\$\"API {ambiente} na porta {porta}\");",
                options = listOf(
                    "Declarar uma expressão regular compilada",
                    "Ativar interpolação de variáveis e expressões dentro da string",
                    "Converter a string para formato JSON automaticamente",
                    "Indicar que a string será executada como comando SQL",
                ),
                correctIndex = 1,
                explanation = "Em C#, `\$` habilita string interpolation, substituindo `{expressao}` de forma legível e segura.",
            ),
        )

        "bash-01" -> CuratedInteractiveSet(
            fillBlank = LessonExercise.FillBlank(
                id = "${lesson.id}-blank",
                prompt = "Qual comando ativa o modo estrito no Bash para falhar ao encontrar erros ou variáveis indefinidas?",
                codeWithBlank = "#!/usr/bin/env bash\n_____ -euo pipefail\necho \"Iniciando deploy...\"",
                options = listOf("export", "set", "local", "echo"),
                correctOption = "set",
                explanation = "`set -euo pipefail` interrompe o script no primeiro erro, variável não definida ou falha em pipes.",
            ),
            orderCode = LessonExercise.OrderCode(
                id = "${lesson.id}-order",
                prompt = "Ordene os argumentos do modo estrito no Bash:",
                shuffledTokens = listOf("pipefail", "-euo", "set"),
                correctOrder = listOf("set", "-euo", "pipefail"),
                explanation = "Combinar `-e`, `-u` e `-o pipefail` torna scripts de automação previsíveis e seguros em CI/CD.",
            ),
            multipleChoice = LessonExercise.MultipleChoice(
                id = "${lesson.id}-choice",
                prompt = "Por que usamos `#!/usr/bin/env bash` na primeira linha do script?",
                codeSnippet = "#!/usr/bin/env bash\nset -euo pipefail",
                options = listOf(
                    "Para comentar o script inteiro antes da execução",
                    "Para localizar o binário `bash` no PATH de forma portável",
                    "Para conceder permissão de root automaticamente",
                    "Para rodar o script dentro de um container Docker",
                ),
                correctIndex = 1,
                explanation = "`/usr/bin/env bash` funciona em diferentes distribuições Linux e macOS respeitando o PATH ativo.",
            ),
        )

        else -> null
    }

    // -------------------------------------------------------------------------
    // Gerador determinístico sensível à sintaxe
    // -------------------------------------------------------------------------

    private data class TokenMatch(
        val text: String,
        val range: IntRange,
        val outsideStringsAndComments: Boolean,
    )

    private fun generateFillBlank(
        lesson: LessonNode,
        language: TargetLanguage,
    ): LessonExercise.FillBlank {
        val code = lesson.codeSnippet
        val candidates = findTokenCandidates(code, language)
        val keywords = LANGUAGE_KEYWORDS[language].orEmpty()
        val keywordSet = keywords.toSet()
        val keywordLower = keywords.map { it.lowercase() }.toSet()

        val scored = candidates
            .filter { it.text.length >= 2 }
            .ifEmpty { candidates }
            .map { match ->
                var score = 0
                if (match.outsideStringsAndComments) score += 200
                if (match.text in keywordSet) {
                    score += 120
                } else if (match.text.lowercase() in keywordLower) {
                    score += 80
                }
                if (match.text.length >= 4) {
                    score += 25
                } else if (match.text.length == 3) {
                    score += 15
                }
                if (match.text.first().isUpperCase()) score += 10
                val prevChar = code.getOrNull(match.range.first - 1)
                val nextChar = code.getOrNull(match.range.last + 1)
                if (prevChar == '.' && nextChar != '(') score -= 20
                if (nextChar == '.' && prevChar?.isLetterOrDigit() == true) score -= 20
                match to score
            }

        val random = Random(lesson.id.hashCode())
        val chosen = if (scored.isNotEmpty()) {
            val maxScore = scored.maxOf { it.second }
            val topCandidates = scored.filter { it.second >= maxScore - 15 }.map { it.first }
            topCandidates[random.nextInt(topCandidates.size)]
        } else {
            null
        }

        val correctOption: String
        val codeWithBlank: String
        if (chosen != null) {
            correctOption = chosen.text
            codeWithBlank = code.replaceRange(chosen.range, "_____")
        } else {
            correctOption = keywords.firstOrNull() ?: "return"
            codeWithBlank = "$code\n_____"
        }

        val distractorPool = (keywords + GENERIC_CODE_DISTRACTORS)
            .distinct()
            .filter { it != correctOption && it.isNotBlank() }

        val preferredPool = distractorPool
            .filter { it.lowercase() != correctOption.lowercase() }
            .distinctBy { it.lowercase() }
            .ifEmpty { distractorPool }

        val shuffledPool = preferredPool.shuffled(Random(lesson.id.hashCode() + 17))
        val distractors = shuffledPool.take(3).toMutableList()
        for (fallback in GENERIC_CODE_DISTRACTORS) {
            if (distractors.size >= 3) break
            if (fallback != correctOption && fallback !in distractors) {
                distractors.add(fallback)
            }
        }

        val options = (listOf(correctOption) + distractors.take(3))
            .shuffled(Random(lesson.id.hashCode() + 31))

        val explanation = lesson.learningPoints.firstOrNull()?.takeIf { it.isNotBlank() }
            ?: lesson.summary

        return LessonExercise.FillBlank(
            id = "${lesson.id}-blank",
            prompt = "Complete a lacuna do código em ${language.label} com o termo correto:",
            codeWithBlank = codeWithBlank,
            options = options,
            correctOption = correctOption,
            explanation = "$explanation (${lesson.summary})",
        )
    }

    private fun generateOrderCode(
        lesson: LessonNode,
        language: TargetLanguage,
    ): LessonExercise.OrderCode {
        val correctOrder = extractOrderTokens(lesson.codeSnippet, language)
        val random = Random(lesson.id.hashCode() + 73)
        var shuffled = correctOrder.shuffled(random)
        if (shuffled == correctOrder) {
            shuffled = rotateUntilDifferent(correctOrder)
        }

        val takeaway = lesson.learningPoints.firstOrNull()?.takeIf { it.isNotBlank() }
            ?: lesson.summary

        return LessonExercise.OrderCode(
            id = "${lesson.id}-order",
            prompt = "Ordene os blocos para montar uma instrução válida de \"${lesson.title}\":",
            shuffledTokens = shuffled,
            correctOrder = correctOrder,
            explanation = "$takeaway. ${lesson.summary}",
        )
    }

    private fun generateMultipleChoice(
        lesson: LessonNode,
        language: TargetLanguage,
    ): LessonExercise.MultipleChoice {
        val correctOption = lesson.learningPoints
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?: lesson.summary.trim()

        val excludedNormalized = (lesson.learningPoints + correctOption + lesson.summary)
            .map { it.trim().lowercase() }
            .toSet()

        val titleKeywords = lesson.title
            .lowercase()
            .split(Regex("[^a-zA-ZÀ-ÿ0-9]+"))
            .filter { it.length >= 5 }
            .toSet()

        val trackLessons = CourseCatalog.trackFor(language).lessons
            .filter { it.id != lesson.id }

        val unrelatedPoints = mutableListOf<String>()
        val otherTrackPoints = mutableListOf<String>()

        for (other in trackLessons) {
            val sharesTitleTopic = other.title
                .lowercase()
                .split(Regex("[^a-zA-ZÀ-ÿ0-9]+"))
                .any { it.length >= 5 && it in titleKeywords }

            for (point in other.learningPoints) {
                val clean = point.trim()
                if (clean.isNotBlank() && clean.lowercase() !in excludedNormalized) {
                    if (!sharesTitleTopic) {
                        unrelatedPoints.add(clean)
                    } else {
                        otherTrackPoints.add(clean)
                    }
                }
            }
        }

        val seenLower = mutableSetOf(correctOption.lowercase())
        val distractors = mutableListOf<String>()

        fun addFrom(source: List<String>, seedOffset: Int) {
            for (candidate in source.shuffled(Random(lesson.id.hashCode() + seedOffset))) {
                if (distractors.size >= 3) break
                val norm = candidate.trim().lowercase()
                if (candidate.isNotBlank() && seenLower.add(norm)) {
                    distractors.add(candidate.trim())
                }
            }
        }

        addFrom(unrelatedPoints, 97)
        addFrom(otherTrackPoints, 103)
        addFrom(GENERIC_MC_DISTRACTORS, 109)

        val options = (listOf(correctOption) + distractors.take(3))
            .shuffled(Random(lesson.id.hashCode() + 131))
        val correctIndex = options.indexOf(correctOption)

        return LessonExercise.MultipleChoice(
            id = "${lesson.id}-choice",
            prompt = "Analisando \"${lesson.title}\" em ${language.label}, qual prática esse exemplo aplica?",
            codeSnippet = lesson.codeSnippet,
            options = options,
            correctIndex = correctIndex,
            explanation = lesson.summary,
        )
    }

    // -------------------------------------------------------------------------
    // Helpers de tokenização e análise de código
    // -------------------------------------------------------------------------

    private fun findTokenCandidates(
        code: String,
        language: TargetLanguage,
    ): List<TokenMatch> {
        val allowHyphen = language == TargetLanguage.HTML_CSS
        val hashIsComment = language in HASH_COMMENT_LANGUAGES
        val matches = mutableListOf<TokenMatch>()

        var i = 0
        var quoteChar: Char? = null
        var inLineComment = false
        var inBlockComment = false
        var escaped = false

        while (i < code.length) {
            val c = code[i]
            val next = code.getOrNull(i + 1)

            if (inLineComment) {
                if (c == '\n') inLineComment = false
                i++
                continue
            }
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false
                    i += 2
                } else {
                    i++
                }
                continue
            }
            if (quoteChar != null) {
                if (escaped) {
                    escaped = false
                    i++
                    continue
                }
                if (c == '\\') {
                    escaped = true
                    i++
                    continue
                }
                if (c == quoteChar) {
                    quoteChar = null
                    i++
                    continue
                }
                if (isTokenStart(c)) {
                    val start = i
                    i++
                    while (i < code.length && isTokenBody(code[i], allowHyphen)) {
                        i++
                    }
                    val token = code.substring(start, i).trimEnd('-')
                    if (token.isNotEmpty()) {
                        val end = start + token.length - 1
                        val prevOutside = code.getOrNull(start - 1)
                        val nextOutside = code.getOrNull(end + 1)
                        if (prevOutside != '{' && nextOutside != '}') {
                            matches.add(TokenMatch(token, start..end, outsideStringsAndComments = false))
                        }
                    }
                    continue
                }
                i++
                continue
            }

            // Comentários fora de strings
            if (c == '/' && next == '/') {
                inLineComment = true
                i += 2
                continue
            }
            if (c == '/' && next == '*') {
                inBlockComment = true
                i += 2
                continue
            }
            if (c == '-' && next == '-' && language == TargetLanguage.SQL) {
                inLineComment = true
                i += 2
                continue
            }
            if (c == '#' && (hashIsComment || next == '!')) {
                inLineComment = true
                i++
                continue
            }

            if (c == '"' || c == '\'' || c == '`') {
                quoteChar = c
                i++
                continue
            }

            if (isTokenStart(c)) {
                val start = i
                i++
                while (i < code.length && isTokenBody(code[i], allowHyphen)) {
                    i++
                }
                val token = code.substring(start, i).trimEnd('-')
                if (token.isNotEmpty()) {
                    val end = start + token.length - 1
                    matches.add(TokenMatch(token, start..end, outsideStringsAndComments = true))
                }
                continue
            }

            i++
        }
        return matches
    }

    private fun isTokenStart(c: Char): Boolean = c.isLetter() || c == '_'

    private fun isTokenBody(c: Char, allowHyphen: Boolean): Boolean =
        c.isLetterOrDigit() || c == '_' || (allowHyphen && c == '-')

    private fun extractOrderTokens(
        codeSnippet: String,
        language: TargetLanguage,
    ): List<String> {
        val nonCommentLines = codeSnippet.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() && !isCommentLine(it, language) }

        val candidateLines = nonCommentLines.ifEmpty {
            codeSnippet.lines().map { it.trim() }.filter { it.isNotBlank() }
        }

        // 1. Melhor linha única já entre 3..6 tokens por espaço (respeitando strings)
        val idealLineTokens = candidateLines
            .map { line -> line to splitRespectingQuotes(line) }
            .filter { (_, tokens) -> tokens.size in 3..6 && tokens.distinct().size >= 2 }
            .maxByOrNull { (line, tokens) -> scoreOrderLine(line, tokens) }
            ?.second
        if (idealLineTokens != null) return idealLineTokens

        // 2. Linha única com > 6 tokens compactada de forma equilibrada
        val longLineTokens = candidateLines
            .map { splitRespectingQuotes(it) }
            .filter { it.size > 6 && it.distinct().size >= 2 }
            .minByOrNull { it.size }
            ?.let { compactToMaxTokens(it, maxTokens = 5) }
        if (longLineTokens != null && longLineTokens.size >= 3 && longLineTokens.distinct().size >= 2) {
            return longLineTokens
        }

        // 3. Quebra sintática em pontuações fora de strings para linhas densas (ex.: C++ / HTML)
        val syntaxTokens = candidateLines
            .sortedByDescending { it.length }
            .map { splitBySyntax(it) }
            .firstOrNull { it.size >= 3 && it.distinct().size >= 2 }
        if (syntaxTokens != null) return compactToMaxTokens(syntaxTokens, maxTokens = 6)

        // 4. Combinação de linhas inteiras quando cada linha é curta (ex.: struct ... end)
        if (candidateLines.size in 3..6 && candidateLines.distinct().size >= 2) {
            return candidateLines
        }

        // 5. Fallback unindo tokens de todas as linhas do snippet
        val combinedTokens = candidateLines
            .flatMap { splitBySyntax(it) }
            .filter { it.isNotBlank() }
            .let { compactToMaxTokens(it, maxTokens = 6) }
        if (combinedTokens.size >= 3 && combinedTokens.distinct().size >= 2) {
            return combinedTokens
        }

        // 6. Salvaguarda extrema para trechos mínimos
        val atomicPieces = codeSnippet.trim()
            .split(Regex("(?<=\\W)|(?=\\W)"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val compacted = compactToMaxTokens(atomicPieces, maxTokens = 6)
        return if (compacted.size >= 3 && compacted.distinct().size >= 2) {
            compacted
        } else {
            val base = compacted.ifEmpty { listOf(language.tag, "code") }
            val padded = base.toMutableList()
            var idx = 0
            while (padded.size < 3 || padded.distinct().size < 2) {
                val filler = listOf("(", ")", ";")[idx % 3]
                padded.add(filler)
                idx++
            }
            padded.take(6)
        }
    }

    private fun isCommentLine(line: String, language: TargetLanguage): Boolean {
        if (line.startsWith("//") || line.startsWith("/*") || line.startsWith("*")) return true
        if (line.startsWith("--") && language == TargetLanguage.SQL) return true
        if (line.startsWith("#") && (language in HASH_COMMENT_LANGUAGES || line.startsWith("#!"))) {
            return true
        }
        return false
    }

    private fun scoreOrderLine(line: String, tokens: List<String>): Int {
        var score = 0
        score += when (tokens.size) {
            4, 5 -> 50
            3, 6 -> 30
            else -> 0
        }
        val first = tokens.first()
        if (!first.startsWith(".") && !first.startsWith(")") && !first.startsWith("}")) {
            score += 25
        }
        if (line.count { it == '(' } == line.count { it == ')' } &&
            line.count { it == '{' } == line.count { it == '}' }
        ) {
            score += 20
        }
        if (line.length <= 68) score += 10
        return score
    }

    private fun splitRespectingQuotes(line: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        var quoteChar: Char? = null
        var escaped = false

        for (ch in line.trim()) {
            if (escaped) {
                current.append(ch)
                escaped = false
                continue
            }
            if (ch == '\\' && quoteChar != null) {
                current.append(ch)
                escaped = true
                continue
            }
            if (quoteChar != null) {
                current.append(ch)
                if (ch == quoteChar) quoteChar = null
                continue
            }
            if (ch == '"' || ch == '\'' || ch == '`') {
                quoteChar = ch
                current.append(ch)
                continue
            }
            if (ch.isWhitespace()) {
                if (current.isNotEmpty()) {
                    tokens.add(current.toString())
                    current.setLength(0)
                }
            } else {
                current.append(ch)
            }
        }
        if (current.isNotEmpty()) tokens.add(current.toString())
        return tokens.filter { it.isNotBlank() }
    }

    private fun splitBySyntax(line: String): List<String> {
        val rough = splitRespectingQuotes(line)
        val result = mutableListOf<String>()
        for (part in rough) {
            if (part.startsWith("\"") || part.startsWith("'") || part.startsWith("`")) {
                result.add(part)
                continue
            }
            val buf = StringBuilder()
            var inQuote: Char? = null
            var escaped = false
            var i = 0
            while (i < part.length) {
                val c = part[i]
                if (inQuote != null) {
                    buf.append(c)
                    if (escaped) {
                        escaped = false
                    } else if (c == '\\') {
                        escaped = true
                    } else if (c == inQuote) {
                        inQuote = null
                    }
                    i++
                    continue
                }
                if (c == '"' || c == '\'' || c == '`') {
                    inQuote = c
                    buf.append(c)
                    i++
                    continue
                }
                if (c == '>' && part.getOrNull(i + 1) == '<') {
                    buf.append(c)
                    result.add(buf.toString())
                    buf.setLength(0)
                    i++
                    continue
                }
                if (c == ':' && part.getOrNull(i + 1) == ':' && buf.isNotEmpty()) {
                    result.add(buf.toString())
                    buf.setLength(0)
                    result.add("::")
                    i += 2
                    continue
                }
                if (c == '(' && buf.isNotEmpty()) {
                    buf.append(c)
                    result.add(buf.toString())
                    buf.setLength(0)
                    i++
                    continue
                }
                if (c == ',' && buf.isNotEmpty()) {
                    buf.append(c)
                    result.add(buf.toString())
                    buf.setLength(0)
                    i++
                    continue
                }
                if (c == '=' && buf.isNotEmpty() && part.getOrNull(i + 1) != '=') {
                    result.add(buf.toString())
                    buf.setLength(0)
                    result.add("=")
                    i++
                    continue
                }
                buf.append(c)
                i++
            }
            if (buf.isNotEmpty()) result.add(buf.toString())
        }
        return result.filter { it.isNotBlank() }
    }

    private fun compactToMaxTokens(tokens: List<String>, maxTokens: Int): List<String> {
        if (tokens.size <= maxTokens) return tokens
        val mutable = tokens.toMutableList()
        while (mutable.size > maxTokens) {
            var bestIdx = 0
            var bestScore = Int.MAX_VALUE
            for (i in 0 until mutable.lastIndex) {
                val combinedLen = mutable[i].length + mutable[i + 1].length
                if (combinedLen < bestScore) {
                    bestScore = combinedLen
                    bestIdx = i
                }
            }
            mutable[bestIdx] = "${mutable[bestIdx]} ${mutable[bestIdx + 1]}"
            mutable.removeAt(bestIdx + 1)
        }
        return mutable
    }

    private fun rotateUntilDifferent(tokens: List<String>): List<String> {
        for (shift in 1 until tokens.size) {
            val rotated = tokens.drop(shift) + tokens.take(shift)
            if (rotated != tokens) return rotated
        }
        return tokens.reversed()
    }

    private val HASH_COMMENT_LANGUAGES = setOf(
        TargetLanguage.PYTHON,
        TargetLanguage.PYSPARK,
        TargetLanguage.R,
        TargetLanguage.BASH,
        TargetLanguage.TERRAFORM,
        TargetLanguage.JULIA,
    )

    private val GENERIC_CODE_DISTRACTORS = listOf(
        "return", "filter", "select", "const", "value", "class", "async", "default",
    )

    private val GENERIC_MC_DISTRACTORS = listOf(
        "Mutar listas globais diretamente para economizar declarações",
        "Substituir validações explícitas por valores mágicos como -1",
        "Usar tipos dinâmicos genéricos em todo contrato público",
        "Misturar chamadas de rede síncronas dentro da camada de apresentação",
        "Duplicar blocos inteiros em vez de extrair funções coesas",
        "Ignorar tratamento de erros mantendo apenas comentários no código",
    )

    private val LANGUAGE_KEYWORDS: Map<TargetLanguage, List<String>> = mapOf(
        TargetLanguage.JAVA to listOf(
            "final", "var", "record", "public", "class", "if", "throw", "new",
            "return", "stream", "filter", "map", "mapToDouble", "sum", "toList",
            "orElse", "Optional", "List", "Map", "of", "try", "catch",
        ),
        TargetLanguage.CSHARP to listOf(
            "const", "var", "string", "decimal", "public", "record", "switch",
            "Where", "Select", "OrderBy", "ToList", "Sum", "MapGet", "Results",
            "Ok", "async", "await", "Task", "interface", "readonly",
        ),
        TargetLanguage.PYTHON to listOf(
            "def", "return", "for", "if", "else", "try", "except", "import",
            "from", "print", "len", "sum", "round", "get", "dict", "list",
            "int", "float", "str", "with", "yield", "lambda", "async",
        ),
        TargetLanguage.NODEJS to listOf(
            "interface", "type", "const", "let", "async", "function", "await",
            "return", "throw", "new", "try", "catch", "Promise", "all", "map",
            "reduce", "trim", "toLowerCase", "includes", "status", "json", "export",
        ),
        TargetLanguage.GO to listOf(
            "const", "type", "struct", "func", "return", "if", "err", "nil",
            "make", "chan", "go", "range", "for", "append", "len", "error",
            "defer", "select", "switch", "package",
        ),
        TargetLanguage.SQL to listOf(
            "SELECT", "FROM", "WHERE", "GROUP", "BY", "HAVING", "ORDER", "DESC",
            "LIMIT", "INNER", "LEFT", "JOIN", "COUNT", "SUM", "AVG", "AS",
            "ON", "AND", "DISTINCT", "COALESCE", "OVER", "PARTITION",
        ),
        TargetLanguage.PYSPARK to listOf(
            "from", "import", "SparkSession", "builder", "getOrCreate", "read",
            "parquet", "select", "filter", "withColumn", "groupBy", "agg",
            "alias", "count", "sum", "join", "orderBy", "desc", "show", "col",
        ),
        TargetLanguage.R to listOf(
            "library", "mean", "sum", "summary", "data", "frame", "filter",
            "select", "mutate", "group_by", "summarise", "arrange", "desc",
            "TRUE", "FALSE", "NA", "na", "is", "return", "function",
        ),
        TargetLanguage.SCALA to listOf(
            "val", "var", "case", "class", "match", "Option", "Some", "None",
            "getOrElse", "List", "filter", "map", "collect", "groupBy", "view",
            "mapValues", "toMap", "for", "yield", "sum", "if", "else",
        ),
        TargetLanguage.TYPESCRIPT to listOf(
            "const", "let", "interface", "type", "readonly", "function", "return",
            "unknown", "string", "number", "boolean", "typeof", "Partial", "Pick",
            "Record", "Omit", "filter", "map", "export", "async",
        ),
        TargetLanguage.JAVASCRIPT to listOf(
            "const", "let", "function", "async", "await", "return", "fetch",
            "json", "filter", "map", "reduce", "includes", "toLowerCase",
            "addEventListener", "Number", "String", "console", "log", "export",
        ),
        TargetLanguage.HTML_CSS to listOf(
            "main", "article", "section", "header", "display", "flex", "grid",
            "align-items", "justify-content", "gap", "padding", "border", "margin",
            "auto", "repeat", "minmax", "media", "min-width", "outline", "transition",
        ),
        TargetLanguage.REACT to listOf(
            "type", "export", "function", "return", "useState", "useEffect",
            "useMemo", "useCallback", "key", "map", "filter", "onClick",
            "onChange", "value", "length", "round", "const", "props",
        ),
        TargetLanguage.KOTLIN to listOf(
            "val", "var", "fun", "data", "class", "when", "else", "null",
            "filter", "map", "sumOf", "count", "firstOrNull", "copy",
            "StateFlow", "MutableStateFlow", "asStateFlow", "update", "override", "sealed",
        ),
        TargetLanguage.SWIFT to listOf(
            "let", "var", "func", "guard", "else", "return", "struct", "enum",
            "case", "protocol", "extension", "compactMap", "filter", "reduce",
            "State", "some", "View", "private", "isEmpty", "async",
        ),
        TargetLanguage.DART to listOf(
            "const", "final", "class", "required", "this", "if", "Future",
            "async", "await", "Stream", "where", "map", "fold", "StatelessWidget",
            "BuildContext", "Widget", "build", "override", "super", "key",
        ),
        TargetLanguage.REACT_NATIVE to listOf(
            "Pressable", "View", "Text", "StyleSheet", "create", "FlatList",
            "data", "keyExtractor", "renderItem", "Platform", "OS", "useState",
            "function", "export", "const", "return", "filter", "round", "onPress",
        ),
        TargetLanguage.BASH to listOf(
            "set", "echo", "printf", "if", "then", "fi", "for", "in", "do",
            "done", "exit", "command", "grep", "awk", "tail", "curl", "local",
            "export", "read", "else",
        ),
        TargetLanguage.TERRAFORM to listOf(
            "terraform", "required_version", "provider", "resource", "variable",
            "type", "default", "locals", "data", "output", "value", "for_each",
            "toset", "each", "key", "tags", "local", "var", "module",
        ),
        TargetLanguage.CPP to listOf(
            "const", "auto", "std", "string", "vector", "push_back", "for",
            "int", "double", "count_if", "begin", "end", "return", "make_unique",
            "optional", "nullopt", "sort", "if", "size", "empty",
        ),
        TargetLanguage.JULIA to listOf(
            "sum", "length", "maximum", "abs", "sqrt", "struct", "end",
            "function", "return", "for", "in", "if", "Float64", "Int64",
            "pi", "println", "map", "filter", "push", "Vector",
        ),
    )
}
