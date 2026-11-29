import type { AuthState } from '../controller/auth.controller';
import {
  DAILY_STUDY_OPTIONS,
  DISCOVERY_SOURCES,
  getLanguagesForTechArea,
  getTargetLanguageLabel,
  getTechAreaLabel,
  LANGUAGE_LEVELS,
  LEARNING_GOALS,
  REGISTRATION_STEPS,
  TECH_AREAS,
  type LoginCredentials,
  type OnboardingDraft,
  type PersonalInfoDraft,
} from '../model/auth.model';
import { LoginStep } from './LoginStep';
import { RegisterChoiceStep } from './RegisterChoiceStep';
import { RegisterPersonalInfoStep } from './RegisterPersonalInfoStep';
import { RegisterProfileStep } from './RegisterProfileStep';
import { WelcomeStep } from './WelcomeStep';

interface AuthViewProps {
  state: AuthState;
  onStartFromWelcome: () => void;
  onBackToWelcome: () => void;
  onLogin: (credentials: LoginCredentials) => void;
  onStartRegister: () => void;
  onBackStep: () => void;
  onUpdatePersonalInfo: (partial: Partial<PersonalInfoDraft>) => void;
  onUpdateOnboarding: (partial: Partial<OnboardingDraft>) => void;
  onAdvanceStep: () => void;
}

export function AuthView({
  state,
  onStartFromWelcome,
  onBackToWelcome,
  onLogin,
  onStartRegister,
  onBackStep,
  onUpdatePersonalInfo,
  onUpdateOnboarding,
  onAdvanceStep,
}: AuthViewProps) {
  const totalSteps = REGISTRATION_STEPS.length;
  const firstName = state.personalInfo.name.trim().split(/\s+/)[0] ?? '';
  const selectedAreaLabel = state.onboarding.techArea
    ? getTechAreaLabel(state.onboarding.techArea)
    : 'Tecnologia';
  const filteredLanguages = getLanguagesForTechArea(state.onboarding.techArea);
  const selectedLanguageLabel = state.onboarding.targetLanguage
    ? getTargetLanguageLabel(state.onboarding.targetLanguage)
    : 'essa linguagem';

  const transitionClass =
    state.transitionDirection === 'backward'
      ? 'animate-step-backward'
      : 'animate-step-forward';

  function renderStep() {
    if (state.step === 'welcome') {
      return <WelcomeStep onStart={onStartFromWelcome} />;
    }

    if (state.step === 'login') {
      return (
        <LoginStep
          error={state.error}
          onLogin={onLogin}
          onStartRegister={onStartRegister}
          onBackToWelcome={onBackToWelcome}
        />
      );
    }

    if (state.step === 'register-info') {
      return (
        <RegisterPersonalInfoStep
          stepNumber={1}
          totalSteps={totalSteps}
          draft={state.personalInfo}
          error={state.error}
          onChange={onUpdatePersonalInfo}
          onContinue={onAdvanceStep}
          onBack={onBackStep}
        />
      );
    }

    if (state.step === 'register-profile') {
      return (
        <RegisterProfileStep
          stepNumber={2}
          totalSteps={totalSteps}
          userName={state.personalInfo.name}
          age={state.onboarding.age}
          occupation={state.onboarding.occupation}
          occupationDetail={state.onboarding.occupationDetail}
          error={state.error}
          onAgeChange={(age) => onUpdateOnboarding({ age })}
          onOccupationSelect={(occupation) =>
            onUpdateOnboarding({ occupation })
          }
          onOccupationDetailChange={(occupationDetail) =>
            onUpdateOnboarding({ occupationDetail })
          }
          onContinue={onAdvanceStep}
          onBack={onBackStep}
        />
      );
    }

    if (state.step === 'register-discovery') {
      return (
        <RegisterChoiceStep
          stepNumber={3}
          totalSteps={totalSteps}
          eyebrow="Descoberta"
          title="Como você ficou sabendo do Kodora?"
          subtitle="Isso nos ajuda a entender onde nossa comunidade está crescendo."
          ariaLabel="Como conheceu o aplicativo"
          options={DISCOVERY_SOURCES}
          selectedValue={state.onboarding.discoverySource}
          ctaLabel="Continuar"
          error={state.error}
          onSelect={(discoverySource) =>
            onUpdateOnboarding({ discoverySource })
          }
          onContinue={onAdvanceStep}
          onBack={onBackStep}
        />
      );
    }

    if (state.step === 'register-area') {
      return (
        <RegisterChoiceStep
          stepNumber={4}
          totalSteps={totalSteps}
          eyebrow="Afinidade"
          title={
            firstName
              ? `${firstName}, qual área de Tecnologia você mais se identifica?`
              : 'Qual área de Tecnologia você mais se identifica?'
          }
          subtitle="Vamos filtrar as linguagens e trilhas de acordo com a área escolhida."
          ariaLabel="Área de tecnologia"
          options={TECH_AREAS}
          selectedValue={state.onboarding.techArea}
          ctaLabel="Continuar"
          error={state.error}
          onSelect={(techArea) => onUpdateOnboarding({ techArea })}
          onContinue={onAdvanceStep}
          onBack={onBackStep}
        />
      );
    }

    if (state.step === 'register-language') {
      return (
        <RegisterChoiceStep
          stepNumber={5}
          totalSteps={totalSteps}
          eyebrow={`Linguagens · ${selectedAreaLabel}`}
          title={`Qual linguagem de ${selectedAreaLabel} você quer aprender?`}
          subtitle="Mostrando as linguagens mais usadas na área que você escolheu."
          ariaLabel="Linguagem desejada"
          options={filteredLanguages}
          selectedValue={state.onboarding.targetLanguage}
          ctaLabel="Continuar"
          error={state.error}
          onSelect={(targetLanguage) => onUpdateOnboarding({ targetLanguage })}
          onContinue={onAdvanceStep}
          onBack={onBackStep}
        />
      );
    }

    if (state.step === 'register-level') {
      return (
        <RegisterChoiceStep
          stepNumber={6}
          totalSteps={totalSteps}
          eyebrow="Nível atual"
          title={`Quanto você já sabe de ${selectedLanguageLabel}?`}
          subtitle="Assim calibramos o ponto de partida ideal para você não perder tempo."
          ariaLabel="Nível de conhecimento na linguagem"
          options={LANGUAGE_LEVELS}
          selectedValue={state.onboarding.languageLevel}
          ctaLabel="Continuar"
          error={state.error}
          onSelect={(languageLevel) => onUpdateOnboarding({ languageLevel })}
          onContinue={onAdvanceStep}
          onBack={onBackStep}
        />
      );
    }

    if (state.step === 'register-goal') {
      return (
        <RegisterChoiceStep
          stepNumber={7}
          totalSteps={totalSteps}
          eyebrow="Motivação"
          title={`Por que você quer aprender ${selectedLanguageLabel}?`}
          subtitle="Saber seu objetivo ajuda a manter o foco nos desafios que mais importam."
          ariaLabel="Motivo para aprender a linguagem"
          options={LEARNING_GOALS}
          selectedValue={state.onboarding.learningGoal}
          ctaLabel="Continuar"
          error={state.error}
          onSelect={(learningGoal) => onUpdateOnboarding({ learningGoal })}
          onContinue={onAdvanceStep}
          onBack={onBackStep}
        />
      );
    }

    return (
      <RegisterChoiceStep
        stepNumber={8}
        totalSteps={totalSteps}
        eyebrow="Meta diária"
        title="Quanto tempo você quer estudar por dia?"
        subtitle="Constância vence intensidade. Você pode ajustar sua meta depois."
        ariaLabel="Tempo de estudo diário"
        options={DAILY_STUDY_OPTIONS}
        selectedValue={state.onboarding.dailyStudyMinutes}
        ctaLabel="Concluir e começar"
        error={state.error}
        onSelect={(dailyStudyMinutes) =>
          onUpdateOnboarding({ dailyStudyMinutes })
        }
        onContinue={onAdvanceStep}
        onBack={onBackStep}
      />
    );
  }

  return (
    <div className="flex flex-1 flex-col overflow-x-hidden">
      <div
        key={state.step}
        className={`flex flex-1 flex-col ${transitionClass}`}
      >
        {renderStep()}
      </div>
    </div>
  );
}
