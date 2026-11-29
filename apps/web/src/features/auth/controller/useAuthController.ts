import { useEffect, useMemo, useState } from 'react';
import { AuthController, type AuthState } from './auth.controller';
import type {
  LoginCredentials,
  OnboardingDraft,
  PersonalInfoDraft,
} from '../model/auth.model';

export function useAuthController() {
  const controller = useMemo(() => new AuthController(), []);
  const [state, setState] = useState<AuthState>(() => controller.getState());

  useEffect(() => controller.subscribe(setState), [controller]);

  return {
    state,
    goToWelcome: () => controller.goToWelcome(),
    goToLogin: () => controller.goToLogin(),
    goToRegisterInfo: () => controller.goToRegisterInfo(),
    goBackStep: () => controller.goBackStep(),
    updatePersonalInfo: (partial: Partial<PersonalInfoDraft>) =>
      controller.updatePersonalInfo(partial),
    updateOnboarding: (partial: Partial<OnboardingDraft>) =>
      controller.updateOnboarding(partial),
    advanceRegistrationStep: () => controller.advanceRegistrationStep(),
    login: (credentials: LoginCredentials) => controller.login(credentials),
    logout: () => controller.logout(),
  };
}
