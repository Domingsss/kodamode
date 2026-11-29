// Define os domínios fixos do Kodora (áreas, linguagens, níveis e objetivos),
// mantendo paridade exata com os enums do aplicativo Android em Kotlin.
namespace Kodora.Api.Models;

public enum TechArea
{
    Backend,
    Data,
    Frontend,
    Mobile,
    DevOps,
    Ai
}

public enum Occupation
{
    Student,
    Developer,
    DataIt,
    CareerTransition,
    Freelancer,
    Other
}

public enum DiscoverySource
{
    SocialMedia,
    Youtube,
    Friends,
    Search,
    Community,
    Other
}

public enum TargetLanguage
{
    Java,
    CSharp,
    Python,
    NodeJs,
    Go,
    Sql,
    PySpark,
    R,
    Scala,
    TypeScript,
    JavaScript,
    HtmlCss,
    React,
    Kotlin,
    Swift,
    Dart,
    ReactNative,
    Bash,
    Terraform,
    Cpp,
    Julia
}

public enum LanguageLevel
{
    BeginnerZero,
    Basic,
    Intermediate,
    Advanced
}

public enum LearningGoal
{
    FirstJob,
    CareerGrowth,
    CareerSwitch,
    PersonalProjects,
    College,
    Curiosity
}

/// <summary>
/// Mapeamento oficial entre cada área de tecnologia e as linguagens recomendadas na plataforma.
/// </summary>
public static class TechAreaCatalog
{
    private static readonly IReadOnlyDictionary<TechArea, IReadOnlyList<TargetLanguage>> LanguagesByArea =
        new Dictionary<TechArea, IReadOnlyList<TargetLanguage>>
        {
            [TechArea.Backend] = new[] { TargetLanguage.Java, TargetLanguage.CSharp, TargetLanguage.Python, TargetLanguage.NodeJs, TargetLanguage.Go },
            [TechArea.Data] = new[] { TargetLanguage.Sql, TargetLanguage.Python, TargetLanguage.PySpark, TargetLanguage.R, TargetLanguage.Scala },
            [TechArea.Frontend] = new[] { TargetLanguage.TypeScript, TargetLanguage.JavaScript, TargetLanguage.HtmlCss, TargetLanguage.React },
            [TechArea.Mobile] = new[] { TargetLanguage.Kotlin, TargetLanguage.Swift, TargetLanguage.Dart, TargetLanguage.ReactNative },
            [TechArea.DevOps] = new[] { TargetLanguage.Bash, TargetLanguage.Python, TargetLanguage.Go, TargetLanguage.Terraform },
            [TechArea.Ai] = new[] { TargetLanguage.Python, TargetLanguage.Sql, TargetLanguage.PySpark, TargetLanguage.Cpp, TargetLanguage.Julia }
        };

    public static IReadOnlyList<TargetLanguage> GetLanguagesForArea(TechArea area) =>
        LanguagesByArea.TryGetValue(area, out var languages)
            ? languages
            : Enum.GetValues<TargetLanguage>();
}
