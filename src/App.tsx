import { useState, useEffect, useMemo } from 'react';
import { SavedLocation, CalcMethodKey, AsrMadhab, PrayerAlertConfig, NotificationSoundKey } from './types';
import {
  calculateDailyPrayers,
  calculateQibla,
  getNextUpcomingPrayer,
  formatCountdown,
  getActivePrayerId,
  calculatePrayerWindows,
  calculateMoonPhase,
  getHijriDate,
  formatDateLabel,
} from './utils/prayerCalculator';
import MapSelector from './components/MapSelector';
import SavedPlaces from './components/SavedPlaces';
import SearchAndGeocode from './components/SearchAndGeocode';
import CompassCalibrationDialog from './components/CompassCalibrationDialog';
import QiblaCompass from './components/QiblaCompass';
import { MoonPhaseIndicator } from './components/MoonPhaseIndicator';
import { PrayerAlertsSettings, DEFAULT_ALERTS } from './components/PrayerAlertsSettings';
import { AndroidHeadsUpNotification } from './components/AndroidHeadsUpNotification';
import AboutModal from './components/AboutModal';
import { UserGuideModal } from './components/UserGuideModal';
import { PrintableTimetableModal } from './components/PrintableTimetableModal';
import { LanguageSwitcher } from './components/LanguageSwitcher';
import { useLanguage } from './utils/LanguageContext';
import { playAlertAudio, stopCurrentAlertAudio } from './utils/audioAlerts';
import {
  GO_PRAYER_CODE,
  KOTLIN_VIEWMODEL_CODE,
  KOTLIN_MAIN_ACTIVITY_CODE,
  KOTLIN_NOTIFICATION_RECEIVER_CODE,
  KOTLIN_SCHEDULER_CODE,
} from './data/sourceCodes';
import {
  Calendar,
  Clock,
  Sliders,
  Sparkles,
  MapPin,
  CalendarDays,
  Globe,
  Settings,
  Download,
  Copy,
  Check,
  Smartphone,
  Terminal,
  Cpu,
  Layers,
  Info,
  RefreshCw,
  Search,
  Loader2,
  Bookmark,
  Trash2,
  CheckCircle,
  Bell,
  BellOff,
  Volume2,
  VolumeX,
  BookOpen,
  Printer,
  FileText,
} from 'lucide-react';

const DEFAULT_PLACES: SavedLocation[] = [
  { id: 'mecca', name: 'Al-Masjid al-Haram, Mecca', lat: 21.4225, lng: 39.8262 },
  { id: 'medina', name: 'Al-Masjid an-Nabawi, Medina', lat: 24.4672, lng: 39.6111 },
  { id: 'aqsa', name: 'Al-Aqsa Mosque, Jerusalem', lat: 31.7761, lng: 35.2358 },
  { id: 'london', name: 'London Central Mosque, UK', lat: 51.5284, lng: -0.1663 },
  { id: 'jakarta', name: 'Istiqlal Mosque, Jakarta', lat: -6.1702, lng: 106.8314 },
];

export const METHOD_DETAILS: Record<CalcMethodKey, { name: string; desc: string }> = {
  UmmAlQura: { name: 'Umm Al-Qura (Makkah)', desc: 'Fajr: 18.5°, Isha: +90 min (Ramadan: +120 min)' },
  MuslimWorldLeague: { name: 'Muslim World League (MWL)', desc: 'Fajr: 18.0°, Isha: 17.0°' },
  Egyptian: { name: 'Egyptian General Authority of Survey', desc: 'Fajr: 19.5°, Isha: 17.5°' },
  Karachi: { name: 'Uni of Islamic Sciences (Karachi)', desc: 'Fajr: 18.0°, Isha: 18.0°' },
  NorthAmerica: { name: 'ISNA (North America)', desc: 'Fajr: 15.0°, Isha: 15.0°' },
  Dubai: { name: 'Dubai Ministry of Awqaf', desc: 'Fajr: 18.2°, Isha: 18.2°' },
  Kuwait: { name: 'Kuwait Ministry of Awqaf', desc: 'Fajr: 18.0°, Isha: 17.5°' },
  Qatar: { name: 'Qatar Ministry of Awqaf', desc: 'Fajr: 18.0°, Isha: +90 min' },
  Singapore: { name: 'Singapore (MUIS)', desc: 'Fajr: 20.0°, Isha: 18.0°' },
  Turkey: { name: 'Turkey (Diyanet)', desc: 'Fajr: 18.0°, Isha: 17.0°' },
};

export default function App() {
  const { language, setLanguage, t, dateFormat, formatDate, formatDateLabelText } = useLanguage();

  // NTP Time Synchronization State
  const [ntpOffset, setNtpOffset] = useState<number>(() => {
    try {
      const cached = localStorage.getItem('islamic_prayer_ntp_offset');
      return cached ? parseInt(cached, 10) : 0;
    } catch {
      return 0;
    }
  });
  const [ntpStatus, setNtpStatus] = useState<'syncing' | 'synced' | 'failed'>('syncing');
  const [rtt, setRtt] = useState<number>(0);

  // Live system clock (synced via NTP)
  const [now, setNow] = useState<Date>(new Date(Date.now() + ntpOffset));

  // Location State (Restored from previous session / saved on exit)
  const [lat, setLat] = useState<number>(() => {
    try {
      const saved = localStorage.getItem('islamic_prayer_last_lat');
      return saved ? parseFloat(saved) : 21.4225;
    } catch {
      return 21.4225;
    }
  });
  const [lng, setLng] = useState<number>(() => {
    try {
      const saved = localStorage.getItem('islamic_prayer_last_lng');
      return saved ? parseFloat(saved) : 39.8262;
    } catch {
      return 39.8262;
    }
  });
  const [placeName, setPlaceName] = useState<string>(() => {
    try {
      const saved = localStorage.getItem('islamic_prayer_last_place_name');
      return saved || 'Al-Masjid al-Haram, Mecca';
    } catch {
      return 'Al-Masjid al-Haram, Mecca';
    }
  });

  // Track if this session started with a restored location
  const isRestoredFromStorage = useMemo(() => {
    try {
      return !!localStorage.getItem('islamic_prayer_last_place_name');
    } catch {
      return false;
    }
  }, []);

  // Configuration Preferences
  const [methodKey, setMethodKey] = useState<CalcMethodKey>(() => {
    try {
      const saved = localStorage.getItem('islamic_prayer_calc_method');
      return (saved as CalcMethodKey) || 'UmmAlQura';
    } catch {
      return 'UmmAlQura';
    }
  });
  const [asrMadhab, setAsrMadhab] = useState<AsrMadhab>(() => {
    try {
      const saved = localStorage.getItem('islamic_prayer_asr_madhab');
      return (saved as AsrMadhab) || 'standard';
    } catch {
      return 'standard';
    }
  });
  const [use24h, setUse24h] = useState<boolean>(() => {
    try {
      const saved = localStorage.getItem('islamic_prayer_use24h');
      return saved ? saved === 'true' : false;
    } catch {
      return false;
    }
  });

  // Date Range states (defaults to today -> next 7 days)
  const [rangeStartStr, setRangeStartStr] = useState<string>(() => {
    const d = new Date();
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const dd = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${dd}`;
  });
  
  const [rangeEndStr, setRangeEndStr] = useState<string>(() => {
    const d = new Date();
    d.setDate(d.getDate() + 6);
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const dd = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${dd}`;
  });

  // Saved Locations List
  const [savedLocations, setSavedLocations] = useState<SavedLocation[]>([]);

  // Compass Calibration Dialog State
  const [showCalibrationDialog, setShowCalibrationDialog] = useState(false);

  // Prayer Alerts Notification Configuration
  const [prayerAlerts, setPrayerAlerts] = useState<Record<string, PrayerAlertConfig>>(() => {
    try {
      const saved = localStorage.getItem('islamic_prayer_alerts_config');
      if (saved) return JSON.parse(saved);
    } catch {}
    return DEFAULT_ALERTS;
  });

  // Active Android Heads-Up Notification Banner State
  const [activeHeadsUp, setActiveHeadsUp] = useState<{
    prayerName: string;
    prayerIcon: string;
    alertConfig?: PrayerAlertConfig;
  } | null>(null);

  // Studio tabs / options
  const [phoneScreenTab, setPhoneScreenTab] = useState<'dashboard' | 'alerts' | 'map' | 'range' | 'params' | 'about' | 'jni'>('dashboard');
  const [showAboutModal, setShowAboutModal] = useState(false);
  const [showGuideModal, setShowGuideModal] = useState(false);
  const [showPrintableModal, setShowPrintableModal] = useState(false);
  const [selectedSourceFile, setSelectedSourceFile] = useState<'go' | 'kotlin_vm' | 'kotlin_ui' | 'kotlin_receiver' | 'kotlin_scheduler'>('go');
  const [copiedState, setCopiedState] = useState(false);
  
  // Simulated logs of JNI traffic between Go C-Engine & Kotlin Virtual Machine
  const [jniLogs, setJniLogs] = useState<string[]>([]);

  // Mobile Map Search state
  const [mapSearchText, setMapSearchText] = useState('');
  const [isMapSearching, setIsMapSearching] = useState(false);
  const [mapSearchError, setMapSearchError] = useState('');

  const handlePhoneMapSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!mapSearchText.trim()) return;
    setIsMapSearching(true);
    setMapSearchError('');
    try {
      const res = await fetch(
        `https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(mapSearchText.trim())}&format=json&limit=1`
      );
      if (res.ok) {
        const data = await res.json();
        if (data && data.length > 0) {
          const item = data[0];
          const newLat = parseFloat(item.lat);
          const newLng = parseFloat(item.lon);
          const displayName = item.display_name || mapSearchText;
          const parts = displayName.split(',');
          const formattedName = parts.slice(0, 3).join(',').trim();
          handleLocationUpdate(newLat, newLng, formattedName);
          setMapSearchText('');
        } else {
          setMapSearchError(t.search_error_not_found || 'Location not found. Try adding city/state.');
        }
      } else {
        setMapSearchError(t.search_error_service || 'Geocoding service unavailable.');
      }
    } catch (err) {
      setMapSearchError(t.search_error_network || 'Network error during geocode lookup.');
    } finally {
      setIsMapSearching(false);
    }
  };

  // Add JNI log helper
  const addJniLog = (message: string) => {
    const timestamp = new Date().toLocaleTimeString();
    setJniLogs((prev) => [`[${timestamp}] JNI Bridge: ${message}`, ...prev.slice(0, 49)]);
  };

  // Persist prayer alerts whenever altered
  useEffect(() => {
    try {
      localStorage.setItem('islamic_prayer_alerts_config', JSON.stringify(prayerAlerts));
    } catch (e) {
      console.error('Failed to persist prayer alerts config', e);
    }
  }, [prayerAlerts]);

  // Prayer alert handlers
  const handleToggleAlert = (prayerId: string, enabled: boolean) => {
    setPrayerAlerts((prev) => {
      const target = prev[prayerId];
      const next = {
        ...prev,
        [prayerId]: {
          ...target,
          enabled,
        },
      };
      addJniLog(`Updated alarm configuration for ${target?.prayerName || prayerId}: ${enabled ? 'ENABLED' : 'MUTED'}`);
      return next;
    });
  };

  const handleSelectSound = (prayerId: string, soundKey: NotificationSoundKey) => {
    setPrayerAlerts((prev) => {
      const target = prev[prayerId];
      const next = {
        ...prev,
        [prayerId]: {
          ...target,
          soundKey,
        },
      };
      addJniLog(`Assigned sound '${soundKey}' to ${target?.prayerName || prayerId} notification channel`);
      return next;
    });
  };

  const handleToggleVibrate = (prayerId: string, vibrate: boolean) => {
    setPrayerAlerts((prev) => ({
      ...prev,
      [prayerId]: {
        ...prev[prayerId],
        vibrate,
      },
    }));
  };

  const handleSetAllAlerts = (enabled: boolean) => {
    setPrayerAlerts((prev) => {
      const next: Record<string, PrayerAlertConfig> = {};
      Object.keys(prev).forEach((key) => {
        next[key] = { ...prev[key], enabled };
      });
      addJniLog(`Broadcasted batch update: all prayer alarms set to ${enabled ? 'ACTIVE' : 'MUTED'}`);
      return next;
    });
  };

  const handleTriggerTestNotification = (prayerId: string) => {
    const config = prayerAlerts[prayerId];
    if (!config) return;
    stopCurrentAlertAudio();
    playAlertAudio(config.soundKey);
    setActiveHeadsUp({
      prayerName: config.prayerName,
      prayerIcon: config.icon,
      alertConfig: config,
    });
    addJniLog(`POST_NOTIFICATIONS: Sent heads-up alert for ${config.prayerName} [Sound: ${config.soundKey}]`);
  };

  // 1. Live system clock loop applying NTP synchronization offset
  useEffect(() => {
    const timer = setInterval(() => {
      setNow(new Date(Date.now() + ntpOffset));
    }, 1000);
    return () => clearInterval(timer);
  }, [ntpOffset]);

  // 1b. Automatically save active location and engine preferences on change and exit
  useEffect(() => {
    try {
      localStorage.setItem('islamic_prayer_last_lat', lat.toString());
      localStorage.setItem('islamic_prayer_last_lng', lng.toString());
      localStorage.setItem('islamic_prayer_last_place_name', placeName);
      localStorage.setItem('islamic_prayer_calc_method', methodKey);
      localStorage.setItem('islamic_prayer_asr_madhab', asrMadhab);
      localStorage.setItem('islamic_prayer_use24h', use24h.toString());
    } catch (e) {
      console.error('Failed to persist location parameters', e);
    }
  }, [lat, lng, placeName, methodKey, asrMadhab, use24h]);

  // Guarantee persistence when the browser window or app is closed / refreshed
  useEffect(() => {
    const handleBeforeUnload = () => {
      try {
        localStorage.setItem('islamic_prayer_last_lat', lat.toString());
        localStorage.setItem('islamic_prayer_last_lng', lng.toString());
        localStorage.setItem('islamic_prayer_last_place_name', placeName);
      } catch {}
    };
    window.addEventListener('beforeunload', handleBeforeUnload);
    return () => window.removeEventListener('beforeunload', handleBeforeUnload);
  }, [lat, lng, placeName]);

  // Log restored location on boot
  useEffect(() => {
    try {
      const savedName = localStorage.getItem('islamic_prayer_last_place_name');
      const savedLat = localStorage.getItem('islamic_prayer_last_lat');
      const savedLng = localStorage.getItem('islamic_prayer_last_lng');
      if (savedName && savedLat && savedLng) {
        addJniLog(`Restored starting location from previous session: "${savedName}" (${parseFloat(savedLat).toFixed(4)}°, ${parseFloat(savedLng).toFixed(4)}°).`);
      } else {
        addJniLog('Initialized default starting location: "Al-Masjid al-Haram, Mecca" (21.4225°, 39.8262°).');
      }
    } catch {}
  }, []);

  // Background NTP Synchronization Effect (RFC 4330 query emulation using reliable public Time APIs)
  useEffect(() => {
    async function performNtpSync() {
      setNtpStatus('syncing');
      addJniLog('Starting NTP background time synchronization (RFC 4330)...');
      const t0 = Date.now();
      try {
        const res = await fetch('https://worldtimeapi.org/api/timezone/Etc/UTC');
        if (!res.ok) throw new Error('Primary server failed');
        const data = await res.json();
        const t3 = Date.now();
        
        const serverMs = new Date(data.utc_datetime).getTime();
        const roundTrip = t3 - t0;
        setRtt(roundTrip);
        
        const synchronized = serverMs + (roundTrip / 2);
        const computedOffset = synchronized - t3;
        
        setNtpOffset(computedOffset);
        setNtpStatus('synced');
        localStorage.setItem('islamic_prayer_ntp_offset', computedOffset.toString());
        addJniLog(`NTP Synced. Offset: ${computedOffset >= 0 ? '+' : ''}${Math.round(computedOffset)}ms, RTT: ${roundTrip}ms.`);
      } catch (err) {
        console.warn('Primary NTP Server failed, attempting fallback...', err);
        addJniLog('Primary NTP server failed. Swapping to fallback server...');
        try {
          const fallbackT0 = Date.now();
          const res = await fetch('https://timeapi.io/api/Time/current/zone?timeZone=UTC');
          if (!res.ok) throw new Error('Fallback failed');
          const data = await res.json();
          const fallbackT3 = Date.now();
          
          const serverMs = new Date(data.dateTime + 'Z').getTime();
          const roundTrip = fallbackT3 - fallbackT0;
          setRtt(roundTrip);
          
          const synchronized = serverMs + (roundTrip / 2);
          const computedOffset = synchronized - fallbackT3;
          
          setNtpOffset(computedOffset);
          setNtpStatus('synced');
          localStorage.setItem('islamic_prayer_ntp_offset', computedOffset.toString());
          addJniLog(`Fallback NTP Synced. Offset: ${computedOffset >= 0 ? '+' : ''}${Math.round(computedOffset)}ms.`);
        } catch (fallbackError) {
          console.error('All NTP sync failed. Reverting to local clock.', fallbackError);
          setNtpStatus('failed');
          addJniLog('NTP Network Sync failed. Defaulting safely to local clock.');
        }
      }
    }
    
    performNtpSync();
  }, []);

  // 2. Load saved locations from localStorage on startup
  useEffect(() => {
    try {
      const stored = localStorage.getItem('islamic_prayer_saved_coords');
      if (stored) {
        setSavedLocations(JSON.parse(stored));
      } else {
        localStorage.setItem('islamic_prayer_saved_coords', JSON.stringify(DEFAULT_PLACES));
        setSavedLocations(DEFAULT_PLACES);
      }
    } catch (e) {
      console.error('Failed to load saved locations', e);
      setSavedLocations(DEFAULT_PLACES);
    }
  }, []);

  // Sync saved locations back to localStorage
  const saveToStorage = (updated: SavedLocation[]) => {
    setSavedLocations(updated);
    try {
      localStorage.setItem('islamic_prayer_saved_coords', JSON.stringify(updated));
    } catch (e) {
      console.error('Failed to write saved locations', e);
    }
  };

  // Add location to saved list
  const handleSaveLocation = (name: string, targetLat: number, targetLng: number) => {
    const locId = 'saved_' + Date.now();
    const newLoc: SavedLocation = {
      id: locId,
      name,
      lat: targetLat,
      lng: targetLng,
    };
    const updated = [newLoc, ...savedLocations];
    saveToStorage(updated);
    addJniLog(`Saved custom location to SQLite/SharedPreferences cache: "${name}" (${targetLat}, ${targetLng})`);
  };

  // Delete saved location
  const handleDeleteLocation = (id: string) => {
    const updated = savedLocations.filter((loc) => loc.id !== id);
    saveToStorage(updated);
    addJniLog(`Removed location target index "${id}" from SQLite context`);
  };

  // Select location from saved list
  const handleSelectLocation = (loc: SavedLocation) => {
    setLat(loc.lat);
    setLng(loc.lng);
    setPlaceName(loc.name);
    addJniLog(`Swapped active workspace via DB to: "${loc.name}". Triggering JNI recalculation...`);
  };

  // Inner handler for updates from map, geocoder, or coordinates form
  const handleLocationUpdate = (newLat: number, newLng: number, newName?: string) => {
    const finalLat = parseFloat(newLat.toFixed(6));
    const finalLng = parseFloat(newLng.toFixed(6));
    setLat(finalLat);
    setLng(finalLng);
    
    const formattedName = newName || `Location (${finalLat.toFixed(4)}, ${finalLng.toFixed(4)})`;
    setPlaceName(formattedName);

    // Save directly to localStorage for session restoration
    try {
      localStorage.setItem('islamic_prayer_last_lat', finalLat.toString());
      localStorage.setItem('islamic_prayer_last_lng', finalLng.toString());
      localStorage.setItem('islamic_prayer_last_place_name', formattedName);
    } catch {}

    // If it's a named location (e.g. searched or custom), also ensure it is in the savedLocations list
    if (newName) {
      setSavedLocations((prev) => {
        const existingIdx = prev.findIndex(
          (loc) =>
            loc.name.toLowerCase() === formattedName.toLowerCase() ||
            (Math.abs(loc.lat - finalLat) < 0.001 && Math.abs(loc.lng - finalLng) < 0.001)
        );
        let updated: SavedLocation[];
        if (existingIdx >= 0) {
          // Move existing to top
          const existing = prev[existingIdx];
          updated = [existing, ...prev.filter((_, i) => i !== existingIdx)];
        } else {
          // Add new saved location entry
          const newSaved: SavedLocation = {
            id: 'loc_' + Date.now(),
            name: formattedName,
            lat: finalLat,
            lng: finalLng,
          };
          updated = [newSaved, ...prev];
        }
        try {
          localStorage.setItem('islamic_prayer_saved_coords', JSON.stringify(updated));
        } catch {}
        return updated;
      });
      addJniLog(`JNI Location Saved & Active: "${formattedName}" (${finalLat}, ${finalLng}). Saved for future sessions.`);
    } else {
      addJniLog(`JNI Location Changed: Coords (${finalLat}, ${finalLng}). Persisted to local storage.`);
    }
  };

  const handleResetToMecca = () => {
    handleLocationUpdate(21.4225, 39.8262, 'Al-Masjid al-Haram, Mecca');
    addJniLog('Reset active location to default: Al-Masjid al-Haram, Mecca');
  };

  // double check calculations & variables:
  const selectedSingleDate = useMemo(() => {
    return new Date(now.getFullYear(), now.getMonth(), now.getDate());
  }, [now]);

  const rangeStartDate = useMemo(() => {
    if (!rangeStartStr) return new Date();
    const [y, m, d] = rangeStartStr.split('-').map(Number);
    return new Date(y, m - 1, d);
  }, [rangeStartStr]);

  const rangeEndDate = useMemo(() => {
    if (!rangeEndStr) return new Date();
    const [y, m, d] = rangeEndStr.split('-').map(Number);
    return new Date(y, m - 1, d);
  }, [rangeEndStr]);

  // Hourly / Daily prayer times for currently selected single date
  const dailyData = useMemo(() => {
    return calculateDailyPrayers(lat, lng, selectedSingleDate, methodKey, asrMadhab, use24h, dateFormat);
  }, [lat, lng, selectedSingleDate, methodKey, asrMadhab, use24h, dateFormat]);

  // Comparison of Standard vs Hanafi Asr times for active coordinates & date
  const standardAsrTime = useMemo(() => {
    const data = calculateDailyPrayers(lat, lng, selectedSingleDate, methodKey, 'standard', use24h, dateFormat);
    return data.prayers.find((p) => p.id === 'asr')?.formattedTime || '--:--';
  }, [lat, lng, selectedSingleDate, methodKey, use24h, dateFormat]);

  const hanafiAsrTime = useMemo(() => {
    const data = calculateDailyPrayers(lat, lng, selectedSingleDate, methodKey, 'hanafi', use24h, dateFormat);
    return data.prayers.find((p) => p.id === 'asr')?.formattedTime || '--:--';
  }, [lat, lng, selectedSingleDate, methodKey, use24h, dateFormat]);

  // Method authority change handler with rich JNI logging
  const handleMethodKeyChange = (newMethod: CalcMethodKey) => {
    setMethodKey(newMethod);
    const details = METHOD_DETAILS[newMethod];
    addJniLog(`Switched Authority Method to: "${details.name}" (${details.desc}).`);
    addJniLog(`[JNI Cgo Call] nativeCalculateMeeusPrayers(lat=${lat.toFixed(4)}, lng=${lng.toFixed(4)}, method=${newMethod}, madhab=${asrMadhab === 'hanafi' ? 2 : 1}) -> Recomputed solar transit & twilight depression angles.`);
  };

  // Asr Madhab change handler with rich JNI logging
  const handleAsrMadhabChange = (newMadhab: AsrMadhab) => {
    setAsrMadhab(newMadhab);
    const isHanafi = newMadhab === 'hanafi';
    const madhabTitle = isHanafi ? 'Hanafi Jurisprudence' : "Standard (Shafi'i, Maliki, Hanbali)";
    const shadowFormula = isHanafi ? '2x shadow multiplier (object length x 2 + noon shadow)' : '1x shadow multiplier (object length x 1 + noon shadow)';
    const calculatedTime = isHanafi ? hanafiAsrTime : standardAsrTime;
    addJniLog(`Switched Asr Calculation Method to: "${madhabTitle}".`);
    addJniLog(`[JNI Cgo Call] nativeCalculateMeeusPrayers(lat=${lat.toFixed(4)}, lng=${lng.toFixed(4)}, method=${methodKey}, madhab=${isHanafi ? 2 : 1}) -> Asr prayer time recalculated to ${calculatedTime} (${shadowFormula}).`);
  };

  // Initial calculation JNI log on mount / coordinates change
  useEffect(() => {
    const asrPrayer = dailyData.prayers.find((p) => p.id === 'asr');
    addJniLog(`Recalculated daily prayers: Method=${methodKey} (${METHOD_DETAILS[methodKey]?.name}), Asr=${asrMadhab} [${asrPrayer?.formattedTime}]`);
  }, [lat, lng, selectedSingleDate, methodKey, asrMadhab, use24h]);

  // Determine active prayer index for styling - ensuring between Sunrise and Dhuhr, no prayer is marked active
  const activePrayerId = useMemo(() => {
    return getActivePrayerId(dailyData.prayers, now);
  }, [dailyData, now]);

  // Calculate live window duration and progress for each consecutive prayer
  const prayerWindows = useMemo(() => {
    return calculatePrayerWindows(dailyData.prayers, now);
  }, [dailyData.prayers, now]);

  // Calculate live upcoming countdown
  const nextPrayer = useMemo(() => {
    return getNextUpcomingPrayer(lat, lng, methodKey, asrMadhab, now);
  }, [lat, lng, methodKey, asrMadhab, now]);

  // Calculate Great-circle Mecca Bearing & direct distance
  const qiblaResult = useMemo(() => {
    return calculateQibla(lat, lng);
  }, [lat, lng]);

  // Generate range compilation for daily listings
  const rangeDataList = useMemo(() => {
    const list = [];
    let current = new Date(rangeStartDate);
    const limit = new Date(rangeEndDate);

    // Limit range calculations to 31 days to ensure robust browser response
    let safetyCounter = 0;
    while (current <= limit && safetyCounter < 31) {
      list.push(calculateDailyPrayers(lat, lng, current, methodKey, asrMadhab, use24h, dateFormat));
      const nextDay = new Date(current);
      nextDay.setDate(current.getDate() + 1);
      current = nextDay;
      safetyCounter++;
    }
    return list;
  }, [lat, lng, rangeStartDate, rangeEndDate, methodKey, asrMadhab, use24h, dateFormat]);

  const dayCount = rangeDataList.length;

  // Source selection strings
  const sourceCodeText = useMemo(() => {
    if (selectedSourceFile === 'go') return GO_PRAYER_CODE;
    if (selectedSourceFile === 'kotlin_vm') return KOTLIN_VIEWMODEL_CODE;
    if (selectedSourceFile === 'kotlin_receiver') return KOTLIN_NOTIFICATION_RECEIVER_CODE;
    if (selectedSourceFile === 'kotlin_scheduler') return KOTLIN_SCHEDULER_CODE;
    return KOTLIN_MAIN_ACTIVITY_CODE;
  }, [selectedSourceFile]);

  const sourceFileName = useMemo(() => {
    if (selectedSourceFile === 'go') return 'prayer.go';
    if (selectedSourceFile === 'kotlin_vm') return 'PrayerViewModel.kt';
    if (selectedSourceFile === 'kotlin_receiver') return 'PrayerNotificationReceiver.kt';
    if (selectedSourceFile === 'kotlin_scheduler') return 'PrayerScheduler.kt';
    return 'MainActivity.kt';
  }, [selectedSourceFile]);

  // Simple copy to clipboard function
  const handleCopyCode = () => {
    navigator.clipboard.writeText(sourceCodeText);
    setCopiedState(true);
    setTimeout(() => setCopiedState(false), 2000);
    addJniLog(`Copied file template code: "${sourceFileName}" to clipboard`);
  };

  // Standard downloader of individual code files
  const handleFileDownload = (filename: string, content: string) => {
    try {
      const blob = new Blob([content], { type: 'text/plain;charset=utf-8' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = filename;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      addJniLog(`Successfully saved & downloaded file assets: "${filename}"`);
    } catch (e) {
      console.error(e);
      addJniLog(`File download failed: ${filename}`);
    }
  };

  return (
    <div className="min-h-screen bg-[#090D1A] text-slate-100 flex flex-col font-sans selection:bg-emerald-500/30 selection:text-white">
      {/* 1. Header Banner */}
      <header className="border-b border-white/5 bg-[#0C1226]/80 backdrop-blur-md sticky top-0 z-50 px-4 py-3 sm:px-6 lg:px-8">
        <div className="max-w-7xl mx-auto flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div className="text-center sm:text-left">
            <div className="inline-flex items-center gap-1.5 bg-emerald-500/10 text-emerald-400 text-xs font-bold px-3.5 py-1 rounded-full border border-emerald-500/20 mb-1.5 uppercase tracking-wider">
              <Sparkles className="w-3.5 h-3.5 text-amber-400 fill-amber-400/20" />
              {t.headerBadge || 'Kotlin & Go Native Android Conversion Studio'}
            </div>
            <h1 className="text-2xl sm:text-3xl font-black tracking-tight text-white font-sans bg-gradient-to-r from-white via-slate-200 to-slate-400 bg-clip-text text-transparent flex items-center justify-center sm:justify-start gap-2">
              <span>🕌</span> {t.appTitle || 'Awkat AlSalah'}
            </h1>
            <p className="text-[11px] text-emerald-300/80 font-medium">
              {t.appSubtitle || 'Islamic Prayer Times • Powered by Jean Meeus Algorithms'}
            </p>
          </div>
          <div className="flex flex-wrap items-center justify-center sm:justify-end gap-2.5">
            {/* Header Language Switcher Component */}
            <LanguageSwitcher />

            {/* 7-Day Timetable PDF Export Modal Button */}
            <button
              id="header-pdf-modal-btn"
              type="button"
              onClick={() => setShowPrintableModal(true)}
              className="flex items-center gap-1.5 px-3 py-2 rounded-xl bg-amber-500/15 hover:bg-amber-500/25 text-amber-300 border border-amber-400/30 text-xs font-bold transition-all shadow-sm active:scale-95"
              title={t.export_7day_pdf || 'Export 7-Day Prayer Timetable to PDF / Print'}
            >
              <Printer className="w-3.5 h-3.5 text-amber-400" />
              <span>{t.timetable_pdf_badge || '7-Day PDF'}</span>
            </button>

            {/* User Guide & Regional Methods Guide Modal Button */}
            <button
              id="header-guide-modal-btn"
              type="button"
              onClick={() => setShowGuideModal(true)}
              className="flex items-center gap-1.5 px-3 py-2 rounded-xl bg-emerald-500/15 hover:bg-emerald-500/25 text-emerald-300 border border-emerald-400/30 text-xs font-bold transition-all shadow-sm active:scale-95"
              title={t.guide_title || 'View Islamic Prayer Methods & Qibla Guide'}
            >
              <BookOpen className="w-3.5 h-3.5 text-emerald-400" />
              <span>{t.guideBtn || 'Guide'}</span>
            </button>

            {/* About Awkat AlSalah Modal Button */}
            <button
              id="header-about-modal-btn"
              type="button"
              onClick={() => setShowAboutModal(true)}
              className="flex items-center gap-1.5 px-3 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 border border-white/10 text-xs font-bold transition-all shadow-sm active:scale-95"
              title="View App Details, Acknowledgements & Copyright"
            >
              <Info className="w-3.5 h-3.5 text-emerald-400" />
              <span>{t.aboutBtn || 'About Awkat AlSalah'}</span>
            </button>

            {/* GMT & Hijri Date HUD */}
            <div className="bg-[#020617] p-2 rounded-xl border border-white/5 flex items-center gap-3 text-left">
              <div>
                <span className="text-[8px] text-slate-500 font-bold block uppercase tracking-wider">{t.gmtTime || 'GMT Time'}</span>
                <span className="font-mono text-xs font-black tracking-wide text-white">
                  {now.getUTCHours().toString().padStart(2, '0')}:
                  {now.getUTCMinutes().toString().padStart(2, '0')}:
                  {now.getUTCSeconds().toString().padStart(2, '0')} UTC
                </span>
              </div>
              <div className="border-l border-white/10 pl-2.5">
                <span className="text-[8px] text-slate-500 font-bold block uppercase tracking-wider">{t.hijriDate || 'Hijri Date'}</span>
                <div className="flex items-center gap-2">
                  <span className="text-[11px] text-amber-400 font-extrabold whitespace-nowrap block">
                    🌙 {getHijriDate(now, language)}
                  </span>
                  <MoonPhaseIndicator
                    moonPhase={dailyData.moonPhase || calculateMoonPhase(now)}
                    compact={true}
                  />
                </div>
              </div>
            </div>
          </div>
        </div>
      </header>

      {/* 2. Main Studio Portal */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-6 lg:mt-8 w-full flex-grow grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        
        {/* LEFT COLUMN: The Interactive Virtual Android Emulator Widget (Grid: 5) */}
        <section className="lg:col-span-5 flex flex-col items-center">
          <div className="w-full text-center mb-3">
            <h2 className="text-xs font-black tracking-widest text-[#a7f3d0] uppercase flex items-center justify-center gap-1.5">
              <Smartphone className="w-4 h-4 text-emerald-400" />
              {t.virtualDeviceTitle || 'Virtual Android 14 Device'}
            </h2>
            <p className="text-[10px] text-slate-400">{t.virtualDeviceSubtitle || 'Click phone buttons to swap screens & customize parameters'}</p>
          </div>

          {/* Core CSS-Polished Smartphone Mockup Frame */}
          <div className="relative w-full max-w-[365px] h-[720px] bg-[#020617] border-[12px] border-[#1e293b] rounded-[42px] shadow-2xl overflow-hidden flex flex-col border-b-[16px]">
            {/* Top Speaker/Front Camera Notch */}
            <div className="absolute top-2 left-1/2 -translate-x-1/2 w-32 h-4.5 bg-[#1F2937] rounded-full z-50 flex items-center justify-center">
              <div className="w-1.5 h-1.5 rounded-full bg-slate-900 ml-16" />
            </div>

            {/* Android Taskbar HUD Panel */}
            <div className="bg-[#0B0F1C] pt-6 px-5 pb-2 text-[10px] text-slate-400 flex items-center justify-between font-mono font-bold select-none border-b border-white/5">
              <span>{t.ntpLiveSync || 'NTP Live Sync'}</span>
              <div className="flex items-center gap-1.5">
                <div className={`w-1.5 h-1.5 rounded-full ${ntpStatus === 'synced' ? 'bg-emerald-400 animate-pulse' : 'bg-amber-400 animate-pulse'}`} />
                <span>
                  {now.getHours().toString().padStart(2, '0')}:
                  {now.getMinutes().toString().padStart(2, '0')}
                </span>
              </div>
            </div>

            {/* Virtual Device Display Window Screen */}
            <div className="flex-grow overflow-y-auto bg-[#0A0E1A] p-4 flex flex-col space-y-4 relative">
              
              {/* Android Heads-Up Notification Overlay */}
              {activeHeadsUp && (
                <AndroidHeadsUpNotification
                  prayerName={activeHeadsUp.prayerName}
                  prayerIcon={activeHeadsUp.prayerIcon}
                  alertConfig={activeHeadsUp.alertConfig}
                  onDismiss={() => setActiveHeadsUp(null)}
                />
              )}

              {/* Virtual Top Header */}
              <div className="flex items-center justify-between border-b border-white/5 pb-2.5">
                <div>
                  <h3 className="font-sans font-black text-xs text-white uppercase tracking-tight flex items-center gap-1">
                    <span>🕌</span> {t.appTitle || 'Awkat AlSalah'}
                  </h3>
                  <span className="text-[8px] font-bold text-emerald-400">
                    {t.phone_about_sub?.toUpperCase() || 'ISLAMIC PRAYER TIMES'}
                  </span>
                </div>
                <div className="flex items-center gap-1.5">
                  <button
                    type="button"
                    onClick={() => setPhoneScreenTab('about')}
                    className={`p-1 rounded text-slate-400 hover:text-emerald-300 border border-white/5 bg-black/40 transition-colors ${phoneScreenTab === 'about' ? 'text-emerald-300 border-emerald-400/40 bg-emerald-500/20' : ''}`}
                    title={t.aboutBtn || 'About Awkat AlSalah'}
                  >
                    <Info className="w-3 h-3 text-emerald-400" />
                  </button>
                  <button
                    type="button"
                    onClick={() => setPhoneScreenTab('alerts')}
                    className={`p-1 rounded text-slate-400 hover:text-amber-400 border border-white/5 bg-black/40 transition-colors ${phoneScreenTab === 'alerts' ? 'text-amber-400 border-amber-400/30' : ''}`}
                    title={t.tooltip_alerts || 'Prayer Notification Settings'}
                  >
                    <Bell className="w-3 h-3 text-amber-400" />
                  </button>
                  <div className="flex gap-1 text-[8px] bg-black/40 px-1.5 py-0.5 rounded border border-white/5">
                    <span className="text-slate-400 font-mono">{t.rttLatency || 'RTT'}: {Math.round(rtt)}ms</span>
                  </div>
                </div>
              </div>

              {/* Conditional Screen View Renderer */}
              {phoneScreenTab === 'dashboard' && (
                <div className="space-y-4 animate-fade-in">
                  {/* NTP Status Widget */}
                  <div className="bg-black/40 border border-emerald-500/15 p-3 rounded-xl flex items-center justify-between">
                    <div className="space-y-0.5 text-left">
                      <span className="text-[8px] text-slate-400 font-black uppercase tracking-widest block">{t.ntpAligned}</span>
                      <span className="text-[10px] text-slate-200 font-extrabold flex items-center gap-1">
                        ⌚ {now.toLocaleDateString(t.localeCode || 'en-US', { weekday: 'short', month: 'short', day: 'numeric' })}
                      </span>
                    </div>
                    <div className="text-right space-y-0.5">
                      <span className="text-[8px] bg-slate-500/10 border border-slate-500/30 text-amber-400 px-2 py-0.5 rounded font-extrabold whitespace-nowrap inline-block">
                        🌙 {getHijriDate(now, language)}
                      </span>
                      {/* Short text on the moon phase under the Hijri date */}
                      <div className="text-[7.5px] font-bold text-slate-400 flex items-center justify-end gap-1 font-mono pt-0.5">
                        <span>{(dailyData.moonPhase || calculateMoonPhase(now)).icon}</span>
                        <span className="text-amber-300">{(dailyData.moonPhase || calculateMoonPhase(now)).phaseName}</span>
                        <span className="text-slate-500">({Math.round((dailyData.moonPhase || calculateMoonPhase(now)).illumination)}%)</span>
                      </div>
                    </div>
                  </div>

                  {/* Large countdown dynamic block */}
                  <div className="bg-gradient-to-br from-[#0c142b] to-[#040813] border border-white/15 rounded-xl p-3 text-center shadow-lg relative overflow-hidden">
                    <div className="absolute top-1.5 right-2 bg-emerald-500/20 text-emerald-400 font-mono text-[7px] font-black tracking-widest px-1 py-0.2 rounded uppercase">
                      {t.noaa_engine || 'NOAA Engine'}
                    </div>
                    <span className="text-[7.5px] uppercase tracking-widest text-[#a7f3d0] font-black block">
                      {t.upcoming_timer || 'Upcoming Obligatory Timer'}
                    </span>
                    <span className="text-sm font-black text-white mt-1 block">
                      {nextPrayer.icon} {nextPrayer.name}
                    </span>
                    <span className="text-[9px] text-[#94a3b8] block mt-0.5 font-mono">
                      {t.in_time || 'in'} <span className="text-emerald-400 font-black tracking-wider text-xs">{formatCountdown(nextPrayer.countdownSeconds)}</span>
                    </span>
                  </div>

                  {/* Interactive Table of Daily Prayers (Placed right below timer) */}
                  <div className="space-y-1.5">
                    <div className="flex items-center justify-between px-0.5">
                      <span className="text-[8.5px] uppercase tracking-wider font-extrabold text-slate-400 block">
                        {t.todays_tabulated_hours || "Today's Tabulated Hours"}
                      </span>
                      <span className="text-[7px] font-mono text-slate-500 uppercase tracking-wider">
                        {t.window_duration || "Window Duration"}
                      </span>
                    </div>
                    {dailyData.prayers.map((p) => {
                      const isActive = p.id !== 'sunrise' && p.id === activePrayerId;
                      const alertConfig = prayerAlerts[p.id.toLowerCase()];
                      const win = prayerWindows[p.id];
                      const durationText = win?.formattedDuration || '';
                      const progress = win?.progressPercent ?? 0;
                      const isWindowOngoing = win?.isActive ?? false;
                      const isWindowDone = win?.isCompleted ?? false;

                      return (
                        <div 
                          key={p.id}
                          className={`p-2 rounded-xl transition-all border flex flex-col gap-1.5 ${
                            isActive 
                            ? 'bg-emerald-500/10 border-emerald-400/50 text-white shadow-sm'
                            : isWindowOngoing
                            ? 'bg-slate-900/80 border-emerald-500/30 text-white'
                            : isWindowDone
                            ? 'bg-black/25 border-white/5 text-slate-400 hover:bg-black/35'
                            : 'bg-black/20 border-white/5 text-slate-300 hover:bg-black/30'
                          }`}
                        >
                          <div className="flex items-center justify-between">
                            <div className="flex items-center gap-1.5 min-w-0">
                              <span className="text-xs shrink-0">{p.icon}</span>
                              <span className={`text-[10px] font-black truncate ${
                                isActive 
                                  ? 'text-emerald-400' 
                                  : isWindowOngoing 
                                  ? 'text-emerald-300' 
                                  : isWindowDone 
                                  ? 'text-slate-400' 
                                  : 'text-slate-200'
                              }`}>
                                {p.name}
                              </span>
                              {isActive && (
                                <span className="text-[6.5px] uppercase font-black tracking-widest text-[#a7f3d0] bg-emerald-500/25 px-1 rounded animate-pulse shrink-0">
                                  {t.status_active || 'active'}
                                </span>
                              )}
                              {durationText && (
                                <span 
                                  className="text-[7.5px] font-mono font-medium text-slate-400 bg-white/5 px-1.5 py-0.5 rounded border border-white/5 shrink-0" 
                                  title={`${t.window_length || 'Window length'}: ${durationText}`}
                                >
                                  ⏱ {durationText}
                                </span>
                              )}
                            </div>
                            <div className="flex items-center gap-2 shrink-0">
                              {alertConfig && (
                                <button
                                  type="button"
                                  onClick={(e) => {
                                    e.stopPropagation();
                                    handleToggleAlert(alertConfig.prayerId, !alertConfig.enabled);
                                  }}
                                  className="text-[10px] p-0.5 text-slate-400 hover:text-amber-400"
                                  title={`Toggle alert for ${p.name}`}
                                >
                                  {alertConfig.enabled ? (
                                    <Bell className="w-2.5 h-2.5 text-amber-400" />
                                  ) : (
                                    <BellOff className="w-2.5 h-2.5 text-slate-600" />
                                  )}
                                </button>
                              )}
                              <span className="text-[10.5px] font-mono font-bold tracking-tight text-white">{p.formattedTime}</span>
                            </div>
                          </div>

                          {/* Prayer Window Duration Progress Bar */}
                          <div className="w-full space-y-0.5">
                            <div className="w-full bg-white/5 h-1 rounded-full overflow-hidden relative">
                              <div 
                                className={`h-full transition-all duration-300 rounded-full ${
                                  isWindowOngoing
                                    ? 'bg-gradient-to-r from-emerald-500 to-teal-300 shadow-[0_0_8px_rgba(52,211,153,0.5)]'
                                    : isWindowDone
                                    ? 'bg-emerald-600/40'
                                    : 'bg-transparent'
                                }`}
                                style={{ width: `${progress}%` }}
                              />
                            </div>
                            <div className="flex items-center justify-between text-[7px] font-mono text-slate-500 px-0.5">
                              <span>
                                {isWindowOngoing ? (
                                  <span className="text-emerald-400 font-bold">{progress}% {t.window_elapsed || 'elapsed'}</span>
                                ) : isWindowDone ? (
                                  <span className="text-slate-500">{t.status_passed || 'completed'}</span>
                                ) : (
                                  <span className="text-slate-500">{t.status_upcoming || 'upcoming'}</span>
                                )}
                              </span>
                              <span>
                                {win?.formattedRemaining && isWindowOngoing 
                                  ? `${win.formattedRemaining} ${t.window_remaining || 'left'}` 
                                  : `${t.window_length || 'Length'}: ${durationText}`}
                              </span>
                            </div>
                          </div>
                        </div>
                      );
                    })}
                  </div>

                  {/* Enhanced Qibla Compass with Dynamic Distance Animation & Subtle Needle Glow */}
                  <QiblaCompass
                    lat={lat}
                    lng={lng}
                    compact={true}
                    onCalibrate={() => {
                      setShowCalibrationDialog(true);
                      addJniLog('Opened Hardware Magnetometer 3-Axis Calibration Dialog.');
                    }}
                  />

                  {/* Visual Moon Phase Indicator & Lunar Cycle Tracker (Placed below Compass Card) */}
                  <MoonPhaseIndicator
                    moonPhase={dailyData.moonPhase || calculateMoonPhase(now)}
                    hijriDate={getHijriDate(now, language)}
                  />

                  {/* ACTIVE COMPUTATIONAL PARAMETERS Card (Moved below Qibla Compass) */}
                  <div className="bg-black/40 border border-emerald-500/20 rounded-xl p-2.5 text-left space-y-1.5 shadow-sm">
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-1.5">
                        <Sliders className="w-3 h-3 text-emerald-400" />
                        <span className="text-[7.5px] font-black uppercase tracking-wider text-emerald-400">
                          {t.active_params_title || 'Active Computational Parameters'}
                        </span>
                      </div>
                      <button
                        type="button"
                        onClick={() => setPhoneScreenTab('params')}
                        className="text-[7.5px] font-black text-emerald-400 hover:text-emerald-300 flex items-center gap-0.5 transition-colors"
                      >
                        <span>{t.params_configure_btn || 'Configure'}</span>
                        <span>→</span>
                      </button>
                    </div>
                    <div className="text-[9px] text-slate-200 font-bold flex items-center justify-between">
                      <span className="truncate pr-1">
                        {METHOD_DETAILS[methodKey]?.name || methodKey} &bull; {asrMadhab === 'hanafi' ? (t.params_hanafi_madhab || 'Hanafi (2x Shadow)') : (t.params_standard_madhab || "Standard (Shafi'i 1x Shadow)")}
                      </span>
                    </div>
                  </div>

                  {/* Active Starting Location HUD card */}
                  <div className="bg-black/40 border border-white/10 rounded-xl p-3 text-left space-y-2">
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-1.5">
                        <MapPin className="w-3.5 h-3.5 text-emerald-400" />
                        <span className="text-[8px] font-black text-slate-300 uppercase tracking-wider">
                          {t.location_basis_title || 'Active Starting Basis'}
                        </span>
                      </div>
                      <span className="text-[7px] font-black uppercase tracking-wider px-1.5 py-0.5 rounded bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 flex items-center gap-1">
                        <span className="w-1 h-1 rounded-full bg-emerald-400 animate-pulse" />
                        {t.saved_on_exit || 'Saved on Exit'}
                      </span>
                    </div>
                    <div>
                      <p className="font-extrabold text-xs text-white truncate">{placeName}</p>
                      <p className="font-mono text-[9px] text-emerald-400 font-bold mt-0.5">
                        {lat.toFixed(4)}°N, {lng.toFixed(4)}°E
                      </p>
                    </div>
                    <div className="flex items-center gap-1.5 pt-1 border-t border-white/5">
                      <button
                        onClick={() => setPhoneScreenTab('map')}
                        className="flex-grow text-[8px] font-black uppercase tracking-wider py-1 px-2 rounded bg-white/5 hover:bg-white/10 text-slate-200 border border-white/10 transition-colors text-center"
                      >
                        {t.location_change_btn || 'Change Location'}
                      </button>
                      <button
                        onClick={handleResetToMecca}
                        className="text-[8px] font-black uppercase tracking-wider py-1 px-2 rounded bg-emerald-500/10 hover:bg-emerald-500/20 text-emerald-400 border border-emerald-500/20 transition-colors text-center shrink-0"
                        title="Reset to default Mecca coords"
                      >
                        {t.location_reset_mecca || 'Reset Mecca'}
                      </button>
                    </div>
                  </div>

                  {/* Prayer Alerts Summary Quick Card */}
                  <div className="bg-black/40 border border-white/10 rounded-xl p-3 text-left space-y-2">
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-1.5">
                        <Bell className="w-3.5 h-3.5 text-amber-400" />
                        <span className="text-[8px] font-black text-slate-300 uppercase tracking-wider">
                          {t.alerts_title || 'Prayer Alerts & Sounds'}
                        </span>
                      </div>
                      <span className="text-[7.5px] font-black uppercase px-1.5 py-0.5 rounded bg-amber-500/15 text-amber-300 border border-amber-500/30">
                        {(Object.values(prayerAlerts) as PrayerAlertConfig[]).filter((a) => a.enabled).length} {t.alerts_active_badge || 'of 5 Active'}
                      </span>
                    </div>

                    <div className="flex items-center justify-between pt-1 border-t border-white/5">
                      <button
                        type="button"
                        onClick={() => setPhoneScreenTab('alerts')}
                        className="text-[8px] font-black uppercase tracking-wider py-1 px-2.5 rounded bg-amber-500/10 hover:bg-amber-500/20 text-amber-300 border border-amber-500/30 transition-colors flex items-center gap-1"
                      >
                        <span>{t.alerts_configure_btn || 'Configure Sounds'}</span>
                        <span>→</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => handleTriggerTestNotification(nextPrayer.id.toLowerCase() in prayerAlerts ? nextPrayer.id.toLowerCase() : 'fajr')}
                        className="text-[8px] font-black uppercase tracking-wider py-1 px-2.5 rounded bg-emerald-500/10 hover:bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 transition-colors flex items-center gap-1"
                      >
                        <Volume2 className="w-2.5 h-2.5" />
                        <span>{t.alerts_test_adhan || 'Test Next Adhan'}</span>
                      </button>
                    </div>
                  </div>
                </div>
              )}

              {/* Screen Tab: Prayer Alerts Settings */}
              {phoneScreenTab === 'alerts' && (
                <div className="animate-fade-in text-left">
                  <PrayerAlertsSettings
                    alerts={prayerAlerts}
                    onToggleAlert={handleToggleAlert}
                    onSelectSound={handleSelectSound}
                    onToggleVibrate={handleToggleVibrate}
                    onSetAllAlerts={handleSetAllAlerts}
                    onTestNotification={handleTriggerTestNotification}
                    compact={true}
                  />
                </div>
              )}

              {/* Screen Tab: Map & Coordinates Select */}
              {phoneScreenTab === 'map' && (
                <div className="space-y-3 animate-fade-in text-left">
                  {/* Geographic Name Search Bar */}
                  <div className="bg-black/40 border border-white/10 rounded-xl p-2.5 space-y-1.5 shadow-sm">
                    <div className="flex items-center justify-between">
                      <label htmlFor="phone-geo-search" className="text-[8.5px] font-black uppercase tracking-wider text-emerald-400 flex items-center gap-1">
                        <Search className="w-3 h-3 text-emerald-400" />
                        <span>{t.search_title || 'Search Geographic Name / City'}</span>
                      </label>
                      <span className="text-[7.5px] text-slate-500 font-mono">e.g. Mt. Rainier, WA</span>
                    </div>

                    <form onSubmit={handlePhoneMapSearch} className="flex items-center gap-1.5">
                      <div className="relative flex-grow">
                        <input
                          id="phone-geo-search"
                          type="text"
                          className="w-full bg-[#0d1222] border border-white/10 rounded-lg pl-6 pr-2 py-1.5 text-[9.5px] text-slate-200 placeholder:text-slate-500 focus:border-emerald-400 outline-none font-medium"
                          placeholder={t.search_placeholder || 'Enter city, mountain, address...'}
                          value={mapSearchText}
                          onChange={(e) => setMapSearchText(e.target.value)}
                        />
                        <Search className="w-3 h-3 text-slate-500 absolute left-2 top-2" />
                      </div>
                      <button
                        type="submit"
                        disabled={isMapSearching || !mapSearchText.trim()}
                        className="bg-emerald-600 hover:bg-emerald-500 disabled:bg-slate-800 disabled:text-slate-500 text-white font-bold text-[8.5px] px-2.5 py-1.5 rounded-lg transition-all flex items-center gap-1 shrink-0 active:scale-95 shadow-sm"
                      >
                        {isMapSearching ? (
                          <>
                            <Loader2 className="w-2.5 h-2.5 animate-spin" />
                            <span>{t.search_searching || 'Finding...'}</span>
                          </>
                        ) : (
                          <span>{t.search_btn || 'Find'}</span>
                        )}
                      </button>
                    </form>

                    {mapSearchError && (
                      <div className="text-[8px] text-rose-400 bg-rose-500/10 border border-rose-500/20 px-2 py-1 rounded-md">
                        {mapSearchError}
                      </div>
                    )}
                  </div>

                  {/* Active Address HUD & Quick Bookmark */}
                  <div className="bg-black/30 border border-white/5 p-2.5 rounded-xl space-y-1.5">
                    <div className="flex items-center justify-between border-b border-white/5 pb-1">
                      <div className="flex items-center gap-1">
                        <MapPin className="w-3.5 h-3.5 text-emerald-400" />
                        <span className="text-[9.5px] font-extrabold text-slate-200">
                          {t.interactive_map_title || 'Interactive Location Map'}
                        </span>
                      </div>
                      
                      {/* 1-Click Bookmark / Save Button */}
                      {savedLocations.some(
                        (loc) => Math.abs(loc.lat - lat) < 0.001 && Math.abs(loc.lng - lng) < 0.001
                      ) ? (
                        <span className="text-[8px] font-bold text-emerald-400 bg-emerald-500/10 border border-emerald-500/30 px-2 py-0.5 rounded-md flex items-center gap-1">
                          <Check className="w-2.5 h-2.5" />
                          <span>Saved in Places</span>
                        </span>
                      ) : (
                        <button
                          type="button"
                          onClick={() => handleSaveLocation(placeName, lat, lng)}
                          className="text-[8px] font-bold text-amber-300 hover:text-amber-200 bg-amber-500/15 hover:bg-amber-500/25 border border-amber-500/30 px-2 py-0.5 rounded-md flex items-center gap-1 transition-all active:scale-95 shadow-sm"
                          title="Bookmark this location to Saved Places"
                        >
                          <Bookmark className="w-2.5 h-2.5" />
                          <span>+ Save to Places</span>
                        </button>
                      )}
                    </div>
                    <AddressHud placeName={placeName} lat={lat} lng={lng} />
                  </div>

                  {/* Embedded Map selector */}
                  <div className="overflow-hidden rounded-xl border border-white/10 [color:initial]">
                    <MapSelector lat={lat} lng={lng} onLocationSelect={handleLocationUpdate} />
                  </div>

                  {/* Coordinates Entry block */}
                  <div className="bg-[#020617] p-2.5 rounded-xl border border-white/5 space-y-2">
                    <span className="text-[8.5px] font-bold text-slate-400 uppercase tracking-wider block">
                      {t.location_modify_coords || 'Modify Source Location Coordinates'}
                    </span>
                    <div className="grid grid-cols-2 gap-2 text-[10px]">
                      <div>
                        <label className="block text-[8px] text-slate-500 font-bold mb-0.5">
                          {t.location_latitude || 'Latitude'}
                        </label>
                        <input 
                          type="number" 
                          step="0.0001" 
                          id="manual-lat"
                          className="w-full bg-[#0d1222] border border-white/10 rounded px-2 py-1 text-slate-200 font-mono font-bold focus:border-emerald-500 outline-none" 
                          value={lat} 
                          onChange={(e) => handleLocationUpdate(parseFloat(e.target.value) || 0, lng)}
                        />
                      </div>
                      <div>
                        <label className="block text-[8px] text-slate-500 font-bold mb-0.5">
                          {t.location_longitude || 'Longitude'}
                        </label>
                        <input 
                          type="number" 
                          step="0.0001" 
                          id="manual-lng"
                          className="w-full bg-[#0d1222] border border-white/10 rounded px-2 py-1 text-slate-200 font-mono font-bold focus:border-emerald-500 outline-none" 
                          value={lng} 
                          onChange={(e) => handleLocationUpdate(lat, parseFloat(e.target.value) || 0)}
                        />
                      </div>
                    </div>
                  </div>

                  {/* SQL/Stored preferences list inside phone UI */}
                  <div className="space-y-1.5">
                    <div className="flex items-center justify-between">
                      <span className="text-[8.5px] font-bold text-slate-400 uppercase tracking-wider block">
                        {t.location_presets || 'Saved & Preselected Places'} ({savedLocations.length})
                      </span>
                      <span className="text-[7.5px] text-emerald-400/80 font-mono">SQLite Persistent</span>
                    </div>
                    <div className="max-h-32 overflow-y-auto space-y-1 pr-1">
                      {savedLocations.map((item) => {
                        const isCurrentActive =
                          Math.abs(lat - item.lat) < 0.001 && Math.abs(lng - item.lng) < 0.001;
                        return (
                          <div
                            key={item.id}
                            className={`group w-full text-left text-[9.5px] p-2 rounded-lg border transition-all flex items-center justify-between gap-1.5 ${
                              isCurrentActive
                                ? 'bg-emerald-500/15 border-emerald-400/50 text-emerald-200 shadow-sm'
                                : 'bg-black/20 border-white/5 text-slate-300 hover:bg-black/40 hover:border-white/10'
                            }`}
                          >
                            <button
                              type="button"
                              onClick={() => handleSelectLocation(item)}
                              className="flex-grow text-left truncate flex items-center gap-1.5"
                            >
                              <MapPin className={`w-3 h-3 shrink-0 ${isCurrentActive ? 'text-emerald-400' : 'text-slate-500'}`} />
                              <div className="truncate">
                                <div className="font-extrabold truncate flex items-center gap-1">
                                  <span>{item.name}</span>
                                  {isCurrentActive && (
                                    <span className="text-[7px] bg-emerald-500/25 text-emerald-300 border border-emerald-500/30 px-1 rounded uppercase font-mono">
                                      Active
                                    </span>
                                  )}
                                </div>
                                <div className="font-mono text-[7.5px] text-slate-500">
                                  {item.lat.toFixed(2)}°, {item.lng.toFixed(2)}°
                                </div>
                              </div>
                            </button>

                            {/* Delete button (except for default if desired, or all) */}
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                handleDeleteLocation(item.id);
                              }}
                              className="p-1 text-slate-500 hover:text-rose-400 hover:bg-rose-500/10 rounded transition-colors shrink-0"
                              title="Delete saved place"
                            >
                              <Trash2 className="w-2.5 h-2.5" />
                            </button>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </div>
              )}

              {/* Screen Tab: Dual Gregorian & Hijri Range Tabulation */}
              {phoneScreenTab === 'range' && (
                <div className="space-y-4 animate-fade-in text-left">
                  <div className="bg-black/30 border border-white/5 p-3 rounded-xl space-y-3">
                    <div className="flex items-center gap-1 border-b border-white/5 pb-1.5 mb-1 text-slate-200 font-extrabold text-[10px]">
                      <CalendarDays className="w-4 h-4 text-emerald-400" />
                      <span>{t.range_generator_title || 'Astronomical Range Generator'}</span>
                    </div>

                    <div className="space-y-2 text-[10px]">
                      <div className="bg-[#020617] p-2 rounded-lg border border-white/5">
                        <label htmlFor="p-start" className="block text-[8px] font-bold text-emerald-400 mb-1 uppercase tracking-widest">
                          {t.range_start_date || 'Start Gregorian Date'}
                        </label>
                        <input 
                          id="p-start"
                          type="date" 
                          className="w-full bg-[#0B0F1C] border border-white/10 rounded px-2 py-1 select-none text-slate-200 outline-none"
                          value={rangeStartStr}
                          onChange={(e) => setRangeStartStr(e.target.value)}
                        />
                        <div className="mt-1 text-[8px] text-slate-400 flex flex-col">
                          <span>🌐 {formatDateLabel(rangeStartDate, dateFormat, t.localeCode)}</span>
                          <span className="text-amber-500 font-bold">🌙 {getHijriDate(rangeStartDate, language)}</span>
                        </div>
                      </div>

                      <div className="bg-[#020617] p-2 rounded-lg border border-white/5">
                        <label htmlFor="p-end" className="block text-[8px] font-bold text-emerald-400 mb-1 uppercase tracking-widest">
                          {t.range_end_date || 'End Gregorian Date'}
                        </label>
                        <input 
                          id="p-end"
                          type="date" 
                          className="w-full bg-[#0B0F1C] border border-white/10 rounded px-2 py-1 select-none text-slate-200 outline-none"
                          value={rangeEndStr}
                          onChange={(e) => setRangeEndStr(e.target.value)}
                        />
                        <div className="mt-1 text-[8px] text-slate-400 flex flex-col">
                          <span>🌐 {formatDateLabel(rangeEndDate, dateFormat, t.localeCode)}</span>
                          <span className="text-amber-500 font-bold">🌙 {getHijriDate(rangeEndDate, language)}</span>
                        </div>
                      </div>
                    </div>
                  </div>

                  {/* Calculations generated list preview inside the phone */}
                  <div className="space-y-2">
                    <div className="flex items-center justify-between px-0.5">
                      <span className="text-[8.5px] uppercase tracking-wider font-extrabold text-slate-400 block">
                        {t.range_calculated_period || 'Calculated Period Listing'} ({dayCount} d)
                      </span>
                      <button
                        type="button"
                        onClick={() => setShowPrintableModal(true)}
                        className="flex items-center gap-1 text-[8.5px] font-bold text-amber-400 hover:text-amber-300 transition-colors"
                      >
                        <Printer className="w-2.5 h-2.5" />
                        <span>{t.export_7day_pdf || '7-Day PDF'}</span>
                      </button>
                    </div>
                    <div className="max-h-48 overflow-y-auto space-y-2 pr-1 border border-white/5 p-1 rounded-xl bg-black/40">
                      {rangeDataList.map((day) => (
                        <div key={day.date} className="bg-black/30 border border-white/5 p-2 rounded-lg text-[9px] space-y-1">
                          <div className="flex items-center justify-between border-b border-white/5 pb-1 gap-1">
                            <div className="flex items-center gap-1.5 min-w-0">
                              <span className="font-extrabold text-slate-200 truncate">{day.dateLabel.split(',').slice(0, 2).join(',')}</span>
                              <MoonPhaseIndicator
                                moonPhase={day.moonPhase || calculateMoonPhase(new Date(day.date + 'T12:00:00'))}
                                compact={true}
                              />
                            </div>
                            <span className="text-amber-400 font-black shrink-0 text-[8.5px]">{day.hijriDate || ''}</span>
                          </div>
                          
                          <div className="flex justify-between text-[7.5px] font-mono text-slate-400 gap-1 mt-0.5 select-all">
                            <span>{t.qibla_bearing || 'Qibla'}: <b className="text-amber-400">{qiblaResult.bearing}°</b></span>
                            <span>{t.prayer_fajr}: {day.prayers.find(p => p.id === 'fajr')?.formattedTime}</span>
                            <span>{t.prayer_asr}: {day.prayers.find(p => p.id === 'asr')?.formattedTime}</span>
                            <span>{t.prayer_maghrib}: {day.prayers.find(p => p.id === 'maghrib')?.formattedTime}</span>
                          </div>
                        </div>
                      ))}
                    </div>

                    {/* Dedicated Button to trigger 7-day Printable & PDF Dialog */}
                    <button
                      type="button"
                      onClick={() => setShowPrintableModal(true)}
                      className="w-full flex items-center justify-center gap-2 px-3 py-2 rounded-xl bg-gradient-to-r from-emerald-600 via-teal-600 to-emerald-500 hover:from-emerald-500 hover:to-teal-500 text-white font-black text-[9.5px] shadow-lg transition-all active:scale-95 border border-emerald-400/30 uppercase tracking-wider"
                    >
                      <Printer className="w-3.5 h-3.5 text-amber-300" />
                      <span>{t.btn_export_pdf || 'Export 7-Day PDF / Print'}</span>
                    </button>
                  </div>
                </div>
              )}

              {/* Screen Tab: Active Computational Parameters */}
              {phoneScreenTab === 'params' && (
                <div className="space-y-3.5 h-full flex flex-col animate-fade-in text-left overflow-y-auto pr-0.5">
                  <div className="bg-slate-900/40 border border-emerald-500/20 p-3 rounded-xl flex items-center justify-between">
                    <div>
                      <div className="flex items-center gap-1.5 text-[10px] text-emerald-400 font-black uppercase tracking-wider">
                        <Sliders className="w-3.5 h-3.5 text-emerald-400" />
                        <span>{t.active_params_title || 'Computational Parameters'}</span>
                      </div>
                      <p className="text-[8px] text-slate-400 mt-0.5">
                        {t.params_meeus_desc || 'Meeus Solar Ephemeris & Asr Jurisprudence'}
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => setPhoneScreenTab('dashboard')}
                      className="text-[8px] font-black bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 px-2 py-1 rounded-lg hover:bg-emerald-500/30 transition-colors"
                    >
                      {t.params_done_btn || 'Done'}
                    </button>
                  </div>

                  {/* Asr Calculation Method Selector */}
                  <div className="bg-black/40 border border-white/10 rounded-xl p-3 space-y-2.5 shadow-sm">
                    <div className="flex items-center justify-between">
                      <span className="text-[8.5px] font-black text-amber-300 uppercase tracking-wider flex items-center gap-1">
                        <span>☀️</span> {t.params_madhab_label || 'Asr School / Madhab'}
                      </span>
                      <span className="text-[7.5px] font-mono font-bold bg-amber-500/10 text-amber-300 border border-amber-500/20 px-1.5 py-0.5 rounded">
                        {asrMadhab === 'hanafi' ? '2x Shadow' : '1x Shadow'}
                      </span>
                    </div>

                    <div className="grid grid-cols-1 gap-2">
                      {/* Standard Option */}
                      <button
                        type="button"
                        onClick={() => handleAsrMadhabChange('standard')}
                        className={`p-2.5 rounded-xl border text-left transition-all relative ${
                          asrMadhab === 'standard'
                            ? 'bg-emerald-500/15 border-emerald-400/60 shadow-sm'
                            : 'bg-black/20 border-white/5 hover:bg-black/40 text-slate-400'
                        }`}
                      >
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-1.5">
                            <div className={`w-3.5 h-3.5 rounded-full border flex items-center justify-center ${
                              asrMadhab === 'standard' ? 'border-emerald-400 bg-emerald-400' : 'border-slate-500'
                            }`}>
                              {asrMadhab === 'standard' && <Check className="w-2.5 h-2.5 text-black stroke-[3]" />}
                            </div>
                            <span className={`text-[9.5px] font-black ${asrMadhab === 'standard' ? 'text-emerald-300' : 'text-slate-200'}`}>
                              {t.params_standard_madhab || "Standard (Shafi'i, Maliki, Hanbali)"}
                            </span>
                          </div>
                          <span className="text-[9px] font-mono font-black text-emerald-400">
                            {standardAsrTime}
                          </span>
                        </div>
                        <p className="text-[7.5px] text-slate-400 mt-1 pl-5">
                          {t.params_standard_desc || 'Shadow = 1x object length + noon shadow. Earlier Asr time.'}
                        </p>
                      </button>

                      {/* Hanafi Option */}
                      <button
                        type="button"
                        onClick={() => handleAsrMadhabChange('hanafi')}
                        className={`p-2.5 rounded-xl border text-left transition-all relative ${
                          asrMadhab === 'hanafi'
                            ? 'bg-emerald-500/15 border-emerald-400/60 shadow-sm'
                            : 'bg-black/20 border-white/5 hover:bg-black/40 text-slate-400'
                        }`}
                      >
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-1.5">
                            <div className={`w-3.5 h-3.5 rounded-full border flex items-center justify-center ${
                              asrMadhab === 'hanafi' ? 'border-emerald-400 bg-emerald-400' : 'border-slate-500'
                            }`}>
                              {asrMadhab === 'hanafi' && <Check className="w-2.5 h-2.5 text-black stroke-[3]" />}
                            </div>
                            <span className={`text-[9.5px] font-black ${asrMadhab === 'hanafi' ? 'text-emerald-300' : 'text-slate-200'}`}>
                              {t.params_hanafi_madhab || 'Hanafi Jurisprudence'}
                            </span>
                          </div>
                          <span className="text-[9px] font-mono font-black text-emerald-400">
                            {hanafiAsrTime}
                          </span>
                        </div>
                        <p className="text-[7.5px] text-slate-400 mt-1 pl-5">
                          {t.params_hanafi_desc || 'Shadow = 2x object length + noon shadow. Later Asr time.'}
                        </p>
                      </button>
                    </div>
                  </div>

                  {/* Authority Method Selection */}
                  <div className="bg-black/40 border border-white/10 rounded-xl p-3 space-y-2 shadow-sm">
                    <span className="text-[8.5px] font-black text-emerald-300 uppercase tracking-wider block">
                      {t.params_method_label || 'Authority Method Preset'}
                    </span>
                    <select
                      className="w-full text-[9.5px] bg-[#030712] border border-white/10 hover:border-emerald-500 rounded-lg px-2.5 py-2 outline-none focus:border-emerald-500 text-slate-200 font-semibold transition-all"
                      value={methodKey}
                      onChange={(e) => handleMethodKeyChange(e.target.value as CalcMethodKey)}
                    >
                      {Object.entries(METHOD_DETAILS).map(([key, details]) => (
                        <option key={key} value={key}>
                          {details.name}
                        </option>
                      ))}
                    </select>
                    <p className="text-[7.5px] text-slate-400 font-mono">
                      {METHOD_DETAILS[methodKey]?.desc}
                    </p>
                  </div>

                  {/* Time Format Toggle & Quick Reset */}
                  <div className="bg-black/40 border border-white/10 rounded-xl p-3 flex items-center justify-between">
                    <div>
                      <span className="text-[8.5px] font-black text-slate-300 uppercase tracking-wider block">{t.clock_format || 'Clock Format'}</span>
                      <span className="text-[8px] text-slate-400">{use24h ? (t.clock_24h || '24-Hour Military') : (t.clock_12h || '12-Hour AM/PM')}</span>
                    </div>
                    <button
                      type="button"
                      onClick={() => setUse24h(!use24h)}
                      className="text-[8px] font-black px-2.5 py-1 rounded-lg bg-emerald-500/15 border border-emerald-400/40 text-emerald-300 hover:bg-emerald-500/25 transition-colors"
                    >
                      {t.clock_toggle || 'Toggle'} {use24h ? '12h' : '24h'}
                    </button>
                  </div>
                </div>
              )}

              {/* Screen Tab: JNI Emulator Console logs */}
              {phoneScreenTab === 'jni' && (
                <div className="space-y-3 h-full flex flex-col animate-fade-in text-left">
                  <div className="bg-slate-900/30 border border-[#a7f3d0]/10 p-3 rounded-xl">
                    <div className="flex items-center gap-1.5 text-[10px] text-[#a7f3d0] font-black uppercase tracking-wider">
                      <Terminal className="w-3.5 h-3.5 text-emerald-400" />
                      <span>{t.jni_recalc_title || 'JNI Bridge Recalculations'}</span>
                    </div>
                    <p className="text-[8.5px] text-slate-400 mt-1">
                      {t.jni_recalc_desc || 'See live event logging as the virtual Android phone executes native Go Meeus functions via JNI wrappers.'}
                    </p>
                  </div>

                  <div className="flex-grow flex flex-col bg-[#020510] border border-white/10 rounded-xl overflow-hidden shadow-2xl">
                    <div className="bg-slate-950 px-3 py-1.5 border-b border-white/5 text-[8.5px] font-mono font-bold text-emerald-400 flex justify-between items-center select-none">
                      <span>{t.jni_trace_monitor || 'JNI TRACE MONITOR'}</span>
                      <button 
                        onClick={() => setJniLogs([])}
                        className="text-[8px] build-btn uppercase text-slate-400 hover:text-white transition-colors"
                      >
                        {t.jni_clear_console || 'Clear console'}
                      </button>
                    </div>
                    
                    <div className="flex-grow overflow-y-auto p-2.5 font-mono text-[8px] space-y-1.5 pr-1 select-all scrollbar-thin">
                      {jniLogs.length === 0 ? (
                        <div className="text-slate-600 italic text-center pt-8">
                          {t.jni_empty_logs || 'No JNI Calls routed yet. Perform location or date parameter updates to stream transactions.'}
                        </div>
                      ) : (
                        jniLogs.map((log, idx) => (
                          <div 
                            key={idx} 
                            className={`leading-relaxed ${
                              idx === 0 ? 'text-[#34d399] font-black' : 'text-slate-400'
                            }`}
                          >
                            {log}
                          </div>
                        ))
                      )}
                    </div>
                  </div>
                </div>
              )}

              {/* Screen Tab: About Awkat AlSalah with 2D Dark Green to Light Green Gradient */}
              {phoneScreenTab === 'about' && (
                <div 
                  className="rounded-2xl p-4 text-white space-y-3.5 animate-fade-in shadow-inner text-left overflow-y-auto border border-emerald-300/20"
                  style={{
                    background: 'linear-gradient(145deg, #022c22 0%, #064e3b 40%, #047857 75%, #10b981 100%)',
                  }}
                >
                  {/* Header */}
                  <div className="text-center space-y-1 pb-2.5 border-b border-emerald-300/20">
                    <span className="text-2xl block">🕌</span>
                    <h3 className="text-base font-black text-white tracking-tight">
                      {t.phone_about_header || 'Awkat AlSalah'}
                    </h3>
                    <p className="text-[10px] font-bold text-emerald-200 tracking-wider uppercase">
                      {t.phone_about_sub || 'Islamic Prayer Times'}
                    </p>
                    <span className="inline-block text-[7.5px] px-2 py-0.5 rounded-full bg-black/30 text-emerald-300 border border-emerald-300/20 font-mono">
                      {t.phone_about_build || 'v1.0.0 • Pixel 7 Pro Build'}
                    </span>
                  </div>

                  {/* Acknowledgements */}
                  <div className="bg-black/30 rounded-xl p-2.5 space-y-1.5 border border-emerald-300/15">
                    <span className="text-[8px] font-black text-amber-300 uppercase tracking-wider block">
                      {t.phone_acknowledgements || 'Acknowledgements'}
                    </span>
                    <p className="text-[9.5px] leading-snug text-emerald-50">
                      {t.phone_ack_meeus || 'Jean Meeus: Astronomical solar declination, equation of time, and ephemeris algorithms.'}
                    </p>
                    <p className="text-[9.5px] leading-snug text-emerald-50">
                      {t.phone_ack_android || 'Android Studio: Modern Jetpack Compose, Kotlin runtime, and Google Tensor tooling.'}
                    </p>
                  </div>

                  {/* Permissions & Data Notice */}
                  <div className="bg-black/30 rounded-xl p-2.5 space-y-1.5 border border-emerald-300/15">
                    <span className="text-[8px] font-black text-emerald-300 uppercase tracking-wider block">
                      {t.about_permissions_title || 'Permissions & Data Notice'}
                    </span>
                    <div className="space-y-1 text-[9px] text-emerald-100">
                      <div>📍 <strong>{t.location_latitude || 'Location'}:</strong> {t.about_perm_location_desc || 'Computes solar angles & Qibla distance.'}</div>
                      <div>🔔 <strong>{t.about_perm_alarms_label || 'Alarms:'}</strong> {t.about_perm_alarms_desc || 'Schedules exact Adhan reminders.'}</div>
                      <div>🧭 <strong>{t.about_perm_sensors_label || 'Sensors:'}</strong> {t.about_perm_sensors_desc || 'Live magnetometer Qibla compass needle.'}</div>
                      <div>🔒 <strong>{t.about_perm_private_label || '100% Private:'}</strong> {t.about_perm_private_desc || 'Data stored purely on-device.'}</div>
                    </div>
                  </div>

                  {/* Support Contact */}
                  <div className="bg-black/30 rounded-xl p-2.5 border border-emerald-300/15 space-y-1">
                    <span className="text-[8px] font-black text-emerald-300 uppercase tracking-wider block">
                      {t.phone_support_contact || 'Support Contact'}
                    </span>
                    <a 
                      href="mailto:support@parkcircus.org" 
                      className="text-white hover:text-amber-300 font-mono font-bold text-[10px] underline block"
                    >
                      support@parkcircus.org
                    </a>
                  </div>

                  {/* Copyright */}
                  <div className="text-center pt-2 border-t border-emerald-300/20 text-[8.5px] text-emerald-200 font-semibold space-y-0.5">
                    <p>&copy; {new Date().getFullYear()} ParkCircus Productions</p>
                    <p className="text-[8px] text-emerald-300/80">{t.phone_copyright || 'All Rights Reserved.'}</p>
                  </div>
                </div>
              )}

            </div>

            {/* Simulated Android Navigation Home Pill button bar */}
            <div className="bg-[#020617] h-12 flex items-center justify-around border-t border-white/5 select-none relative px-1">
              {/* Home tab button */}
              <button 
                type="button"
                onClick={() => setPhoneScreenTab('dashboard')}
                className={`flex flex-col items-center justify-center gap-0.5 text-[8px] uppercase font-black tracking-wider w-9 transition-colors ${phoneScreenTab === 'dashboard' ? 'text-emerald-400' : 'text-slate-500 hover:text-slate-300'}`}
              >
                <span className="text-xs">🕌</span>
                <span>{t.nav_hub || 'Hub'}</span>
              </button>

              {/* Alerts tab button */}
              <button 
                type="button"
                onClick={() => setPhoneScreenTab('alerts')}
                className={`flex flex-col items-center justify-center gap-0.5 text-[8px] uppercase font-black tracking-wider w-9 transition-colors relative ${phoneScreenTab === 'alerts' ? 'text-amber-400' : 'text-slate-500 hover:text-slate-300'}`}
              >
                <span className="text-xs">🔔</span>
                <span>{t.nav_alerts || 'Alerts'}</span>
                {(Object.values(prayerAlerts) as PrayerAlertConfig[]).some((a) => a.enabled) && (
                  <span className="absolute top-1 right-1.5 w-1.5 h-1.5 rounded-full bg-amber-400" />
                )}
              </button>

              {/* Map tab button */}
              <button 
                type="button"
                onClick={() => setPhoneScreenTab('map')}
                className={`flex flex-col items-center justify-center gap-0.5 text-[8px] uppercase font-black tracking-wider w-9 transition-colors ${phoneScreenTab === 'map' ? 'text-emerald-400' : 'text-slate-500 hover:text-slate-300'}`}
              >
                <span className="text-xs">🗺️</span>
                <span>{t.nav_map || 'Map'}</span>
              </button>

              {/* Range tab button */}
              <button 
                type="button"
                onClick={() => setPhoneScreenTab('range')}
                className={`flex flex-col items-center justify-center gap-0.5 text-[8px] uppercase font-black tracking-wider w-8 transition-colors ${phoneScreenTab === 'range' ? 'text-emerald-400' : 'text-slate-500 hover:text-slate-300'}`}
              >
                <span className="text-xs">📅</span>
                <span>{t.nav_range || 'Range'}</span>
              </button>

              {/* Params tab button */}
              <button 
                type="button"
                onClick={() => setPhoneScreenTab('params')}
                className={`flex flex-col items-center justify-center gap-0.5 text-[8px] uppercase font-black tracking-wider w-8 transition-colors ${phoneScreenTab === 'params' ? 'text-emerald-400' : 'text-slate-500 hover:text-slate-300'}`}
              >
                <span className="text-xs">⚙️</span>
                <span>{t.nav_params || 'Params'}</span>
              </button>

              {/* About tab button */}
              <button 
                type="button"
                onClick={() => setPhoneScreenTab('about')}
                className={`flex flex-col items-center justify-center gap-0.5 text-[8px] uppercase font-black tracking-wider w-8 transition-colors ${phoneScreenTab === 'about' ? 'text-emerald-300' : 'text-slate-500 hover:text-slate-300'}`}
              >
                <span className="text-xs">ℹ️</span>
                <span>{t.nav_about || 'About'}</span>
              </button>

              {/* JNI debug tab button */}
              <button 
                type="button"
                onClick={() => setPhoneScreenTab('jni')}
                className={`flex flex-col items-center justify-center gap-0.5 text-[8px] uppercase font-black tracking-wider w-8 transition-colors ${phoneScreenTab === 'jni' ? 'text-emerald-400' : 'text-slate-500 hover:text-slate-300'}`}
              >
                <span className="text-xs">💻</span>
                <span>{t.nav_jni || 'JNI'}</span>
              </button>
            </div>
          </div>
        </section>

        {/* RIGHT COLUMN: The Architecture Studio & Code Explorer (Grid: 7) */}
        <section className="lg:col-span-7 space-y-6">

          {/* Dedicated Prayer Alerts & Notification Audio Studio Card */}
          <div className="bg-white/5 border border-white/10 rounded-2xl p-5 shadow-sm space-y-4 text-left">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 border-b border-white/5 pb-3">
              <div className="flex items-center gap-2">
                <div className="p-1.5 bg-amber-500/10 text-amber-400 rounded-lg border border-amber-500/20">
                  <Bell className="w-4 h-4" />
                </div>
                <div>
                  <h3 className="text-sm font-black text-white uppercase tracking-tight">
                    {t.alerts_card_title || 'Prayer Alerts & Notification Audio'}
                  </h3>
                  <p className="text-[10px] text-slate-400">
                    {t.alerts_card_subtitle || 'Configure exact system reminders, high-importance channels, and distinctive adhan recitations'}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <span className="text-[8px] font-black uppercase tracking-wider px-2 py-0.5 rounded-full bg-amber-500/20 text-amber-300 border border-amber-500/30 flex items-center gap-1">
                  <span className="w-1.5 h-1.5 rounded-full bg-amber-400 animate-pulse" />
                  Exact AlarmManager
                </span>
              </div>
            </div>

            {/* Render full-sized prayer alerts settings component */}
            <PrayerAlertsSettings
              alerts={prayerAlerts}
              onToggleAlert={handleToggleAlert}
              onSelectSound={handleSelectSound}
              onToggleVibrate={handleToggleVibrate}
              onSetAllAlerts={handleSetAllAlerts}
              onTestNotification={handleTriggerTestNotification}
              compact={false}
            />
          </div>

          {/* Persistent Location & City Geocoder Controller */}
          <div className="bg-white/5 border border-white/10 rounded-2xl p-5 shadow-sm space-y-4 text-left">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 border-b border-white/5 pb-3">
              <div className="flex items-center gap-2">
                <div className="p-1.5 bg-emerald-500/10 text-emerald-400 rounded-lg border border-emerald-500/20">
                  <MapPin className="w-4 h-4" />
                </div>
                <div>
                  <h3 className="text-sm font-black text-white uppercase tracking-tight">
                    {t.location_active_starting || 'Active Starting Location'}
                  </h3>
                  <p className="text-[10px] text-slate-400">
                    {t.location_active_desc || 'Persisted across app exit/launch and used as calculation basis'}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <span className="text-[8px] font-black uppercase tracking-wider px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 flex items-center gap-1">
                  <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                  {t.saved_on_exit || 'Saved on Exit'}
                </span>
                <button
                  onClick={handleResetToMecca}
                  className="text-[9px] font-extrabold uppercase px-2.5 py-1 rounded-lg bg-white/5 hover:bg-white/10 text-slate-300 border border-white/10 transition-colors"
                >
                  {t.location_reset_mecca || 'Reset Mecca'}
                </button>
              </div>
            </div>

            {/* Quick Geocoder Search & Saved Places Grid */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <SearchAndGeocode
                currentLat={lat}
                currentLng={lng}
                onLocationSelect={handleLocationUpdate}
              />
              <SavedPlaces
                currentLat={lat}
                currentLng={lng}
                currentPlaceName={placeName}
                savedLocations={savedLocations}
                onSaveLocation={handleSaveLocation}
                onDeleteLocation={handleDeleteLocation}
                onSelectLocation={handleSelectLocation}
              />
            </div>
          </div>
          
          {/* Universal System Configurations */}
          <div className="bg-white/5 border border-white/10 rounded-2xl p-5 shadow-sm space-y-5 text-left">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 border-b border-white/5 pb-3">
              <div className="flex items-center gap-2">
                <div className="p-1.5 bg-emerald-500/10 text-emerald-400 rounded-lg border border-emerald-500/20">
                  <Sliders className="w-5 h-5 text-emerald-400" />
                </div>
                <div>
                  <h3 className="text-sm font-black text-white uppercase tracking-tight">
                    {t.params_card_title || 'Active Computational Engine Parameters'}
                  </h3>
                  <p className="text-[10px] text-slate-400">
                    {t.params_card_subtitle || 'Jean Meeus solar ephemeris calculations, twilight angles & Asr shadow jurisprudence'}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-1.5">
                <span className="text-[8.5px] font-mono font-bold px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-300 border border-emerald-500/20">
                  Asr: {asrMadhab === 'hanafi' ? 'Hanafi (2x)' : 'Standard (1x)'}
                </span>
                <span className="text-[8.5px] font-mono font-bold px-2 py-0.5 rounded-full bg-blue-500/10 text-blue-300 border border-blue-500/20">
                  {methodKey}
                </span>
              </div>
            </div>

            {/* Asr Calculation Method Selector (Standard vs Hanafi) */}
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <div className="space-y-0.5">
                  <span className="text-xs font-black text-white uppercase tracking-wider flex items-center gap-1.5">
                    <span>☀️</span> {t.params_madhab_label || 'Asr Calculation Method (Jurisprudential Shadow Multiplier)'}
                  </span>
                  <p className="text-[10.5px] text-slate-400">
                    {t.params_standard_desc || 'Select shadow ratio determining the start of Asr prayer.'}
                  </p>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
                {/* Standard Card */}
                <button
                  type="button"
                  onClick={() => handleAsrMadhabChange('standard')}
                  className={`p-4 rounded-xl border text-left transition-all relative cursor-pointer ${
                    asrMadhab === 'standard'
                      ? 'bg-emerald-500/15 border-emerald-400/70 shadow-lg ring-1 ring-emerald-400/30'
                      : 'bg-black/30 border-white/10 hover:border-white/20 text-slate-400 hover:bg-black/50'
                  }`}
                >
                  <div className="flex items-start justify-between">
                    <div className="flex items-center gap-2">
                      <div className={`w-4 h-4 rounded-full border flex items-center justify-center ${
                        asrMadhab === 'standard' ? 'border-emerald-400 bg-emerald-400' : 'border-slate-500'
                      }`}>
                        {asrMadhab === 'standard' && <Check className="w-3 h-3 text-black stroke-[3]" />}
                      </div>
                      <div>
                        <span className={`text-xs font-black block ${asrMadhab === 'standard' ? 'text-white' : 'text-slate-200'}`}>
                          {t.params_standard_madhab || "Standard (Shafi'i, Maliki, Hanbali)"}
                        </span>
                        <span className="text-[9.5px] text-emerald-400 font-bold uppercase tracking-wider">
                          {t.params_standard_badge || '1x Shadow Factor (Dominant Majority)'}
                        </span>
                      </div>
                    </div>
                    <div className="text-right">
                      <span className="text-xs font-mono font-black text-emerald-400 bg-emerald-500/10 px-2 py-0.5 rounded border border-emerald-500/20">
                        {standardAsrTime}
                      </span>
                    </div>
                  </div>

                  <div className="mt-3 pt-2 border-t border-white/5 text-[10px] text-slate-400 space-y-1">
                    <p className="font-mono text-slate-300">
                      <strong>Formula:</strong> Shadow length = 1 &times; Object height + Noon shadow
                    </p>
                    <p className="text-slate-400">
                      {t.params_standard_desc || "Earlier Asr entry time practiced in standard Shafi'i, Maliki, Hanbali, and Ja'fari jurisprudence."}
                    </p>
                  </div>
                </button>

                {/* Hanafi Card */}
                <button
                  type="button"
                  onClick={() => handleAsrMadhabChange('hanafi')}
                  className={`p-4 rounded-xl border text-left transition-all relative cursor-pointer ${
                    asrMadhab === 'hanafi'
                      ? 'bg-emerald-500/15 border-emerald-400/70 shadow-lg ring-1 ring-emerald-400/30'
                      : 'bg-black/30 border-white/10 hover:border-white/20 text-slate-400 hover:bg-black/50'
                  }`}
                >
                  <div className="flex items-start justify-between">
                    <div className="flex items-center gap-2">
                      <div className={`w-4 h-4 rounded-full border flex items-center justify-center ${
                        asrMadhab === 'hanafi' ? 'border-emerald-400 bg-emerald-400' : 'border-slate-500'
                      }`}>
                        {asrMadhab === 'hanafi' && <Check className="w-3 h-3 text-black stroke-[3]" />}
                      </div>
                      <div>
                        <span className={`text-xs font-black block ${asrMadhab === 'hanafi' ? 'text-white' : 'text-slate-200'}`}>
                          {t.params_hanafi_madhab || 'Hanafi Jurisprudence'}
                        </span>
                        <span className="text-[9.5px] text-amber-400 font-bold uppercase tracking-wider">
                          {t.params_hanafi_badge || '2x Shadow Factor (Imam Abu Hanifa)'}
                        </span>
                      </div>
                    </div>
                    <div className="text-right">
                      <span className="text-xs font-mono font-black text-amber-400 bg-amber-500/10 px-2 py-0.5 rounded border border-amber-500/20">
                        {hanafiAsrTime}
                      </span>
                    </div>
                  </div>

                  <div className="mt-3 pt-2 border-t border-white/5 text-[10px] text-slate-400 space-y-1">
                    <p className="font-mono text-slate-300">
                      <strong>Formula:</strong> Shadow length = 2 &times; Object height + Noon shadow
                    </p>
                    <p className="text-slate-400">
                      {t.params_hanafi_desc || 'Later Asr entry time practiced in Hanafi jurisprudence across South Asia, Turkey, Central Asia & Levant.'}
                    </p>
                  </div>
                </button>
              </div>

              {/* Dynamic Comparison Live Banner */}
              <div className="bg-black/40 border border-white/10 rounded-xl p-3 flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs">
                <div className="flex items-center gap-2">
                  <span className="text-emerald-400 font-black">⚡ {t.params_live_calc || 'Live Calculation'}:</span>
                  <span className="text-slate-300">
                    Active Asr is set to <strong>{asrMadhab === 'hanafi' ? 'Hanafi (2x)' : 'Standard (1x)'}</strong> &rarr; <b className="text-white">{dailyData.prayers.find(p => p.id === 'asr')?.formattedTime}</b>
                  </span>
                </div>
                <div className="text-[11px] text-slate-400 font-mono">
                  Standard: <span className="text-emerald-300 font-bold">{standardAsrTime}</span> | Hanafi: <span className="text-amber-300 font-bold">{hanafiAsrTime}</span>
                </div>
              </div>
            </div>

            {/* Authority Method & Core Clock Controls */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-2 border-t border-white/5">
              <div>
                <label htmlFor="global-method-select" className="block text-[9px] font-black text-slate-400 uppercase tracking-widest mb-1.5">
                  {t.params_method_label || 'Authority Method Preset'}
                </label>
                <select
                  id="global-method-select"
                  className="w-full text-xs bg-[#030712] border border-white/10 hover:border-emerald-500 rounded-xl px-3 py-2.5 outline-none focus:border-emerald-500 text-slate-200 font-semibold transition-all"
                  value={methodKey}
                  onChange={(e) => handleMethodKeyChange(e.target.value as CalcMethodKey)}
                >
                  {Object.entries(METHOD_DETAILS).map(([key, details]) => (
                    <option key={key} value={key}>
                      {details.name}
                    </option>
                  ))}
                </select>
                <p className="text-[9.5px] text-slate-400 mt-1.5 font-mono">
                  {METHOD_DETAILS[methodKey]?.desc}
                </p>
              </div>

              <div>
                <span className="block text-[9px] font-black text-slate-400 uppercase tracking-widest mb-1.5">
                  {t.clock_format || 'Astronomical Core Clock & Timepiece'}
                </span>
                <div className="flex items-center gap-2">
                  <button 
                    onClick={() => {
                      setUse24h(!use24h);
                      addJniLog(`Swapped timepiece representation to ${!use24h ? '24h Military' : '12h Standard'}`);
                    }}
                    className={`flex-grow text-xs font-black rounded-xl py-2.5 border transition-all text-center ${use24h ? 'bg-emerald-500/10 border-emerald-400/50 text-emerald-400' : 'bg-[#030712] border-white/10 text-slate-400 hover:text-white'}`}
                  >
                    {use24h ? (t.clock_24h || '24 Hour Format') : (t.clock_12h || '12 Hour Format')}
                  </button>
                  <button 
                    onClick={async () => {
                      setNtpStatus('syncing');
                      try {
                        const t0 = Date.now();
                        const res = await fetch('https://worldtimeapi.org/api/timezone/Etc/UTC');
                        const data = await res.json();
                        const t3 = Date.now();
                        const serverMs = new Date(data.utc_datetime).getTime();
                        const roundTrip = t3 - t0;
                        setRtt(roundTrip);
                        const computedOffset = serverMs + (roundTrip / 2) - t3;
                        setNtpOffset(computedOffset);
                        setNtpStatus('synced');
                        localStorage.setItem('islamic_prayer_ntp_offset', computedOffset.toString());
                        addJniLog(`NTP clock synchronized manually. Offset: ${computedOffset}ms`);
                      } catch {
                        setNtpStatus('failed');
                      }
                    }}
                    className="p-2.5 bg-[#030712] border border-white/10 rounded-xl hover:border-slate-500 transition-colors text-slate-400 hover:text-white flex items-center gap-1.5"
                    title="Manual NTP Query"
                  >
                    <RefreshCw className={`w-4 h-4 ${ntpStatus === 'syncing' ? 'animate-spin text-emerald-400' : ''}`} />
                    <span className="text-[10px] font-bold">NTP Sync</span>
                  </button>
                </div>
                <p className="text-[9.5px] text-slate-400 mt-1.5 font-mono">
                  Offset: {ntpOffset >= 0 ? '+' : ''}{Math.round(ntpOffset)}ms (RTT: {Math.round(rtt)}ms)
                </p>
              </div>
            </div>
          </div>

          {/* Architecture Summary block */}
          <div className="bg-[#0b101f] border border-white/15 rounded-2xl p-5 shadow-lg space-y-4">
            <div className="flex items-center gap-2.5">
              <div className="p-2 bg-gradient-to-br from-emerald-500/20 to-teal-500/20 text-emerald-400 rounded-xl border border-emerald-500/20">
                <Cpu className="w-5 h-5" />
              </div>
              <div>
                <h3 className="text-sm font-black text-white uppercase tracking-tight">
                  {t.arch_title || 'Android Foundational Architecture'}
                </h3>
                <p className="text-[10px] text-slate-400">
                  {t.arch_subtitle || 'High-Precision native computational bridge details'}
                </p>
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs mt-2">
              <div className="bg-black/30 border border-white/5 p-3 rounded-xl space-y-1 rounded-bl-none text-left">
                <span className="text-[9px] text-[#34D399] font-black uppercase tracking-wider block">
                  {t.arch_go_title || 'Go Performance Pillar'}
                </span>
                <p className="text-[11px] text-slate-300 leading-relaxed">
                  {t.arch_go_desc || 'Computes high-speed astronomical parameters (Julian Days, Solar transit) with zero Garbarge Collection (GC) latency or JVM interpretation gaps. Easily packaged for android targets via Go Mobile toolchains.'}
                </p>
              </div>
              <div className="bg-black/30 border border-white/5 p-3 rounded-xl space-y-1 rounded-br-none text-left">
                <span className="text-[9px] text-amber-400 font-black uppercase tracking-wider block">
                  {t.arch_kotlin_title || 'Kotlin Jetpack Compose Pillar'}
                </span>
                <p className="text-[11px] text-slate-300 leading-relaxed">
                  {t.arch_kotlin_desc || 'Handles standard Material 3 styles, permissions flow, background worker routines, network SNTP time-synchronization checks (RFC 4330), and calls high performance Go functions directly via JNI libraries.'}
                </p>
              </div>
            </div>
          </div>

          {/* Tabbed Production Files Viewer Box */}
          <div className="bg-white/5 border border-white/10 rounded-2xl overflow-hidden shadow-2xl flex flex-col">
            {/* Header selection file tab list */}
            <div className="bg-black/40 border-b border-white/10 px-4 py-2 flex flex-col sm:flex-row sm:items-center justify-between gap-2 select-none">
              <div className="flex flex-wrap gap-1.5 pt-1">
                {/* Go Code Tab */}
                <button
                  onClick={() => setSelectedSourceFile('go')}
                  className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-1.5 ${
                    selectedSourceFile === 'go'
                    ? 'bg-emerald-500/10 border border-emerald-400/40 text-[#a7f3d0]'
                    : 'text-slate-400 hover:text-white border border-transparent'
                  }`}
                >
                  <span className="font-mono text-[10px] text-emerald-400">go</span>
                  <span>prayer.go</span>
                </button>

                {/* Kotlin ViewModel Tab */}
                <button
                  onClick={() => setSelectedSourceFile('kotlin_vm')}
                  className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-1.5 ${
                    selectedSourceFile === 'kotlin_vm'
                    ? 'bg-emerald-500/10 border border-emerald-400/40 text-[#a7f3d0]'
                    : 'text-slate-400 hover:text-white border border-transparent'
                  }`}
                >
                  <span className="font-mono text-[10px] text-amber-500">kt</span>
                  <span>PrayerViewModel.kt</span>
                </button>

                {/* Kotlin UI Tab */}
                <button
                  onClick={() => setSelectedSourceFile('kotlin_ui')}
                  className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-1.5 ${
                    selectedSourceFile === 'kotlin_ui'
                    ? 'bg-emerald-500/10 border border-emerald-400/40 text-[#a7f3d0]'
                    : 'text-slate-400 hover:text-white border border-transparent'
                  }`}
                >
                  <span className="font-mono text-[10px] text-amber-500">kt</span>
                  <span>MainActivity.kt</span>
                </button>

                {/* Kotlin Notification Receiver Tab */}
                <button
                  onClick={() => setSelectedSourceFile('kotlin_receiver')}
                  className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-1.5 ${
                    selectedSourceFile === 'kotlin_receiver'
                    ? 'bg-emerald-500/10 border border-emerald-400/40 text-[#a7f3d0]'
                    : 'text-slate-400 hover:text-white border border-transparent'
                  }`}
                >
                  <span className="font-mono text-[10px] text-amber-500">kt</span>
                  <span>PrayerNotificationReceiver.kt</span>
                </button>

                {/* Kotlin Scheduler Tab */}
                <button
                  onClick={() => setSelectedSourceFile('kotlin_scheduler')}
                  className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-1.5 ${
                    selectedSourceFile === 'kotlin_scheduler'
                    ? 'bg-emerald-500/10 border border-emerald-400/40 text-[#a7f3d0]'
                    : 'text-slate-400 hover:text-white border border-transparent'
                  }`}
                >
                  <span className="font-mono text-[10px] text-amber-500">kt</span>
                  <span>PrayerScheduler.kt</span>
                </button>
              </div>

              {/* Code actions panel */}
              <div className="flex items-center gap-2 self-end sm:self-auto">
                <button
                  onClick={handleCopyCode}
                  className="px-2.5 py-1.5 bg-[#030712] border border-white/10 hover:border-emerald-500 rounded-lg text-xs font-bold text-slate-300 hover:text-white transition-all flex items-center gap-1"
                  title={t.code_copy || 'Copy Code'}
                >
                  {copiedState ? <Check className="w-3.5 h-3.5 text-[#34d399]" /> : <Copy className="w-3.5 h-3.5" />}
                  <span>{copiedState ? (t.code_copied || 'Copied') : (t.code_copy || 'Copy')}</span>
                </button>

                <button
                  onClick={() => handleFileDownload(sourceFileName, sourceCodeText)}
                  className="px-2.5 py-1.5 bg-[#030712] border border-white/10 hover:border-emerald-500 rounded-lg text-xs font-bold text-slate-300 hover:text-white transition-all flex items-center gap-1"
                  title={t.code_download || 'Download File'}
                >
                  <Download className="w-3.5 h-3.5 text-emerald-400" />
                  <span>{t.code_download || 'Download'}</span>
                </button>
              </div>
            </div>

            {/* Code Body Text Block representation */}
            <div className="bg-[#030712] p-5 font-mono text-[10.5px] leading-relaxed text-slate-300 overflow-x-auto max-h-[460px] text-left select-all">
              <pre className="whitespace-pre">{sourceCodeText}</pre>
            </div>

            {/* Code Bottom Details status */}
            <div className="bg-black/30 border-t border-white/10 px-5 py-2.5 text-[10px] text-slate-400 flex items-center justify-between">
              <span className="flex items-center gap-1">
                <Info className="w-3.5 h-3.5 text-emerald-400" />
                <span>{t.code_template_note || 'Production ready template compatible with compiled JNI architectures'}</span>
              </span>
              <span className="font-mono text-[9px] text-slate-500 pr-1">{sourceCodeText.length} bytes</span>
            </div>
          </div>

          {/* Quick download bundle callout package */}
          <div className="bg-gradient-to-r from-[#030a1c] to-[#01030e] border border-white/10 rounded-2xl p-4 flex flex-col sm:flex-row items-center justify-between gap-4">
            <div className="text-center sm:text-left">
              <span className="text-[8px] bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 font-extrabold px-2 py-0.5 rounded tracking-wider uppercase block w-max mx-auto sm:mx-0 mb-1.5">
                {t.suite_bundle_badge || 'Bundle package available'}
              </span>
              <h4 className="text-xs font-black text-white uppercase tracking-wide">
                {t.suite_bundle_title || 'Download Complete Native Suite'}
              </h4>
              <p className="text-[10px] text-slate-400">
                {t.suite_bundle_desc || 'Includes core Go solver, ViewModel, MainActivity, plus local Notification Receivers/Schedulers'}
              </p>
            </div>
            <button
              onClick={() => {
                handleFileDownload('prayer.go', GO_PRAYER_CODE);
                setTimeout(() => handleFileDownload('PrayerViewModel.kt', KOTLIN_VIEWMODEL_CODE), 150);
                setTimeout(() => handleFileDownload('MainActivity.kt', KOTLIN_MAIN_ACTIVITY_CODE), 300);
                setTimeout(() => handleFileDownload('PrayerNotificationReceiver.kt', KOTLIN_NOTIFICATION_RECEIVER_CODE), 450);
                setTimeout(() => handleFileDownload('PrayerScheduler.kt', KOTLIN_SCHEDULER_CODE), 600);
              }}
              className="flex items-center gap-1.5 px-4 py-2 bg-emerald-500 hover:bg-emerald-400 text-slate-950 text-xs font-black rounded-xl transition-all shadow-lg active:scale-95 shrink-0"
            >
              <Download className="w-4 h-4 text-slate-950" />
              <span>{t.suite_bundle_btn || 'DOWNLOAD SOURCE SUITE'}</span>
            </button>
          </div>

        </section>

      </main>

      {/* Footer bar */}
      <footer className="text-center text-[10px] text-slate-500 uppercase tracking-widest mt-16 max-w-7xl mx-auto w-full px-4 border-t border-white/5 pt-6 pb-6 font-bold flex flex-col sm:flex-row items-center justify-between gap-2">
        <div>{t.footer_text || 'Islamic Prayer Times Explorer • Android Conversion Studio • ParkCircus Productive Assets'}</div>
        <div className="text-[9px] font-mono text-slate-600">{t.footer_subtext || 'Built using Jean Meeus Equations & NTP Clock Offsets'}</div>
      </footer>

      {/* Real-time Hardware Magnetometer Calibration Modal Dialog */}
      <CompassCalibrationDialog
        isOpen={showCalibrationDialog}
        onClose={() => setShowCalibrationDialog(false)}
        onCalibrationComplete={() => {
          addJniLog('Magnetometer calibration finished: Hard/soft-iron bias vectors calibrated.');
        }}
      />

      {/* Awkat AlSalah About Modal Dialog */}
      <AboutModal
        isOpen={showAboutModal}
        onClose={() => setShowAboutModal(false)}
        currentLanguage={language}
        onLanguageChange={setLanguage}
      />

      {/* Islamic Calculation & Qibla Regional User Guide Modal */}
      <UserGuideModal
        isOpen={showGuideModal}
        onClose={() => setShowGuideModal(false)}
        currentLanguage={language}
        onLanguageChange={setLanguage}
      />

      {/* 7-Day Prayer Timetable Export & Print Modal */}
      <PrintableTimetableModal
        isOpen={showPrintableModal}
        onClose={() => setShowPrintableModal(false)}
        lat={lat}
        lng={lng}
        placeName={placeName}
        methodKey={methodKey}
        asrMadhab={asrMadhab}
        use24h={use24h}
        dateFormat={dateFormat}
      />
    </div>
  );
}


// Subcomponents
function AddressHud({ placeName, lat, lng }: { placeName: string; lat: number; lng: number }) {
  const { t } = useLanguage();
  return (
    <div className="bg-[#020511] p-2.5 rounded-lg border border-white/5 text-[9.5px] space-y-1">
      <div className="flex items-center justify-between">
        <span className="text-[7.5px] text-slate-400 font-black uppercase tracking-wider block">
          {t.calc_coordinates || 'Calculating Coordinates'}
        </span>
        <span className="text-[7px] font-black uppercase tracking-wider px-1.5 py-0.5 rounded bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 flex items-center gap-1">
          <span className="w-1 h-1 rounded-full bg-emerald-400 animate-pulse" />
          {t.saved_on_exit || 'Saved on Exit'}
        </span>
      </div>
      <p className="font-extrabold text-[#edf2f7] truncate">{placeName}</p>
      <div className="flex items-center justify-between font-mono text-emerald-400 font-bold text-[8.5px] pt-1 border-t border-white/5">
        <span>Lat: {lat.toFixed(4)}°N &bull; Lng: {lng.toFixed(4)}°E</span>
        <span className="text-slate-500 font-sans font-semibold text-[7.5px]">
          {t.calc_basis || 'Calculation Basis'}
        </span>
      </div>
    </div>
  );
}
