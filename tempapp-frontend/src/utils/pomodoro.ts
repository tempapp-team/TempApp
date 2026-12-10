import type { PomodoroSession } from '../api/pomodoro'

export type PomodoroPhase = 'work' | 'break' | 'done'

export interface PomodoroProgress {
  phase: PomodoroPhase
  workElapsed: number
  breakElapsed: number
}

export function computeProgress(session: PomodoroSession, atMs: number): PomodoroProgress {
  const planWork = session.plannedWorkSeconds ?? 1500
  const planBreak = session.plannedBreakSeconds ?? 0
  const baseWork = session.actualWorkSeconds ?? 0
  const baseBreak = session.actualBreakSeconds ?? 0

  if (session.status !== 'RUNNING') {
    const workElapsed = Math.min(baseWork, planWork)
    const breakElapsed = Math.min(baseBreak, planBreak)
    const phase: PomodoroPhase =
      workElapsed < planWork ? 'work' : breakElapsed < planBreak ? 'break' : 'done'
    return { phase, workElapsed, breakElapsed }
  }

  const sinceStart = Math.max(0, (atMs - new Date(session.startedAt).getTime()) / 1000)
  const remainingWork = Math.max(0, planWork - baseWork)

  if (sinceStart < remainingWork) {
    return { phase: 'work', workElapsed: baseWork + sinceStart, breakElapsed: baseBreak }
  }

  const breakElapsed = Math.min(planBreak, baseBreak + (sinceStart - remainingWork))
  return {
    phase: breakElapsed >= planBreak ? 'done' : 'break',
    workElapsed: planWork,
    breakElapsed,
  }
}

export function formatClock(totalSeconds: number): string {
  const s = Math.max(0, Math.ceil(totalSeconds))
  const m = Math.floor(s / 60)
  return `${String(m).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`
}