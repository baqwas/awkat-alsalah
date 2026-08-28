import fs from 'fs';
import path from 'path';
import { runPrayerCalculatorTests } from '../src/utils/prayerCalculator.test';
import { runLocalizationTests } from '../src/utils/localization.test';

async function runAndGenerateReport() {
  const startTime = Date.now();
  const timestamp = new Date().toISOString();

  console.log('🚀 Running automated test suite (Prayer Engine & Localization)...\n');

  // Execute both test suites
  const prayerResult = runPrayerCalculatorTests();
  const locResult = runLocalizationTests();

  const total = prayerResult.total + locResult.total;
  const passed = prayerResult.passed + locResult.passed;
  const failed = prayerResult.failed + locResult.failed;
  const tests = [...prayerResult.tests, ...locResult.tests];
  const errors = [...prayerResult.errors, ...locResult.errors];

  const durationMs = Date.now() - startTime;
  const successRate = total > 0 ? ((passed / total) * 100).toFixed(1) : '0';
  const status = failed === 0 ? 'PASSED' : 'FAILED';

  // 1. Terminal Output with clear indicators
  console.log('======================================================');
  console.log(`TEST RUN SUMMARY: ${status === 'PASSED' ? '✅ ALL TESTS PASSED' : '❌ SOME TESTS FAILED'}`);
  console.log('======================================================');
  console.log(`\n--- Part 1: Prayer Engine & Qibla Geodesics (${prayerResult.passed}/${prayerResult.total} Passed) ---`);
  prayerResult.tests.forEach((t, index) => {
    const icon = t.passed ? '  ✓' : '  ✗';
    console.log(`${icon} [${String(index + 1).padStart(2, '0')}] ${t.name}`);
    if (!t.passed && t.error) {
      console.log(`      Error: ${t.error}`);
    }
  });

  console.log(`\n--- Part 2: Localization Coverage & Dictionary Parity (${locResult.passed}/${locResult.total} Passed) ---`);
  locResult.tests.forEach((t, index) => {
    const icon = t.passed ? '  ✓' : '  ✗';
    console.log(`${icon} [${String(index + 1).padStart(2, '0')}] ${t.name}`);
    if (!t.passed && t.error) {
      console.log(`      Error: ${t.error}`);
    }
  });

  console.log('\n------------------------------------------------------');
  console.log(`Total: ${total} | Passed: ${passed} | Failed: ${failed} | Success Rate: ${successRate}% | Duration: ${durationMs}ms`);
  console.log('------------------------------------------------------\n');

  // 2. Structured JSON Report
  const jsonReport = {
    timestamp,
    environment: {
      nodeVersion: process.version,
      platform: process.platform,
      arch: process.arch
    },
    summary: {
      total,
      passed,
      failed,
      successRate: `${successRate}%`,
      durationMs,
      status,
      suites: {
        prayerEngine: { total: prayerResult.total, passed: prayerResult.passed, failed: prayerResult.failed },
        localization: { total: locResult.total, passed: locResult.passed, failed: locResult.failed }
      }
    },
    tests,
    errors
  };

  // 3. GitHub / Markdown Compatible Report
  const markdownReport = `# 🧪 Automated Prayer Calculation & Localization Test Report

**Execution Timestamp:** \`${timestamp}\`  
**Status:** **${status === 'PASSED' ? '✅ PASSED' : '❌ FAILED'}**  
**Success Rate:** **${successRate}%** (${passed}/${total} passed)  
**Total Duration:** \`${durationMs} ms\`

---

## 📊 Summary Metrics

| Metric | Result |
| :--- | :--- |
| **Total Test Cases** | ${total} |
| **Prayer Engine Tests** | ✅ ${prayerResult.passed}/${prayerResult.total} |
| **Localization Tests** | ✅ ${locResult.passed}/${locResult.total} |
| **Passed** | ✅ ${passed} |
| **Failed** | ${failed === 0 ? '0' : `❌ ${failed}`} |
| **Success Rate** | **${successRate}%** |
| **Execution Time** | ${durationMs} ms |

---

## 📋 Detailed Test Case Breakdown

### Part 1: Prayer Engine & Qibla Geodesics
| # | Test Name | Status |
| :-: | :--- | :-: |
${prayerResult.tests.map((t, idx) => `| ${idx + 1} | ${t.name} | ${t.passed ? '✅ Passed' : '❌ Failed'} |`).join('\n')}

### Part 2: Localization Coverage & Dictionary Parity
| # | Test Name | Status |
| :-: | :--- | :-: |
${locResult.tests.map((t, idx) => `| ${idx + 1} | ${t.name} | ${t.passed ? '✅ Passed' : '❌ Failed'} |`).join('\n')}

${errors.length > 0 ? `
---

## ❌ Failures and Stack Traces

${errors.map((err, i) => `### ${i + 1}. ${err}`).join('\n\n')}
` : `
---

## 🎯 Verified Engineering & Localization Scenarios
- **Meeus Ephemeris & Julian Day (JD)**: Tested J2000.0 epoch ($JD = 2451545.0$) and leap year rollover (Feb 28 $\\to$ Feb 29 $\\to$ Mar 1).
- **Solar Declination ($\\delta$) & Equation of Time ($E_t$)**: Tested summer solstice ($+23.44^\\circ$), winter solstice ($-23.44^\\circ$), and equinoxes ($0^\\circ$).
- **Jurisprudence Rules**: Verified Hanafi $2\\times$ shadow ratio onset vs. Standard $1\\times$ ratio and Umm Al-Qura 90-minute Maghrib-Isha interval.
- **High-Latitude & Polar Solstice**: Verified non-NaN results in London ($51.5^\\circ\\text{ N}$) and midnight sun proportional twilight fallback in Tromsø ($69.6^\\circ\\text{ N}$).
- **Southern Hemisphere**: Verified inverted seasonal calculations in Sydney ($-33.86^\\circ\\text{ S}$).
- **Cross-Date Rollover**: Verified late-night post-Isha transitions to next day's Fajr and countdown calculations.
- **Great-Circle (Orthodromic) Qibla Geodesics**: Verified accurate forward azimuths and distances for New York, London, and Tokyo.
- **Localization Key Parity**: Guaranteed 100% key parity across English (\`en.json\`), Spanish (\`es.json\`), and German (\`de.json\`).
- **Placeholder & Integrity Validation**: Verified template interpolation tags (e.g., \`{name}\`) and non-empty values for all translation strings.
- **Multi-lingual Regional Method Matrix**: Validated all regional calculation method explanations across all 3 languages.
`}
`;

  // Write reports to workspace root
  const jsonPath = path.join(process.cwd(), 'test-report.json');
  const mdPath = path.join(process.cwd(), 'test-report.md');

  fs.writeFileSync(jsonPath, JSON.stringify(jsonReport, null, 2), 'utf-8');
  fs.writeFileSync(mdPath, markdownReport, 'utf-8');

  console.log(`📄 Reports successfully generated:`);
  console.log(`  - Markdown Report: ${path.relative(process.cwd(), mdPath)}`);
  console.log(`  - JSON Report:     ${path.relative(process.cwd(), jsonPath)}\n`);

  if (failed > 0) {
    process.exit(1);
  }
}

runAndGenerateReport().catch((err) => {
  console.error('Fatal error during test execution:', err);
  process.exit(1);
});

