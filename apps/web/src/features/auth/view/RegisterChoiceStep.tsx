import type { ChoiceOption } from '../model/auth.model';
import { OnboardingShell } from './OnboardingShell';

interface RegisterChoiceStepProps<TId extends string | number> {
  stepNumber: number;
  totalSteps: number;
  eyebrow: string;
  title: string;
  subtitle: string;
  ariaLabel: string;
  options: readonly ChoiceOption<TId>[];
  selectedValue: TId | null;
  ctaLabel: string;
  error: string | null;
  onSelect: (value: TId) => void;
  onContinue: () => void;
  onBack: () => void;
}

function SignalBars({
  level,
  active,
}: {
  level: 1 | 2 | 3 | 4;
  active: boolean;
}) {
  const heights = ['h-2', 'h-3', 'h-4', 'h-5'];
  return (
    <div
      aria-hidden="true"
      className="flex items-end gap-1 rounded-lg bg-[#14161f] px-2 py-1.5"
    >
      {heights.map((heightClass, index) => {
        const filled = index < level;
        return (
          <span
            key={heightClass}
            className={`w-1.5 rounded-full transition-colors ${heightClass} ${
              filled
                ? active
                  ? 'bg-[#f25f4c]'
                  : 'bg-[#6246ea]'
                : 'bg-[#2a2f40]'
            }`}
          />
        );
      })}
    </div>
  );
}

export function RegisterChoiceStep<TId extends string | number>({
  stepNumber,
  totalSteps,
  eyebrow,
  title,
  subtitle,
  ariaLabel,
  options,
  selectedValue,
  ctaLabel,
  error,
  onSelect,
  onContinue,
  onBack,
}: RegisterChoiceStepProps<TId>) {
  return (
    <OnboardingShell
      stepNumber={stepNumber}
      totalSteps={totalSteps}
      eyebrow={eyebrow}
      title={title}
      subtitle={subtitle}
      ctaLabel={ctaLabel}
      ctaDisabled={selectedValue === null}
      error={error}
      onBack={onBack}
      onCtaClick={onContinue}
    >
      <div
        role="radiogroup"
        aria-label={ariaLabel}
        className="flex flex-col gap-2.5"
      >
        {options.map((option, index) => {
          const isSelected = selectedValue === option.id;
          return (
            <button
              key={String(option.id)}
              type="button"
              role="radio"
              aria-checked={isSelected}
              onClick={() => onSelect(option.id)}
              style={{ animationDelay: `${index * 45}ms` }}
              className={`animate-card-enter flex w-full cursor-pointer items-center justify-between gap-3 rounded-2xl border-2 p-3.5 text-left transition-all duration-200 ease-out active:scale-[0.98] ${
                isSelected
                  ? 'border-[#f25f4c] bg-[#f25f4c]/15 shadow-[0_4px_0_#c43e2d]'
                  : 'border-[#2a2f40] bg-[#1c1f2b] hover:border-[#3c435c] hover:bg-[#222636]'
              }`}
            >
              <div className="flex min-w-0 items-center gap-3">
                {option.levelBars && (
                  <SignalBars level={option.levelBars} active={isSelected} />
                )}

                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-2">
                    {option.tag && (
                      <span
                        className={`font-mono-code rounded-md px-1.5 py-0.5 text-[10px] font-bold tracking-wider uppercase ${
                          isSelected
                            ? 'bg-[#f25f4c] text-white'
                            : 'bg-[#262a3a] text-[#9ea5bd]'
                        }`}
                      >
                        {option.tag}
                      </span>
                    )}
                    <span className="text-sm font-black text-white">
                      {option.label}
                    </span>
                    {option.badge && (
                      <span className="font-mono-code rounded-full bg-[#6246ea]/25 px-2 py-0.5 text-[10px] font-bold text-[#a799ff]">
                        {option.badge}
                      </span>
                    )}
                  </div>
                  <p className="mt-1 text-xs leading-snug text-[#9ea5bd]">
                    {option.description}
                  </p>
                </div>
              </div>

              <span
                aria-hidden="true"
                className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border-2 ${
                  isSelected
                    ? 'border-[#f25f4c] bg-[#f25f4c]'
                    : 'border-[#48506b]'
                }`}
              >
                {isSelected && (
                  <span className="h-2 w-2 rounded-full bg-white" />
                )}
              </span>
            </button>
          );
        })}
      </div>
    </OnboardingShell>
  );
}
