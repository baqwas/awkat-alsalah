import { PrayerTimeItem, DailyPrayerTimes, CalcMethodKey, AsrMadhab, PrayerWindowInfo, MoonPhaseInfo, MoonPhaseKey } from '../types';

// Coordinates of Mecca (for Qibla calculations)
export const MECCA_LAT = 21.4225;
export const MECCA_LNG = 39.8262;

function d2r(d: number): number {
  return (d * Math.PI) / 180;
}

function r2d(r: number): number {
  return (r * 180) / Math.PI;
}

/**
 * Julian Day calculation based on Jean Meeus Astronomical Algorithms
 */
export function getJD(year: number, month: number, day: number, utcHour: number): number {
  let Y = year;
  let M = month;
  if (M <= 2) {
    Y -= 1;
    M += 12;
  }
  const A = Math.floor(Y / 100);
  const B = Math.floor(A / 4);
  const C = 2 - A + B;
  const D = Math.floor(365.25 * (Y + 4716));
  const E = Math.floor(30.6001 * (M + 1));
  const jd = C + day + D + E + (utcHour / 24) - 1524.5;
  return jd;
}

/**
 * Computes solar parameters (declination and equation of time) using NOAA/Meeus Algorithms
 */
export function computeSolarParams(jd: number): { declination: number; eqTime: number } {
  const T = (jd - 2451545.0) / 36525.0;

  let L0 = 280.46646 + T * (36000.76983 + T * 0.0003032);
  L0 = L0 % 360;
  if (L0 < 0) L0 += 360;

  let M = 357.52911 + T * (35999.050291 - T * 0.0001537);
  M = M % 360;
  if (M < 0) M += 360;

  const e = 0.016708634 - T * (0.000042037 + T * 0.0000001267);

  const mRad = d2r(M);
  const C =
    Math.sin(mRad) * (1.914602 - T * (0.004817 + T * 0.000014)) +
    Math.sin(2 * mRad) * (0.019993 - T * 0.000101) +
    Math.sin(3 * mRad) * 0.000289;

  const trueLong = L0 + C;
  const omega = 125.04 - 1934.136 * T;
  const lambda = trueLong - 0.00569 - 0.00478 * Math.sin(d2r(omega));

  const epsilon0 = 23 + (26 + (21.448 - T * (46.815 + T * (0.00059 - T * 0.001813))) / 60) / 60;
  const epsilon = epsilon0 + 0.00256 * Math.cos(d2r(omega));

  const declination = r2d(Math.asin(Math.sin(d2r(epsilon)) * Math.sin(d2r(lambda))));
  const yVal = Math.tan(d2r(epsilon) / 2) * Math.tan(d2r(epsilon) / 2);

  const l0Rad = d2r(L0);
  const eqTimeRad =
    yVal * Math.sin(2 * l0Rad) -
    2 * e * Math.sin(mRad) +
    4 * e * yVal * Math.sin(mRad) * Math.cos(2 * l0Rad) -
    0.5 * yVal * yVal * Math.sin(4 * l0Rad) -
    1.25 * e * e * Math.sin(2 * mRad);
  const eqTime = r2d(eqTimeRad) * 4;

  return { declination, eqTime };
}

/**
 * Calculates the hour angle (H) for a given latitude, declination, and solar altitude (in degrees)
 */
function getHourAngle(lat: number, decl: number, alt: number): number | null {
  const latRad = d2r(lat);
  const declRad = d2r(decl);
  const altRad = d2r(alt);

  const mole = Math.sin(altRad) - Math.sin(latRad) * Math.sin(declRad);
  const deno = Math.cos(latRad) * Math.cos(declRad);
  const cosH = mole / deno;

  if (cosH > 1 || cosH < -1) {
    return null;
  }

  return r2d(Math.acos(cosH));
}

interface MethodParams {
  fajrAngle: number;
  ishaAngle?: number;
  ishaInterval?: number; // minutes from Maghrib
}

export const METHODS: Record<CalcMethodKey, MethodParams> = {
  MuslimWorldLeague: { fajrAngle: 18, ishaAngle: 17 },
  Egyptian: { fajrAngle: 19.5, ishaAngle: 17.5 },
  Karachi: { fajrAngle: 18, ishaAngle: 18 },
  UmmAlQura: { fajrAngle: 18.5, ishaInterval: 90 },
  Dubai: { fajrAngle: 18.2, ishaAngle: 18.2 },
  Qatar: { fajrAngle: 18, ishaInterval: 90 },
  Kuwait: { fajrAngle: 18, ishaAngle: 17.5 },
  Singapore: { fajrAngle: 20, ishaAngle: 18 },
  Turkey: { fajrAngle: 18, ishaAngle: 17 },
  NorthAmerica: { fajrAngle: 15, ishaAngle: 15 }
};

export const METHOD_DETAILS: Record<CalcMethodKey, { name: string; desc: string }> = {
  MuslimWorldLeague: { name: 'Muslim World League (MWL)', desc: 'Fajr 18°, Isha 17° • Europe, Far East, parts of America' },
  Egyptian: { name: 'Egyptian General Authority of Survey', desc: 'Fajr 19.5°, Isha 17.5° • Africa, Syria, Iraq, Lebanon' },
  Karachi: { name: 'Univ. of Islamic Sciences, Karachi', desc: 'Fajr 18°, Isha 18° • Pakistan, India, Bangladesh, Afghanistan' },
  UmmAlQura: { name: 'Umm al-Qura University, Makkah', desc: 'Fajr 18.5°, Isha 90 min after Maghrib • Arabian Peninsula' },
  Dubai: { name: 'Dubai / UAE Awqaf', desc: 'Fajr 18.2°, Isha 18.2° • United Arab Emirates' },
  Qatar: { name: 'Qatar Ministry of Awqaf', desc: 'Fajr 18°, Isha 90 min after Maghrib • Qatar' },
  Kuwait: { name: 'Kuwait Ministry of Awqaf', desc: 'Fajr 18°, Isha 17.5° • Kuwait' },
  Singapore: { name: 'MUIS Singapore', desc: 'Fajr 20°, Isha 18° • Singapore, Malaysia, Indonesia' },
  Turkey: { name: 'Diyanet İşleri Başkanlığı', desc: 'Fajr 18°, Isha 17° • Turkey' },
  NorthAmerica: { name: 'ISNA (Islamic Society of North America)', desc: 'Fajr 15°, Isha 15° • North America' }
};

/**
 * Dummy function for backward-compatibility with UI or setup configs if needed.
 */
export function getCalculationParameters(key: CalcMethodKey, asrMadhab: AsrMadhab) {
  return { method: key, madhab: asrMadhab };
}

/**
 * Format a Hijri date using native Intl API with full day, month, and Hijri year
 */
export function getHijriDate(date: Date, locale: string = 'en'): string {
  let intlLocale = 'en-u-ca-islamic-umalqura';
  if (locale === 'es' || locale === 'es-ES') {
    intlLocale = 'es-u-ca-islamic-umalqura';
  } else if (locale === 'de' || locale === 'de-DE') {
    intlLocale = 'de-u-ca-islamic-umalqura';
  }

  try {
    const formatter = new Intl.DateTimeFormat(intlLocale, {
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    });
    const formatted = formatter.format(date);
    return formatted.includes('AH') || formatted.includes('d. H.') ? formatted : `${formatted} AH`;
  } catch (e) {
    try {
      const fallbackLocale = intlLocale.replace('-umalqura', '');
      const formatter = new Intl.DateTimeFormat(fallbackLocale, {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
      });
      const formatted = formatter.format(date);
      return formatted.includes('AH') ? formatted : `${formatted} AH`;
    } catch {
      return '';
    }
  }
}

/**
 * Format a Date using a localized pattern string (e.g. 'dd/MM/yyyy' for Germany/Spain vs 'MM/dd/yyyy' for US)
 * or a locale identifier (e.g. 'en', 'es', 'de', 'en-US', 'es-ES', 'de-DE').
 */
export function formatDateByPattern(
  date: Date,
  pattern: string = 'MM/dd/yyyy',
  locale: string = 'en-US'
): string {
  // If pattern is a predefined locale code or shortcut
  if (pattern === 'en' || pattern === 'en-US') {
    pattern = 'MM/dd/yyyy';
    locale = 'en-US';
  } else if (pattern === 'es' || pattern === 'es-ES') {
    pattern = 'dd/MM/yyyy';
    locale = 'es-ES';
  } else if (pattern === 'de' || pattern === 'de-DE') {
    pattern = 'dd/MM/yyyy';
    locale = 'de-DE';
  }

  const yyyy = date.getFullYear();
  const yy = String(yyyy).slice(-2);
  const monthNum = date.getMonth() + 1;
  const MM = String(monthNum).padStart(2, '0');
  const M = String(monthNum);
  const dayNum = date.getDate();
  const dd = String(dayNum).padStart(2, '0');
  const d = String(dayNum);

  // Month & Day Names for complex patterns
  let MMMM = '';
  let MMM = '';
  let EEEE = '';
  let EEE = '';
  try {
    MMMM = new Intl.DateTimeFormat(locale, { month: 'long' }).format(date);
    MMM = new Intl.DateTimeFormat(locale, { month: 'short' }).format(date);
    EEEE = new Intl.DateTimeFormat(locale, { weekday: 'long' }).format(date);
    EEE = new Intl.DateTimeFormat(locale, { weekday: 'short' }).format(date);
  } catch {
    MMMM = String(monthNum);
    MMM = String(monthNum);
    EEEE = '';
    EEE = '';
  }

  return pattern
    .replace(/EEEE/g, EEEE)
    .replace(/EEE/g, EEE)
    .replace(/MMMM/g, MMMM)
    .replace(/MMM/g, MMM)
    .replace(/yyyy/g, String(yyyy))
    .replace(/yy/g, yy)
    .replace(/MM/g, MM)
    .replace(/(^|[^M])M([^M]|$)/g, `$1${M}$2`)
    .replace(/dd/g, dd)
    .replace(/(^|[^d])d([^d]|$)/g, `$1${d}$2`);
}

/**
 * Format Date to localized human readable string using specified pattern or locale.
 * Examples:
 * - formatDateLabel(d, 'MM/dd/yyyy') => "08/25/2026"
 * - formatDateLabel(d, 'dd/MM/yyyy') => "25/08/2026"
 * - formatDateLabel(d, 'de') => "Dienstag, 25. August 2026"
 */
export function formatDateLabel(
  date: Date,
  patternOrLocale?: string,
  locale?: string
): string {
  if (!patternOrLocale) {
    return new Intl.DateTimeFormat('en-US', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    }).format(date);
  }

  // If explicit format pattern provided with date tokens
  if (
    patternOrLocale.includes('dd') ||
    patternOrLocale.includes('MM') ||
    patternOrLocale.includes('yyyy') ||
    patternOrLocale.includes('d/') ||
    patternOrLocale.includes('/M') ||
    patternOrLocale.includes('.')
  ) {
    return formatDateByPattern(date, patternOrLocale, locale || 'en-US');
  }

  // If a locale code is passed (e.g. 'de', 'es', 'en', 'de-DE')
  let resolvedLocale = locale || patternOrLocale;
  if (resolvedLocale === 'en') resolvedLocale = 'en-US';
  if (resolvedLocale === 'es') resolvedLocale = 'es-ES';
  if (resolvedLocale === 'de') resolvedLocale = 'de-DE';

  try {
    return new Intl.DateTimeFormat(resolvedLocale, {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    }).format(date);
  } catch {
    return date.toDateString();
  }
}

/**
 * Format time (HH:MM AM/PM) safely
 */
export function formatTime24hOr12h(date: Date, is24h: boolean = false): string {
  return new Intl.DateTimeFormat('en-US', {
    hour: 'numeric',
    minute: '2-digit',
    hour12: !is24h,
  }).format(date);
}

/**
 * Converts decimal hours count (0 to 24) to a local Date object.
 * Correctly accounts for absolute timezone offset alignment of target baseDate local day.
 */
function decimalHoursToDate(baseDate: Date, decimalHours: number): Date {
  const result = new Date(baseDate.getFullYear(), baseDate.getMonth(), baseDate.getDate(), 0, 0, 0, 0);
  const msOffset = decimalHours * 3600000;
  result.setTime(result.getTime() + msOffset);
  return result;
}

/**
 * Calculate prayer times for a single date using custom NOAA Meeus equations.
 */
export function calculateDailyPrayers(
  lat: number,
  lng: number,
  date: Date,
  methodKey: CalcMethodKey,
  asrMadhab: AsrMadhab,
  use24h: boolean = false,
  dateFormatOrPattern?: string
): DailyPrayerTimes {
  const year = date.getFullYear();
  const month = date.getMonth() + 1;
  const day = date.getDate();

  // Local Timezone Offset (hours)
  const tzOffset = -date.getTimezoneOffset() / 60;

  // Compute solar params at approximate local noon
  const approxUtchour = 12 - (lng / 15);
  const jdNoon = getJD(year, month, day, approxUtchour);
  const { declination, eqTime } = computeSolarParams(jdNoon);

  // Solar Noon (transit) in UTC hours
  const noonUTC = 12 - (lng / 15) - (eqTime / 60);

  // Method parameters
  const method = METHODS[methodKey] || METHODS.MuslimWorldLeague;

  // Sunrise: Sun is at -0.833°
  const H_sunrise = getHourAngle(lat, declination, -0.833);
  let sunriseUTC: number;
  if (H_sunrise !== null) {
    sunriseUTC = noonUTC - (H_sunrise / 15);
  } else {
    sunriseUTC = noonUTC - 6.0;
  }
  const sunriseLocal = decimalHoursToDate(date, sunriseUTC + tzOffset);

  // Fajr: Sun is at -fajrAngle
  const H_fajr = getHourAngle(lat, declination, -method.fajrAngle);
  let fajrLocal: Date;
  if (H_fajr !== null) {
    const fajrUTC = noonUTC - (H_fajr / 15);
    fajrLocal = decimalHoursToDate(date, fajrUTC + tzOffset);
  } else {
    // High-latitude twilight fallback: 1.5 hours before sunrise
    const fajrUTC = sunriseUTC - 1.5;
    fajrLocal = decimalHoursToDate(date, fajrUTC + tzOffset);
  }

  // Dhuhr: Transit + 1 minute safety buffer
  const dhuhrUTC = noonUTC + (1 / 60);
  const dhuhrLocal = decimalHoursToDate(date, dhuhrUTC + tzOffset);

  // Asr: Sun altitude defined by Shafi'i (1x) or Hanafi (2x) shadow
  const zDiff = Math.abs(lat - declination);
  const sFactor = asrMadhab === 'hanafi' ? 2 : 1;
  const cotAsr = sFactor + Math.tan(d2r(zDiff));
  const asrAlt = r2d(Math.atan(1 / cotAsr));
  const H_asr = getHourAngle(lat, declination, asrAlt);
  let asrLocal: Date;
  if (H_asr !== null) {
    const asrUTC = noonUTC + (H_asr / 15);
    asrLocal = decimalHoursToDate(date, asrUTC + tzOffset);
  } else {
    asrLocal = decimalHoursToDate(date, dhuhrUTC + tzOffset + 3.0);
  }

  // Maghrib: Sunset + 1 minute buffer
  let maghribLocal: Date;
  const H_sunset = getHourAngle(lat, declination, -0.833);
  if (H_sunset !== null) {
    const sunsetUTC = noonUTC + (H_sunset / 15);
    maghribLocal = decimalHoursToDate(date, sunsetUTC + tzOffset + (1 / 60));
  } else {
    maghribLocal = decimalHoursToDate(date, dhuhrLocalHours(noonUTC, tzOffset) + 6.0);
  }

  // Isha: Sun is at -ishaAngle or is fixed interval from Maghrib
  let ishaLocal: Date;
  if (method.ishaInterval !== undefined) {
    ishaLocal = new Date(maghribLocal.getTime() + method.ishaInterval * 60000);
  } else {
    const ishaAngle = method.ishaAngle || 17;
    const H_isha = getHourAngle(lat, declination, -ishaAngle);
    if (H_isha !== null) {
      const ishaUTC = noonUTC + (H_isha / 15);
      ishaLocal = decimalHoursToDate(date, ishaUTC + tzOffset);
    } else {
      // High-latitude twilight fallback: 1.5 hours (90 minutes) after Maghrib
      ishaLocal = new Date(maghribLocal.getTime() + 90 * 60000);
    }
  }

  // Organizing into formatted array
  const prayersList: PrayerTimeItem[] = [
    { id: 'fajr', name: 'Fajr', time: fajrLocal, formattedTime: formatTime24hOr12h(fajrLocal, use24h), icon: '🌅' },
    { id: 'sunrise', name: 'Sunrise', time: sunriseLocal, formattedTime: formatTime24hOr12h(sunriseLocal, use24h), icon: '☀️' },
    { id: 'dhuhr', name: 'Dhuhr', time: dhuhrLocal, formattedTime: formatTime24hOr12h(dhuhrLocal, use24h), icon: '🕌' },
    { id: 'asr', name: 'Asr', time: asrLocal, formattedTime: formatTime24hOr12h(asrLocal, use24h), icon: '⏳' },
    { id: 'maghrib', name: 'Maghrib', time: maghribLocal, formattedTime: formatTime24hOr12h(maghribLocal, use24h), icon: '🌇' },
    { id: 'isha', name: 'Isha', time: ishaLocal, formattedTime: formatTime24hOr12h(ishaLocal, use24h), icon: '🌌' },
  ];

  // Map to YYYY-MM-DD
  const yyyy = date.getFullYear();
  const mm = String(date.getMonth() + 1).padStart(2, '0');
  const dd = String(date.getDate()).padStart(2, '0');
  const dateStr = `${yyyy}-${mm}-${dd}`;

  return {
    date: dateStr,
    dateLabel: formatDateLabel(date, dateFormatOrPattern),
    prayers: prayersList,
    hijriDate: getHijriDate(date, dateFormatOrPattern),
    moonPhase: calculateMoonPhase(date),
  };
}

function dhuhrLocalHours(noonUTC: number, tzOffset: number): number {
  return noonUTC + tzOffset + (1 / 60);
}

/**
 * Calculates Great Circle Bearing (0 to 360 degrees) to Mecca
 */
export function calculateQibla(lat: number, lng: number): { bearing: number; distanceKm: number; direction: string } {
  const latRad = (lat * Math.PI) / 180;
  const lngRad = (lng * Math.PI) / 180;
  const meccaLatRad = (MECCA_LAT * Math.PI) / 180;
  const meccaLngRad = (MECCA_LNG * Math.PI) / 180;

  const dLng = meccaLngRad - lngRad;

  const y = Math.sin(dLng);
  const x = Math.cos(latRad) * Math.tan(meccaLatRad) - Math.sin(latRad) * Math.cos(dLng);
  let bearing = (Math.atan2(y, x) * 180) / Math.PI;
  bearing = (bearing + 360) % 360;

  const dLat = meccaLatRad - latRad;
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(latRad) * Math.cos(meccaLatRad) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  const R = 6371;
  const distanceKm = R * c;

  const directions = ['N', 'NNE', 'NE', 'ENE', 'E', 'ESE', 'SE', 'SSE', 'S', 'SSW', 'SW', 'WSW', 'W', 'WNW', 'NW', 'NNW'];
  const index = Math.round(bearing / 22.5) % 16;
  const direction = directions[index];

  return {
    bearing: parseFloat(bearing.toFixed(1)),
    distanceKm: parseFloat(distanceKm.toFixed(0)),
    direction,
  };
}

/**
 * Find the next upcoming obligatory prayer and the countdown in seconds
 */
export function getNextUpcomingPrayer(
  lat: number,
  lng: number,
  methodKey: CalcMethodKey,
  asrMadhab: AsrMadhab,
  now: Date
): { id: string; name: string; time: Date; icon: string; countdownSeconds: number } {
  const today = calculateDailyPrayers(lat, lng, now, methodKey, asrMadhab);
  
  const prayerTargets = today.prayers.filter(p => p.id !== 'sunrise');
  const next = prayerTargets.find(p => p.time > now);
  
  if (!next) {
    const tomorrow = new Date(now);
    tomorrow.setDate(now.getDate() + 1);
    const tomorrowPrayers = calculateDailyPrayers(lat, lng, tomorrow, methodKey, asrMadhab);
    const fajr = tomorrowPrayers.prayers.find(p => p.id === 'fajr')!;
    
    return {
      id: 'fajr',
      name: 'Fajr (Tomorrow)',
      time: fajr.time,
      icon: fajr.icon,
      countdownSeconds: Math.max(0, Math.floor((fajr.time.getTime() - now.getTime()) / 1000))
    };
  }
  
  return {
    id: next.id,
    name: next.name,
    time: next.time,
    icon: next.icon,
    countdownSeconds: Math.max(0, Math.floor((next.time.getTime() - now.getTime()) / 1000))
  };
}

/**
 * Format total seconds to hh:mm:ss countdown string
 */
export function formatCountdown(totalSeconds: number): string {
  const h = Math.floor(totalSeconds / 3600);
  const m = Math.floor((totalSeconds % 3600) / 60);
  const s = totalSeconds % 60;
  
  const hStr = h > 0 ? `${h}h ` : '';
  const mStr = m > 0 ? `${m}m ` : '';
  const sStr = `${s}s`;
  
  return `${hStr}${mStr}${sStr}`;
}

/**
 * Determines which prayer is currently "active" in terms of valid obligatory prayer windows.
 * In Islamic jurisprudence:
 * - Fajr window: from Fajr until Sunrise (Shuruq).
 * - Between Sunrise and Dhuhr: No obligatory prayer is active (returns null).
 * - Dhuhr window: from Dhuhr until Asr.
 * - Asr window: from Asr until Maghrib.
 * - Maghrib window: from Maghrib until Isha.
 * - Isha window: from Isha tonight onwards, or overnight before today's Fajr.
 *
 * Explicitly ensures 'sunrise' is never returned and between Sunrise and Dhuhr, null is returned.
 */
export function getActivePrayerId(
  prayers: PrayerTimeItem[],
  now: Date
): string | null {
  const fajr = prayers.find((p) => p.id === 'fajr')?.time;
  const sunrise = prayers.find((p) => p.id === 'sunrise')?.time;
  const dhuhr = prayers.find((p) => p.id === 'dhuhr')?.time;
  const asr = prayers.find((p) => p.id === 'asr')?.time;
  const maghrib = prayers.find((p) => p.id === 'maghrib')?.time;
  const isha = prayers.find((p) => p.id === 'isha')?.time;

  if (!fajr || !sunrise || !dhuhr || !asr || !maghrib || !isha) {
    return null;
  }

  const nowMs = now.getTime();
  const fajrMs = fajr.getTime();
  const sunriseMs = sunrise.getTime();
  const dhuhrMs = dhuhr.getTime();
  const asrMs = asr.getTime();
  const maghribMs = maghrib.getTime();
  const ishaMs = isha.getTime();

  // 1. Fajr window: [Fajr, Sunrise)
  if (nowMs >= fajrMs && nowMs < sunriseMs) {
    return 'fajr';
  }

  // 2. Between Sunrise and Dhuhr: [Sunrise, Dhuhr) -> NO prayer is active
  if (nowMs >= sunriseMs && nowMs < dhuhrMs) {
    return null;
  }

  // 3. Dhuhr window: [Dhuhr, Asr)
  if (nowMs >= dhuhrMs && nowMs < asrMs) {
    return 'dhuhr';
  }

  // 4. Asr window: [Asr, Maghrib)
  if (nowMs >= asrMs && nowMs < maghribMs) {
    return 'asr';
  }

  // 5. Maghrib window: [Maghrib, Isha)
  if (nowMs >= maghribMs && nowMs < ishaMs) {
    return 'maghrib';
  }

  // 6. Isha window: [Isha tonight onwards) OR [Midnight up to Fajr today)
  if (nowMs >= ishaMs || nowMs < fajrMs) {
    return 'isha';
  }

  return null;
}

/**
 * Format milliseconds into human-readable duration (e.g. "1h 11m", "45m", "8h")
 */
export function formatDuration(durationMs: number): string {
  const totalMinutes = Math.max(0, Math.round(durationMs / 60000));
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  
  if (hours > 0 && minutes > 0) {
    return `${hours}h ${minutes}m`;
  }
  if (hours > 0) {
    return `${hours}h`;
  }
  return `${minutes}m`;
}

/**
 * Calculates window durations and live progress percentage for all consecutive prayers in the daily schedule.
 * For each prayer i:
 * - Start time = prayers[i].time
 * - End time = prayers[i+1].time (or tomorrow's Fajr for the final prayer Isha)
 * - Duration = End time - Start time
 * - Progress = percentage (0 - 100) of duration elapsed relative to `now`
 */
export function calculatePrayerWindows(
  prayers: PrayerTimeItem[],
  now: Date = new Date()
): Record<string, PrayerWindowInfo> {
  const windows: Record<string, PrayerWindowInfo> = {};
  if (!prayers || prayers.length === 0) return windows;

  const nowMs = now.getTime();

  for (let i = 0; i < prayers.length; i++) {
    const current = prayers[i];
    const startTime = current.time;
    let endTime: Date;

    if (i < prayers.length - 1) {
      endTime = prayers[i + 1].time;
    } else {
      // Last prayer in sequence (Isha) -> ends at tomorrow's Fajr
      const firstPrayer = prayers[0];
      endTime = new Date(firstPrayer.time.getTime() + 24 * 60 * 60 * 1000);
    }

    let startMs = startTime.getTime();
    let endMs = endTime.getTime();
    let durationMs = Math.max(0, endMs - startMs);

    // Special overnight handling for early morning before today's Fajr (e.g. 02:00 AM)
    // when calculating Isha window that started yesterday night
    if (current.id === 'isha' && nowMs < prayers[0].time.getTime()) {
      startMs = startTime.getTime() - 24 * 60 * 60 * 1000;
      endMs = prayers[0].time.getTime();
      durationMs = Math.max(0, endMs - startMs);
    }

    let elapsedMs = 0;
    let remainingMs = durationMs;
    let progressPercent = 0;
    let isCompleted = false;
    let isActive = false;
    let isUpcoming = false;

    if (nowMs >= endMs) {
      isCompleted = true;
      progressPercent = 100;
      elapsedMs = durationMs;
      remainingMs = 0;
    } else if (nowMs < startMs) {
      isUpcoming = true;
      progressPercent = 0;
      elapsedMs = 0;
      remainingMs = durationMs;
    } else {
      // Currently inside this active interval [startMs, endMs)
      isActive = true;
      elapsedMs = Math.max(0, nowMs - startMs);
      remainingMs = Math.max(0, endMs - nowMs);
      progressPercent = durationMs > 0 ? Math.min(100, Math.max(0, (elapsedMs / durationMs) * 100)) : 0;
    }

    windows[current.id] = {
      id: current.id,
      name: current.name,
      startTime: new Date(startMs),
      endTime: new Date(endMs),
      durationMs,
      formattedDuration: formatDuration(durationMs),
      progressPercent: Math.round(progressPercent * 10) / 10,
      isCompleted,
      isActive,
      isUpcoming,
      elapsedMs,
      remainingMs,
      formattedElapsed: formatDuration(elapsedMs),
      formattedRemaining: formatDuration(remainingMs),
    };
  }

  return windows;
}

/**
 * Average synodic month (mean lunar cycle in days)
 */
export const SYNODIC_MONTH = 29.530588853;

/**
 * Known reference New Moon epoch: January 6, 2000 at 18:14 UTC (JD 2451550.26)
 */
export const KNOWN_NEW_MOON_JD = 2451550.26;

/**
 * Calculates high-precision astronomical moon phase parameters for a given date.
 * Returns lunar phase cycle (0.0 - 1.0), age in days, illuminated percentage,
 * 8 standard astronomical phases, and Islamic lunar cycle significance (e.g. Ayyam al-Bid, Hilal).
 */
export function calculateMoonPhase(date: Date): MoonPhaseInfo {
  const year = date.getFullYear();
  const month = date.getMonth() + 1;
  const day = date.getDate();
  const utcHours = date.getUTCHours() + date.getUTCMinutes() / 60 + date.getUTCSeconds() / 3600;

  const jd = getJD(year, month, day, utcHours);
  const daysSinceNewMoon = jd - KNOWN_NEW_MOON_JD;
  let phase = (daysSinceNewMoon / SYNODIC_MONTH) % 1;
  if (phase < 0) phase += 1;

  const ageInDays = phase * SYNODIC_MONTH;
  // Fractional illumination: (1 - cos(2 * pi * phase)) / 2
  const illumination = Math.round(((1 - Math.cos(2 * Math.PI * phase)) / 2) * 1000) / 10;
  const isWaxing = phase < 0.5;

  let phaseKey: MoonPhaseKey;
  let phaseName: string;
  let arabicName: string;
  let icon: string;

  // 8 standard astronomical lunar phases
  if (phase < 0.033 || phase >= 0.967) {
    phaseKey = 'new_moon';
    phaseName = 'New Moon';
    arabicName = 'المحاق (Al-Muhāq)';
    icon = '🌑';
  } else if (phase < 0.217) {
    phaseKey = 'waxing_crescent';
    phaseName = 'Waxing Crescent';
    arabicName = 'الهلال (Al-Hilāl)';
    icon = '🌒';
  } else if (phase < 0.283) {
    phaseKey = 'first_quarter';
    phaseName = 'First Quarter';
    arabicName = 'التربيع الأول (At-Tarbīʻ al-Awwal)';
    icon = '🌓';
  } else if (phase < 0.467) {
    phaseKey = 'waxing_gibbous';
    phaseName = 'Waxing Gibbous';
    arabicName = 'الأحدب المتزايد (Al-Aḥdab al-Mutazāyid)';
    icon = '🌔';
  } else if (phase < 0.533) {
    phaseKey = 'full_moon';
    phaseName = 'Full Moon';
    arabicName = 'البدر (Al-Badr)';
    icon = '🌕';
  } else if (phase < 0.717) {
    phaseKey = 'waning_gibbous';
    phaseName = 'Waning Gibbous';
    arabicName = 'الأحدب المتناقص (Al-Aḥdab al-Mutanāqiṣ)';
    icon = '🌖';
  } else if (phase < 0.783) {
    phaseKey = 'last_quarter';
    phaseName = 'Last Quarter';
    arabicName = 'التربيع الثاني (At-Tarbīʻ ath-Thānī)';
    icon = '🌗';
  } else {
    phaseKey = 'waning_crescent';
    phaseName = 'Waning Crescent';
    arabicName = 'العرجون / المحاق (Al-ʻUrjūn al-Qadīm)';
    icon = '🌘';
  }

  // Check for Islamic White Days (Ayyam al-Bid: approx 13, 14, 15 of lunar cycle)
  const isWhiteDay = ageInDays >= 12.5 && ageInDays <= 15.5;

  let islamicSignificance: string | undefined;
  if (isWhiteDay) {
    islamicSignificance = 'Ayyām al-Bīḍ (White Days - Sunnah Fasting)';
  } else if (phaseKey === 'new_moon' || (phaseKey === 'waxing_crescent' && ageInDays <= 2.5)) {
    islamicSignificance = 'Hilāl (New Lunar Month Sighting)';
  } else if (phaseKey === 'waning_crescent' && ageInDays >= 27.5) {
    islamicSignificance = 'Al-ʻUrjūn (End of Lunar Month)';
  }

  return {
    phase: Math.round(phase * 1000) / 1000,
    ageInDays: Math.round(ageInDays * 10) / 10,
    illumination,
    phaseKey,
    phaseName,
    arabicName,
    icon,
    isWaxing,
    isWhiteDay,
    islamicSignificance,
  };
}

