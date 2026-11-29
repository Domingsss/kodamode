interface WelcomeStepProps {
  onStart: () => void;
}

export function WelcomeStep({ onStart }: WelcomeStepProps) {
  return (
    <div className="relative flex flex-1 flex-col justify-between overflow-hidden px-5 pt-8 pb-7">
      {/* Subtle ambient background glows */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute -top-20 -left-16 h-64 w-64 rounded-full bg-[#6246ea]/20 blur-3xl"
      />
      <div
        aria-hidden="true"
        className="pointer-events-none absolute -right-20 bottom-12 h-64 w-64 rounded-full bg-[#f25f4c]/15 blur-3xl"
      />

      {/* Top brand bar */}
      <header className="relative z-10 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div
            aria-hidden="true"
            className="flex h-10 w-10 items-center justify-center rounded-xl border-b-[3px] border-[#472ec2] bg-[#6246ea] font-mono-code text-sm font-bold text-white shadow-md"
          >
            &lt;/&gt;
          </div>
          <span className="font-mono-code text-sm font-bold tracking-widest text-white uppercase">
            Kodora
          </span>
        </div>

        <span className="font-mono-code rounded-full border border-[#2a2f40] bg-[#1c1f2b]/90 px-3 py-1 text-[11px] font-bold text-[#9ea5bd]">
          BETA · PT-BR
        </span>
      </header>

      {/* Center hero visual + copy */}
      <div className="relative z-10 my-auto py-8">
        {/* Stylized floating code & gamification preview */}
        <div className="animate-gentle-float relative mx-auto mb-8 max-w-[340px]">
          <div className="rounded-2xl border-2 border-[#2a2f40] bg-[#1c1f2b]/95 p-4 shadow-[0_18px_40px_rgba(0,0,0,0.45)]">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-1.5">
                <span className="h-2.5 w-2.5 rounded-full bg-[#f25f4c]" />
                <span className="h-2.5 w-2.5 rounded-full bg-[#f5c542]" />
                <span className="h-2.5 w-2.5 rounded-full bg-[#6246ea]" />
              </div>
              <span className="font-mono-code text-[10px] font-bold tracking-wider text-[#8c93ab] uppercase">
                trilha_diaria.sql
              </span>
            </div>

            <div className="font-mono-code mt-3.5 space-y-1 rounded-xl bg-[#14161f] p-3 text-xs leading-relaxed">
              <p>
                <span className="text-[#a799ff]">SELECT</span>{' '}
                <span className="text-white">evolucao</span>
              </p>
              <p>
                <span className="text-[#a799ff]">FROM</span>{' '}
                <span className="text-[#7c9cff]">kodora_trilhas</span>
              </p>
              <p>
                <span className="text-[#a799ff]">WHERE</span>{' '}
                <span className="text-white">pratica_diaria</span>{' '}
                <span className="text-[#f25f4c]">=</span>{' '}
                <span className="text-[#f5c542]">true</span>
                <span className="text-[#6b728c]">;</span>
              </p>
            </div>

            <div className="mt-3 flex items-center justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-[#ff9f1c]/15 px-2.5 py-1 font-mono-code text-[11px] font-bold text-[#ff9f1c]">
                <svg
                  aria-hidden="true"
                  viewBox="0 0 24 24"
                  className="h-3.5 w-3.5"
                  fill="currentColor"
                >
                  <path d="M12.5 2.5c.6 3.1-1.9 4.7-1.9 7.2 0 1.2.8 2.1 1.9 2.1 1.3 0 2.1-1.1 2.2-2.6 2.2 1.7 3.8 4.2 3.8 6.8 0 3.6-2.9 6.5-6.5 6.5S5.5 19.6 5.5 16c0-4.2 3.1-7.4 7-13.5z" />
                </svg>
                10 min/dia
              </span>
              <span className="inline-flex items-center gap-1.5 rounded-full bg-[#f5c542]/15 px-2.5 py-1 font-mono-code text-[11px] font-bold text-[#f5c542]">
                <svg
                  aria-hidden="true"
                  viewBox="0 0 24 24"
                  className="h-3.5 w-3.5"
                  fill="currentColor"
                >
                  <path d="M13 2 4 14h7l-1 8 9-12h-7l1-8Z" />
                </svg>
                +20 XP
              </span>
            </div>
          </div>
        </div>

        <div className="text-center">
          <h1 className="text-[28px] leading-[1.15] font-black tracking-tight text-white">
            Aprenda tecnologia no seu ritmo, todos os dias.
          </h1>
          <p className="mx-auto mt-3 max-w-[320px] text-sm leading-relaxed text-[#9ea5bd]">
            Lições curtas, código na prática e uma trilha personalizada para o
            seu momento na área de tech.
          </p>
        </div>

        <div className="mt-6 flex flex-wrap items-center justify-center gap-2">
          {['Lições curtas', 'Prática real', 'Trilha sob medida'].map(
            (highlight) => (
              <span
                key={highlight}
                className="rounded-full border border-[#2a2f40] bg-[#1c1f2b] px-3 py-1 text-xs font-extrabold text-[#c5cbe0]"
              >
                {highlight}
              </span>
            ),
          )}
        </div>
      </div>

      {/* Bottom floating pill ("balãozinho") to start */}
      <div className="relative z-10 flex flex-col items-center">
        <div className="mb-3 rounded-2xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-2 text-center shadow-lg">
          <p className="text-xs font-extrabold text-[#c5cbe0]">
            Pronto para sua primeira linha de código?
          </p>
        </div>

        <button
          type="button"
          onClick={onStart}
          className="group flex w-full cursor-pointer items-center justify-center gap-2.5 rounded-full border-b-4 border-[#c43e2d] bg-[#f25f4c] px-6 py-4 text-sm font-black tracking-wider text-white uppercase shadow-[0_12px_28px_rgba(242,95,76,0.35)] transition-all hover:brightness-105 active:translate-y-0.5"
        >
          <span>Começar</span>
          <svg
            aria-hidden="true"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="3"
            strokeLinecap="round"
            strokeLinejoin="round"
            className="h-4 w-4 transition-transform group-hover:translate-x-0.5"
          >
            <path d="M5 12h14" />
            <path d="m12 5 7 7-7 7" />
          </svg>
        </button>
      </div>
    </div>
  );
}
