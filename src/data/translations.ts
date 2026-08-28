import enTranslations from '../locales/en.json';
import esTranslations from '../locales/es.json';
import deTranslations from '../locales/de.json';

export type SupportedLanguage = 'en' | 'es' | 'de';

export type TranslationDictionary = typeof enTranslations;

export const translations: Record<SupportedLanguage, TranslationDictionary> = {
  en: enTranslations,
  es: esTranslations,
  de: deTranslations
};

export interface RegionalMethodEntry {
  flag: string;
  regions: Record<SupportedLanguage, string>;
  methodName: string;
  keyNotes: Record<SupportedLanguage, string>;
}

export const regionalMethodTable: RegionalMethodEntry[] = [
  {
    flag: "🇺🇸 🇨🇦",
    regions: {
      en: "United States & Canada",
      es: "Estados Unidos y Canadá",
      de: "Vereinigte Staaten & Kanada"
    },
    methodName: "ISNA (Islamic Society of North America)",
    keyNotes: {
      en: "Standard for North America (15° Fajr, 15° Isha).",
      es: "Estándar para América del Norte (15° Fajr, 15° Isha).",
      de: "Standard für Nordamerika (15° Fajr, 15° Isha)."
    }
  },
  {
    flag: "🇸🇦 🇦🇪 🇶🇦",
    regions: {
      en: "Saudi Arabia & Arabian Peninsula",
      es: "Arabia Saudita y Península Arábiga",
      de: "Saudi-Arabien & Arabische Halbinsel"
    },
    methodName: "Umm al-Qura University, Makkah",
    keyNotes: {
      en: "Official calendar for Saudi Arabia, UAE, Qatar, Bahrain, Kuwait, Oman. (Isha fixed at 90 min after Maghrib, 120 min during Ramadan).",
      es: "Calendario oficial para Arabia Saudita, EAU, Qatar, Bahréin, Kuwait y Omán. (Isha fija 90 min tras Maghrib, 120 min en Ramadán).",
      de: "Offizieller Kalender für Saudi-Arabien, VAE, Katar, Bahrain, Kuwait, Oman. (Isha 90 Min. nach Maghrib, 120 Min. im Ramadan)."
    }
  },
  {
    flag: "🇵🇰 🇮🇳 🇧🇩 🇦🇫",
    regions: {
      en: "Pakistan, India, Bangladesh, Afghanistan",
      es: "Pakistán, India, Bangladesh, Afganistán",
      de: "Pakistan, Indien, Bangladesch, Afghanistan"
    },
    methodName: "University of Islamic Sciences, Karachi",
    keyNotes: {
      en: "De facto standard for South Asia (18° Fajr, 18° Isha).",
      es: "Estándar de facto para el sur de Asia (18° Fajr, 18° Isha).",
      de: "De-facto-Standard für Südasien (18° Fajr, 18° Isha)."
    }
  },
  {
    flag: "🇪🇬 🇸🇩 🇱🇾 🇸🇾 🇲🇾 🇮🇩",
    regions: {
      en: "Egypt, Sudan, Libya, Levant, Malaysia, Indonesia",
      es: "Egipto, Sudán, Libia, Levante, Malasia, Indonesia",
      de: "Ägypten, Sudan, Libyen, Levante, Malaysia, Indonesien"
    },
    methodName: "Egyptian General Authority of Survey",
    keyNotes: {
      en: "Standard across Egypt, East Africa, Levant, and widely used in SE Asia (19.5° Fajr, 17.5° Isha).",
      es: "Estándar en Egipto, África Oriental, Levante y ampliamente usado en el Sudeste Asiático (19.5° Fajr, 17.5° Isha).",
      de: "Standard in Ägypten, Ostafrika, Levante und weit verbreitet in Südostasien (19,5° Fajr, 17,5° Isha)."
    }
  },
  {
    flag: "🇬🇧 🇪🇺",
    regions: {
      en: "United Kingdom & Western Europe",
      es: "Reino Unido y Europa Occidental",
      de: "Vereinigtes Königreich & Westeuropa"
    },
    methodName: "Muslim World League (MWL)",
    keyNotes: {
      en: "Standard recommendation for UK & Europe (18° Fajr, 17° Isha).",
      es: "Recomendación estándar para el Reino Unido y Europa (18° Fajr, 17° Isha).",
      de: "Standardempfehlung für Großbritannien & Europa (18° Fajr, 17° Isha)."
    }
  },
  {
    flag: "🇫🇷",
    regions: {
      en: "France & Northern High Latitudes",
      es: "Francia y Altas Latitudes del Norte",
      de: "Frankreich & Hohe Nördliche Breiten"
    },
    methodName: "UOIF (12° Angle)",
    keyNotes: {
      en: "Designed for higher northern latitudes where twilight lingers during summer.",
      es: "Diseñado para latitudes septentrionales más altas donde el crepúsculo persiste en verano.",
      de: "Entwickelt für höhere nördliche Breitengrade mit langer Sommerdämmerung."
    }
  },
  {
    flag: "🇹🇷",
    regions: {
      en: "Turkey & Turkish Diaspora",
      es: "Turquía y Diáspora Turca",
      de: "Türkei & Türkische Diaspora"
    },
    methodName: "Diyanet (Presidency of Religious Affairs)",
    keyNotes: {
      en: "Official calculation standard in Turkey and Turkish diaspora mosques (18° Fajr, 17° Isha).",
      es: "Estándar oficial de cálculo en Turquía y mezquitas de la diáspora turca (18° Fajr, 17° Isha).",
      de: "Offizieller Standard in der Türkei und türkischen Diaspora-Moscheen (18° Fajr, 17° Isha)."
    }
  },
  {
    flag: "🇮🇷",
    regions: {
      en: "Iran & Shia Communities Globally",
      es: "Irán y Comunidades Chiíes Globales",
      de: "Iran & Schiitische Gemeinschaften Weltweit"
    },
    methodName: "Institute of Geophysics, Univ. of Tehran",
    keyNotes: {
      en: "Uses 17.7° Fajr and 4.5° Maghrib angle (after sunset redness disappears).",
      es: "Utiliza 17.7° Fajr y un ángulo de Maghrib de 4.5° (tras desaparecer el enrojecimiento crepuscular).",
      de: "Nutzt 17,7° Fajr und 4,5° Maghrib-Winkel (nach Verschwinden der Abendröte)."
    }
  }
];
