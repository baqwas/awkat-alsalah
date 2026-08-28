import React, { useState } from 'react';
import { MoonPhaseInfo } from '../types';
import { useLanguage } from '../utils/LanguageContext';
import { Sparkles, Info, ChevronRight, Moon } from 'lucide-react';

interface MoonPhaseIndicatorProps {
  moonPhase: MoonPhaseInfo;
  hijriDate?: string;
  compact?: boolean;
  className?: string;
}

export const MoonPhaseIndicator: React.FC<MoonPhaseIndicatorProps> = ({
  moonPhase,
  hijriDate,
  compact = false,
  className = '',
}) => {
  const { t } = useLanguage();
  const [showDetails, setShowDetails] = useState(false);

  // Localized Phase Name lookup
  const getLocalizedPhaseName = (key: string): string => {
    switch (key) {
      case 'new_moon':
        return t.moon_phase_new_moon || 'New Moon';
      case 'waxing_crescent':
        return t.moon_phase_waxing_crescent || 'Waxing Crescent';
      case 'first_quarter':
        return t.moon_phase_first_quarter || 'First Quarter';
      case 'waxing_gibbous':
        return t.moon_phase_waxing_gibbous || 'Waxing Gibbous';
      case 'full_moon':
        return t.moon_phase_full_moon || 'Full Moon';
      case 'waning_gibbous':
        return t.moon_phase_waning_gibbous || 'Waning Gibbous';
      case 'last_quarter':
        return t.moon_phase_last_quarter || 'Last Quarter';
      case 'waning_crescent':
        return t.moon_phase_waning_crescent || 'Waning Crescent';
      default:
        return moonPhase.phaseName;
    }
  };

  const localizedName = getLocalizedPhaseName(moonPhase.phaseKey);

  // 8 Phase milestones across the 29.53-day synodic cycle
  const phasesMilestones: Array<{ key: string; icon: string; name: string; targetAge: number }> = [
    { key: 'new_moon', icon: '🌑', name: t.moon_phase_new_moon || 'New Moon', targetAge: 0 },
    { key: 'waxing_crescent', icon: '🌒', name: t.moon_phase_waxing_crescent || 'Waxing Crescent', targetAge: 3.7 },
    { key: 'first_quarter', icon: '🌓', name: t.moon_phase_first_quarter || 'First Quarter', targetAge: 7.4 },
    { key: 'waxing_gibbous', icon: '🌔', name: t.moon_phase_waxing_gibbous || 'Waxing Gibbous', targetAge: 11.1 },
    { key: 'full_moon', icon: '🌕', name: t.moon_phase_full_moon || 'Full Moon', targetAge: 14.8 },
    { key: 'waning_gibbous', icon: '🌖', name: t.moon_phase_waning_gibbous || 'Waning Gibbous', targetAge: 18.5 },
    { key: 'last_quarter', icon: '🌗', name: t.moon_phase_last_quarter || 'Last Quarter', targetAge: 22.1 },
    { key: 'waning_crescent', icon: '🌘', name: t.moon_phase_waning_crescent || 'Waning Crescent', targetAge: 25.8 },
  ];

  // SVG Moon Disc Render with realistic illumination shading
  const renderMoonSvg = (size: number = 48) => {
    const radius = size / 2 - 2;
    const center = size / 2;
    const p = moonPhase.phase; // 0 to 1

    // Determine shadow path
    // For 2D moon phase representation:
    // Waxing: light from right; Waning: light from left
    const illumRatio = moonPhase.illumination / 100;
    const isWaxing = moonPhase.isWaxing;

    // Control point for the terminator ellipse
    // Normalized [-1, 1] where -1 = full dark, 0 = quarter, 1 = full light
    const termX = Math.cos(2 * Math.PI * p);

    return (
      <svg
        width={size}
        height={size}
        viewBox={`0 0 ${size} ${size}`}
        className="shrink-0 drop-shadow-[0_0_8px_rgba(251,191,36,0.35)]"
      >
        <defs>
          <radialGradient id="moonGlow" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor="#fef3c7" stopOpacity="1" />
            <stop offset="70%" stopColor="#fde68a" stopOpacity="0.9" />
            <stop offset="100%" stopColor="#d97706" stopOpacity="0.6" />
          </radialGradient>
          <radialGradient id="moonDark" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor="#1e293b" stopOpacity="1" />
            <stop offset="100%" stopColor="#090d16" stopOpacity="1" />
          </radialGradient>
          <clipPath id={`moonClip-${size}`}>
            <circle cx={center} cy={center} r={radius} />
          </clipPath>
        </defs>

        {/* Outer subtle glow rim */}
        <circle
          cx={center}
          cy={center}
          r={radius + 1}
          fill="none"
          stroke="#f59e0b"
          strokeWidth="0.75"
          strokeOpacity="0.3"
        />

        {/* Base dark disk */}
        <circle cx={center} cy={center} r={radius} fill="url(#moonDark)" />

        {/* Lunar Surface Texture / Craters */}
        <g clipPath={`url(#moonClip-${size})`} opacity="0.35">
          <circle cx={center - radius * 0.3} cy={center - radius * 0.2} r={radius * 0.22} fill="#0f172a" />
          <circle cx={center + radius * 0.25} cy={center + radius * 0.35} r={radius * 0.28} fill="#0f172a" />
          <circle cx={center + radius * 0.1} cy={center - radius * 0.4} r={radius * 0.18} fill="#0f172a" />
          <circle cx={center - radius * 0.35} cy={center + radius * 0.3} r={radius * 0.15} fill="#0f172a" />
        </g>

        {/* Illuminated portion */}
        {moonPhase.illumination > 0 && (
          <g clipPath={`url(#moonClip-${size})`}>
            {/* If Full or near full, fill entire disc with slight terminator shading */}
            {illumRatio > 0.96 ? (
              <circle cx={center} cy={center} r={radius} fill="url(#moonGlow)" />
            ) : isWaxing ? (
              // Waxing: right hemisphere base + terminator ellipse
              <path
                d={
                  termX >= 0
                    ? `M ${center} ${center - radius} A ${radius} ${radius} 0 0 1 ${center} ${center + radius} A ${Math.abs(termX) * radius} ${radius} 0 0 0 ${center} ${center - radius}`
                    : `M ${center} ${center - radius} A ${radius} ${radius} 0 0 1 ${center} ${center + radius} A ${Math.abs(termX) * radius} ${radius} 0 0 1 ${center} ${center - radius}`
                }
                fill="url(#moonGlow)"
              />
            ) : (
              // Waning: left hemisphere base + terminator ellipse
              <path
                d={
                  termX >= 0
                    ? `M ${center} ${center - radius} A ${radius} ${radius} 0 0 0 ${center} ${center + radius} A ${Math.abs(termX) * radius} ${radius} 0 0 0 ${center} ${center - radius}`
                    : `M ${center} ${center - radius} A ${radius} ${radius} 0 0 0 ${center} ${center + radius} A ${Math.abs(termX) * radius} ${radius} 0 0 1 ${center} ${center - radius}`
                }
                fill="url(#moonGlow)"
              />
            )}
          </g>
        )}

        {/* Subtle glass reflection highlight */}
        <ellipse
          cx={center}
          cy={center - radius * 0.55}
          rx={radius * 0.65}
          ry={radius * 0.25}
          fill="#ffffff"
          opacity="0.1"
          clipPath={`url(#moonClip-${size})`}
        />
      </svg>
    );
  };

  // Compact Pill Mode (for headers, NTP bar, list items)
  if (compact) {
    return (
      <div
        className={`inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full bg-slate-900/80 border border-amber-400/30 text-amber-300 font-mono text-[9px] select-none hover:border-amber-400/60 transition-all ${className}`}
        title={`${localizedName} • ${moonPhase.illumination}% ${t.moon_illumination || 'Illuminated'} • ${moonPhase.arabicName}`}
      >
        <span className="text-xs leading-none">{moonPhase.icon}</span>
        <span className="font-extrabold text-amber-200">{moonPhase.illumination}%</span>
        <span className="text-slate-400 font-sans truncate max-w-[90px]">{localizedName}</span>
      </div>
    );
  }

  return (
    <div
      className={`bg-slate-950/80 border border-amber-500/20 hover:border-amber-400/40 rounded-xl p-3 text-left transition-all duration-300 shadow-sm relative overflow-hidden group ${className}`}
    >
      {/* Background ambient lunar glow */}
      <div className="absolute top-0 right-0 w-32 h-32 bg-amber-500/5 rounded-full blur-2xl pointer-events-none -mr-8 -mt-8" />

      {/* Main Header & Moon Visual Row */}
      <div className="flex items-start justify-between gap-2.5 relative z-10">
        <div className="flex items-center gap-3 min-w-0">
          {/* Animated SVG Moon */}
          <div className="relative">
            {renderMoonSvg(44)}
            <span className="absolute -bottom-1 -right-1 text-[11px] select-none bg-black/70 rounded-full px-0.5 border border-white/10">
              {moonPhase.icon}
            </span>
          </div>

          {/* Texts and Names */}
          <div className="space-y-0.5 min-w-0">
            <div className="flex items-center gap-1.5 flex-wrap">
              <span className="text-[8px] font-mono font-bold uppercase tracking-wider text-amber-400/90 bg-amber-500/10 px-1.5 py-0.2 rounded border border-amber-500/20">
                {t.moon_phase || 'Moon Phase'}
              </span>
              {moonPhase.isWhiteDay && (
                <span
                  className="text-[7.5px] font-black uppercase tracking-wider text-emerald-300 bg-emerald-500/20 px-1.5 py-0.2 rounded border border-emerald-400/40 flex items-center gap-0.5 animate-pulse"
                  title="White Days (13th, 14th, 15th of Hijri month) - Sunnah Fasting"
                >
                  <Sparkles className="w-2 h-2 text-emerald-400" />
                  {t.islamic_white_days_short || 'Ayyām al-Bīḍ'}
                </span>
              )}
            </div>

            <h4 className="text-xs font-black text-white tracking-tight flex items-center gap-1.5 truncate">
              <span>{localizedName}</span>
              <span className="text-[10px] font-arabic font-normal text-amber-300/80 shrink-0">
                {moonPhase.arabicName.split(' ')[0]}
              </span>
            </h4>

            <p className="text-[9px] font-mono text-slate-400 flex items-center gap-2">
              <span>
                {t.lunar_age || 'Age'}: <strong className="text-slate-200">{moonPhase.ageInDays}d</strong> / 29.5d
              </span>
              <span>•</span>
              <span className="text-amber-300 font-bold">
                {moonPhase.illumination}% {t.moon_illumination || 'Illuminated'}
              </span>
            </p>
          </div>
        </div>

        {/* Toggle Details / Hijri Sync Badge */}
        <div className="text-right shrink-0 flex flex-col items-end gap-1">
          {hijriDate && (
            <span className="text-[8px] font-extrabold text-slate-300 bg-black/40 border border-white/10 px-1.5 py-0.5 rounded font-mono">
              🌙 {hijriDate.split(' ').slice(0, 3).join(' ')}
            </span>
          )}
          <button
            type="button"
            onClick={() => setShowDetails(!showDetails)}
            className="text-[8px] font-mono text-slate-400 hover:text-amber-300 flex items-center gap-0.5 px-1 py-0.5 rounded hover:bg-white/5 transition-colors"
            title="Toggle Lunar Cycle Track"
          >
            <span>{showDetails ? 'Hide' : (t.lunar_cycle || 'Cycle')}</span>
            <ChevronRight className={`w-2.5 h-2.5 transition-transform ${showDetails ? 'rotate-90 text-amber-400' : ''}`} />
          </button>
        </div>
      </div>

      {/* Progress Bar through 29.5-day synodic cycle */}
      <div className="mt-2.5 space-y-1 relative z-10">
        <div className="w-full bg-slate-900 h-1.5 rounded-full overflow-hidden border border-white/5 relative">
          {/* Active Progress Marker */}
          <div
            className="h-full bg-gradient-to-r from-amber-500 via-amber-300 to-emerald-400 rounded-full transition-all duration-300 shadow-[0_0_8px_rgba(251,191,36,0.5)]"
            style={{ width: `${Math.min(100, Math.max(0, (moonPhase.ageInDays / 29.53) * 100))}%` }}
          />
        </div>

        <div className="flex justify-between items-center text-[7.5px] font-mono text-slate-400 px-0.5">
          <span>🌑 {t.moon_phase_new_moon || 'New'} (0d)</span>
          <span className="text-amber-300 font-bold">
            🌕 {t.moon_phase_full_moon || 'Full (Badr)'} (~14.8d)
          </span>
          <span>🌘 29.5d</span>
        </div>
      </div>

      {/* Expandable 8-Phase Visual Track & Islamic Significance Guide */}
      {showDetails && (
        <div className="mt-3 pt-2.5 border-t border-white/10 space-y-2.5 animate-fade-in relative z-10">
          {/* Mini 8-Phase Synodic Strip */}
          <div className="grid grid-cols-8 gap-1 text-center bg-black/40 p-1.5 rounded-lg border border-white/5">
            {phasesMilestones.map((p) => {
              const isCurrent = p.key === moonPhase.phaseKey;
              return (
                <div
                  key={p.key}
                  className={`flex flex-col items-center p-1 rounded transition-all ${
                    isCurrent
                      ? 'bg-amber-500/20 border border-amber-400/50 shadow-sm scale-105 text-white'
                      : 'text-slate-500 hover:text-slate-300'
                  }`}
                  title={`${p.name} (~Day ${p.targetAge})`}
                >
                  <span className="text-xs select-none">{p.icon}</span>
                  <span className={`text-[6.5px] font-mono tracking-tighter truncate w-full ${isCurrent ? 'text-amber-300 font-bold' : ''}`}>
                    {p.targetAge}d
                  </span>
                </div>
              );
            })}
          </div>

          {/* Islamic Context Explanation Note */}
          <div className="bg-emerald-950/40 border border-emerald-500/20 rounded-lg p-2 text-[8.5px] text-emerald-100/90 leading-relaxed space-y-1">
            <div className="flex items-center gap-1 text-emerald-300 font-black uppercase text-[7.5px] tracking-wider">
              <Sparkles className="w-2.5 h-2.5 text-emerald-400 shrink-0" />
              <span>{t.lunar_cycle_context || 'Islamic Lunar & Hijri Context'}</span>
            </div>
            <p>
              {moonPhase.islamicSignificance ? (
                <span>
                  ✨ <strong className="text-amber-300">{moonPhase.islamicSignificance}</strong>. The Islamic Hijri calendar is inherently lunar, synchronized with visual Hilal sighting and the synodic cycle.
                </span>
              ) : (
                <span>
                  The Islamic calendar months begin with the physical or astronomical sighting of the crescent moon (<em>Hilāl</em>), completing in 29 or 30 days per synodic cycle.
                </span>
              )}
            </p>
          </div>
        </div>
      )}
    </div>
  );
};
export default MoonPhaseIndicator;
