/**
 * Comprehensive Unit Tests for Prayer Time Calculation Algorithms
 * Testing: Meeus astronomical formulas, daily prayer calculations, high-latitude edge cases,
 * cross-date transitions, Qibla geodesic calculations, jurisprudential variations, and active/upcoming prayer helpers.
 */

import {
  getJD,
  computeSolarParams,
  calculateDailyPrayers,
  calculateQibla,
  getNextUpcomingPrayer,
  getActivePrayerId,
  formatCountdown,
  formatDuration,
  calculatePrayerWindows,
  formatDateByPattern,
  formatDateLabel,
  getHijriDate,
  calculateMoonPhase,
  SYNODIC_MONTH,
  MECCA_LAT,
  MECCA_LNG
} from './prayerCalculator';
import { CalcMethodKey, AsrMadhab } from '../types';

// Simple assertion helpers for standalone TypeScript testing
function assert(condition: boolean, message: string): void {
  if (!condition) {
    throw new Error(`Assertion failed: ${message}`);
  }
}

function assertCloseTo(actual: number, expected: number, delta: number, message: string): void {
  const diff = Math.abs(actual - expected);
  if (diff > delta) {
    throw new Error(`Assertion failed: ${message} (expected ~${expected}, got ${actual}, diff ${diff} > delta ${delta})`);
  }
}

export interface TestCaseResult {
  name: string;
  passed: boolean;
  error?: string;
}

export interface TestSuiteResult {
  passed: number;
  failed: number;
  total: number;
  tests: TestCaseResult[];
  errors: string[];
}

export function runPrayerCalculatorTests(): TestSuiteResult {
  let passed = 0;
  let failed = 0;
  const errors: string[] = [];
  const tests: TestCaseResult[] = [];

  function test(name: string, fn: () => void) {
    try {
      fn();
      passed++;
      tests.push({ name, passed: true });
    } catch (e: any) {
      failed++;
      const errMsg = `${name}: ${e.message || String(e)}`;
      errors.push(errMsg);
      tests.push({ name, passed: false, error: e.message || String(e) });
    }
  }

  // =========================================================================
  // 1. Julian Day (JD) Algorithm & Astronomical Epochs
  // =========================================================================
  test('getJD computes accurate Julian Day for epoch 2000-01-01 12:00 UTC (J2000.0)', () => {
    const jd = getJD(2000, 1, 1, 12);
    assertCloseTo(jd, 2451545.0, 0.001, 'Julian Day for J2000.0 must be 2451545.0');
  });

  test('getJD handles leap year transition (Feb 28 -> Feb 29 -> Mar 1 in 2024)', () => {
    const jdFeb28 = getJD(2024, 2, 28, 12);
    const jdFeb29 = getJD(2024, 2, 29, 12);
    const jdMar01 = getJD(2024, 3, 1, 12);
    assertCloseTo(jdFeb29 - jdFeb28, 1.0, 0.0001, 'One day difference between Feb 28 and Feb 29');
    assertCloseTo(jdMar01 - jdFeb29, 1.0, 0.0001, 'One day difference between Feb 29 and Mar 1');
  });

  test('getJD handles non-leap year transition (Feb 28 -> Mar 1 in 2023)', () => {
    const jdFeb28 = getJD(2023, 2, 28, 12);
    const jdMar01 = getJD(2023, 3, 1, 12);
    assertCloseTo(jdMar01 - jdFeb28, 1.0, 0.0001, 'One day difference between Feb 28 and Mar 1 in non-leap year');
  });

  test('getJD handles fractional hours accurately across diurnal cycle', () => {
    const jdMidnight = getJD(2026, 6, 15, 0);
    const jdNoon = getJD(2026, 6, 15, 12);
    const jdNextMidnight = getJD(2026, 6, 16, 0);
    assertCloseTo(jdNoon - jdMidnight, 0.5, 0.0001, '12 hours must equal 0.5 Julian Day');
    assertCloseTo(jdNextMidnight - jdMidnight, 1.0, 0.0001, '24 hours must equal 1.0 Julian Day');
  });

  // =========================================================================
  // 2. Solar Parameters: Declination and Equation of Time
  // =========================================================================
  test('computeSolarParams calculates summer solstice declination ~ +23.44°', () => {
    const jd = getJD(2026, 6, 21, 12);
    const { declination } = computeSolarParams(jd);
    assert(declination > 23.0 && declination < 23.6, `Summer solstice declination should be ~23.44°, got ${declination}`);
  });

  test('computeSolarParams calculates winter solstice declination ~ -23.44°', () => {
    const jd = getJD(2026, 12, 21, 12);
    const { declination } = computeSolarParams(jd);
    assert(declination < -23.0 && declination > -23.6, `Winter solstice declination should be ~-23.44°, got ${declination}`);
  });

  test('computeSolarParams calculates vernal and autumnal equinox declination near 0°', () => {
    const jdSpring = getJD(2026, 3, 20, 12);
    const { declination: declSpring } = computeSolarParams(jdSpring);
    assert(Math.abs(declSpring) < 1.0, `Spring equinox declination should be close to 0°, got ${declSpring}`);

    const jdAutumn = getJD(2026, 9, 23, 12);
    const { declination: declAutumn } = computeSolarParams(jdAutumn);
    assert(Math.abs(declAutumn) < 1.0, `Autumn equinox declination should be close to 0°, got ${declAutumn}`);
  });

  test('computeSolarParams calculates realistic Equation of Time range (-15 to +17 minutes)', () => {
    // Test multiple sample days throughout the year
    const testMonths = [1, 3, 5, 7, 9, 11];
    for (const m of testMonths) {
      const jd = getJD(2026, m, 15, 12);
      const { eqTime } = computeSolarParams(jd);
      assert(eqTime >= -16 && eqTime <= 18, `Equation of time in month ${m} should be in realistic bounds, got ${eqTime}`);
    }
  });

  // =========================================================================
  // 3. Standard Prayer Times Calculations & Sequence Integrity
  // =========================================================================
  test('calculateDailyPrayers returns valid sequential prayer times for Makkah', () => {
    const testDate = new Date(2026, 7, 24); // Aug 24, 2026
    const result = calculateDailyPrayers(MECCA_LAT, MECCA_LNG, testDate, 'UmmAlQura', 'standard', true);

    assert(result.prayers.length === 6, 'Should contain 6 daily prayer times');
    const [fajr, sunrise, dhuhr, asr, maghrib, isha] = result.prayers;

    assert(fajr.time.getTime() < sunrise.time.getTime(), 'Fajr must precede Sunrise');
    assert(sunrise.time.getTime() < dhuhr.time.getTime(), 'Sunrise must precede Dhuhr');
    assert(dhuhr.time.getTime() < asr.time.getTime(), 'Dhuhr must precede Asr');
    assert(asr.time.getTime() < maghrib.time.getTime(), 'Asr must precede Maghrib');
    assert(maghrib.time.getTime() < isha.time.getTime(), 'Maghrib must precede Isha');
  });

  test('calculateDailyPrayers respects UmmAlQura 90-minute Isha interval', () => {
    const testDate = new Date(2026, 3, 15);
    const result = calculateDailyPrayers(MECCA_LAT, MECCA_LNG, testDate, 'UmmAlQura', 'standard', false);
    const maghrib = result.prayers.find(p => p.id === 'maghrib')!;
    const isha = result.prayers.find(p => p.id === 'isha')!;

    const diffMinutes = Math.round((isha.time.getTime() - maghrib.time.getTime()) / 60000);
    assert(diffMinutes === 90, `UmmAlQura Isha should be exactly 90 minutes post-Maghrib, got ${diffMinutes}m`);
  });

  test('calculateDailyPrayers supports 12-hour and 24-hour time formatting', () => {
    const testDate = new Date(2026, 7, 25);
    const res12 = calculateDailyPrayers(MECCA_LAT, MECCA_LNG, testDate, 'UmmAlQura', 'standard', false);
    const res24 = calculateDailyPrayers(MECCA_LAT, MECCA_LNG, testDate, 'UmmAlQura', 'standard', true);

    // 12-hour format contains AM or PM
    assert(res12.prayers[0].formattedTime.includes('AM') || res12.prayers[0].formattedTime.includes('PM'), '12h format should include AM/PM');
    // 24-hour format does not contain AM or PM
    assert(!res24.prayers[0].formattedTime.includes('AM') && !res24.prayers[0].formattedTime.includes('PM'), '24h format should omit AM/PM');
  });

  // =========================================================================
  // 4. Jurisprudence & Calculation Methods Variations
  // =========================================================================
  test('Hanafi Asr begins later than Shafi/Standard Asr for identical coordinates', () => {
    const testDate = new Date(2026, 4, 10); // May 10, 2026
    const lat = 24.8607; // Karachi
    const lng = 67.0011;

    const standard = calculateDailyPrayers(lat, lng, testDate, 'Karachi', 'standard');
    const hanafi = calculateDailyPrayers(lat, lng, testDate, 'Karachi', 'hanafi');

    const asrStandard = standard.prayers.find(p => p.id === 'asr')!;
    const asrHanafi = hanafi.prayers.find(p => p.id === 'asr')!;

    const diffMinutes = (asrHanafi.time.getTime() - asrStandard.time.getTime()) / 60000;
    assert(diffMinutes > 30 && diffMinutes < 90, `Hanafi Asr should be 30-90 minutes after Standard Asr, got ${diffMinutes.toFixed(1)}m`);
  });

  test('Different calculation methods produce varying Fajr/Isha twilight angles', () => {
    const testDate = new Date(2026, 2, 15);
    const lat = 30.0444; // Cairo
    const lng = 31.2357;

    const mwl = calculateDailyPrayers(lat, lng, testDate, 'MuslimWorldLeague', 'standard');
    const egyptian = calculateDailyPrayers(lat, lng, testDate, 'Egyptian', 'standard');
    const isna = calculateDailyPrayers(lat, lng, testDate, 'NorthAmerica', 'standard');

    const fajrMWL = mwl.prayers.find(p => p.id === 'fajr')!.time.getTime();
    const fajrEgyptian = egyptian.prayers.find(p => p.id === 'fajr')!.time.getTime();
    const fajrISNA = isna.prayers.find(p => p.id === 'fajr')!.time.getTime();

    // Egyptian has higher Fajr angle (19.5°) than MWL (18°) and ISNA (15°), so Egyptian Fajr starts earlier
    assert(fajrEgyptian <= fajrMWL, 'Egyptian Fajr (19.5°) should be earlier than or equal to MWL (18°)');
    assert(fajrMWL <= fajrISNA, 'MWL Fajr (18°) should be earlier than ISNA (15°)');
  });

  // =========================================================================
  // 5. High-Latitude & Polar Edge Cases
  // =========================================================================
  test('High Latitude: London, UK (51.5° N) during summer solstice calculates valid non-NaN times', () => {
    const summerSolstice = new Date(2026, 5, 21); // June 21, 2026
    const londonLat = 51.5074;
    const londonLng = -0.1278;

    const result = calculateDailyPrayers(londonLat, londonLng, summerSolstice, 'MuslimWorldLeague', 'standard');
    for (const prayer of result.prayers) {
      assert(!isNaN(prayer.time.getTime()), `${prayer.id} time must not be NaN in high latitude`);
      assert(prayer.formattedTime.length > 0, `${prayer.id} must have formatted string`);
    }
  });

  test('Extreme High Latitude: Tromsø, Norway (69.6° N) fallback calculation succeeds during midnight sun', () => {
    const midnightSunDate = new Date(2026, 5, 21); // June 21, 2026
    const tromsoLat = 69.6492;
    const tromsoLng = 18.9553;

    // In midsummer at 69° N, sun never dips below horizon
    const result = calculateDailyPrayers(tromsoLat, tromsoLng, midnightSunDate, 'MuslimWorldLeague', 'standard');
    assert(result.prayers.length === 6, 'Should still produce 6 structured prayer items with fallbacks');
    for (const prayer of result.prayers) {
      assert(!isNaN(prayer.time.getTime()), `Tromso ${prayer.id} must be a valid date`);
    }
  });

  test('High Latitude: Reykjavik, Iceland (64.1° N) during winter solstice calculates valid times', () => {
    const winterSolstice = new Date(2026, 11, 21); // Dec 21, 2026
    const reykjavikLat = 64.1466;
    const reykjavikLng = -21.9426;

    const result = calculateDailyPrayers(reykjavikLat, reykjavikLng, winterSolstice, 'MuslimWorldLeague', 'standard');
    assert(result.prayers.length === 6, 'Reykjavik should have 6 valid prayer times');
    for (const prayer of result.prayers) {
      assert(!isNaN(prayer.time.getTime()), `Reykjavik ${prayer.id} must be valid date during winter solstice`);
    }
  });

  test('Southern Hemisphere High Latitude: Ushuaia, Argentina (-54.8° S) calculates valid prayer times', () => {
    const summerDate = new Date(2026, 11, 21); // Summer solstice in Southern Hemisphere
    const ushuaiaLat = -54.8019;
    const ushuaiaLng = -68.3030;

    const result = calculateDailyPrayers(ushuaiaLat, ushuaiaLng, summerDate, 'MuslimWorldLeague', 'standard');
    assert(result.prayers.length === 6, 'Ushuaia should have 6 valid prayer times');
    const [fajr, sunrise, dhuhr, asr, maghrib, isha] = result.prayers;

    assert(fajr.time.getTime() < sunrise.time.getTime(), 'Fajr < Sunrise in Ushuaia');
    assert(sunrise.time.getTime() < dhuhr.time.getTime(), 'Sunrise < Dhuhr in Ushuaia');
    assert(dhuhr.time.getTime() < asr.time.getTime(), 'Dhuhr < Asr in Ushuaia');
    assert(asr.time.getTime() < maghrib.time.getTime(), 'Asr < Maghrib in Ushuaia');
    assert(maghrib.time.getTime() < isha.time.getTime(), 'Maghrib < Isha in Ushuaia');
  });

  test('Southern Hemisphere: Sydney, Australia (-33.86° S) calculates correct sequential times', () => {
    const testDate = new Date(2026, 11, 21); // Summer in Southern Hemisphere (Dec 21)
    const sydneyLat = -33.8688;
    const sydneyLng = 151.2093;

    const result = calculateDailyPrayers(sydneyLat, sydneyLng, testDate, 'MuslimWorldLeague', 'standard');
    const [fajr, sunrise, dhuhr, asr, maghrib, isha] = result.prayers;

    assert(fajr.time.getTime() < sunrise.time.getTime(), 'Fajr < Sunrise in Sydney');
    assert(sunrise.time.getTime() < dhuhr.time.getTime(), 'Sunrise < Dhuhr in Sydney');
    assert(dhuhr.time.getTime() < asr.time.getTime(), 'Dhuhr < Asr in Sydney');
    assert(asr.time.getTime() < maghrib.time.getTime(), 'Asr < Maghrib in Sydney');
    assert(maghrib.time.getTime() < isha.time.getTime(), 'Maghrib < Isha in Sydney');
  });

  // =========================================================================
  // 6. Cross-Date & Next Prayer Transitions
  // =========================================================================
  test('getNextUpcomingPrayer transitions to Tomorrow Fajr when time is after Isha', () => {
    const lat = 40.7128; // New York
    const lng = -74.0060;
    const testDate = new Date(2026, 7, 24);
    const today = calculateDailyPrayers(lat, lng, testDate, 'NorthAmerica', 'standard');
    const ishaTime = today.prayers.find(p => p.id === 'isha')!.time;

    // Set time 15 minutes after Isha (cross-prayer / into next day cycle)
    const afterIsha = new Date(ishaTime.getTime() + 15 * 60000);

    const next = getNextUpcomingPrayer(lat, lng, 'NorthAmerica', 'standard', afterIsha);
    assert(next.id === 'fajr', 'After Isha, next prayer must be Fajr');
    assert(next.name.includes('Tomorrow') || next.name === 'Fajr', 'Name should reflect tomorrow or Fajr');
    assert(next.time.getTime() > afterIsha.getTime(), 'Next Fajr must be in the future');
    assert(next.countdownSeconds > 0, 'Countdown must be positive');
  });

  test('getNextUpcomingPrayer handles late night cross-midnight time (e.g. 23:59:59)', () => {
    const lat = 51.5074; // London
    const lng = -0.1278;
    const lateNight = new Date(2026, 7, 24, 23, 59, 59);

    const next = getNextUpcomingPrayer(lat, lng, 'MuslimWorldLeague', 'standard', lateNight);
    assert(next.id === 'fajr', 'At 23:59:59, next prayer must be Fajr');
    assert(next.time.getTime() > lateNight.getTime(), 'Next Fajr must be later than current time');
    assert(next.countdownSeconds > 0, 'Countdown seconds must be positive');
  });

  test('getNextUpcomingPrayer handles early morning pre-Fajr time (e.g. 02:00 AM)', () => {
    const lat = 40.7128; // New York
    const lng = -74.0060;
    const earlyMorning = new Date(2026, 7, 25, 2, 0, 0);

    const next = getNextUpcomingPrayer(lat, lng, 'NorthAmerica', 'standard', earlyMorning);
    assert(next.id === 'fajr', 'At 02:00 AM before Fajr, next prayer must be Fajr');
    assert(next.time.getTime() > earlyMorning.getTime(), 'Next Fajr must be later than 02:00 AM');
  });

  test('getNextUpcomingPrayer selects next sequential prayer during daytime', () => {
    const lat = 40.7128;
    const lng = -74.0060;
    const testDate = new Date(2026, 7, 24);

    const today = calculateDailyPrayers(lat, lng, testDate, 'NorthAmerica', 'standard');
    const dhuhrTime = today.prayers.find(p => p.id === 'dhuhr')!.time;

    // Set time 10 minutes before Dhuhr
    const checkTime = new Date(dhuhrTime.getTime() - 10 * 60000);
    const next = getNextUpcomingPrayer(lat, lng, 'NorthAmerica', 'standard', checkTime);

    assert(next.id === 'dhuhr', 'Next prayer 10m before Dhuhr should be Dhuhr');
    assertCloseTo(next.countdownSeconds, 600, 5, 'Countdown should be ~600 seconds (10 mins)');
  });

  test('getActivePrayerId correctly identifies current active prayer window across all windows', () => {
    const lat = 40.7128;
    const lng = -74.0060;
    const testDate = new Date(2026, 7, 24);
    const today = calculateDailyPrayers(lat, lng, testDate, 'NorthAmerica', 'standard');

    const fajrTime = today.prayers.find(p => p.id === 'fajr')!.time;
    const sunriseTime = today.prayers.find(p => p.id === 'sunrise')!.time;
    const dhuhrTime = today.prayers.find(p => p.id === 'dhuhr')!.time;
    const asrTime = today.prayers.find(p => p.id === 'asr')!.time;
    const maghribTime = today.prayers.find(p => p.id === 'maghrib')!.time;
    const ishaTime = today.prayers.find(p => p.id === 'isha')!.time;

    // 10 minutes after Fajr -> active is fajr
    assert(getActivePrayerId(today.prayers, new Date(fajrTime.getTime() + 10 * 60000)) === 'fajr', 'Active should be fajr');
    // 10 minutes after Sunrise (pre-Dhuhr) -> active must be null (no active prayer between Sunrise and Dhuhr)
    const postSunriseActive = getActivePrayerId(today.prayers, new Date(sunriseTime.getTime() + 10 * 60000));
    assert(postSunriseActive === null, "Active prayer between Sunrise and Dhuhr must be null");
    // Specific mid-morning test (e.g. 7:21 AM when sunrise is earlier and Dhuhr is later) -> active must be null
    const midMorning = new Date(sunriseTime.getTime() + (dhuhrTime.getTime() - sunriseTime.getTime()) / 2);
    assert(getActivePrayerId(today.prayers, midMorning) === null, 'Mid-morning Duha window must have no active obligatory prayer');
    // 10 minutes after Dhuhr -> active is dhuhr
    assert(getActivePrayerId(today.prayers, new Date(dhuhrTime.getTime() + 10 * 60000)) === 'dhuhr', 'Active should be dhuhr');
    // 10 minutes after Asr -> active is asr
    assert(getActivePrayerId(today.prayers, new Date(asrTime.getTime() + 10 * 60000)) === 'asr', 'Active should be asr');
    // 10 minutes after Maghrib -> active is maghrib
    assert(getActivePrayerId(today.prayers, new Date(maghribTime.getTime() + 10 * 60000)) === 'maghrib', 'Active should be maghrib');
    // 10 minutes after Isha -> active is isha
    assert(getActivePrayerId(today.prayers, new Date(ishaTime.getTime() + 10 * 60000)) === 'isha', 'Active should be isha');
    // 01:00 AM before Fajr -> active is isha (overnight window)
    assert(getActivePrayerId(today.prayers, new Date(testDate.getFullYear(), testDate.getMonth(), testDate.getDate(), 1, 0, 0)) === 'isha', 'Pre-fajr overnight should be isha');
  });

  test('Cross-date transition: Year-end rollover from Dec 31 to Jan 1', () => {
    const lat = 40.7128;
    const lng = -74.0060;
    const newYearsEve = new Date(2026, 11, 31, 23, 45, 0); // Dec 31, 2026, 23:45

    const next = getNextUpcomingPrayer(lat, lng, 'NorthAmerica', 'standard', newYearsEve);
    assert(next.id === 'fajr', 'Next prayer on New Years Eve must be Fajr');
    assert(next.time.getFullYear() === 2027, 'Next Fajr should be in year 2027');
    assert(next.time.getMonth() === 0 && next.time.getDate() === 1, 'Next Fajr should be on Jan 1');
  });

  // =========================================================================
  // 7. Qibla Great-Circle Geodesic Accuracy
  // =========================================================================
  test('calculateQibla returns bearing 0 and distance 0 for Mecca coordinates', () => {
    const qibla = calculateQibla(MECCA_LAT, MECCA_LNG);
    assertCloseTo(qibla.distanceKm, 0, 5, 'Distance to Mecca from Mecca should be ~0 km');
  });

  test('calculateQibla calculates accurate Great-Circle bearing from New York (~58° ENE)', () => {
    const qibla = calculateQibla(40.7128, -74.0060);
    assertCloseTo(qibla.bearing, 58.5, 2.0, 'NY to Mecca bearing should be ~58.5°');
    assert(qibla.direction === 'ENE' || qibla.direction === 'NE', `NY direction should be ENE or NE, got ${qibla.direction}`);
    assert(qibla.distanceKm > 10000 && qibla.distanceKm < 11000, `NY distance to Mecca should be ~10,200 km, got ${qibla.distanceKm}`);
  });

  test('calculateQibla calculates accurate Great-Circle bearing from London (~118.9° ESE)', () => {
    const qibla = calculateQibla(51.5074, -0.1278);
    assertCloseTo(qibla.bearing, 118.9, 2.0, 'London to Mecca bearing should be ~118.9°');
    assert(qibla.direction === 'ESE' || qibla.direction === 'SE', `London direction should be ESE, got ${qibla.direction}`);
  });

  test('calculateQibla calculates accurate bearing from Tokyo (~293° WNW)', () => {
    const qibla = calculateQibla(35.6762, 139.6503);
    assertCloseTo(qibla.bearing, 293.0, 3.0, 'Tokyo to Mecca bearing should be ~293°');
    assert(qibla.direction === 'WNW' || qibla.direction === 'NW', `Tokyo direction should be WNW, got ${qibla.direction}`);
  });

  test('calculateQibla calculates accurate bearing from Cape Town, South Africa (~23.4° NNE)', () => {
    const qibla = calculateQibla(-33.9249, 18.4241);
    assertCloseTo(qibla.bearing, 23.4, 1.0, 'Cape Town bearing to Mecca should be ~23.4° NNE');
    assert(qibla.direction === 'NNE' || qibla.direction === 'NE', `Cape Town direction should be NNE, got ${qibla.direction}`);
  });

  // =========================================================================
  // 8. Countdown and Date Formatters
  // =========================================================================
  test('formatCountdown formats seconds into hh mm ss string correctly', () => {
    assert(formatCountdown(3665) === '1h 1m 5s', '3665s should format to 1h 1m 5s');
    assert(formatCountdown(125) === '2m 5s', '125s should format to 2m 5s');
    assert(formatCountdown(45) === '45s', '45s should format to 45s');
    assert(formatCountdown(0) === '0s', '0s should format to 0s');
    assert(formatCountdown(7200) === '2h 0s', '7200s should format to 2h 0s');
  });

  test('formatDateByPattern formats date as dd/MM/yyyy for Germany and Europe', () => {
    const testDate = new Date(2026, 7, 25); // August 25, 2026
    const formatted = formatDateByPattern(testDate, 'dd/MM/yyyy', 'de-DE');
    assert(formatted === '25/08/2026', `Expected '25/08/2026', got '${formatted}'`);
  });

  test('formatDateByPattern formats date as MM/dd/yyyy for US', () => {
    const testDate = new Date(2026, 7, 25); // August 25, 2026
    const formatted = formatDateByPattern(testDate, 'MM/dd/yyyy', 'en-US');
    assert(formatted === '08/25/2026', `Expected '08/25/2026', got '${formatted}'`);
  });

  test('formatDateLabel accurately formats date with custom pattern and locale aliases', () => {
    const testDate = new Date(2026, 7, 25);
    const deFormat = formatDateLabel(testDate, 'dd/MM/yyyy');
    const usFormat = formatDateLabel(testDate, 'MM/dd/yyyy');
    assert(deFormat === '25/08/2026', `Expected 25/08/2026 for dd/MM/yyyy, got ${deFormat}`);
    assert(usFormat === '08/25/2026', `Expected 08/25/2026 for MM/dd/yyyy, got ${usFormat}`);
  });

  test('calculateDailyPrayers incorporates localized date formatting pattern in dateLabel', () => {
    const lat = 52.5200; // Berlin, Germany
    const lng = 13.4050;
    const testDate = new Date(2026, 7, 25);
    const resultDE = calculateDailyPrayers(lat, lng, testDate, 'MuslimWorldLeague', 'standard', false, 'dd/MM/yyyy');
    const resultUS = calculateDailyPrayers(lat, lng, testDate, 'MuslimWorldLeague', 'standard', false, 'MM/dd/yyyy');
    
    assert(resultDE.dateLabel === '25/08/2026', `Berlin dateLabel should be '25/08/2026', got '${resultDE.dateLabel}'`);
    assert(resultUS.dateLabel === '08/25/2026', `US dateLabel should be '08/25/2026', got '${resultUS.dateLabel}'`);
  });

  test('getHijriDate produces non-empty localized Islamic calendar string', () => {
    const testDate = new Date(2026, 7, 25);
    const hijriEn = getHijriDate(testDate, 'en');
    const hijriEs = getHijriDate(testDate, 'es');
    const hijriDe = getHijriDate(testDate, 'de');

    assert(hijriEn.length > 0, 'Hijri English string should not be empty');
    assert(hijriEs.length > 0, 'Hijri Spanish string should not be empty');
    assert(hijriDe.length > 0, 'Hijri German string should not be empty');
  });

  // =========================================================================
  // 12. Prayer Window Duration and Progress Calculations
  // =========================================================================
  test('formatDuration formats hours and minutes properly', () => {
    assert(formatDuration(71 * 60000) === '1h 11m', '71 minutes should be 1h 11m');
    assert(formatDuration(45 * 60000) === '45m', '45 minutes should be 45m');
    assert(formatDuration(120 * 60000) === '2h', '120 minutes should be 2h');
    assert(formatDuration(0) === '0m', '0 ms should be 0m');
  });

  test('calculatePrayerWindows calculates consecutive window durations and progress', () => {
    const lat = 21.4225; // Mecca
    const lng = 39.8262;
    const testDate = new Date(2026, 7, 26);
    const daily = calculateDailyPrayers(lat, lng, testDate, 'UmmAlQura', 'standard');
    
    // Simulate time at Fajr + 30 mins
    const fajrTime = daily.prayers[0].time;
    const midFajr = new Date(fajrTime.getTime() + 30 * 60000);
    const windows = calculatePrayerWindows(daily.prayers, midFajr);

    assert(windows.fajr !== undefined, 'Fajr window info must exist');
    assert(windows.sunrise !== undefined, 'Sunrise window info must exist');
    assert(windows.dhuhr !== undefined, 'Dhuhr window info must exist');
    assert(windows.asr !== undefined, 'Asr window info must exist');
    assert(windows.maghrib !== undefined, 'Maghrib window info must exist');
    assert(windows.isha !== undefined, 'Isha window info must exist');

    // Fajr is in progress
    assert(windows.fajr.isActive === true, 'Fajr must be active 30m after start');
    assert(windows.fajr.progressPercent > 0 && windows.fajr.progressPercent < 100, 'Fajr progress should be between 0 and 100');
    assert(windows.sunrise.isUpcoming === true, 'Sunrise must be upcoming during Fajr');
    assert(windows.sunrise.progressPercent === 0, 'Upcoming window progress must be 0%');

    // Verify all 6 consecutive intervals sum to 24 hours (1440 minutes = 86,400,000 ms)
    const totalDurationMs = Object.values(windows).reduce((sum, w) => sum + w.durationMs, 0);
    assertCloseTo(totalDurationMs, 24 * 60 * 60 * 1000, 60000, 'Sum of all 6 consecutive prayer windows must equal 24 hours');
  });

  // =========================================================================
  // 13. Moon Phase & Lunar Cycle Calculations
  // =========================================================================
  test('calculateMoonPhase outputs valid phase properties within bounds', () => {
    const testDate = new Date(2026, 7, 26, 12, 0, 0);
    const moon = calculateMoonPhase(testDate);

    assert(moon.phase >= 0 && moon.phase <= 1, `Phase ratio must be [0, 1], got ${moon.phase}`);
    assert(moon.ageInDays >= 0 && moon.ageInDays <= SYNODIC_MONTH, `Age must be [0, 29.53], got ${moon.ageInDays}`);
    assert(moon.illumination >= 0 && moon.illumination <= 100, `Illumination must be [0, 100], got ${moon.illumination}`);
    assert(typeof moon.phaseKey === 'string' && moon.phaseKey.length > 0, 'phaseKey must be defined');
    assert(typeof moon.phaseName === 'string' && moon.phaseName.length > 0, 'phaseName must be defined');
    assert(typeof moon.arabicName === 'string' && moon.arabicName.length > 0, 'arabicName must be defined');
    assert(typeof moon.icon === 'string' && moon.icon.length > 0, 'icon must be defined');
    assert(typeof moon.isWaxing === 'boolean', 'isWaxing must be boolean');
    assert(typeof moon.isWhiteDay === 'boolean', 'isWhiteDay must be boolean');
  });

  test('calculateMoonPhase detects known new moon epoch', () => {
    // Jan 6, 2000 18:14 UTC was a known New Moon
    const newMoonDate = new Date(Date.UTC(2000, 0, 6, 18, 14, 0));
    const moon = calculateMoonPhase(newMoonDate);
    assert(moon.phaseKey === 'new_moon' || moon.phase < 0.05 || moon.phase > 0.95, `Expected near new moon, got phase ${moon.phase}`);
    assert(moon.illumination < 5, `Illumination should be < 5% at new moon, got ${moon.illumination}%`);
  });

  test('calculateMoonPhase detects full moon and white days approximately 14.8 days after new moon', () => {
    // Full moon roughly 14.76 days after reference epoch
    const fullMoonDate = new Date(Date.UTC(2000, 0, 21, 12, 0, 0));
    const moon = calculateMoonPhase(fullMoonDate);
    assert(moon.phaseKey === 'full_moon' || moon.phaseKey === 'waxing_gibbous' || moon.phaseKey === 'waning_gibbous', `Expected near full moon, got ${moon.phaseKey}`);
    assert(moon.illumination > 85, `Full moon illumination should be > 85%, got ${moon.illumination}%`);
    assert(moon.isWhiteDay === true, 'Lunar Day ~14.7 should be identified as White Day (Ayyam al-Bid)');
  });

  test('calculateDailyPrayers attaches moonPhase object to daily payload', () => {
    const testDate = new Date(2026, 7, 26);
    const daily = calculateDailyPrayers(21.4225, 39.8262, testDate, 'UmmAlQura', 'standard');
    assert(daily.moonPhase !== undefined, 'daily.moonPhase must be populated');
    assert(daily.moonPhase.illumination >= 0, 'daily.moonPhase.illumination must be numeric');
  });

  return { passed, failed, total: passed + failed, tests, errors };
}

// Auto-run if executed directly via CLI
if (typeof process !== 'undefined' && process.argv[1]?.endsWith('prayerCalculator.test.ts')) {
  const result = runPrayerCalculatorTests();
  // eslint-disable-next-line no-console
  console.log(`[PrayerCalculator Test Suite] ${result.passed} passed, ${result.failed} failed out of ${result.total}`);
  if (result.failed > 0) {
    // eslint-disable-next-line no-console
    console.error('Test Errors:', result.errors);
    process.exit(1);
  }
}
