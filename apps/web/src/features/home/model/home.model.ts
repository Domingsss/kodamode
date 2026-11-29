export interface UserStats {
  readonly level: number;
  readonly streakDays: number;
  readonly xp: number;
}

export interface ActiveUnit {
  readonly courseTitle: string;
  readonly unitTitle: string;
  readonly currentLessonId: string;
  readonly currentLessonCode: string;
  readonly currentLessonTitle: string;
  readonly estimatedMinutes: number;
  readonly progressPercent: number;
}

export type LessonNodeStatus = 'completed' | 'current' | 'locked';

export type LessonNodeKind = 'lesson' | 'practice' | 'review' | 'checkpoint';

export interface LessonNode {
  readonly id: string;
  readonly number: string;
  readonly title: string;
  readonly kind: LessonNodeKind;
  readonly kindLabel: string;
  readonly xpReward: number;
  readonly status: LessonNodeStatus;
  readonly side: 'left' | 'center' | 'right';
}

export interface HomeSnapshot {
  readonly stats: UserStats;
  readonly activeUnit: ActiveUnit;
  readonly nodes: readonly LessonNode[];
}

export function canOpenLesson(node: LessonNode): boolean {
  return node.status === 'completed' || node.status === 'current';
}

export function getInitialHomeSnapshot(): HomeSnapshot {
  return {
    stats: {
      level: 4,
      streakDays: 7,
      xp: 420,
    },
    activeUnit: {
      courseTitle: 'SQL',
      unitTitle: 'Unit 1: Foundations',
      currentLessonId: 'sql-04',
      currentLessonCode: 'Lesson 04',
      currentLessonTitle: 'Filtering with WHERE',
      estimatedMinutes: 3,
      progressPercent: 38,
    },
    nodes: [
      {
        id: 'sql-01',
        number: '01',
        title: 'SELECT Basics',
        kind: 'lesson',
        kindLabel: 'Lesson',
        xpReward: 20,
        status: 'completed',
        side: 'center',
      },
      {
        id: 'sql-02',
        number: '02',
        title: 'Columns & Aliases',
        kind: 'lesson',
        kindLabel: 'Lesson',
        xpReward: 20,
        status: 'completed',
        side: 'left',
      },
      {
        id: 'sql-03',
        number: '03',
        title: 'SELECT Practice',
        kind: 'practice',
        kindLabel: 'Practice',
        xpReward: 25,
        status: 'completed',
        side: 'right',
      },
      {
        id: 'sql-04',
        number: '04',
        title: 'Filtering with WHERE',
        kind: 'lesson',
        kindLabel: 'Lesson',
        xpReward: 20,
        status: 'current',
        side: 'left',
      },
      {
        id: 'sql-05',
        number: '05',
        title: 'AND, OR & NOT',
        kind: 'lesson',
        kindLabel: 'Lesson',
        xpReward: 20,
        status: 'locked',
        side: 'right',
      },
      {
        id: 'sql-06',
        number: '06',
        title: 'WHERE Practice',
        kind: 'practice',
        kindLabel: 'Practice',
        xpReward: 25,
        status: 'locked',
        side: 'left',
      },
      {
        id: 'sql-07',
        number: '07',
        title: 'SELECT + WHERE Review',
        kind: 'review',
        kindLabel: 'Review',
        xpReward: 30,
        status: 'locked',
        side: 'right',
      },
      {
        id: 'sql-08',
        number: '08',
        title: 'Unit 1 Challenge',
        kind: 'checkpoint',
        kindLabel: 'Challenge',
        xpReward: 50,
        status: 'locked',
        side: 'center',
      },
    ],
  };
}
