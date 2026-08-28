import React from 'react';
import { PrayerScheduleItem, PrayerTimeItem, PrayerWindowInfo } from '../types';
import { useLanguage } from '../utils/LanguageContext';

interface TabulatedHoursCardProps {
  scheduleItem: PrayerScheduleItem | PrayerTimeItem;
  currentTimeMs?: number;
  windowInfo?: PrayerWindowInfo;
  className?: string;
}

export const TabulatedHoursCard: React.FC<TabulatedHoursCardProps> = ({
  scheduleItem,
  currentTimeMs = Date.now(),
  windowInfo,
  className = '',
}) => {
  const { t } = useLanguage();
  const itemTimeMs = 'timeMs' in scheduleItem && scheduleItem.timeMs 
    ? scheduleItem.timeMs 
    : ('time' in scheduleItem && scheduleItem.time ? scheduleItem.time.getTime() : 0);

  const isPassed = ('isPassed' in scheduleItem && scheduleItem.isPassed) || (itemTimeMs > 0 && currentTimeMs > itemTimeMs);
  
  const displayTime = 'formattedTime' in scheduleItem && scheduleItem.formattedTime
    ? scheduleItem.formattedTime
    : (itemTimeMs > 0 ? new Date(itemTimeMs).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) : '');

  const progress = windowInfo?.progressPercent ?? (isPassed ? 100 : 0);
  const durationLabel = windowInfo?.formattedDuration;

  return (
    <div
      className={`flex flex-col gap-2 p-3 rounded-xl border transition-colors ${
        isPassed
          ? 'bg-slate-900/60 border-slate-800 text-slate-500'
          : 'bg-slate-800/80 border-emerald-500/20 text-slate-200 hover:border-emerald-500/40'
      } ${className}`}
    >
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          {scheduleItem.icon && (
            <span className="text-lg select-none">{scheduleItem.icon}</span>
          )}
          <div>
            <div className="flex items-center gap-2">
              <p className={`text-sm font-semibold ${isPassed ? 'text-slate-400' : 'text-white'}`}>
                {scheduleItem.name}
              </p>
              {durationLabel && (
                <span className="text-[9px] font-mono font-medium px-1.5 py-0.5 rounded bg-white/5 text-slate-400 border border-white/5">
                  ⏱ {durationLabel}
                </span>
              )}
            </div>
            {isPassed && (
              <span className="text-[10px] font-medium uppercase tracking-wider text-slate-500">
                {t.status_passed || 'completed'}
              </span>
            )}
          </div>
        </div>

        <div className="text-right">
          <span
            className={`font-mono text-sm font-bold ${
              isPassed ? 'text-slate-500' : 'text-emerald-400'
            }`}
          >
            {displayTime}
          </span>
        </div>
      </div>

      {/* Progress bar and duration metrics */}
      <div className="w-full space-y-1">
        <div className="w-full bg-slate-950/80 h-1.5 rounded-full overflow-hidden border border-white/5">
          <div
            className={`h-full transition-all duration-300 rounded-full ${
              windowInfo?.isActive
                ? 'bg-gradient-to-r from-emerald-500 to-teal-300 shadow-[0_0_8px_rgba(52,211,153,0.5)]'
                : isPassed
                ? 'bg-emerald-600/40'
                : 'bg-transparent'
            }`}
            style={{ width: `${progress}%` }}
          />
        </div>
        {durationLabel && (
          <div className="flex justify-between items-center text-[9px] font-mono text-slate-500 px-0.5">
            <span>
              {windowInfo?.isActive 
                ? `${progress}% ${t.window_elapsed || 'elapsed'}` 
                : isPassed 
                ? (t.status_passed || 'completed') 
                : (t.status_upcoming || 'upcoming')}
            </span>
            <span>
              {windowInfo?.isActive && windowInfo.formattedRemaining 
                ? `${windowInfo.formattedRemaining} ${t.window_remaining || 'left'}` 
                : `${t.window_length || 'Length'}: ${durationLabel}`}
            </span>
          </div>
        )}
      </div>
    </div>
  );
};

export default TabulatedHoursCard;

