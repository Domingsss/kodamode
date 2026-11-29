import { describe, expect, it, vi } from 'vitest';
import { HomeController } from './home.controller';

describe('HomeController', () => {
  it('opens the current lesson when resumeCurrentLesson is called', () => {
    const controller = new HomeController();
    controller.resumeCurrentLesson();

    expect(controller.getState().selectedLesson?.id).toBe('sql-04');
  });

  it('allows selecting a completed lesson', () => {
    const controller = new HomeController();
    controller.selectNode('sql-01');

    expect(controller.getState().selectedLesson?.id).toBe('sql-01');
  });

  it('ignores selection on locked lessons', () => {
    const controller = new HomeController();
    const listener = vi.fn();
    controller.subscribe(listener);

    controller.selectNode('sql-05');
    controller.selectNode('sql-07');

    expect(controller.getState().selectedLesson).toBeNull();
    expect(listener).not.toHaveBeenCalled();
  });

  it('clears the selected lesson', () => {
    const controller = new HomeController();
    controller.resumeCurrentLesson();
    controller.clearSelection();

    expect(controller.getState().selectedLesson).toBeNull();
  });
});
