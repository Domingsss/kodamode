import {
  createBrowserAuthStorage,
  LANGUAGES_BY_TECH_AREA,
  normalizeEmail,
  REGISTRATION_STEPS,
  toPublicUser,
  validatePersonalInfo,
  validateProfileStep,
  type AuthStep,
  type AuthStorage,
  type LoginCredentials,
  type OnboardingDraft,
  type PersonalInfoDraft,
  type StoredUser,
  type UserProfile,
} from '../model/auth.model';

export type TransitionDirection = 'forward' | 'backward';

export interface AuthState {
  readonly step: AuthStep;
  readonly transitionDirection: TransitionDirection;
  readonly currentUser: UserProfile | null;
  readonly personalInfo: PersonalInfoDraft;
  readonly onboarding: OnboardingDraft;
  readonly error: string | null;
}

type Listener = (state: AuthState) => void;

const EMPTY_PERSONAL_INFO: PersonalInfoDraft = {
  name: '',
  email: '',
  password: '',
  confirmPassword: '',
};

const EMPTY_ONBOARDING: OnboardingDraft = {
  age: '',
  occupation: null,
  occupationDetail: '',
  discoverySource: null,
  techArea: null,
  targetLanguage: null,
  languageLevel: null,
  learningGoal: null,
  dailyStudyMinutes: null,
};

function generateUserId(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID();
  }
  return `user-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
}

export class AuthController {
  private state: AuthState;
  private listeners = new Set<Listener>();
  private readonly storage: AuthStorage;

  constructor(storage: AuthStorage = createBrowserAuthStorage()) {
    this.storage = storage;
    const restoredUser = this.restoreSession();

    this.state = {
      step: 'welcome',
      transitionDirection: 'forward',
      currentUser: restoredUser,
      personalInfo: { ...EMPTY_PERSONAL_INFO },
      onboarding: { ...EMPTY_ONBOARDING },
      error: null,
    };
  }

  getState(): AuthState {
    return this.state;
  }

  goToWelcome(): void {
    this.updateState({
      ...this.state,
      step: 'welcome',
      transitionDirection: 'backward',
      error: null,
    });
  }

  goToLogin(): void {
    const direction: TransitionDirection =
      this.state.step === 'welcome' ? 'forward' : 'backward';
    this.updateState({
      ...this.state,
      step: 'login',
      transitionDirection: direction,
      error: null,
    });
  }

  goToRegisterInfo(): void {
    this.updateState({
      ...this.state,
      step: 'register-info',
      transitionDirection: 'forward',
      error: null,
    });
  }

  goBackStep(): void {
    const { step } = this.state;
    if (step === 'login') {
      this.goToWelcome();
      return;
    }

    const index = REGISTRATION_STEPS.findIndex((item) => item === step);
    if (index <= 0) {
      this.goToLogin();
      return;
    }

    const previousStep = REGISTRATION_STEPS[index - 1];
    if (previousStep) {
      this.updateState({
        ...this.state,
        step: previousStep,
        transitionDirection: 'backward',
        error: null,
      });
    }
  }

  updatePersonalInfo(partial: Partial<PersonalInfoDraft>): void {
    this.updateState({
      ...this.state,
      personalInfo: {
        ...this.state.personalInfo,
        ...partial,
      },
      error: null,
    });
  }

  updateOnboarding(partial: Partial<OnboardingDraft>): void {
    const nextOnboarding: OnboardingDraft = {
      ...this.state.onboarding,
      ...partial,
    };

    if (partial.techArea) {
      const allowedLanguages = LANGUAGES_BY_TECH_AREA[partial.techArea];
      if (
        nextOnboarding.targetLanguage &&
        !allowedLanguages.includes(nextOnboarding.targetLanguage)
      ) {
        this.updateState({
          ...this.state,
          onboarding: {
            ...nextOnboarding,
            targetLanguage: null,
            languageLevel: null,
          },
          error: null,
        });
        return;
      }
    }

    this.updateState({
      ...this.state,
      onboarding: nextOnboarding,
      error: null,
    });
  }

  advanceRegistrationStep(): boolean {
    const { step, personalInfo, onboarding } = this.state;

    if (step === 'register-info') {
      const existingUsers = this.storage.getUsers();
      const validationError = validatePersonalInfo(personalInfo, existingUsers);
      if (validationError) {
        this.setError(validationError);
        return false;
      }
      this.goToStep('register-profile');
      return true;
    }

    if (step === 'register-profile') {
      const validationError = validateProfileStep(
        onboarding.age,
        onboarding.occupation,
      );
      if (validationError) {
        this.setError(validationError);
        return false;
      }
      this.goToStep('register-discovery');
      return true;
    }

    if (step === 'register-discovery') {
      if (!onboarding.discoverySource) {
        this.setError('Selecione como você conheceu o Kodora.');
        return false;
      }
      this.goToStep('register-area');
      return true;
    }

    if (step === 'register-area') {
      if (!onboarding.techArea) {
        this.setError(
          'Selecione a área de tecnologia com a qual você mais se identifica.',
        );
        return false;
      }
      this.goToStep('register-language');
      return true;
    }

    if (step === 'register-language') {
      if (!onboarding.targetLanguage) {
        this.setError('Escolha a linguagem que você deseja aprender.');
        return false;
      }
      this.goToStep('register-level');
      return true;
    }

    if (step === 'register-level') {
      if (!onboarding.languageLevel) {
        this.setError('Informe o seu nível atual nessa linguagem.');
        return false;
      }
      this.goToStep('register-goal');
      return true;
    }

    if (step === 'register-goal') {
      if (!onboarding.learningGoal) {
        this.setError('Selecione o principal motivo para aprender essa linguagem.');
        return false;
      }
      this.goToStep('register-daily-goal');
      return true;
    }

    if (step === 'register-daily-goal') {
      return this.completeRegistration();
    }

    return false;
  }

  completeRegistration(): boolean {
    const { personalInfo, onboarding } = this.state;

    if (!onboarding.dailyStudyMinutes) {
      this.setError('Escolha quanto tempo você quer estudar por dia.');
      return false;
    }

    const existingUsers = this.storage.getUsers();
    const personalError = validatePersonalInfo(personalInfo, existingUsers);
    if (personalError) {
      this.updateState({
        ...this.state,
        step: 'register-info',
        error: personalError,
      });
      return false;
    }

    const profileError = validateProfileStep(
      onboarding.age,
      onboarding.occupation,
    );
    if (
      profileError ||
      !onboarding.occupation ||
      !onboarding.discoverySource ||
      !onboarding.techArea ||
      !onboarding.targetLanguage ||
      !onboarding.languageLevel ||
      !onboarding.learningGoal
    ) {
      this.setError(
        profileError ?? 'Complete todas as etapas do cadastro antes de continuar.',
      );
      return false;
    }

    const parsedAge = Number.parseInt(onboarding.age.trim(), 10);
    const trimmedDetail = onboarding.occupationDetail.trim();

    const newUser: StoredUser = {
      id: generateUserId(),
      name: personalInfo.name.trim(),
      email: normalizeEmail(personalInfo.email),
      password: personalInfo.password,
      age: parsedAge,
      occupation: onboarding.occupation,
      ...(trimmedDetail ? { occupationDetail: trimmedDetail } : {}),
      discoverySource: onboarding.discoverySource,
      techArea: onboarding.techArea,
      targetLanguage: onboarding.targetLanguage,
      languageLevel: onboarding.languageLevel,
      learningGoal: onboarding.learningGoal,
      dailyStudyMinutes: onboarding.dailyStudyMinutes,
      createdAt: new Date().toISOString(),
    };

    this.storage.saveUsers([...existingUsers, newUser]);
    this.storage.saveSessionUserId(newUser.id);

    this.updateState({
      step: 'welcome',
      transitionDirection: 'forward',
      currentUser: toPublicUser(newUser),
      personalInfo: { ...EMPTY_PERSONAL_INFO },
      onboarding: { ...EMPTY_ONBOARDING },
      error: null,
    });
    return true;
  }

  login(credentials: LoginCredentials): boolean {
    const normalizedEmail = normalizeEmail(credentials.email);
    if (!normalizedEmail || !credentials.password) {
      this.setError('Preencha seu e-mail e sua senha para entrar.');
      return false;
    }

    const users = this.storage.getUsers();
    const matched = users.find(
      (user) =>
        normalizeEmail(user.email) === normalizedEmail &&
        user.password === credentials.password,
    );

    if (!matched) {
      this.setError(
        'E-mail ou senha incorretos. Se for novo por aqui, crie sua conta.',
      );
      return false;
    }

    this.storage.saveSessionUserId(matched.id);
    this.updateState({
      ...this.state,
      currentUser: toPublicUser(matched),
      error: null,
    });
    return true;
  }

  logout(): void {
    this.storage.saveSessionUserId(null);
    this.updateState({
      step: 'welcome',
      transitionDirection: 'backward',
      currentUser: null,
      personalInfo: { ...EMPTY_PERSONAL_INFO },
      onboarding: { ...EMPTY_ONBOARDING },
      error: null,
    });
  }

  subscribe(listener: Listener): () => void {
    this.listeners.add(listener);
    return () => {
      this.listeners.delete(listener);
    };
  }

  private goToStep(step: AuthStep): void {
    this.updateState({
      ...this.state,
      step,
      transitionDirection: 'forward',
      error: null,
    });
  }

  private setError(message: string): void {
    this.updateState({
      ...this.state,
      error: message,
    });
  }

  private restoreSession(): UserProfile | null {
    const sessionUserId = this.storage.getSessionUserId();
    if (!sessionUserId) return null;

    const users = this.storage.getUsers();
    const user = users.find((item) => item.id === sessionUserId);
    return user ? toPublicUser(user) : null;
  }

  private updateState(nextState: AuthState): void {
    this.state = nextState;
    this.listeners.forEach((listener) => listener(this.state));
  }
}
