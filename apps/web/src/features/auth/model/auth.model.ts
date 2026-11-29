export type TechAreaId =
  | 'backend'
  | 'data'
  | 'frontend'
  | 'mobile'
  | 'devops'
  | 'ai';

export type OccupationId =
  | 'student'
  | 'developer'
  | 'data-it'
  | 'career-transition'
  | 'freelancer'
  | 'other';

export type DiscoverySourceId =
  | 'social-media'
  | 'youtube'
  | 'friends'
  | 'search'
  | 'community'
  | 'other';

export type TargetLanguageId =
  | 'sql'
  | 'python'
  | 'java'
  | 'csharp'
  | 'nodejs'
  | 'go'
  | 'pyspark'
  | 'r'
  | 'scala'
  | 'typescript'
  | 'javascript'
  | 'html-css'
  | 'react'
  | 'kotlin'
  | 'swift'
  | 'dart'
  | 'react-native'
  | 'bash'
  | 'terraform'
  | 'cpp'
  | 'julia';

export type LanguageLevelId =
  | 'beginner-zero'
  | 'basic'
  | 'intermediate'
  | 'advanced';

export type LearningGoalId =
  | 'first-job'
  | 'career-growth'
  | 'career-switch'
  | 'personal-projects'
  | 'college'
  | 'curiosity';

export type DailyStudyMinutes = 5 | 10 | 15 | 30;

export interface ChoiceOption<TId extends string | number> {
  readonly id: TId;
  readonly label: string;
  readonly description: string;
  readonly tag?: string;
  readonly badge?: string;
  readonly levelBars?: 1 | 2 | 3 | 4;
}

export const OCCUPATIONS: readonly ChoiceOption<OccupationId>[] = [
  {
    id: 'student',
    label: 'Estudante',
    description: 'Escola, faculdade ou curso técnico',
    tag: 'EDU',
  },
  {
    id: 'developer',
    label: 'Desenvolvedor(a)',
    description: 'Já atua escrevendo código no dia a dia',
    tag: 'DEV',
  },
  {
    id: 'data-it',
    label: 'Dados / TI',
    description: 'Análise de dados, suporte, infra ou produto',
    tag: 'TECH',
  },
  {
    id: 'career-transition',
    label: 'Em transição de carreira',
    description: 'Migrando de outra profissão para tecnologia',
    tag: 'NEW',
  },
  {
    id: 'freelancer',
    label: 'Autônomo / Empreendedor',
    description: 'Projetos próprios ou trabalho independente',
    tag: 'PRO',
  },
  {
    id: 'other',
    label: 'Outra área',
    description: 'Trabalho fora de tecnologia atualmente',
    tag: 'OUTRO',
  },
] as const;

export const DISCOVERY_SOURCES: readonly ChoiceOption<DiscoverySourceId>[] = [
  {
    id: 'social-media',
    label: 'Instagram / TikTok',
    description: 'Vi um vídeo, post ou anúncio nas redes sociais',
    tag: 'SOCIAL',
  },
  {
    id: 'youtube',
    label: 'YouTube',
    description: 'Através de um canal ou recomendação de vídeo',
    tag: 'VIDEO',
  },
  {
    id: 'friends',
    label: 'Indicação de amigos',
    description: 'Alguém recomendou o Kodora para mim',
    tag: 'AMIGO',
  },
  {
    id: 'search',
    label: 'Busca no Google',
    description: 'Pesquisando plataformas para aprender código',
    tag: 'BUSCA',
  },
  {
    id: 'community',
    label: 'Comunidade / GitHub',
    description: 'Discord, fóruns, LinkedIn ou repositório open source',
    tag: 'DEV',
  },
  {
    id: 'other',
    label: 'Outro lugar',
    description: 'Encontrei de outra forma',
    tag: 'OUTRO',
  },
] as const;

export const TECH_AREAS: readonly ChoiceOption<TechAreaId>[] = [
  {
    id: 'backend',
    label: 'Backend',
    description: 'APIs, arquitetura de sistemas, Java e .NET',
    tag: 'API',
  },
  {
    id: 'data',
    label: 'Dados & Analytics',
    description: 'SQL, Python, PySpark e Databricks',
    tag: 'DATA',
  },
  {
    id: 'frontend',
    label: 'Frontend',
    description: 'Interfaces web modernas com React e TypeScript',
    tag: 'UI',
  },
  {
    id: 'mobile',
    label: 'Mobile',
    description: 'Apps nativos e multiplataforma para iOS e Android',
    tag: 'APP',
  },
  {
    id: 'devops',
    label: 'DevOps & Cloud',
    description: 'Infraestrutura, containers, CI/CD e nuvem',
    tag: 'OPS',
  },
  {
    id: 'ai',
    label: 'IA & Machine Learning',
    description: 'Modelos inteligentes, automação e ciência de dados',
    tag: 'AI',
  },
] as const;

export const TARGET_LANGUAGES: readonly ChoiceOption<TargetLanguageId>[] = [
  {
    id: 'java',
    label: 'Java',
    description: 'Sistemas corporativos, Spring Boot e APIs robustas',
    tag: 'JAVA',
  },
  {
    id: 'csharp',
    label: 'C# / .NET',
    description: 'APIs modernas, cloud e ecossistema Microsoft',
    tag: 'C#',
  },
  {
    id: 'python',
    label: 'Python',
    description: 'Linguagem versátil para backend, dados, automação e IA',
    tag: 'PY',
  },
  {
    id: 'nodejs',
    label: 'Node.js (TypeScript)',
    description: 'APIs rápidas e escaláveis com JavaScript no servidor',
    tag: 'NODE',
  },
  {
    id: 'go',
    label: 'Go',
    description: 'Alta performance, microsserviços e concorrência',
    tag: 'GO',
  },
  {
    id: 'sql',
    label: 'SQL',
    description: 'Consultas, modelagem e análise em bancos de dados',
    tag: 'SQL',
  },
  {
    id: 'pyspark',
    label: 'PySpark',
    description: 'Processamento distribuído de big data e Databricks',
    tag: 'SPARK',
  },
  {
    id: 'r',
    label: 'R',
    description: 'Estatística aplicada, visualização e análise exploratória',
    tag: 'R',
  },
  {
    id: 'scala',
    label: 'Scala',
    description: 'Engenharia de dados em larga escala com Apache Spark',
    tag: 'SCALA',
  },
  {
    id: 'typescript',
    label: 'TypeScript',
    description: 'JavaScript tipado para interfaces web escaláveis',
    tag: 'TS',
  },
  {
    id: 'javascript',
    label: 'JavaScript',
    description: 'A linguagem essencial da web moderna no navegador',
    tag: 'JS',
  },
  {
    id: 'html-css',
    label: 'HTML & CSS',
    description: 'Estrutura semântica, layouts responsivos e animações',
    tag: 'WEB',
  },
  {
    id: 'react',
    label: 'React (TSX)',
    description: 'Componentes reativos e SPAs modernas',
    tag: 'REACT',
  },
  {
    id: 'kotlin',
    label: 'Kotlin',
    description: 'Desenvolvimento nativo moderno para Android',
    tag: 'KT',
  },
  {
    id: 'swift',
    label: 'Swift',
    description: 'Apps nativos para iPhone, iPad e ecossistema Apple',
    tag: 'SWIFT',
  },
  {
    id: 'dart',
    label: 'Dart (Flutter)',
    description: 'Um único código para iOS e Android com UI fluida',
    tag: 'DART',
  },
  {
    id: 'react-native',
    label: 'React Native (TS)',
    description: 'Apps mobile multiplataforma usando React e TypeScript',
    tag: 'RN',
  },
  {
    id: 'bash',
    label: 'Bash / Shell',
    description: 'Automação Linux, scripts de deploy e linha de comando',
    tag: 'SH',
  },
  {
    id: 'terraform',
    label: 'Terraform (HCL)',
    description: 'Infraestrutura como código para AWS, Azure e GCP',
    tag: 'IAC',
  },
  {
    id: 'cpp',
    label: 'C++',
    description: 'Alto desempenho para engines, visão computacional e IA',
    tag: 'C++',
  },
  {
    id: 'julia',
    label: 'Julia',
    description: 'Computação científica e modelagem numérica rápida',
    tag: 'JULIA',
  },
] as const;

export const LANGUAGES_BY_TECH_AREA: Record<
  TechAreaId,
  readonly TargetLanguageId[]
> = {
  backend: ['java', 'csharp', 'python', 'nodejs', 'go'],
  data: ['sql', 'python', 'pyspark', 'r', 'scala'],
  frontend: ['typescript', 'javascript', 'html-css', 'react'],
  mobile: ['kotlin', 'swift', 'dart', 'react-native'],
  devops: ['bash', 'python', 'go', 'terraform'],
  ai: ['python', 'sql', 'pyspark', 'cpp', 'julia'],
};

export function getLanguagesForTechArea(
  areaId: TechAreaId | null,
): readonly ChoiceOption<TargetLanguageId>[] {
  if (!areaId) return TARGET_LANGUAGES;
  const allowedIds = LANGUAGES_BY_TECH_AREA[areaId];
  return allowedIds
    .map((id) => TARGET_LANGUAGES.find((lang) => lang.id === id))
    .filter((lang): lang is ChoiceOption<TargetLanguageId> => lang !== undefined);
}

export const LANGUAGE_LEVELS: readonly ChoiceOption<LanguageLevelId>[] = [
  {
    id: 'beginner-zero',
    label: 'Estou começando do zero',
    description: 'Nunca escrevi código nessa linguagem antes',
    levelBars: 1,
  },
  {
    id: 'basic',
    label: 'Conheço o básico',
    description: 'Entendo conceitos simples, mas preciso praticar',
    levelBars: 2,
  },
  {
    id: 'intermediate',
    label: 'Já tenho boa base',
    description: 'Consigo resolver problemas e criar pequenos projetos',
    levelBars: 3,
  },
  {
    id: 'advanced',
    label: 'Quero me aprofundar',
    description: 'Uso com frequência e busco domínio avançado',
    levelBars: 4,
  },
] as const;

export const LEARNING_GOALS: readonly ChoiceOption<LearningGoalId>[] = [
  {
    id: 'first-job',
    label: 'Conseguir meu primeiro emprego',
    description: 'Construir base sólida para entrar no mercado de tech',
    tag: 'CARREIRA',
  },
  {
    id: 'career-growth',
    label: 'Crescer no trabalho atual',
    description: 'Ganhar senioridade, produtividade ou uma promoção',
    tag: 'EVOLUIR',
  },
  {
    id: 'career-switch',
    label: 'Mudar de área',
    description: 'Fazer transição para uma nova especialidade em tecnologia',
    tag: 'TRANSIÇÃO',
  },
  {
    id: 'personal-projects',
    label: 'Criar meus próprios projetos',
    description: 'Tirar ideias do papel com autonomia técnica',
    tag: 'CRIAR',
  },
  {
    id: 'college',
    label: 'Apoiar estudos e provas',
    description: 'Reforçar matérias da faculdade ou certificações',
    tag: 'ESTUDO',
  },
  {
    id: 'curiosity',
    label: 'Curiosidade e desafio pessoal',
    description: 'Aprender algo novo no meu próprio ritmo',
    tag: 'HOBBY',
  },
] as const;

export const DAILY_STUDY_OPTIONS: readonly ChoiceOption<DailyStudyMinutes>[] = [
  {
    id: 5,
    label: '5 min / dia',
    description: 'Ritmo leve · ideal para criar o hábito sem pressão',
    tag: 'CASUAL',
  },
  {
    id: 10,
    label: '10 min / dia',
    description: 'Ritmo equilibrado · ~2 lições por dia',
    tag: 'REGULAR',
    badge: 'Recomendado',
  },
  {
    id: 15,
    label: '15 min / dia',
    description: 'Ritmo consistente · evolução rápida na semana',
    tag: 'FOCADO',
  },
  {
    id: 30,
    label: '30 min / dia',
    description: 'Ritmo acelerado · prática intensiva diária',
    tag: 'INTENSO',
  },
] as const;

export interface UserOnboardingProfile {
  readonly age: number;
  readonly occupation: OccupationId;
  readonly occupationDetail?: string;
  readonly discoverySource: DiscoverySourceId;
  readonly techArea: TechAreaId;
  readonly targetLanguage: TargetLanguageId;
  readonly languageLevel: LanguageLevelId;
  readonly learningGoal: LearningGoalId;
  readonly dailyStudyMinutes: DailyStudyMinutes;
}

export interface UserProfile extends UserOnboardingProfile {
  readonly id: string;
  readonly name: string;
  readonly email: string;
  readonly createdAt: string;
}

export interface StoredUser extends UserProfile {
  readonly password: string;
}

export interface PersonalInfoDraft {
  readonly name: string;
  readonly email: string;
  readonly password: string;
  readonly confirmPassword: string;
}

export interface OnboardingDraft {
  readonly age: string;
  readonly occupation: OccupationId | null;
  readonly occupationDetail: string;
  readonly discoverySource: DiscoverySourceId | null;
  readonly techArea: TechAreaId | null;
  readonly targetLanguage: TargetLanguageId | null;
  readonly languageLevel: LanguageLevelId | null;
  readonly learningGoal: LearningGoalId | null;
  readonly dailyStudyMinutes: DailyStudyMinutes | null;
}

export interface LoginCredentials {
  readonly email: string;
  readonly password: string;
}

export type AuthStep =
  | 'welcome'
  | 'login'
  | 'register-info'
  | 'register-profile'
  | 'register-discovery'
  | 'register-area'
  | 'register-language'
  | 'register-level'
  | 'register-goal'
  | 'register-daily-goal';

export const REGISTRATION_STEPS: readonly Exclude<AuthStep, 'welcome' | 'login'>[] = [
  'register-info',
  'register-profile',
  'register-discovery',
  'register-area',
  'register-language',
  'register-level',
  'register-goal',
  'register-daily-goal',
] as const;

export interface AuthStorage {
  getUsers(): StoredUser[];
  saveUsers(users: readonly StoredUser[]): void;
  getSessionUserId(): string | null;
  saveSessionUserId(userId: string | null): void;
}

const USERS_STORAGE_KEY = 'kodora:users';
const SESSION_STORAGE_KEY = 'kodora:session-user-id';

export function createBrowserAuthStorage(): AuthStorage {
  return {
    getUsers(): StoredUser[] {
      if (typeof window === 'undefined') return [];
      try {
        const raw = window.localStorage.getItem(USERS_STORAGE_KEY);
        if (!raw) return [];
        const parsed: unknown = JSON.parse(raw);
        return Array.isArray(parsed) ? (parsed as StoredUser[]) : [];
      } catch {
        return [];
      }
    },
    saveUsers(users: readonly StoredUser[]): void {
      if (typeof window === 'undefined') return;
      window.localStorage.setItem(USERS_STORAGE_KEY, JSON.stringify(users));
    },
    getSessionUserId(): string | null {
      if (typeof window === 'undefined') return null;
      return window.localStorage.getItem(SESSION_STORAGE_KEY);
    },
    saveSessionUserId(userId: string | null): void {
      if (typeof window === 'undefined') return;
      if (userId === null) {
        window.localStorage.removeItem(SESSION_STORAGE_KEY);
      } else {
        window.localStorage.setItem(SESSION_STORAGE_KEY, userId);
      }
    },
  };
}

export function normalizeEmail(email: string): string {
  return email.trim().toLowerCase();
}

export function isValidEmail(email: string): boolean {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizeEmail(email));
}

export function validatePersonalInfo(
  draft: PersonalInfoDraft,
  existingUsers: readonly StoredUser[],
): string | null {
  if (draft.name.trim().length < 2) {
    return 'Informe seu nome completo (mínimo de 2 caracteres).';
  }
  if (!isValidEmail(draft.email)) {
    return 'Informe um e-mail válido.';
  }
  const normalized = normalizeEmail(draft.email);
  if (existingUsers.some((user) => normalizeEmail(user.email) === normalized)) {
    return 'Já existe uma conta cadastrada com este e-mail.';
  }
  if (draft.password.length < 6) {
    return 'A senha deve ter pelo menos 6 caracteres.';
  }
  if (draft.password !== draft.confirmPassword) {
    return 'As senhas não coincidem.';
  }
  return null;
}

export function validateProfileStep(
  ageInput: string,
  occupation: OccupationId | null,
): string | null {
  const parsedAge = Number.parseInt(ageInput.trim(), 10);
  if (!ageInput.trim() || Number.isNaN(parsedAge) || parsedAge < 10 || parsedAge > 110) {
    return 'Informe uma idade válida (entre 10 e 110 anos).';
  }
  if (!occupation) {
    return 'Selecione com o que você trabalha ou estuda atualmente.';
  }
  return null;
}

export function toPublicUser(user: StoredUser): UserProfile {
  return {
    id: user.id,
    name: user.name,
    email: user.email,
    age: user.age,
    occupation: user.occupation,
    occupationDetail: user.occupationDetail,
    discoverySource: user.discoverySource,
    techArea: user.techArea,
    targetLanguage: user.targetLanguage,
    languageLevel: user.languageLevel,
    learningGoal: user.learningGoal,
    dailyStudyMinutes: user.dailyStudyMinutes,
    createdAt: user.createdAt,
  };
}

export function getTechAreaLabel(areaId: TechAreaId): string {
  return TECH_AREAS.find((area) => area.id === areaId)?.label ?? areaId;
}

export function getTargetLanguageLabel(languageId: TargetLanguageId): string {
  return (
    TARGET_LANGUAGES.find((language) => language.id === languageId)?.label ??
    languageId
  );
}

export function getLanguageLevelLabel(levelId: LanguageLevelId): string {
  return (
    LANGUAGE_LEVELS.find((level) => level.id === levelId)?.label ?? levelId
  );
}

export function getOccupationLabel(occupationId: OccupationId): string {
  return (
    OCCUPATIONS.find((occupation) => occupation.id === occupationId)?.label ??
    occupationId
  );
}
