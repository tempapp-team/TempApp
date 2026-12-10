export interface PomodoroSettings {
    workMinutes: number
    breakMinutes: number
    longBreakMinutes: number
    longBreakEvery: number
  }
  
  export const DEFAULT_SETTINGS: PomodoroSettings = {
    workMinutes: 25,
    breakMinutes: 5,
    longBreakMinutes: 15,
    longBreakEvery: 4,
  }
  
  const KEY = 'tempapp.pomodoroSettings'
  
  export function loadSettings(): PomodoroSettings {
    try {
      const raw = localStorage.getItem(KEY)
      if (!raw) return DEFAULT_SETTINGS
      return { ...DEFAULT_SETTINGS, ...(JSON.parse(raw) as Partial<PomodoroSettings>) }
    } catch {
      return DEFAULT_SETTINGS
    }
  }
  
  export function saveSettings(settings: PomodoroSettings): void {
    localStorage.setItem(KEY, JSON.stringify(settings))
  }