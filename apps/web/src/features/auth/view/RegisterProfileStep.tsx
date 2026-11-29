import type { FormEvent } from 'react';
import { OCCUPATIONS, type OccupationId } from '../model/auth.model';
import { OnboardingShell } from './OnboardingShell';

interface RegisterProfileStepProps {
  stepNumber: number;
  totalSteps: number;
  userName: string;
  age: string;
  occupation: OccupationId | null;
  occupationDetail: string;
  error: string | null;
  onAgeChange: (age: string) => void;
  onOccupationSelect: (occupation: OccupationId) => void;
  onOccupationDetailChange: (detail: string) => void;
  onContinue: () => void;
  onBack: () => void;
}

export function RegisterProfileStep({
  stepNumber,
  totalSteps,
  userName,
  age,
  occupation,
  occupationDetail,
  error,
  onAgeChange,
  onOccupationSelect,
  onOccupationDetailChange,
  onContinue,
  onBack,
}: RegisterProfileStepProps) {
  const firstName = userName.trim().split(/\s+/)[0] ?? '';

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onContinue();
  }

  return (
    <OnboardingShell
      stepNumber={stepNumber}
      totalSteps={totalSteps}
      eyebrow="Sobre você"
      title={
        firstName
          ? `Conte um pouco sobre você, ${firstName}`
          : 'Conte um pouco sobre você'
      }
      subtitle="Saber sua idade e ocupação ajuda a adaptar exemplos e desafios ao seu dia a dia."
      ctaLabel="Continuar"
      ctaFormId="register-profile-form"
      error={error}
      onBack={onBack}
    >
      <form
        id="register-profile-form"
        onSubmit={handleSubmit}
        className="flex flex-col gap-5"
      >
        <div className="flex flex-col gap-1.5">
          <label
            htmlFor="register-age"
            className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
          >
            Qual é a sua idade?
          </label>
          <div className="relative">
            <input
              id="register-age"
              type="number"
              inputMode="numeric"
              min={10}
              max={110}
              value={age}
              onChange={(event) => onAgeChange(event.target.value)}
              placeholder="Ex.: 22"
              className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-3 pr-16 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
            />
            <span className="font-mono-code pointer-events-none absolute top-1/2 right-4 -translate-y-1/2 text-xs font-bold text-[#6b728c]">
              anos
            </span>
          </div>
        </div>

        <div className="flex flex-col gap-2">
          <span className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase">
            Com o que você trabalha hoje?
          </span>

          <div
            role="radiogroup"
            aria-label="Ocupação atual"
            className="grid grid-cols-2 gap-2.5"
          >
            {OCCUPATIONS.map((item, index) => {
              const isSelected = occupation === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  role="radio"
                  aria-checked={isSelected}
                  onClick={() => onOccupationSelect(item.id)}
                  style={{ animationDelay: `${index * 40}ms` }}
                  className={`animate-card-enter flex cursor-pointer flex-col items-start rounded-2xl border-2 p-3 text-left transition-all duration-200 ease-out active:scale-[0.98] ${
                    isSelected
                      ? 'border-[#f25f4c] bg-[#f25f4c]/15 shadow-[0_4px_0_#c43e2d]'
                      : 'border-[#2a2f40] bg-[#1c1f2b] hover:border-[#3c435c] hover:bg-[#222636]'
                  }`}
                >
                  {item.tag && (
                    <span
                      className={`font-mono-code rounded-md px-1.5 py-0.5 text-[10px] font-bold tracking-wider uppercase ${
                        isSelected
                          ? 'bg-[#f25f4c] text-white'
                          : 'bg-[#262a3a] text-[#9ea5bd]'
                      }`}
                    >
                      {item.tag}
                    </span>
                  )}
                  <span className="mt-2 text-xs font-black leading-snug text-white">
                    {item.label}
                  </span>
                  <span className="mt-0.5 text-[11px] leading-tight text-[#8c93ab]">
                    {item.description}
                  </span>
                </button>
              );
            })}
          </div>
        </div>

        {occupation && (
          <div className="flex flex-col gap-1.5">
            <label
              htmlFor="register-occupation-detail"
              className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
            >
              Cargo ou área específica{' '}
              <span className="font-semibold text-[#6b728c] normal-case">
                (opcional)
              </span>
            </label>
            <input
              id="register-occupation-detail"
              type="text"
              value={occupationDetail}
              onChange={(event) => onOccupationDetailChange(event.target.value)}
              placeholder="Ex.: Engenharia de Software, Administração, Vendas..."
              className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-2.5 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
            />
          </div>
        )}
      </form>
    </OnboardingShell>
  );
}
