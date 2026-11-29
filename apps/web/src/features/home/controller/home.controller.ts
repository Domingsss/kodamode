import {
  canOpenLesson,
  getInitialHomeSnapshot,
  type HomeSnapshot,
  type LessonNode,
} from '../model/home.model';

export interface HomeState extends HomeSnapshot {
  readonly selectedLesson: LessonNode | null;
}

type Listener = (state: HomeState) => void;

export class HomeController {
  private state: HomeState;
  private listeners = new Set<Listener>();

  constructor(initialSnapshot: HomeSnapshot = getInitialHomeSnapshot()) {
    this.state = {
      ...initialSnapshot,
      selectedLesson: null,
    };
  }

  getState(): HomeState {
    return this.state;
  }

  resumeCurrentLesson(): void {
    const current = this.state.nodes.find(
      (node) => node.id === this.state.activeUnit.currentLessonId,
    );
    if (!current) {
      return;
    }
    this.updateState({ ...this.state, selectedLesson: current });
  }

  selectNode(nodeId: string): void {
    const node = this.state.nodes.find((item) => item.id === nodeId);
    if (!node || !canOpenLesson(node)) {
      return;
    }
    this.updateState({ ...this.state, selectedLesson: node });
  }

  clearSelection(): void {
    if (!this.state.selectedLesson) {
      return;
    }
    this.updateState({ ...this.state, selectedLesson: null });
  }

  subscribe(listener: Listener): () => void {
    this.listeners.add(listener);
    return () => {
      this.listeners.delete(listener);
    };
  }

  private updateState(nextState: HomeState): void {
    this.state = nextState;
    this.listeners.forEach((listener) => listener(this.state));
  }
}
