export type ReleaseType = 'major' | 'minor' | 'patch' | 'initial';
export type ChangeType = 'feature' | 'fix' | 'breaking' | 'improvement';

export interface VersionChange {
  type: ChangeType;
  description: string;
}

export interface VersionRelease {
  version: string;
  versionCode: number;
  date: string;
  tag: string;
  releaseType: ReleaseType;
  summary: string;
  changes: VersionChange[];
}

export const CURRENT_APP_VERSION = '1.0.0';
export const CURRENT_VERSION_CODE = 1;

/**
 * Structured Versioning Log & Changelog.
 * 
 * Version increment guide:
 * - PATCH (1.0.0 -> 1.0.1): Bug fixes, internal performance tweaks, UI typo corrections (Backward-compatible).
 * - MINOR (1.0.0 -> 1.1.0): New features, new prayer calculation authorities, new audio themes (Backward-compatible).
 * - MAJOR (1.0.0 -> 2.0.0): Breaking architectural rewrites, database schema changes, overhaul of calculation engines.
 */
export const VERSION_HISTORY: VersionRelease[] = [
  {
    version: 'v1.0.0',
    versionCode: 1,
    date: 'August 23, 2026',
    tag: 'Production Milestone',
    releaseType: 'initial',
    summary: 'Official initial production release of Awkat AlSalah prayer companion.',
    changes: [
      {
        type: 'feature',
        description: 'Meeus astronomical ephemeris solar declination and equation of time prayer calculations.'
      },
      {
        type: 'feature',
        description: 'Complete Dual Calendar integration with full Hijri day, month, and year display.'
      },
      {
        type: 'feature',
        description: 'True Great-Circle Qibla compass needle with haptic feedback and real-time heading.'
      },
      {
        type: 'feature',
        description: 'Makruh (prohibited prayer times) detection and voluntary (Nawafil) hours tracker.'
      },
      {
        type: 'feature',
        description: 'NTP millisecond atomic time offset sync with drift calibration.'
      },
      {
        type: 'improvement',
        description: 'Reordered Active Computational Parameters card directly beneath Qibla Compass for clean visual hierarchy.'
      },
      {
        type: 'fix',
        description: 'Resolved Android Compose AAR metadata compileSdk dependencies and optimized for physical device deployment.'
      }
    ]
  }
];

export const SEMVER_GUIDE = {
  patch: {
    label: 'Patch (x.x.+1)',
    when: 'Bug fixes, minor visual refinements, and non-breaking corrections.',
    examples: ['Fix NTP offset calculation', 'Correct typography overflow', 'Update ProGuard rules']
  },
  minor: {
    label: 'Minor (x.+1.0)',
    when: 'New functionality or feature creep added in a backward-compatible manner.',
    examples: ['Add AR Qibla camera viewfinder', 'Custom Adhan audio file import', 'Ramadan 30-day export']
  },
  major: {
    label: 'Major (+1.0.0)',
    when: 'Breaking architectural shifts, database format migrations, or complete overhauls.',
    examples: ['Full multi-platform rewrite', 'Cloud sync backend integration', 'Breaking schema update']
  }
};
