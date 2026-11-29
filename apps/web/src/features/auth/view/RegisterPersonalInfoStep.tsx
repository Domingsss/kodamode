import type { FormEvent } from 'react';
import type { PersonalInfoDraft } from '../model/auth.model';
import { OnboardingShell } from './OnboardingShell';

interface RegisterPersonalInfoStepProps {
  stepNumber: number;
  totalSteps: number;
  draft: PersonalInfoDraft;
  error: string | null;
  onChange: (partial: Partial<PersonalInfoDraft>) => void;
  onContinue: () => void;
  onBack: () => void;
}

export function RegisterPersonalInfoStep({
  stepNumber,
  totalSteps,
  draft,
  error,
  onChange,
  onContinue,
  onBack,
}: RegisterPersonalInfoStepProps) {
  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onContinue();
  }

  return (
    <OnboardingShell
      stepNumber={stepNumber}
      totalSteps={totalSteps}
      eyebrow="Seus dados"
      title="Crie sua conta"
      subtitle="Preencha suas informações pessoais para começarmos a montar seu perfil."
      ctaLabel="Continuar"
      ctaFormId="register-personal-info-form"
      error={error}
      onBack={onBack}
    >
      <form
        id="register-personal-info-form"
        onSubmit={handleSubmit}
        className="flex flex-col gap-3.5"
      >
        <div className="flex flex-col gap-1.5">
          <label
            htmlFor="register-name"
            className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
          >
            Nome completo
          </label>
          <input
            id="register-name"
            type="text"
            autoComplete="name"
            value={draft.name}
            onChange={(event) => onChange({ name: event.target.value })}
            placeholder="Ex.: Maria Silva"
            className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-3 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
          />
        </div>

        <div className="flex flex-col gap-1.5">
          <label
            htmlFor="register-email"
            className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
          >
            E-mail
          </label>
          <input
            id="register-email"
            type="email"
            autoComplete="email"
            value={draft.email}
            onChange={(event) => onChange({ email: event.target.value })}
            placeholder="voce@exemplo.com"
            className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-3 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
          />
        </div>

        <div className="flex flex-col gap-1.5">
          <label
            htmlFor="register-password"
            className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
          >
            Senha
          </label>
          <input
            id="register-password"
            type="password"
            autoComplete="new-password"
            value={draft.password}
            onChange={(event) => onChange({ password: event.target.value })}
            placeholder="Mínimo de 6 caracteres"
            className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-3 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
          />
        </div>

        <div className="flex flex-col gap-1.5">
          <label
            htmlFor="register-confirm-password"
            className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
          >
            Confirmar senha
          </label>
          <input
            id="register-confirm-password"
            type="password"
            autoComplete="new-password"
            value={draft.confirmPassword}
            onChange={(event) =>
              onChange({ confirmPassword: event.target.value })
            }
            placeholder="Repita sua senha"
            className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-3 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
          />
        </div>
      </form>
    </OnboardingShell>
  );
}
