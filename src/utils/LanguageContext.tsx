import React, { createContext, useContext, useState } from 'react';
import { SupportedLanguage, translations, TranslationDictionary } from '../data/translations';
import { formatDateByPattern, formatDateLabel } from './prayerCalculator';

interface LanguageContextType {
  language: SupportedLanguage;
  setLanguage: (lang: SupportedLanguage) => void;
  t: TranslationDictionary;
  dateFormat: string;
  formatDate: (date: Date, pattern?: string) => string;
  formatDateLabelText: (date: Date, patternOrLocale?: string) => string;
}

const LanguageContext = createContext<LanguageContextType | undefined>(undefined);

export const LanguageProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [language, setLanguageState] = useState<SupportedLanguage>(() => {
    try {
      const saved = localStorage.getItem('awkat_alsalah_locale');
      if (saved === 'en' || saved === 'es' || saved === 'de') {
        return saved;
      }
      // Check browser navigator language
      const navLang = navigator.language || '';
      if (navLang.startsWith('es')) return 'es';
      if (navLang.startsWith('de')) return 'de';
      return 'en';
    } catch {
      return 'en';
    }
  });

  const setLanguage = (lang: SupportedLanguage) => {
    setLanguageState(lang);
    try {
      localStorage.setItem('awkat_alsalah_locale', lang);
    } catch (e) {
      console.error('Failed to save language preference', e);
    }
  };

  const t = translations[language];
  const dateFormat = (t as any).dateFormat || (language === 'en' ? 'MM/dd/yyyy' : 'dd/MM/yyyy');

  const formatDate = (date: Date, pattern?: string) => {
    return formatDateByPattern(date, pattern || dateFormat, (t as any).localeCode || language);
  };

  const formatDateLabelText = (date: Date, patternOrLocale?: string) => {
    return formatDateLabel(date, patternOrLocale || dateFormat, (t as any).localeCode || language);
  };

  return (
    <LanguageContext.Provider value={{ language, setLanguage, t, dateFormat, formatDate, formatDateLabelText }}>
      {children}
    </LanguageContext.Provider>
  );
};

export const useLanguage = (): LanguageContextType => {
  const context = useContext(LanguageContext);
  if (!context) {
    throw new Error('useLanguage must be used within a LanguageProvider');
  }
  return context;
};
