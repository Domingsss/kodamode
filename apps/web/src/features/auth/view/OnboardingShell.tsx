import type { ReactNode } from 'react';

interface OnboardingShellProps {
  stepNumber: number;
  totalSteps: number;
  eyebrow: string;
  title: string;
  subtitle: string;
  ctaLabel: string;
  ctaDisabled?: boolean;
  ctaFormId?: string;
  error: string | null;
  onBack: () => void;
  onCtaClick?: () => void;
  children: ReactNode;
}

export function OnboardingShell({
  stepNumber,
  totalSteps,
  eyebrow,
  title,
  subtitle,
  ctaLabel,
  ctaDisabled = false,
  ctaFormId,
  error,
  onBack,
  onCtaClick,
  children,
}: OnboardingShellProps) {
  const progressPercent = Math.round((stepNumber / totalSteps) * 100);
  const formattedStep = String(stepNumber).padStart(2, '0');
  const formattedTotal = String(totalSteps).padStart(2, '0');

  return (
    <div className="flex flex-1 flex-col justify-between px-5 pt-5 pb-6">
      <div className="flex flex-1 flex-col">
        {/* Top bar with back + progress */}
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label="Voltar etapa"
            className="flex h-9 w-9 shrink-0 cursor-pointer items-center justify-center rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] text-[#9ea5bd] transition-colors hover:border-[#3c435c] hover:text-white"
          >
            <svg
              aria-hidden="true"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2.5"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="h-4 w-4"
            >
              <path d="m15 18-6-6 6-6" />
            </svg>
          </button>

          <div className="h-2.5 flex-1 overflow-hidden rounded-full bg-[#242838]">
            <div
              className="h-full rounded-full bg-gradient-to-r from-[#6246ea] to-[#f25f4c] transition-all duration-500 ease-out"
              style={{ width: `${progressPercent}%` }}
            />
          </div>

          <span className="font-mono-code shrink-0 text-[11px] font-bold text-[#8c93ab]">
            {formattedStep}/{formattedTotal}
          </span>
        </div>

        {/* Step header */}
        <div className="mt-6">
          <span className="font-mono-code text-[11px] font-bold tracking-wider text-[#f25f4c] uppercase">
            {eyebrow}
          </span>
          <h1 className="mt-1 text-xl leading-snug font-black tracking-tight text-white">
            {title}
          </h1>
          <p className="mt-1.5 text-sm leading-relaxed text-[#9ea5bd]">
            {subtitle}
          </p>
        </div>

        {/* Body */}
        <div className="mt-5 flex-1">{children}</div>

        {error && (
          <p
            role="alert"
            className="mt-4 rounded-xl border border-[#f25f4c]/40 bg-[#f25f4c]/10 px-3.5 py-2.5 text-xs font-bold text-[#ff8b7b]"
          >
            {error}
          </p>
        )}
      </div>

      {/* Bottom CTA */}
      <div className="mt-6 pt-2">
        <button
          type={ctaFormId ? 'submit' : 'button'}
          form={ctaFormId}
          onClick={ctaFormId ? undefined : onCtaClick}
          disabled={ctaDisabled}
          className={`w-full rounded-2xl border-b-4 py-3.5 text-sm font-black tracking-wide uppercase transition-all ${
            ctaDisabled
              ? 'cursor-not-allowed border-[#191c27] bg-[#262a3a] text-[#6b728c]'
              : 'cursor-pointer border-[#c43e2d] bg-[#f25f4c] text-white shadow-[0_8px_20px_rgba(242,95,76,0.28)] hover:brightness-105 active:translate-y-0.5'
          }`}
        >
          {ctaLabel}
        </button>
      </div>
    </div>
  );
}
