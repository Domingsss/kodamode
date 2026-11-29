import { describe, expect, it } from 'vitest';
import {
  getLanguagesForTechArea,
  type AuthStorage,
  type StoredUser,
} from '../model/auth.model';
import { AuthController } from './auth.controller';

function createMemoryStorage(
  initialUsers: StoredUser[] = [],
  initialSessionUserId: string | null = null,
): AuthStorage {
  let users = [...initialUsers];
  let sessionUserId = initialSessionUserId;

  return {
    getUsers: () => [...users],
    saveUsers: (nextUsers) => {
      users = [...nextUsers];
    },
    getSessionUserId: () => sessionUserId,
    saveSessionUserId: (nextUserId) => {
      sessionUserId = nextUserId;
    },
  };
}

function completeFullRegistration(controller: AuthController) {
  controller.goToLogin();
  controller.goToRegisterInfo();
  controller.updatePersonalInfo({
    name: 'Maria Silva',
    email: 'maria@exemplo.com',
    password: 'segredo123',
    confirmPassword: 'segredo123',
  });
  expect(controller.advanceRegistrationStep()).toBe(true);
  expect(controller.getState().step).toBe('register-profile');

  controller.updateOnboarding({
    age: '24',
    occupation: 'career-transition',
    occupationDetail: 'Administração',
  });
  expect(controller.advanceRegistrationStep()).toBe(true);
  expect(controller.getState().step).toBe('register-discovery');

  controller.updateOnboarding({ discoverySource: 'youtube' });
  expect(controller.advanceRegistrationStep()).toBe(true);
  expect(controller.getState().step).toBe('register-area');

  controller.updateOnboarding({ techArea: 'data' });
  expect(controller.advanceRegistrationStep()).toBe(true);
  expect(controller.getState().step).toBe('register-language');

  controller.updateOnboarding({ targetLanguage: 'python' });
  expect(controller.advanceRegistrationStep()).toBe(true);
  expect(controller.getState().step).toBe('register-level');

  controller.updateOnboarding({ languageLevel: 'basic' });
  expect(controller.advanceRegistrationStep()).toBe(true);
  expect(controller.getState().step).toBe('register-goal');

  controller.updateOnboarding({ learningGoal: 'first-job' });
  expect(controller.advanceRegistrationStep()).toBe(true);
  expect(controller.getState().step).toBe('register-daily-goal');

  controller.updateOnboarding({ dailyStudyMinutes: 15 });
  expect(controller.advanceRegistrationStep()).toBe(true);
}

describe('AuthController', () => {
  it('starts unauthenticated on the welcome screen before login', () => {
    const controller = new AuthController(createMemoryStorage());

    expect(controller.getState().currentUser).toBeNull();
    expect(controller.getState().step).toBe('welcome');

    controller.goToLogin();
    expect(controller.getState().step).toBe('login');

    controller.goBackStep();
    expect(controller.getState().step).toBe('welcome');
  });

  it('validates personal info and age/occupation before advancing', () => {
    const controller = new AuthController(createMemoryStorage());
    controller.goToRegisterInfo();

    controller.updatePersonalInfo({
      name: 'A',
      email: 'invalid-email',
      password: '123',
      confirmPassword: '456',
    });

    expect(controller.advanceRegistrationStep()).toBe(false);
    expect(controller.getState().step).toBe('register-info');
    expect(controller.getState().error).not.toBeNull();

    controller.updatePersonalInfo({
      name: 'João Souza',
      email: 'joao@exemplo.com',
      password: 'password123',
      confirmPassword: 'password123',
    });
    expect(controller.advanceRegistrationStep()).toBe(true);
    expect(controller.getState().step).toBe('register-profile');

    controller.updateOnboarding({ age: '5', occupation: null });
    expect(controller.advanceRegistrationStep()).toBe(false);
    expect(controller.getState().step).toBe('register-profile');
    expect(controller.getState().error).not.toBeNull();
  });

  it('completes the full onboarding registration and persists all answers', () => {
    const storage = createMemoryStorage();
    const controller = new AuthController(storage);

    completeFullRegistration(controller);

    const user = controller.getState().currentUser;
    expect(user).not.toBeNull();
    expect(user?.name).toBe('Maria Silva');
    expect(user?.email).toBe('maria@exemplo.com');
    expect(user?.age).toBe(24);
    expect(user?.occupation).toBe('career-transition');
    expect(user?.occupationDetail).toBe('Administração');
    expect(user?.discoverySource).toBe('youtube');
    expect(user?.techArea).toBe('data');
    expect(user?.targetLanguage).toBe('python');
    expect(user?.languageLevel).toBe('basic');
    expect(user?.learningGoal).toBe('first-job');
    expect(user?.dailyStudyMinutes).toBe(15);
    expect(storage.getUsers()).toHaveLength(1);
    expect(storage.getSessionUserId()).toBe(user?.id);
  });

  it('preserves answers when navigating backwards through onboarding steps', () => {
    const controller = new AuthController(createMemoryStorage());
    controller.goToRegisterInfo();
    controller.updatePersonalInfo({
      name: 'João Souza',
      email: 'joao@exemplo.com',
      password: 'senha123',
      confirmPassword: 'senha123',
    });
    controller.advanceRegistrationStep();
    controller.updateOnboarding({ age: '28', occupation: 'developer' });
    controller.advanceRegistrationStep();

    expect(controller.getState().step).toBe('register-discovery');
    controller.goBackStep();
    expect(controller.getState().step).toBe('register-profile');
    expect(controller.getState().onboarding.age).toBe('28');
    expect(controller.getState().onboarding.occupation).toBe('developer');
  });

  it('allows logging out to welcome screen and logging back in', () => {
    const storage = createMemoryStorage();
    const controller = new AuthController(storage);

    completeFullRegistration(controller);

    controller.logout();
    expect(controller.getState().currentUser).toBeNull();
    expect(controller.getState().step).toBe('welcome');

    controller.goToLogin();
    expect(
      controller.login({ email: 'maria@exemplo.com', password: 'wrong' }),
    ).toBe(false);
    expect(controller.getState().error).not.toBeNull();

    expect(
      controller.login({
        email: 'MARIA@exemplo.com',
        password: 'segredo123',
      }),
    ).toBe(true);
    expect(controller.getState().currentUser?.email).toBe('maria@exemplo.com');
  });

  it('restores an existing session from storage on initialization', () => {
    const existingUser: StoredUser = {
      id: 'user-1',
      name: 'Lucas Lima',
      email: 'lucas@exemplo.com',
      password: 'password123',
      age: 26,
      occupation: 'developer',
      discoverySource: 'community',
      techArea: 'frontend',
      targetLanguage: 'typescript',
      languageLevel: 'intermediate',
      learningGoal: 'career-growth',
      dailyStudyMinutes: 10,
      createdAt: '2026-01-01T00:00:00.000Z',
    };
    const storage = createMemoryStorage([existingUser], 'user-1');

    const controller = new AuthController(storage);
    expect(controller.getState().currentUser?.id).toBe('user-1');
    expect(controller.getState().currentUser?.targetLanguage).toBe('typescript');
  });

  it('filters languages strictly by selected tech area and resets incompatible language on area change', () => {
    const backendIds = getLanguagesForTechArea('backend').map((l) => l.id);
    const frontendIds = getLanguagesForTechArea('frontend').map((l) => l.id);
    const mobileIds = getLanguagesForTechArea('mobile').map((l) => l.id);

    expect(backendIds).toContain('java');
    expect(backendIds).not.toContain('swift');
    expect(frontendIds).toContain('typescript');
    expect(frontendIds).not.toContain('java');
    expect(mobileIds).toContain('kotlin');
    expect(mobileIds).not.toContain('sql');

    const controller = new AuthController(createMemoryStorage());
    controller.updateOnboarding({
      techArea: 'backend',
      targetLanguage: 'java',
      languageLevel: 'basic',
    });

    controller.updateOnboarding({ techArea: 'frontend' });
    expect(controller.getState().onboarding.targetLanguage).toBeNull();
    expect(controller.getState().onboarding.languageLevel).toBeNull();

    controller.updateOnboarding({
      techArea: 'backend',
      targetLanguage: 'python',
      languageLevel: 'intermediate',
    });
    controller.updateOnboarding({ techArea: 'data' });
    expect(controller.getState().onboarding.targetLanguage).toBe('python');
    expect(controller.getState().onboarding.languageLevel).toBe('intermediate');
  });

  it('tracks forward and backward transition directions across steps', () => {
    const controller = new AuthController(createMemoryStorage());

    controller.goToLogin();
    expect(controller.getState().transitionDirection).toBe('forward');

    controller.goBackStep();
    expect(controller.getState().step).toBe('welcome');
    expect(controller.getState().transitionDirection).toBe('backward');
  });
});
