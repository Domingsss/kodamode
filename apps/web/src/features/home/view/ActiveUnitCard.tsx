import type { ActiveUnit } from '../model/home.model';

interface ActiveUnitCardProps {
  unit: ActiveUnit;
  onResume: () => void;
}

export function ActiveUnitCard({ unit, onResume }: ActiveUnitCardProps) {
  return (
    <section
      aria-label="Current unit"
      className="rounded-2xl border-b-4 border-[#c43e2d] bg-[#f25f4c] p-4 text-white"
    >
      <div className="flex items-center justify-between gap-3">
        <div className="min-w-0">
          <p className="text-[11px] font-extrabold tracking-wider text-white/85 uppercase">
            {unit.courseTitle} · {unit.unitTitle}
          </p>
          <h1 className="mt-0.5 truncate text-base font-black tracking-tight text-white">
            {unit.currentLessonCode} · {unit.currentLessonTitle}
          </h1>
        </div>

        <button
          type="button"
          onClick={onResume}
          className="shrink-0 cursor-pointer rounded-xl border-b-[3px] border-[#d6d9e2] bg-white px-4 py-1.5 text-xs font-black tracking-wide text-[#c43e2d] uppercase transition-transform active:translate-y-0.5"
        >
          Resume
        </button>
      </div>

      <div className="mt-3 flex items-center gap-3">
        <div className="h-2.5 flex-1 overflow-hidden rounded-full bg-[#c43e2d]">
          <div
            className="h-full rounded-full bg-white transition-all duration-300"
            style={{ width: `${unit.progressPercent}%` }}
          />
        </div>
        <span className="font-mono-code shrink-0 text-[11px] font-bold text-white/95">
          {unit.estimatedMinutes}m · {unit.progressPercent}%
        </span>
      </div>
    </section>
  );
}
