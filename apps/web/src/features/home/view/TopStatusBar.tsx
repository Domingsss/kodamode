import type { UserStats } from '../model/home.model';

interface TopStatusBarProps {
  stats: UserStats;
}

export function TopStatusBar({ stats }: TopStatusBarProps) {
  return (
    <div className="flex items-center justify-between rounded-2xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-3 py-2">
      <div className="flex items-center gap-2.5">
        <div
          aria-hidden="true"
          className="flex h-9 w-9 items-center justify-center rounded-xl border-b-2 border-[#472ec2] bg-[#6246ea] font-mono-code text-xs font-bold text-white"
        >
          &lt;/&gt;
        </div>

        <div className="flex items-baseline gap-1.5">
          <span className="text-xs font-extrabold tracking-wide text-[#8c93ab] uppercase">
            LVL
          </span>
          <span className="font-mono-code text-base font-bold text-white">
            {stats.level}
          </span>
        </div>
      </div>

      <div className="flex items-center gap-4 pr-1">
        <div className="flex items-center gap-1.5" title="Daily streak">
          <svg
            aria-hidden="true"
            viewBox="0 0 24 24"
            className="h-5 w-5 text-[#ff9f1c]"
            fill="currentColor"
          >
            <path d="M12.5 2.5c.6 3.1-1.9 4.7-1.9 7.2 0 1.2.8 2.1 1.9 2.1 1.3 0 2.1-1.1 2.2-2.6 2.2 1.7 3.8 4.2 3.8 6.8 0 3.6-2.9 6.5-6.5 6.5S5.5 19.6 5.5 16c0-4.2 3.1-7.4 7-13.5z" />
          </svg>
          <span className="font-mono-code text-sm font-bold text-[#ff9f1c]">
            {stats.streakDays}
          </span>
        </div>

        <div className="flex items-center gap-1.5" title="Total XP">
          <svg
            aria-hidden="true"
            viewBox="0 0 24 24"
            className="h-5 w-5 text-[#f5c542]"
            fill="currentColor"
          >
            <path d="M13 2 4 14h7l-1 8 9-12h-7l1-8Z" />
          </svg>
          <span className="font-mono-code text-sm font-bold text-[#f5c542]">
            {stats.xp}
          </span>
        </div>
      </div>
    </div>
  );
}
