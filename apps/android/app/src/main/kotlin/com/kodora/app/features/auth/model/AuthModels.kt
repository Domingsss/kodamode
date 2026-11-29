package com.kodora.app.features.auth.model

enum class TechArea(
    val label: String,
    val description: String,
    val tag: String,
) {
    BACKEND("Backend", "APIs, arquitetura de sistemas, Java e .NET", "API"),
    DATA("Dados & Analytics", "SQL, Python, PySpark e Databricks", "DATA"),
    FRONTEND("Frontend", "Interfaces web modernas com React e TypeScript", "UI"),
    MOBILE("Mobile", "Apps nativos e multiplataforma para iOS e Android", "APP"),
    DEVOPS("DevOps & Cloud", "Infraestrutura, containers, CI/CD e nuvem", "OPS"),
    AI("IA & Machine Learning", "Modelos inteligentes, automação e ciência de dados", "AI"),
}

enum class Occupation(
    val label: String,
    val description: String,
    val tag: String,
) {
    STUDENT("Estudante", "Escola, faculdade ou curso técnico", "EDU"),
    DEVELOPER("Desenvolvedor(a)", "Já atua escrevendo código no dia a dia", "DEV"),
    DATA_IT("Dados / TI", "Análise de dados, suporte, infra ou produto", "TECH"),
    CAREER_TRANSITION("Em transição de carreira", "Migrando de outra profissão para tecnologia", "NEW"),
    FREELANCER("Autônomo / Empreendedor", "Projetos próprios ou trabalho independente", "PRO"),
    OTHER("Outra área", "Trabalho fora de tecnologia atualmente", "OUTRO"),
}

enum class DiscoverySource(
    val label: String,
    val description: String,
    val tag: String,
) {
    SOCIAL_MEDIA("Instagram / TikTok", "Vi um vídeo, post ou anúncio nas redes sociais", "SOCIAL"),
    YOUTUBE("YouTube", "Através de um canal ou recomendação de vídeo", "VIDEO"),
    FRIENDS("Indicação de amigos", "Alguém recomendou o Kodora para mim", "AMIGO"),
    SEARCH("Busca no Google", "Pesquisando plataformas para aprender código", "BUSCA"),
    COMMUNITY("Comunidade / GitHub", "Discord, fóruns, LinkedIn ou repositório open source", "DEV"),
    OTHER("Outro lugar", "Encontrei de outra forma", "OUTRO"),
}

enum class TargetLanguage(
    val label: String,
    val description: String,
    val tag: String,
) {
    JAVA("Java", "Sistemas corporativos, Spring Boot e APIs robustas", "JAVA"),
    CSHARP("C# / .NET", "APIs modernas, cloud e ecossistema Microsoft", "C#"),
    PYTHON("Python", "Linguagem versátil para backend, dados, automação e IA", "PY"),
    NODEJS("Node.js (TypeScript)", "APIs rápidas e escaláveis com JavaScript no servidor", "NODE"),
    GO("Go", "Alta performance, microsserviços e concorrência", "GO"),
    SQL("SQL", "Consultas, modelagem e análise em bancos de dados", "SQL"),
    PYSPARK("PySpark", "Processamento distribuído de big data e Databricks", "SPARK"),
    R("R", "Estatística aplicada, visualização e análise exploratória", "R"),
    SCALA("Scala", "Engenharia de dados em larga escala com Apache Spark", "SCALA"),
    TYPESCRIPT("TypeScript", "JavaScript tipado para interfaces web escaláveis", "TS"),
    JAVASCRIPT("JavaScript", "A linguagem essencial da web moderna no navegador", "JS"),
    HTML_CSS("HTML & CSS", "Estrutura semântica, layouts responsivos e animações", "WEB"),
    REACT("React (TSX)", "Componentes reativos e SPAs modernas", "REACT"),
    KOTLIN("Kotlin", "Desenvolvimento nativo moderno para Android", "KT"),
    SWIFT("Swift", "Apps nativos para iPhone, iPad e ecossistema Apple", "SWIFT"),
    DART("Dart (Flutter)", "Um único código para iOS e Android com UI fluida", "DART"),
    REACT_NATIVE("React Native (TS)", "Apps mobile multiplataforma usando React e TypeScript", "RN"),
    BASH("Bash / Shell", "Automação Linux, scripts de deploy e linha de comando", "SH"),
    TERRAFORM("Terraform (HCL)", "Infraestrutura como código para AWS, Azure e GCP", "IAC"),
    CPP("C++", "Alto desempenho para engines, visão computacional e IA", "C++"),
    JULIA("Julia", "Computação científica e modelagem numérica rápida", "JULIA"),
}

enum class LanguageLevel(
    val label: String,
    val description: String,
    val levelBars: Int,
) {
    BEGINNER_ZERO("Estou começando do zero", "Nunca escrevi código nessa linguagem antes", 1),
    BASIC("Conheço o básico", "Entendo conceitos simples, mas preciso praticar", 2),
    INTERMEDIATE("Já tenho boa base", "Consigo resolver problemas e criar pequenos projetos", 3),
    ADVANCED("Quero me aprofundar", "Uso com frequência e busco domínio avançado", 4),
}

enum class LearningGoal(
    val label: String,
    val description: String,
    val tag: String,
) {
    FIRST_JOB("Conseguir meu primeiro emprego", "Construir base sólida para entrar no mercado de tech", "CARREIRA"),
    CAREER_GROWTH("Crescer no trabalho atual", "Ganhar senioridade, produtividade ou uma promoção", "EVOLUIR"),
    CAREER_SWITCH("Mudar de área", "Fazer transição para uma nova especialidade em tecnologia", "TRANSIÇÃO"),
    PERSONAL_PROJECTS("Criar meus próprios projetos", "Tirar ideias do papel com autonomia técnica", "CRIAR"),
    COLLEGE("Apoiar estudos e provas", "Reforçar matérias da faculdade ou certificações", "ESTUDO"),
    CURIOSITY("Curiosidade e desafio pessoal", "Aprender algo novo no meu próprio ritmo", "HOBBY"),
}

enum class DailyStudyOption(
    val minutes: Int,
    val label: String,
    val description: String,
    val tag: String,
    val badge: String? = null,
) {
    CASUAL(5, "5 min / dia", "Ritmo leve · ideal para criar o hábito sem pressão", "CASUAL"),
    REGULAR(10, "10 min / dia", "Ritmo equilibrado · ~2 lições por dia", "REGULAR", "Recomendado"),
    FOCUSED(15, "15 min / dia", "Ritmo consistente · evolução rápida na semana", "FOCADO"),
    INTENSE(30, "30 min / dia", "Ritmo acelerado · prática intensiva diária", "INTENSO"),
}

data class ChoiceOption<T>(
    val id: T,
    val label: String,
    val description: String,
    val tag: String? = null,
    val badge: String? = null,
    val levelBars: Int? = null,
)

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val age: Int,
    val occupation: Occupation,
    val occupationDetail: String? = null,
    val discoverySource: DiscoverySource,
    val techArea: TechArea,
    val targetLanguage: TargetLanguage,
    val languageLevel: LanguageLevel,
    val learningGoal: LearningGoal,
    val dailyStudyMinutes: Int,
)

data class StoredUser(
    val profile: UserProfile,
    val password: String,
)

data class PersonalInfoDraft(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
)

data class OnboardingDraft(
    val age: String = "",
    val occupation: Occupation? = null,
    val occupationDetail: String = "",
    val discoverySource: DiscoverySource? = null,
    val techArea: TechArea? = null,
    val targetLanguage: TargetLanguage? = null,
    val languageLevel: LanguageLevel? = null,
    val learningGoal: LearningGoal? = null,
    val dailyStudyOption: DailyStudyOption? = null,
)

enum class AuthStep {
    WELCOME,
    LOGIN,
    REGISTER_INFO,
    REGISTER_PROFILE,
    REGISTER_DISCOVERY,
    REGISTER_AREA,
    REGISTER_LANGUAGE,
    REGISTER_LEVEL,
    REGISTER_GOAL,
    REGISTER_DAILY_GOAL,
}

enum class TransitionDirection {
    FORWARD,
    BACKWARD,
}

val REGISTRATION_STEPS = listOf(
    AuthStep.REGISTER_INFO,
    AuthStep.REGISTER_PROFILE,
    AuthStep.REGISTER_DISCOVERY,
    AuthStep.REGISTER_AREA,
    AuthStep.REGISTER_LANGUAGE,
    AuthStep.REGISTER_LEVEL,
    AuthStep.REGISTER_GOAL,
    AuthStep.REGISTER_DAILY_GOAL,
)

fun languagesForTechArea(area: TechArea?): List<TargetLanguage> = when (area) {
    TechArea.BACKEND -> listOf(
        TargetLanguage.JAVA,
        TargetLanguage.CSHARP,
        TargetLanguage.PYTHON,
        TargetLanguage.NODEJS,
        TargetLanguage.GO,
    )
    TechArea.DATA -> listOf(
        TargetLanguage.SQL,
        TargetLanguage.PYTHON,
        TargetLanguage.PYSPARK,
        TargetLanguage.R,
        TargetLanguage.SCALA,
    )
    TechArea.FRONTEND -> listOf(
        TargetLanguage.TYPESCRIPT,
        TargetLanguage.JAVASCRIPT,
        TargetLanguage.HTML_CSS,
        TargetLanguage.REACT,
    )
    TechArea.MOBILE -> listOf(
        TargetLanguage.KOTLIN,
        TargetLanguage.SWIFT,
        TargetLanguage.DART,
        TargetLanguage.REACT_NATIVE,
    )
    TechArea.DEVOPS -> listOf(
        TargetLanguage.BASH,
        TargetLanguage.PYTHON,
        TargetLanguage.GO,
        TargetLanguage.TERRAFORM,
    )
    TechArea.AI -> listOf(
        TargetLanguage.PYTHON,
        TargetLanguage.SQL,
        TargetLanguage.PYSPARK,
        TargetLanguage.CPP,
        TargetLanguage.JULIA,
    )
    null -> TargetLanguage.entries
}

interface AuthStorage {
    fun getUsers(): List<StoredUser>
    fun saveUsers(users: List<StoredUser>)
    fun getSessionUserId(): String?
    fun saveSessionUserId(userId: String?)
}

private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

fun normalizeEmail(email: String): String = email.trim().lowercase()

fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(normalizeEmail(email))

fun validatePersonalInfo(
    draft: PersonalInfoDraft,
    existingUsers: List<StoredUser>,
): String? {
    if (draft.name.trim().length < 2) {
        return "Informe seu nome completo (mínimo de 2 caracteres)."
    }
    if (!isValidEmail(draft.email)) {
        return "Informe um e-mail válido."
    }
    val normalized = normalizeEmail(draft.email)
    if (existingUsers.any { normalizeEmail(it.profile.email) == normalized }) {
        return "Já existe uma conta cadastrada com este e-mail."
    }
    if (draft.password.length < 6) {
        return "A senha deve ter pelo menos 6 caracteres."
    }
    if (draft.password != draft.confirmPassword) {
        return "As senhas não coincidem."
    }
    return null
}

fun validateProfileStep(
    ageInput: String,
    occupation: Occupation?,
): String? {
    val parsedAge = ageInput.trim().toIntOrNull()
    if (parsedAge == null || parsedAge !in 10..110) {
        return "Informe uma idade válida (entre 10 e 110 anos)."
    }
    if (occupation == null) {
        return "Selecione com o que você trabalha ou estuda atualmente."
    }
    return null
}
