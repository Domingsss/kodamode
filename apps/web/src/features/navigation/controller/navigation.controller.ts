import { DEFAULT_TAB, type TabId } from '../model/navigation.model';

type Listener = (activeTab: TabId) => void;

export class NavigationController {
  private activeTab: TabId;
  private listeners = new Set<Listener>();

  constructor(initialTab: TabId = DEFAULT_TAB) {
    this.activeTab = initialTab;
  }

  getActiveTab(): TabId {
    return this.activeTab;
  }

  selectTab(tab: TabId): void {
    if (this.activeTab === tab) {
      return;
    }
    this.activeTab = tab;
    this.listeners.forEach((listener) => listener(this.activeTab));
  }

  subscribe(listener: Listener): () => void {
    this.listeners.add(listener);
    return () => {
      this.listeners.delete(listener);
    };
  }
}
