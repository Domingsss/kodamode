import { useEffect, useMemo, useState } from 'react';
import { HomeController, type HomeState } from './home.controller';

export function useHomeController() {
  const controller = useMemo(() => new HomeController(), []);
  const [state, setState] = useState<HomeState>(() => controller.getState());

  useEffect(() => controller.subscribe(setState), [controller]);

  return {
    state,
    resumeCurrentLesson: () => controller.resumeCurrentLesson(),
    selectNode: (nodeId: string) => controller.selectNode(nodeId),
    clearSelection: () => controller.clearSelection(),
  };
}
