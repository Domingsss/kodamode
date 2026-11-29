export type TabId = 'home' | 'tracks' | 'code-lab' | 'profile';

export interface NavTab {
  readonly id: TabId;
  readonly label: string;
}

export const NAV_TABS: readonly NavTab[] = [
  { id: 'home', label: 'Home' },
  { id: 'tracks', label: 'Tracks' },
  { id: 'code-lab', label: 'Code Lab' },
  { id: 'profile', label: 'Profile' },
] as const;

export const DEFAULT_TAB: TabId = 'home';
