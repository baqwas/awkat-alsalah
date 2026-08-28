import React, { useState } from 'react';
import { 
  Mail, 
  ShieldCheck, 
  Cpu, 
  Code2, 
  Award, 
  X, 
  Sparkles, 
  Compass, 
  Bell, 
  MapPin, 
  History, 
  GitCommit, 
  CheckCircle2, 
  Layers, 
  Wrench, 
  AlertCircle, 
  ChevronDown, 
  ChevronUp,
  Tag,
  Globe
} from 'lucide-react';
import { VERSION_HISTORY, CURRENT_APP_VERSION, SEMVER_GUIDE } from '../data/versionLog';
import { useLanguage } from '../utils/LanguageContext';
import { SupportedLanguage } from '../data/translations';

interface AboutModalProps {
  isOpen: boolean;
  onClose: () => void;
  currentLanguage?: SupportedLanguage;
  onLanguageChange?: (lang: SupportedLanguage) => void;
}

export const AboutModal: React.FC<AboutModalProps> = ({ 
  isOpen, 
  onClose,
  currentLanguage: propLanguage,
  onLanguageChange: propOnLanguageChange,
}) => {
  const { language: contextLanguage, setLanguage: contextSetLanguage, t } = useLanguage();
  const currentLanguage = propLanguage || contextLanguage || 'en';
  const onLanguageChange = propOnLanguageChange || contextSetLanguage;
  const [activeTab, setActiveTab] = useState<'overview' | 'changelog' | 'semver'>('overview');
  const [expandedVersion, setExpandedVersion] = useState<string>('v1.0.0');

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/80 backdrop-blur-sm animate-fade-in">
      {/* 2D Gradient Fill transitioning from Dark Green to Light Green */}
      <div 
        className="relative w-full max-w-lg rounded-3xl p-5 sm:p-7 text-white shadow-2xl border border-emerald-300/30 overflow-hidden transform transition-all max-h-[90vh] flex flex-col"
        style={{
          background: 'linear-gradient(145deg, #022c22 0%, #064e3b 40%, #047857 75%, #10b981 100%)',
        }}
      >
        {/* Subtle geometric background motif */}
        <div className="absolute top-0 right-0 -mt-10 -mr-10 w-44 h-44 rounded-full bg-emerald-400/10 blur-2xl pointer-events-none" />
        <div className="absolute bottom-0 left-0 -mb-10 -ml-10 w-44 h-44 rounded-full bg-teal-300/10 blur-2xl pointer-events-none" />

        {/* Top Controls */}
        <div className="absolute top-4 right-4 flex items-center gap-2 z-10">
          {onLanguageChange && (
            <div className="flex items-center gap-1 bg-black/40 border border-emerald-300/30 rounded-lg px-2 py-1 text-xs">
              <Globe className="w-3.5 h-3.5 text-emerald-300" />
              <select
                value={currentLanguage}
                onChange={(e) => onLanguageChange(e.target.value as SupportedLanguage)}
                className="bg-transparent text-[11px] font-bold text-white outline-none cursor-pointer"
              >
                <option value="en" className="bg-slate-900 text-white">🇺🇸 EN</option>
                <option value="es" className="bg-slate-900 text-white">🇺🇸 ES</option>
                <option value="de" className="bg-slate-900 text-white">🇩🇪 DE</option>
              </select>
            </div>
          )}

          <button
            type="button"
            onClick={onClose}
            className="p-2 rounded-full bg-black/25 hover:bg-black/40 text-emerald-100 transition-colors border border-white/10"
            aria-label="Close about modal"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Header Section */}
        <div className="text-center space-y-1 pb-3 border-b border-emerald-300/20 shrink-0">
          <div className="inline-flex items-center justify-center w-12 h-12 rounded-2xl bg-black/25 border border-emerald-300/30 shadow-inner mb-0.5">
            <span className="text-2xl">🕌</span>
          </div>
          <h2 className="text-xl sm:text-2xl font-black tracking-tight text-white font-sans drop-shadow-sm">
            {t.about_title}
          </h2>
          <p className="text-xs font-semibold tracking-wide text-emerald-200 uppercase">
            {t.about_subtitle}
          </p>
          <div className="inline-flex items-center gap-1.5 px-3 py-0.5 rounded-full bg-black/30 border border-emerald-400/30 text-[10.5px] font-mono text-emerald-300">
            <Sparkles className="w-3 h-3 text-amber-300" />
            <span className="font-bold">v{CURRENT_APP_VERSION}</span>
            <span className="text-emerald-400/60">&bull;</span>
            <span className="text-emerald-200">Production Build</span>
          </div>
        </div>

        {/* Navigation Tabs */}
        <div className="flex items-center gap-1.5 pt-3 pb-1 border-b border-emerald-300/15 shrink-0 text-[11px] font-bold">
          <button
            type="button"
            onClick={() => setActiveTab('overview')}
            className={`flex-1 py-1.5 px-2.5 rounded-xl transition-all flex items-center justify-center gap-1.5 ${
              activeTab === 'overview'
                ? 'bg-black/40 text-amber-300 border border-amber-300/40 shadow-sm font-black'
                : 'text-emerald-200/80 hover:bg-black/20 hover:text-white'
            }`}
          >
            <ShieldCheck className="w-3.5 h-3.5" />
            <span>{t.about_tab_overview || 'Overview'}</span>
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('changelog')}
            className={`flex-1 py-1.5 px-2.5 rounded-xl transition-all flex items-center justify-center gap-1.5 ${
              activeTab === 'changelog'
                ? 'bg-black/40 text-amber-300 border border-amber-300/40 shadow-sm font-black'
                : 'text-emerald-200/80 hover:bg-black/20 hover:text-white'
            }`}
          >
            <History className="w-3.5 h-3.5" />
            <span>{t.about_tab_changelog || 'Version Log'}</span>
            <span className="bg-emerald-400/30 text-emerald-100 text-[9px] px-1.5 py-0.2 rounded-full">
              {VERSION_HISTORY.length}
            </span>
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('semver')}
            className={`flex-1 py-1.5 px-2.5 rounded-xl transition-all flex items-center justify-center gap-1.5 ${
              activeTab === 'semver'
                ? 'bg-black/40 text-amber-300 border border-amber-300/40 shadow-sm font-black'
                : 'text-emerald-200/80 hover:bg-black/20 hover:text-white'
            }`}
          >
            <Layers className="w-3.5 h-3.5" />
            <span>{t.about_tab_semver || 'SemVer'}</span>
          </button>
        </div>

        {/* Scrollable Content Body */}
        <div className="py-3 space-y-3.5 text-left text-xs leading-relaxed text-emerald-50 overflow-y-auto pr-1">
          {activeTab === 'overview' && (
            <>
              {/* Engine Card */}
              <div className="bg-black/30 backdrop-blur-md rounded-2xl p-3.5 border border-emerald-400/20 space-y-2">
                <div className="flex items-center gap-1.5 text-emerald-300 font-bold uppercase tracking-wider text-[10px]">
                  <Award className="w-3.5 h-3.5 text-amber-300" />
                  <span>{t.about_engine_title}</span>
                </div>
                <p className="text-[11px] text-emerald-100/90 font-medium">
                  {t.about_engine_desc}
                </p>
                <ul className="space-y-1.5 text-[11px] text-emerald-100/90 font-medium pt-1">
                  <li className="flex items-start gap-2">
                    <Code2 className="w-3.5 h-3.5 text-emerald-300 shrink-0 mt-0.5" />
                    <span>
                      <strong>Jean Meeus</strong> &mdash; Astronomical solar declination, equation of time, and ephemeris algorithms.
                    </span>
                  </li>
                  <li className="flex items-start gap-2">
                    <Cpu className="w-3.5 h-3.5 text-emerald-300 shrink-0 mt-0.5" />
                    <span>
                      <strong>Android Studio &amp; Compose</strong> &mdash; Modern Jetpack Compose, Kotlin runtime, and Google Tensor optimization.
                    </span>
                  </li>
                </ul>
              </div>

              {/* Permissions & Data Notice */}
              <div className="bg-black/30 backdrop-blur-md rounded-2xl p-3.5 border border-emerald-400/20 space-y-2">
                <div className="flex items-center gap-1.5 text-emerald-300 font-bold uppercase tracking-wider text-[10px]">
                  <ShieldCheck className="w-3.5 h-3.5 text-emerald-400" />
                  <span>{t.about_permissions_title || 'Permissions & Data Privacy'}</span>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-[10.5px]">
                  <div className="flex items-start gap-1.5">
                    <MapPin className="w-3 h-3 text-amber-300 shrink-0 mt-0.5" />
                    <span>
                      <strong>{t.location_latitude}/{t.location_longitude}:</strong> {t.about_perm_location_desc || 'Computes solar angles & Qibla distance.'}
                    </span>
                  </div>
                  <div className="flex items-start gap-1.5">
                    <Bell className="w-3 h-3 text-amber-300 shrink-0 mt-0.5" />
                    <span>
                      <strong>{t.about_perm_alarms_label || 'Alarms:'}</strong> {t.about_perm_alarms_desc || 'Schedules exact Adhan reminders.'}
                    </span>
                  </div>
                  <div className="flex items-start gap-1.5">
                    <Compass className="w-3 h-3 text-amber-300 shrink-0 mt-0.5" />
                    <span>
                      <strong>{t.about_perm_sensors_label || 'Sensors:'}</strong> {t.about_perm_sensors_desc || 'Live Qibla compass needle.'}
                    </span>
                  </div>
                  <div className="flex items-start gap-1.5">
                    <ShieldCheck className="w-3 h-3 text-emerald-300 shrink-0 mt-0.5" />
                    <span>
                      <strong>{t.about_perm_private_label || '100% Private:'}</strong> {t.about_perm_private_desc || 'Saved only on this device.'}
                    </span>
                  </div>
                </div>
              </div>

              {/* Support & Contact Card */}
              <div className="bg-black/30 backdrop-blur-md rounded-2xl p-3.5 border border-emerald-400/20 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
                <div>
                  <span className="text-[9px] uppercase font-bold text-emerald-300 block tracking-wider">
                    {t.about_support_title || 'Support & Feedback'}
                  </span>
                  <a
                    href="mailto:support@parkcircus.org"
                    className="text-white hover:text-amber-300 font-mono font-bold text-xs inline-flex items-center gap-1.5 transition-colors underline decoration-emerald-400/50 underline-offset-2"
                  >
                    <Mail className="w-3.5 h-3.5 text-amber-300" />
                    support@parkcircus.org
                  </a>
                </div>
                <a
                  href="mailto:support@parkcircus.org?subject=Awkat%20AlSalah%20Feedback"
                  className="px-3 py-1.5 rounded-xl bg-emerald-500/30 hover:bg-emerald-500/50 border border-emerald-300/40 text-emerald-100 font-bold text-[10px] text-center uppercase tracking-wider transition-colors shadow-sm"
                >
                  {t.about_send_email || 'Send Email'}
                </a>
              </div>
            </>
          )}

          {activeTab === 'changelog' && (
            <div className="space-y-3">
              <div className="flex items-center justify-between text-[11px] text-emerald-200 pb-1">
                <span className="font-bold flex items-center gap-1.5">
                  <GitCommit className="w-3.5 h-3.5 text-amber-300" />
                  {t.about_release_history || 'Release History'}
                </span>
                <span className="font-mono text-[10px] text-emerald-300/80">Latest: v{CURRENT_APP_VERSION}</span>
              </div>

              {VERSION_HISTORY.map((rel) => {
                const isExpanded = expandedVersion === rel.version;
                return (
                  <div 
                    key={rel.version}
                    className="bg-black/35 backdrop-blur-md rounded-2xl border border-emerald-400/25 overflow-hidden transition-all shadow-md"
                  >
                    <button
                      type="button"
                      onClick={() => setExpandedVersion(isExpanded ? '' : rel.version)}
                      className="w-full p-3.5 text-left flex items-center justify-between gap-2 hover:bg-white/5 transition-colors"
                    >
                      <div className="flex items-center gap-2">
                        <div className="px-2 py-0.5 rounded-lg bg-emerald-400/20 border border-emerald-300/40 font-mono font-black text-amber-300 text-[11px]">
                          {rel.version}
                        </div>
                        <div>
                          <div className="text-[11.5px] font-bold text-white flex items-center gap-1.5">
                            <span>{rel.tag}</span>
                            <span className="text-[9.5px] text-emerald-300/70 font-mono font-normal">
                              ({rel.date})
                            </span>
                          </div>
                          <div className="text-[10px] text-emerald-200/80 line-clamp-1">
                            {rel.summary}
                          </div>
                        </div>
                      </div>
                      <div className="p-1 text-emerald-300">
                        {isExpanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
                      </div>
                    </button>

                    {isExpanded && (
                      <div className="px-3.5 pb-3.5 pt-1 border-t border-emerald-400/15 space-y-2 text-[10.5px]">
                        <p className="text-emerald-100 text-[11px] font-medium leading-normal italic">
                          "{rel.summary}"
                        </p>
                        
                        <div className="space-y-1.5 pt-1">
                          {rel.changes.map((change, idx) => {
                            let badgeBg = 'bg-emerald-400/20 text-emerald-300 border-emerald-400/30';
                            let icon = <CheckCircle2 className="w-3 h-3 text-emerald-400 shrink-0 mt-0.5" />;
                            let label = 'FEATURE';

                            if (change.type === 'fix') {
                              badgeBg = 'bg-sky-400/20 text-sky-300 border-sky-400/30';
                              icon = <Wrench className="w-3 h-3 text-sky-400 shrink-0 mt-0.5" />;
                              label = 'FIX';
                            } else if (change.type === 'improvement') {
                              badgeBg = 'bg-amber-400/20 text-amber-300 border-amber-400/30';
                              icon = <Sparkles className="w-3 h-3 text-amber-400 shrink-0 mt-0.5" />;
                              label = 'TWEAK';
                            } else if (change.type === 'breaking') {
                              badgeBg = 'bg-rose-400/20 text-rose-300 border-rose-400/30';
                              icon = <AlertCircle className="w-3 h-3 text-rose-400 shrink-0 mt-0.5" />;
                              label = 'BREAKING';
                            }

                            return (
                              <div key={idx} className="flex items-start gap-2 bg-black/20 p-2 rounded-xl border border-white/5">
                                {icon}
                                <div className="space-y-0.5 flex-1">
                                  <div className="flex items-center gap-1.5">
                                    <span className={`text-[8.5px] px-1.5 py-0.2 rounded border font-mono font-black ${badgeBg}`}>
                                      {label}
                                    </span>
                                  </div>
                                  <p className="text-emerald-100/90 leading-snug">
                                    {change.description}
                                  </p>
                                </div>
                              </div>
                            );
                          })}
                        </div>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}

          {activeTab === 'semver' && (
            <div className="space-y-3">
              <div className="bg-black/30 backdrop-blur-md rounded-2xl p-3.5 border border-emerald-400/20 space-y-1.5">
                <div className="flex items-center gap-1.5 text-emerald-300 font-bold uppercase tracking-wider text-[10px]">
                  <Tag className="w-3.5 h-3.5 text-amber-300" />
                  <span>{t.about_semver_protocol || 'Semantic Versioning Protocol (SemVer)'}</span>
                </div>
                <p className="text-[11px] text-emerald-100/90 leading-relaxed">
                  {t.about_semver_desc || 'Awkat AlSalah adheres to the structured MAJOR.MINOR.PATCH release format to provide clear expectations for bug fixes and feature enhancements.'}
                </p>
              </div>

              {/* Patch Card */}
              <div className="bg-black/30 backdrop-blur-md rounded-2xl p-3.5 border border-sky-400/20 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="font-bold text-sky-300 text-xs flex items-center gap-1.5">
                    <Wrench className="w-3.5 h-3.5" />
                    {SEMVER_GUIDE.patch.label}
                  </span>
                  <span className="text-[9px] font-mono bg-sky-500/20 text-sky-200 px-1.5 py-0.5 rounded border border-sky-400/30 font-bold">
                    1.0.0 &rarr; 1.0.1
                  </span>
                </div>
                <p className="text-[10.5px] text-emerald-100/90">
                  <strong>{t.about_trigger_label || 'Trigger:'}</strong> {SEMVER_GUIDE.patch.when}
                </p>
                <div className="text-[10px] text-emerald-200/80 space-y-0.5 bg-black/20 p-2 rounded-lg border border-white/5">
                  <span className="font-bold text-sky-300 block text-[9px] uppercase">{t.about_examples_label || 'Examples:'}</span>
                  <ul className="list-disc list-inside space-y-0.5 text-[10px]">
                    {SEMVER_GUIDE.patch.examples.map((ex, i) => (
                      <li key={i}>{ex}</li>
                    ))}
                  </ul>
                </div>
              </div>

              {/* Minor Card */}
              <div className="bg-black/30 backdrop-blur-md rounded-2xl p-3.5 border border-emerald-400/20 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="font-bold text-emerald-300 text-xs flex items-center gap-1.5">
                    <Sparkles className="w-3.5 h-3.5 text-amber-300" />
                    {SEMVER_GUIDE.minor.label}
                  </span>
                  <span className="text-[9px] font-mono bg-emerald-500/20 text-emerald-200 px-1.5 py-0.5 rounded border border-emerald-400/30 font-bold">
                    1.0.0 &rarr; 1.1.0
                  </span>
                </div>
                <p className="text-[10.5px] text-emerald-100/90">
                  <strong>{t.about_trigger_label || 'Trigger:'}</strong> {SEMVER_GUIDE.minor.when}
                </p>
                <div className="text-[10px] text-emerald-200/80 space-y-0.5 bg-black/20 p-2 rounded-lg border border-white/5">
                  <span className="font-bold text-emerald-300 block text-[9px] uppercase">{t.about_examples_label || 'Examples:'}</span>
                  <ul className="list-disc list-inside space-y-0.5 text-[10px]">
                    {SEMVER_GUIDE.minor.examples.map((ex, i) => (
                      <li key={i}>{ex}</li>
                    ))}
                  </ul>
                </div>
              </div>

              {/* Major Card */}
              <div className="bg-black/30 backdrop-blur-md rounded-2xl p-3.5 border border-rose-400/20 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="font-bold text-rose-300 text-xs flex items-center gap-1.5">
                    <AlertCircle className="w-3.5 h-3.5" />
                    {SEMVER_GUIDE.major.label}
                  </span>
                  <span className="text-[9px] font-mono bg-rose-500/20 text-rose-200 px-1.5 py-0.5 rounded border border-rose-400/30 font-bold">
                    1.0.0 &rarr; 2.0.0
                  </span>
                </div>
                <p className="text-[10.5px] text-emerald-100/90">
                  <strong>{t.about_trigger_label || 'Trigger:'}</strong> {SEMVER_GUIDE.major.when}
                </p>
                <div className="text-[10px] text-emerald-200/80 space-y-0.5 bg-black/20 p-2 rounded-lg border border-white/5">
                  <span className="font-bold text-rose-300 block text-[9px] uppercase">{t.about_examples_label || 'Examples:'}</span>
                  <ul className="list-disc list-inside space-y-0.5 text-[10px]">
                    {SEMVER_GUIDE.major.examples.map((ex, i) => (
                      <li key={i}>{ex}</li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>
          )}
        </div>

        {/* Footer / Copyright */}
        <div className="pt-2.5 border-t border-emerald-300/20 text-center space-y-0.5 shrink-0">
          <div className="flex items-center justify-between text-[9.5px] text-emerald-200/90 font-mono">
            <span>v{CURRENT_APP_VERSION} (Build 1)</span>
            <span>2026 &copy; ParkCircus</span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AboutModal;
