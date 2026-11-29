import { describe, expect, it, vi } from 'vitest';
import { NavigationController } from './navigation.controller';

describe('NavigationController', () => {
  it('starts on the default home tab', () => {
    const controller = new NavigationController();
    expect(controller.getActiveTab()).toBe('home');
  });

  it('switches tabs and notifies subscribers', () => {
    const controller = new NavigationController();
    const listener = vi.fn();
    controller.subscribe(listener);

    controller.selectTab('tracks');

    expect(controller.getActiveTab()).toBe('tracks');
    expect(listener).toHaveBeenCalledWith('tracks');
    expect(listener).toHaveBeenCalledTimes(1);
  });

  it('does not notify when selecting the already active tab', () => {
    const controller = new NavigationController('home');
    const listener = vi.fn();
    controller.subscribe(listener);

    controller.selectTab('home');

    expect(listener).not.toHaveBeenCalled();
  });
});
