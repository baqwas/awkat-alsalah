export interface LocationInfo {
  name: string;
  lat: number;
  lng: number;
}

export interface SavedLocation extends LocationInfo {
  id: string; // unique ID
}

export interface PrayerTimeItem {
  id: string; // e.g. 'fajr', 'sunrise', etc.
  name: string;
  time: Date;
  formattedTime: string;
  icon: string;
}

/**
 * Equivalent prayer schedule item interface for component tabulation and Android interop.
 */
export interface PrayerScheduleItem {
  id?: string;
  name: string;
  timeMs?: number;
  time?: Date;
  formattedTime?: string;
  icon?: string;
  isPassed?: boolean;
}

export interface DayPrayerSchedule {
  dateLabel: string;
  hijriLabel?: string;
  epochMs?: number;
  prayers: (PrayerTimeItem | PrayerScheduleItem)[];
}

export interface DailyPrayerTimes {
  date: string; // YYYY-MM-DD
  dateLabel: string; // e.g., Friday, June 19, 2026
  prayers: PrayerTimeItem[];
  hijriDate?: string;
  moonPhase?: MoonPhaseInfo;
}

export type MoonPhaseKey =
  | 'new_moon'
  | 'waxing_crescent'
  | 'first_quarter'
  | 'waxing_gibbous'
  | 'full_moon'
  | 'waning_gibbous'
  | 'last_quarter'
  | 'waning_crescent';

export interface MoonPhaseInfo {
  phase: number; // 0.0 to 1.0
  ageInDays: number; // 0.0 to 29.53
  illumination: number; // 0 to 100%
  phaseKey: MoonPhaseKey;
  phaseName: string;
  arabicName: string;
  icon: string;
  isWaxing: boolean;
  isWhiteDay: boolean; // Ayyam al-Bid (White Days)
  islamicSignificance?: string;
}

export type CalcMethodKey = 'MuslimWorldLeague' | 'Egyptian' | 'Karachi' | 'UmmAlQura' | 'Dubai' | 'Qatar' | 'Kuwait' | 'Singapore' | 'Turkey' | 'NorthAmerica';

export type AsrMadhab = 'standard' | 'hanafi';

export type NotificationSoundKey = 
  | 'makkah_adhan'
  | 'madinah_adhan'
  | 'alaqsa_adhan'
  | 'gentle_takbeer'
  | 'subtle_chime'
  | 'soft_beep'
  | 'standard_ping';

export interface SoundOption {
  key: NotificationSoundKey;
  label: string;
  category: 'Adhan' | 'Chime & Tone' | 'System';
  description: string;
}

export interface PrayerAlertConfig {
  prayerId: string; // 'fajr' | 'dhuhr' | 'asr' | 'maghrib' | 'isha' | 'sunrise'
  prayerName: string;
  icon: string;
  enabled: boolean;
  soundKey: NotificationSoundKey;
  vibrate: boolean;
}

export interface PrayerWindowInfo {
  id: string;
  name: string;
  startTime: Date;
  endTime: Date;
  durationMs: number;
  formattedDuration: string;
  progressPercent: number; // 0 to 100
  isCompleted: boolean;
  isActive: boolean;
  isUpcoming: boolean;
  elapsedMs: number;
  remainingMs: number;
  formattedElapsed: string;
  formattedRemaining: string;
}
