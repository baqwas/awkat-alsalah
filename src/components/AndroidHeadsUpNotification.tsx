import React, { useEffect } from 'react';
import { X, Volume2 } from 'lucide-react';
import { PrayerAlertConfig } from '../types';
import { SOUND_OPTIONS } from '../utils/audioAlerts';
import { useLanguage } from '../utils/LanguageContext';
import { SupportedLanguage } from '../data/translations';

interface AndroidHeadsUpNotificationProps {
  prayerName: string;
  prayerIcon: string;
  alertConfig?: PrayerAlertConfig;
  onDismiss: () => void;
  currentLanguage?: SupportedLanguage;
}

export const AndroidHeadsUpNotification: React.FC<AndroidHeadsUpNotificationProps> = ({
  prayerName,
  prayerIcon,
  alertConfig,
  onDismiss,
  currentLanguage: propLanguage,
}) => {
  const { language: contextLanguage, t } = useLanguage();
  const currentLanguage = propLanguage || contextLanguage || 'en';

  useEffect(() => {
    const timer = setTimeout(() => {
      onDismiss();
    }, 6000);
    return () => clearTimeout(timer);
  }, [onDismiss]);

  const soundLabel = alertConfig
    ? SOUND_OPTIONS.find((s) => s.key === alertConfig.soundKey)?.label || 'System Sound'
    : 'Makkah Adhan';

  return (
    <div className="absolute top-10 left-3 right-3 z-50 animate-in slide-in-from-top-4 duration-300">
      <div className="bg-[#0f172a]/95 backdrop-blur-md border border-emerald-500/40 rounded-2xl p-3 shadow-2xl text-left text-white space-y-1.5 ring-1 ring-emerald-400/20">
        {/* App identity header line */}
        <div className="flex items-center justify-between text-[8px] text-slate-400 font-bold uppercase tracking-wider border-b border-white/5 pb-1">
          <div className="flex items-center gap-1.5">
            <span className="w-2 h-2 rounded-full bg-emerald-400 animate-ping" />
            <span className="text-emerald-400">🕌 {t.appTitle}</span>
            <span>&bull;</span>
            <span>{t.notif_now}</span>
          </div>
          <button
            type="button"
            onClick={onDismiss}
            className="p-0.5 text-slate-400 hover:text-white rounded"
          >
            <X className="w-3 h-3" />
          </button>
        </div>

        {/* Content body */}
        <div className="flex items-center gap-3 pt-0.5">
          <div className="w-9 h-9 rounded-xl bg-emerald-500/20 border border-emerald-500/30 flex items-center justify-center text-lg shrink-0">
            {prayerIcon}
          </div>
          <div className="flex-grow min-w-0">
            <h4 className="text-xs font-black text-white flex items-center gap-1.5 truncate">
              <span>
                {t.notif_prayer_time.replace('{name}', prayerName)}
              </span>
            </h4>
            <p className="text-[9px] text-slate-300 truncate">
              {t.notif_body}
            </p>
          </div>
        </div>

        {/* Sound badge */}
        <div className="flex items-center justify-between text-[7.5px] bg-black/40 px-2 py-1 rounded-lg border border-white/5 text-slate-400 font-mono">
          <span className="flex items-center gap-1 text-emerald-300">
            <Volume2 className="w-2.5 h-2.5" />
            <span className="truncate">{soundLabel}</span>
          </span>
          <span className="text-amber-400 font-bold uppercase">
            {t.notif_high_importance}
          </span>
        </div>
      </div>
    </div>
  );
};
