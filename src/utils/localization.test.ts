import enTranslations from '../locales/en.json';
import esTranslations from '../locales/es.json';
import deTranslations from '../locales/de.json';
import { translations, regionalMethodTable, SupportedLanguage } from '../data/translations';

export interface TestCaseResult {
  name: string;
  passed: boolean;
  error?: string;
  details?: Record<string, unknown>;
}

export interface LocalizationTestSuiteResult {
  total: number;
  passed: number;
  failed: number;
  tests: TestCaseResult[];
  errors: string[];
}

/**
 * Localization Test Suite
 * Verifies key parity, non-empty values, placeholder consistency,
 * regional method completeness, and dictionary mapping across en, es, and de.
 */
export function runLocalizationTests(): LocalizationTestSuiteResult {
  const tests: TestCaseResult[] = [];
  const errors: string[] = [];

  function test(name: string, fn: () => void) {
    try {
      fn();
      tests.push({ name, passed: true });
    } catch (err) {
      const errorMsg = err instanceof Error ? err.message : String(err);
      tests.push({ name, passed: false, error: errorMsg });
      errors.push(`[FAILED] ${name}: ${errorMsg}`);
    }
  }

  function assert(condition: boolean, message: string) {
    if (!condition) {
      throw new Error(message);
    }
  }

  const enKeys = Object.keys(enTranslations);
  const esKeys = Object.keys(esTranslations);
  const deKeys = Object.keys(deTranslations);

  // 1. Key count parity
  test('[LOC-01] en.json has a non-empty list of localization keys', () => {
    assert(enKeys.length > 50, `Expected en.json to contain > 50 keys, found ${enKeys.length}`);
  });

  test('[LOC-02] Every key in en.json is present in es.json (Full Spanish coverage)', () => {
    const missingInEs = enKeys.filter(key => !(key in esTranslations));
    assert(
      missingInEs.length === 0,
      `Missing keys in es.json (${missingInEs.length}): ${missingInEs.slice(0, 10).join(', ')}${missingInEs.length > 10 ? '...' : ''}`
    );
  });

  test('[LOC-03] Every key in en.json is present in de.json (Full German coverage)', () => {
    const missingInDe = enKeys.filter(key => !(key in deTranslations));
    assert(
      missingInDe.length === 0,
      `Missing keys in de.json (${missingInDe.length}): ${missingInDe.slice(0, 10).join(', ')}${missingInDe.length > 10 ? '...' : ''}`
    );
  });

  test('[LOC-04] No orphaned keys in es.json that are missing in en.json', () => {
    const extraInEs = esKeys.filter(key => !(key in enTranslations));
    assert(
      extraInEs.length === 0,
      `Extra/orphaned keys in es.json (${extraInEs.length}): ${extraInEs.join(', ')}`
    );
  });

  test('[LOC-05] No orphaned keys in de.json that are missing in en.json', () => {
    const extraInDe = deKeys.filter(key => !(key in enTranslations));
    assert(
      extraInDe.length === 0,
      `Extra/orphaned keys in de.json (${extraInDe.length}): ${extraInDe.join(', ')}`
    );
  });

  // 2. Non-empty string value checks
  test('[LOC-06] All values in en.json are non-empty strings', () => {
    const emptyKeys = Object.entries(enTranslations)
      .filter(([, value]) => typeof value !== 'string' || value.trim().length === 0)
      .map(([key]) => key);
    assert(emptyKeys.length === 0, `en.json contains empty values for keys: ${emptyKeys.join(', ')}`);
  });

  test('[LOC-07] All values in es.json are non-empty strings', () => {
    const emptyKeys = Object.entries(esTranslations)
      .filter(([, value]) => typeof value !== 'string' || value.trim().length === 0)
      .map(([key]) => key);
    assert(emptyKeys.length === 0, `es.json contains empty values for keys: ${emptyKeys.join(', ')}`);
  });

  test('[LOC-08] All values in de.json are non-empty strings', () => {
    const emptyKeys = Object.entries(deTranslations)
      .filter(([, value]) => typeof value !== 'string' || value.trim().length === 0)
      .map(([key]) => key);
    assert(emptyKeys.length === 0, `de.json contains empty values for keys: ${emptyKeys.join(', ')}`);
  });

  // 3. Placeholders consistency (e.g. {name})
  test('[LOC-09] Parameterized templates maintain consistent variable placeholders across locales', () => {
    const placeholderRegex = /\{([a-zA-Z0-9_]+)\}/g;
    const mismatches: string[] = [];

    enKeys.forEach(key => {
      const enVal = (enTranslations as Record<string, string>)[key];
      const esVal = (esTranslations as Record<string, string>)[key];
      const deVal = (deTranslations as Record<string, string>)[key];

      const enPlaceholders = (enVal.match(placeholderRegex) || []).sort();
      const esPlaceholders = (esVal ? (esVal.match(placeholderRegex) || []).sort() : []);
      const dePlaceholders = (deVal ? (deVal.match(placeholderRegex) || []).sort() : []);

      if (enPlaceholders.length > 0) {
        if (JSON.stringify(enPlaceholders) !== JSON.stringify(esPlaceholders)) {
          mismatches.push(`Key '${key}' placeholder mismatch in ES: expected ${enPlaceholders.join(',')} got ${esPlaceholders.join(',')}`);
        }
        if (JSON.stringify(enPlaceholders) !== JSON.stringify(dePlaceholders)) {
          mismatches.push(`Key '${key}' placeholder mismatch in DE: expected ${enPlaceholders.join(',')} got ${dePlaceholders.join(',')}`);
        }
      }
    });

    assert(mismatches.length === 0, `Placeholder mismatches:\n${mismatches.join('\n')}`);
  });

  // 4. Core navigation, prayer names, and status keys
  test('[LOC-10] Core prayer names (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha) are translated', () => {
    const prayerKeys = ['prayer_fajr', 'prayer_sunrise', 'prayer_dhuhr', 'prayer_asr', 'prayer_maghrib', 'prayer_isha'];
    const langs: SupportedLanguage[] = ['en', 'es', 'de'];
    
    langs.forEach(lang => {
      const dict = translations[lang];
      prayerKeys.forEach(pk => {
        assert(
          Boolean(dict[pk as keyof typeof dict]),
          `Missing '${pk}' in '${lang}' dictionary`
        );
      });
    });
  });

  test('[LOC-11] Navigation tabs (Hub, Alerts, Map, Range, Params, Guide, About, JNI) are translated', () => {
    const navKeys = ['nav_hub', 'nav_alerts', 'nav_map', 'nav_range', 'nav_params', 'nav_guide', 'nav_about', 'nav_jni'];
    const langs: SupportedLanguage[] = ['en', 'es', 'de'];

    langs.forEach(lang => {
      const dict = translations[lang];
      navKeys.forEach(nk => {
        assert(
          Boolean(dict[nk as keyof typeof dict]),
          `Missing navigation key '${nk}' in '${lang}' dictionary`
        );
      });
    });
  });

  test('[LOC-12] Locale codes and date patterns are properly configured per language', () => {
    assert(enTranslations.localeCode === 'en-US', `en.json localeCode should be 'en-US'`);
    assert(esTranslations.localeCode === 'es-ES', `es.json localeCode should be 'es-ES'`);
    assert(deTranslations.localeCode === 'de-DE', `de.json localeCode should be 'de-DE'`);

    assert(Boolean(enTranslations.dateFormat), 'en.json missing dateFormat');
    assert(Boolean(esTranslations.dateFormat), 'es.json missing dateFormat');
    assert(Boolean(deTranslations.dateFormat), 'de.json missing dateFormat');
  });

  // 5. Regional Method Table entries localization check
  test('[LOC-13] regionalMethodTable entries provide complete localized regions and keyNotes for en, es, de', () => {
    assert(regionalMethodTable.length >= 8, `Expected >= 8 regional methods, found ${regionalMethodTable.length}`);

    regionalMethodTable.forEach((entry, idx) => {
      assert(Boolean(entry.methodName), `Entry ${idx} is missing methodName`);
      assert(Boolean(entry.flag), `Entry ${idx} (${entry.methodName}) is missing flag`);

      (['en', 'es', 'de'] as SupportedLanguage[]).forEach(lang => {
        assert(
          Boolean(entry.regions[lang] && entry.regions[lang].trim().length > 0),
          `Entry ${idx} (${entry.methodName}) missing region text for '${lang}'`
        );
        assert(
          Boolean(entry.keyNotes[lang] && entry.keyNotes[lang].trim().length > 0),
          `Entry ${idx} (${entry.methodName}) missing keyNotes text for '${lang}'`
        );
      });
    });
  });

  // 6. Runtime translations dictionary integrity
  test('[LOC-14] translations map exports all supported languages (en, es, de)', () => {
    assert(Boolean(translations.en), 'translations.en is undefined');
    assert(Boolean(translations.es), 'translations.es is undefined');
    assert(Boolean(translations.de), 'translations.de is undefined');
    assert(Object.keys(translations).length === 3, 'translations dictionary should contain exactly 3 languages');
  });

  const passed = tests.filter(t => t.passed).length;
  const failed = tests.filter(t => !t.passed).length;

  return {
    total: tests.length,
    passed,
    failed,
    tests,
    errors
  };
}

// Support direct standalone CLI execution: `npx tsx src/utils/localization.test.ts`
if (process.argv[1] && (process.argv[1].endsWith('localization.test.ts') || process.argv[1].endsWith('localization.test.js'))) {
  console.log('🌐 Executing Localization Test Suite (en.json vs es.json & de.json)...\n');
  const result = runLocalizationTests();
  
  result.tests.forEach((t, i) => {
    const icon = t.passed ? '  ✓' : '  ✗';
    console.log(`${icon} [${String(i + 1).padStart(2, '0')}] ${t.name}`);
    if (!t.passed && t.error) {
      console.log(`      Error: ${t.error}`);
    }
  });

  console.log('\n------------------------------------------------------');
  console.log(`Total: ${result.total} | Passed: ${result.passed} | Failed: ${result.failed}`);
  console.log('------------------------------------------------------\n');

  if (result.failed > 0) {
    process.exit(1);
  }
}
