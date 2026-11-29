import { useHomeController } from '../controller/useHomeController';
import { ActiveUnitCard } from './ActiveUnitCard';
import { LearningPath } from './LearningPath';
import { TopStatusBar } from './TopStatusBar';

export function HomeView() {
  const { state, resumeCurrentLesson, selectNode, clearSelection } =
    useHomeController();

  return (
    <div className="relative flex flex-1 flex-col">
      <div className="sticky top-0 z-30 flex flex-col gap-3 border-b-2 border-[#242838] bg-[#14161f] px-4 pt-3.5 pb-3.5">
        <TopStatusBar stats={state.stats} />
        <ActiveUnitCard
          unit={state.activeUnit}
          onResume={resumeCurrentLesson}
        />
      </div>

      <LearningPath nodes={state.nodes} onSelectNode={selectNode} />

      {state.selectedLesson && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label="Lesson preview"
          className="fixed inset-0 z-40 flex items-center justify-center bg-black/70 px-6"
        >
          <div className="w-full max-w-xs rounded-2xl border-2 border-[#2a2f40] bg-[#1c1f2b] p-5 text-center shadow-xl">
            <span className="font-mono-code text-[11px] font-bold tracking-wider text-[#f25f4c] uppercase">
              {state.selectedLesson.number} · {state.selectedLesson.kindLabel} · +
              {state.selectedLesson.xpReward} XP
            </span>
            <h2 className="mt-1 text-lg font-black text-white">
              {state.selectedLesson.title}
            </h2>
            <p className="mt-2 text-sm text-[#9ea5bd]">
              A tela de exercício interativo será conectada na próxima etapa.
            </p>
            <button
              type="button"
              onClick={clearSelection}
              className="mt-4 w-full cursor-pointer rounded-xl border-b-4 border-[#c43e2d] bg-[#f25f4c] py-2.5 text-sm font-black tracking-wide text-white uppercase active:translate-y-0.5"
            >
              Fechar
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
