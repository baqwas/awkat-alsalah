import React, { useState } from 'react';
import { Bell, BellOff, Volume2, Square, Sparkles, Check, Smartphone, Radio } from 'lucide-react';
import { PrayerAlertConfig, NotificationSoundKey } from '../types';
import { SOUND_OPTIONS, playAlertAudio, stopCurrentAlertAudio } from '../utils/audioAlerts';
import { useLanguage } from '../utils/LanguageContext';
import { SupportedLanguage } from '../data/translations';

interface PrayerAlertsSettingsProps {
  alerts: Record<string, PrayerAlertConfig>;
  onToggleAlert: (prayerId: string, enabled: boolean) => void;
  onSelectSound: (prayerId: string, soundKey: NotificationSoundKey) => void;
  onToggleVibrate: (prayerId: string, vibrate: boolean) => void;
  onSetAllAlerts: (enabled: boolean) => void;
  onTestNotification?: (prayerId: string) => void;
  compact?: boolean; // For phone viewport
  currentLanguage?: SupportedLanguage;
}

export const DEFAULT_ALERTS: Record<string, PrayerAlertConfig> = {
  fajr: {
    prayerId: 'fajr',
    prayerName: 'Fajr',
    icon: '🌅',
    enabled: true,
    soundKey: 'makkah_adhan',
    vibrate: true,
  },
  dhuhr: {
    prayerId: 'dhuhr',
    prayerName: 'Dhuhr',
    icon: '🕌',
    enabled: true,
    soundKey: 'madinah_adhan',
    vibrate: true,
  },
  asr: {
    prayerId: 'asr',
    prayerName: 'Asr',
    icon: '⏳',
    enabled: true,
    soundKey: 'alaqsa_adhan',
    vibrate: true,
  },
  maghrib: {
    prayerId: 'maghrib',
    prayerName: 'Maghrib',
    icon: '🌇',
    enabled: true,
    soundKey: 'makkah_adhan',
    vibrate: true,
  },
  isha: {
    prayerId: 'isha',
    prayerName: 'Isha',
    icon: '🌌',
    enabled: true,
    soundKey: 'gentle_takbeer',
    vibrate: true,
  },
};

export const PRAYER_ALERT_ORDER = ['fajr', 'dhuhr', 'asr', 'maghrib', 'isha'];

export const PrayerAlertsSettings: React.FC<PrayerAlertsSettingsProps> = ({
  alerts,
  onToggleAlert,
  onSelectSound,
  onToggleVibrate,
  onSetAllAlerts,
  onTestNotification,
  compact = false,
  currentLanguage: propLanguage,
}) => {
  const { language: contextLanguage, t } = useLanguage();
  const currentLanguage = propLanguage || contextLanguage || 'en';
  const [playingPrayerId, setPlayingPrayerId] = useState<string | null>(null);
  const [previewSoundKey, setPreviewSoundKey] = useState<NotificationSoundKey | null>(null);

  const handlePlaySound = (prayerId: string, soundKey: NotificationSoundKey) => {
    if (playingPrayerId === prayerId && previewSoundKey === soundKey) {
      stopCurrentAlertAudio();
      setPlayingPrayerId(null);
      setPreviewSoundKey(null);
      return;
    }

    setPlayingPrayerId(prayerId);
    setPreviewSoundKey(soundKey);

    playAlertAudio(soundKey, () => {
      setPlayingPrayerId(null);
      setPreviewSoundKey(null);
    });
  };

  const allEnabled = PRAYER_ALERT_ORDER.every((id) => alerts[id]?.enabled);
  const noneEnabled = PRAYER_ALERT_ORDER.every((id) => !alerts[id]?.enabled);

  const getLocalizedPrayerName = (prayerId: string, defaultName: string) => {
    switch (prayerId) {
      case 'fajr': return t.prayer_fajr;
      case 'dhuhr': return t.prayer_dhuhr;
      case 'asr': return t.prayer_asr;
      case 'maghrib': return t.prayer_maghrib;
      case 'isha': return t.prayer_isha;
      case 'sunrise': return t.prayer_sunrise;
      default: return defaultName;
    }
  };

  return (
    <div className={`space-y-4 text-left ${compact ? 'text-xs' : ''}`}>
      {/* Header & Quick Global Presets */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 border-b border-white/5 pb-3">
        <div className="flex items-center gap-2">
          <div className="p-1.5 bg-emerald-500/10 text-emerald-400 rounded-lg border border-emerald-500/20">
            <Bell className={compact ? 'w-3.5 h-3.5' : 'w-4 h-4'} />
          </div>
          <div>
            <h3 className={`font-black text-white uppercase tracking-tight ${compact ? 'text-xs' : 'text-sm'}`}>
              {t.alerts_title}
            </h3>
            <p className={`text-slate-400 ${compact ? 'text-[8.5px]' : 'text-[10px]'}`}>
              {t.alerts_subtitle_custom}
            </p>
          </div>
        </div>

        {/* Global toggles */}
        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={() => onSetAllAlerts(true)}
            disabled={allEnabled}
            className={`px-2 py-1 rounded-md text-[8.5px] font-extrabold uppercase tracking-wider border transition-all flex items-center gap-1 ${
              allEnabled
                ? 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40 cursor-default'
                : 'bg-white/5 text-slate-300 border-white/10 hover:bg-white/10 hover:text-white'
            }`}
          >
            <Check className="w-2.5 h-2.5" />
            <span>{t.alerts_enable_all}</span>
          </button>

          <button
            type="button"
            onClick={() => onSetAllAlerts(false)}
            disabled={noneEnabled}
            className={`px-2 py-1 rounded-md text-[8.5px] font-extrabold uppercase tracking-wider border transition-all flex items-center gap-1 ${
              noneEnabled
                ? 'bg-rose-500/20 text-rose-300 border-rose-500/40 cursor-default'
                : 'bg-white/5 text-slate-300 border-white/10 hover:bg-white/10 hover:text-rose-300'
            }`}
          >
            <BellOff className="w-2.5 h-2.5" />
            <span>{t.alerts_mute_all}</span>
          </button>
        </div>
      </div>

      {/* List of prayer alert cards */}
      <div className="space-y-2.5">
        {PRAYER_ALERT_ORDER.map((prayerId) => {
          const config = alerts[prayerId] || DEFAULT_ALERTS[prayerId];
          const isPlaying = playingPrayerId === prayerId;
          const currentSound = SOUND_OPTIONS.find((s) => s.key === config.soundKey) || SOUND_OPTIONS[0];
          const localizedName = getLocalizedPrayerName(prayerId, config.prayerName);

          return (
            <div
              key={prayerId}
              className={`p-3 rounded-xl border transition-all ${
                config.enabled
                  ? 'bg-black/30 border-white/10 hover:border-emerald-500/40'
                  : 'bg-black/15 border-white/5 opacity-60'
              }`}
            >
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2.5">
                {/* Left: Prayer identity & Toggle */}
                <div className="flex items-center justify-between sm:justify-start gap-3">
                  <div className="flex items-center gap-2">
                    <span className="text-base sm:text-lg">{config.icon}</span>
                    <div>
                      <div className="flex items-center gap-1.5">
                        <span className="font-black text-white text-xs sm:text-sm">
                          {localizedName}
                        </span>
                        {config.enabled ? (
                          <span className="text-[7px] font-black uppercase tracking-widest px-1 py-0.2 rounded bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                            {t.status_active}
                          </span>
                        ) : (
                          <span className="text-[7px] font-black uppercase tracking-widest px-1 py-0.2 rounded bg-slate-800 text-slate-500 border border-white/5">
                            {t.status_muted}
                          </span>
                        )}
                      </div>
                      <span className="text-[8px] text-slate-400 block font-mono">
                        {currentSound.category} &bull; {currentSound.label.split(' ')[0]}
                      </span>
                    </div>
                  </div>

                  {/* Toggle switch */}
                  <label className="relative inline-flex items-center cursor-pointer select-none">
                    <input
                      type="checkbox"
                      id={`toggle-${prayerId}`}
                      checked={config.enabled}
                      onChange={(e) => onToggleAlert(prayerId, e.target.checked)}
                      className="sr-only peer"
                    />
                    <div className="w-8 h-4.5 bg-slate-800 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:rounded-full after:h-3.5 after:w-3.5 after:transition-all peer-checked:bg-emerald-500"></div>
                  </label>
                </div>

                {/* Right: Sound Selector & Audio Preview */}
                <div className="flex items-center gap-2 pt-2 sm:pt-0 border-t sm:border-t-0 border-white/5">
                  <div className="flex-grow sm:w-56">
                    <select
                      id={`sound-select-${prayerId}`}
                      value={config.soundKey}
                      disabled={!config.enabled}
                      onChange={(e) => onSelectSound(prayerId, e.target.value as NotificationSoundKey)}
                      className="w-full text-[10px] bg-[#030712] border border-white/10 hover:border-emerald-500/50 disabled:opacity-40 disabled:hover:border-white/10 rounded-lg px-2.5 py-1.5 outline-none focus:border-emerald-500 text-slate-200 font-medium transition-all"
                    >
                      <optgroup label={t.alerts_cat_adhan}>
                        {SOUND_OPTIONS.filter((s) => s.category === 'Adhan').map((s) => (
                          <option key={s.key} value={s.key}>
                            {s.label}
                          </option>
                        ))}
                      </optgroup>
                      <optgroup label={t.alerts_cat_chimes}>
                        {SOUND_OPTIONS.filter((s) => s.category === 'Chime & Tone').map((s) => (
                          <option key={s.key} value={s.key}>
                            {s.label}
                          </option>
                        ))}
                      </optgroup>
                      <optgroup label={t.alerts_cat_system}>
                        {SOUND_OPTIONS.filter((s) => s.category === 'System').map((s) => (
                          <option key={s.key} value={s.key}>
                            {s.label}
                          </option>
                        ))}
                      </optgroup>
                    </select>
                  </div>

                  {/* Play audio preview */}
                  <button
                    type="button"
                    onClick={() => handlePlaySound(prayerId, config.soundKey)}
                    className={`p-1.5 rounded-lg border transition-all flex items-center justify-center shrink-0 ${
                      isPlaying
                        ? 'bg-amber-500/20 text-amber-300 border-amber-500/50 animate-pulse'
                        : 'bg-white/5 hover:bg-emerald-500/10 text-slate-300 hover:text-emerald-400 border-white/10 hover:border-emerald-500/30'
                    }`}
                    title={isPlaying ? 'Stop audio preview' : 'Preview notification sound'}
                  >
                    {isPlaying ? (
                      <Square className="w-3.5 h-3.5 fill-current" />
                    ) : (
                      <Volume2 className="w-3.5 h-3.5" />
                    )}
                  </button>

                  {/* Test notification trigger */}
                  {onTestNotification && (
                    <button
                      type="button"
                      onClick={() => onTestNotification(prayerId)}
                      disabled={!config.enabled}
                      className="px-2 py-1.5 rounded-lg border border-white/10 bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:hover:bg-white/5 text-slate-300 hover:text-white text-[9px] font-bold uppercase tracking-wider transition-all flex items-center gap-1 shrink-0"
                      title="Send test Android 14 notification"
                    >
                      <Smartphone className="w-3 h-3 text-emerald-400" />
                      <span className="hidden sm:inline">
                        {t.alerts_test_btn}
                      </span>
                    </button>
                  )}
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Note about Sunrise and Silent Mode */}
      <div className="bg-[#030712] border border-white/5 rounded-xl p-3 flex items-start gap-2.5 text-slate-400 text-[9.5px]">
        <Radio className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" />
        <div>
          <p className="font-bold text-slate-300">
            {t.alerts_rtc_title}
          </p>
          <p className="mt-0.5 leading-relaxed">
            {t.alerts_rtc_desc}
          </p>
        </div>
      </div>
    </div>
  );
};
