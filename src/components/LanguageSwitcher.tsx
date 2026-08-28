import React, { useState, useRef, useEffect } from 'react';
import { useLanguage } from '../utils/LanguageContext';
import { SupportedLanguage } from '../data/translations';
import { Globe, Check, ChevronDown } from 'lucide-react';

interface LanguageOption {
  code: SupportedLanguage;
  label: string;
  nativeLabel: string;
  flag: string;
  region: string;
}

const LANGUAGES: LanguageOption[] = [
  {
    code: 'en',
    label: 'English (US)',
    nativeLabel: 'English',
    flag: '🇺🇸',
    region: 'United States',
  },
  {
    code: 'es',
    label: 'Español (EE. UU.)',
    nativeLabel: 'Español',
    flag: '🇪🇸',
    region: 'Estados Unidos',
  },
  {
    code: 'de',
    label: 'Deutsch',
    nativeLabel: 'Deutsch',
    flag: '🇩🇪',
    region: 'Deutschland',
  },
];

interface LanguageSwitcherProps {
  variant?: 'header' | 'compact' | 'segmented';
  className?: string;
}

export const LanguageSwitcher: React.FC<LanguageSwitcherProps> = ({
  variant = 'header',
  className = '',
}) => {
  const { language, setLanguage, t } = useLanguage();
  const [isOpen, setIsOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement>(null);

  const currentOption = LANGUAGES.find((l) => l.code === language) || LANGUAGES[0];

  // Close dropdown on click outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
        setIsOpen(false);
      }
    };
    if (isOpen) {
      document.addEventListener('mousedown', handleClickOutside);
    }
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [isOpen]);

  // Handle keyboard navigation inside dropdown
  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Escape') {
      setIsOpen(false);
    }
  };

  const handleSelectLanguage = (langCode: SupportedLanguage) => {
    setLanguage(langCode);
    setIsOpen(false);
  };

  if (variant === 'segmented') {
    return (
      <div 
        id="language-segmented-switcher"
        className={`inline-flex items-center p-1 rounded-xl bg-slate-900/90 border border-slate-800 shadow-inner ${className}`}
        role="group"
        aria-label={t.language || 'Language'}
      >
        {LANGUAGES.map((item) => {
          const isSelected = item.code === language;
          return (
            <button
              key={item.code}
              id={`lang-btn-${item.code}`}
              type="button"
              onClick={() => handleSelectLanguage(item.code)}
              className={`flex items-center gap-1.5 px-2.5 py-1.5 rounded-lg text-xs font-bold transition-all ${
                isSelected
                  ? 'bg-emerald-500 text-slate-950 shadow-md scale-100'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/60'
              }`}
              aria-pressed={isSelected}
            >
              <span>{item.flag}</span>
              <span className="hidden sm:inline">{item.nativeLabel}</span>
            </button>
          );
        })}
      </div>
    );
  }

  return (
    <div 
      ref={dropdownRef} 
      className={`relative inline-block text-left ${className}`}
      onKeyDown={handleKeyDown}
      id="language-switcher-container"
    >
      {/* Trigger Button */}
      <button
        id="language-switcher-btn"
        type="button"
        onClick={() => setIsOpen(!isOpen)}
        aria-haspopup="listbox"
        aria-expanded={isOpen}
        aria-label={`${t.language || 'Language'}: ${currentOption.label}`}
        className="flex items-center gap-2 px-3 py-2 rounded-xl bg-[#020617] hover:bg-slate-900 text-slate-200 border border-white/10 hover:border-emerald-500/40 text-xs font-bold transition-all shadow-sm active:scale-95 group focus:outline-none focus:ring-2 focus:ring-emerald-500/50"
      >
        <div className="flex items-center gap-1.5">
          <Globe className="w-3.5 h-3.5 text-emerald-400 group-hover:rotate-12 transition-transform duration-300" />
          <span className="text-sm leading-none" role="img" aria-label={currentOption.region}>
            {currentOption.flag}
          </span>
          <span className="font-semibold text-slate-200 text-xs whitespace-nowrap">
            {currentOption.nativeLabel}
          </span>
        </div>
        <ChevronDown 
          className={`w-3.5 h-3.5 text-slate-400 transition-transform duration-200 ${isOpen ? 'rotate-180 text-emerald-400' : ''}`} 
        />
      </button>

      {/* Popover Dropdown Menu */}
      {isOpen && (
        <div
          id="language-dropdown-menu"
          role="listbox"
          aria-label={t.language || 'Select Language'}
          className="absolute right-0 mt-1.5 w-52 rounded-2xl bg-[#0C1226] border border-emerald-500/30 shadow-2xl shadow-emerald-950/40 py-1.5 z-50 animate-fadeIn backdrop-blur-xl overflow-hidden focus:outline-none"
        >
          <div className="px-3 py-1.5 border-b border-white/5 flex items-center justify-between">
            <span className="text-[10px] uppercase font-black tracking-wider text-slate-400">
              {t.language || 'Language'} / Locale
            </span>
            <span className="text-[9px] font-mono text-emerald-400/80 bg-emerald-500/10 px-1.5 py-0.5 rounded border border-emerald-500/20">
              3 Locales
            </span>
          </div>

          <div className="p-1 space-y-0.5">
            {LANGUAGES.map((option) => {
              const isSelected = option.code === language;
              return (
                <button
                  key={option.code}
                  id={`lang-option-${option.code}`}
                  role="option"
                  aria-selected={isSelected}
                  type="button"
                  onClick={() => handleSelectLanguage(option.code)}
                  className={`w-full flex items-center justify-between px-2.5 py-2 rounded-xl text-xs font-bold transition-all text-left group ${
                    isSelected
                      ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 font-extrabold'
                      : 'text-slate-300 hover:bg-white/5 hover:text-white border border-transparent'
                  }`}
                >
                  <div className="flex items-center gap-2.5">
                    <span className="text-base" role="img" aria-label={option.region}>
                      {option.flag}
                    </span>
                    <div>
                      <div className="text-slate-200 text-xs font-semibold leading-tight">
                        {option.label}
                      </div>
                      <div className="text-[10px] text-slate-400 font-normal">
                        {option.nativeLabel} &bull; {option.region}
                      </div>
                    </div>
                  </div>

                  {isSelected ? (
                    <div className="w-4 h-4 rounded-full bg-emerald-500 text-slate-950 flex items-center justify-center shrink-0">
                      <Check className="w-2.5 h-2.5 stroke-[3]" />
                    </div>
                  ) : (
                    <span className="text-[9px] uppercase font-mono text-slate-500 group-hover:text-slate-400">
                      {option.code}
                    </span>
                  )}
                </button>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
};

export default LanguageSwitcher;
