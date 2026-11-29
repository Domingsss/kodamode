import {
  canOpenLesson,
  type LessonNode,
  type LessonNodeKind,
} from '../model/home.model';

interface LearningPathProps {
  nodes: readonly LessonNode[];
  onSelectNode: (nodeId: string) => void;
}

const VIEWBOX_WIDTH = 360;
const ROW_HEIGHT = 122;
const TOP_OFFSET = 64;

function getNodeX(side: LessonNode['side']): number {
  if (side === 'left') return 108;
  if (side === 'right') return 252;
  return 180;
}

function buildCurvePath(
  points: ReadonlyArray<{ x: number; y: number }>,
): string {
  if (points.length === 0) return '';
  const first = points[0];
  if (!first) return '';

  let d = `M ${first.x} ${first.y}`;
  for (let i = 1; i < points.length; i++) {
    const prev = points[i - 1];
    const curr = points[i];
    if (!prev || !curr) continue;
    const midY = (prev.y + curr.y) / 2;
    d += ` C ${prev.x} ${midY}, ${curr.x} ${midY}, ${curr.x} ${curr.y}`;
  }
  return d;
}

function NodeIcon({
  kind,
  status,
}: {
  kind: LessonNodeKind;
  status: LessonNode['status'];
}) {
  if (status === 'completed') {
    return (
      <svg
        aria-hidden="true"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="3"
        strokeLinecap="round"
        strokeLinejoin="round"
        className="h-7 w-7"
      >
        <path d="M5 13l4 4L19 7" />
      </svg>
    );
  }

  if (status === 'current') {
    return (
      <svg
        aria-hidden="true"
        viewBox="0 0 24 24"
        fill="currentColor"
        className="ml-0.5 h-7 w-7"
      >
        <polygon points="7,5 20,12 7,19" />
      </svg>
    );
  }

  switch (kind) {
    case 'practice':
      return (
        <svg
          aria-hidden="true"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className="h-6 w-6"
        >
          <path d="m8 8-4 4 4 4" />
          <path d="m16 8 4 4-4 4" />
          <path d="m13.5 5-3 14" />
        </svg>
      );
    case 'review':
      return (
        <svg
          aria-hidden="true"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className="h-6 w-6"
        >
          <path d="M3 12a9 9 0 1 0 3-6.7L3 8" />
          <path d="M3 3v5h5" />
        </svg>
      );
    case 'checkpoint':
      return (
        <svg
          aria-hidden="true"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className="h-6 w-6"
        >
          <path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6" />
          <path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18" />
          <path d="M6 4h12v6a6 6 0 0 1-12 0V4Z" />
          <path d="M12 16v4" />
          <path d="M8 20h8" />
        </svg>
      );
    case 'lesson':
      return (
        <svg
          aria-hidden="true"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className="h-6 w-6"
        >
          <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
          <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2Z" />
        </svg>
      );
  }
}

export function LearningPath({ nodes, onSelectNode }: LearningPathProps) {
  const points = nodes.map((node, index) => ({
    x: getNodeX(node.side),
    y: TOP_OFFSET + index * ROW_HEIGHT,
  }));

  const totalHeight = TOP_OFFSET + (nodes.length - 1) * ROW_HEIGHT + 96;

  const currentIndex = nodes.findIndex((n) => n.status === 'current');
  const activeCount = currentIndex >= 0 ? currentIndex + 1 : nodes.length;

  const fullPath = buildCurvePath(points);
  const completedPath = buildCurvePath(points.slice(0, activeCount));

  return (
    <section aria-label="Lesson path" className="relative mx-auto w-full pt-2">
      <div className="relative w-full" style={{ height: `${totalHeight}px` }}>
        {/* Clean solid winding path */}
        <svg
          viewBox={`0 0 ${VIEWBOX_WIDTH} ${totalHeight}`}
          preserveAspectRatio="none"
          aria-hidden="true"
          className="pointer-events-none absolute inset-0 h-full w-full"
        >
          <path
            d={fullPath}
            fill="none"
            stroke="#262a3a"
            strokeWidth="10"
            strokeLinecap="round"
          />
          {completedPath && (
            <path
              d={completedPath}
              fill="none"
              stroke="#6246ea"
              strokeWidth="10"
              strokeLinecap="round"
            />
          )}
        </svg>

        {/* Chunky tactile nodes */}
        <ol className="relative z-10 h-full w-full">
          {nodes.map((node, index) => {
            const point = points[index];
            if (!point) return null;

            const isInteractive = canOpenLesson(node);
            const isCurrent = node.status === 'current';
            const isCompleted = node.status === 'completed';

            const leftPercent = (point.x / VIEWBOX_WIDTH) * 100;

            const buttonColors = isCurrent
              ? 'bg-[#f25f4c] text-white shadow-[0_6px_0_#c43e2d] ring-4 ring-[#f25f4c]/25 active:translate-y-1 active:shadow-[0_2px_0_#c43e2d]'
              : isCompleted
                ? 'bg-[#6246ea] text-white shadow-[0_6px_0_#472ec2] active:translate-y-1 active:shadow-[0_2px_0_#472ec2]'
                : 'bg-[#262a3a] text-[#6b728c] shadow-[0_6px_0_#191c27]';

            const kindBadgeColor =
              node.kind === 'practice'
                ? 'text-[#7c9cff]'
                : node.kind === 'review'
                  ? 'text-[#f5c542]'
                  : node.kind === 'checkpoint'
                    ? 'text-[#ff9f1c]'
                    : 'text-[#8c93ab]';

            return (
              <li
                key={node.id}
                className="absolute -translate-x-1/2 -translate-y-1/2"
                style={{
                  left: `${leftPercent}%`,
                  top: `${point.y}px`,
                }}
              >
                <button
                  type="button"
                  disabled={!isInteractive}
                  onClick={() => onSelectNode(node.id)}
                  className={`group relative flex flex-col items-center text-center ${isInteractive ? 'cursor-pointer' : 'cursor-not-allowed'
                    }`}
                >
                  {isCurrent && (
                    <span className="mb-2 rounded-xl border-2 border-[#343a4f] bg-[#1c1f2b] px-3 py-1 text-[11px] font-black tracking-wider text-[#f25f4c] uppercase shadow-sm">
                      START
                    </span>
                  )}

                  <div
                    className={`flex h-16 w-16 items-center justify-center rounded-full transition-transform duration-100 ${buttonColors}`}
                  >
                    <NodeIcon kind={node.kind} status={node.status} />
                  </div>

                  <div className="mt-2.5 flex flex-col items-center">
                    <span
                      className={`font-mono-code text-[10px] font-bold tracking-wider uppercase ${kindBadgeColor}`}
                    >
                      {node.number} · {node.kindLabel}
                    </span>
                    <span
                      className={`mt-0.5 w-36 text-xs font-extrabold leading-tight ${
                        node.status === 'locked'
                          ? 'text-[#6b728c]'
                          : 'text-white'
                      }`}
                    >
                      {node.title}
                    </span>
                  </div>
                </button>
              </li>
            );
          })}
        </ol>
      </div>
    </section>
  );
}
