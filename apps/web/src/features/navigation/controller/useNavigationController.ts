import { useEffect, useMemo, useState } from 'react';
import { NavigationController } from './navigation.controller';
import type { TabId } from '../model/navigation.model';

export function useNavigationController(initialTab?: TabId) {
  const controller = useMemo(
    () => new NavigationController(initialTab),
    [initialTab],
  );
  const [activeTab, setActiveTab] = useState<TabId>(() =>
    controller.getActiveTab(),
  );

  useEffect(() => controller.subscribe(setActiveTab), [controller]);

  return {
    activeTab,
    selectTab: (tab: TabId) => controller.selectTab(tab),
  };
}
