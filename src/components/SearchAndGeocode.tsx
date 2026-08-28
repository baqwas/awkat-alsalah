import React, { useState } from 'react';
import { Search, Compass, AlertCircle, Check } from 'lucide-react';
import { SupportedLanguage, translations } from '../data/translations';

interface SearchAndGeocodeProps {
  onLocationSelect: (lat: number, lng: number, placeName?: string) => void;
  currentLat: number;
  currentLng: number;
  currentLanguage?: SupportedLanguage;
}

export default function SearchAndGeocode({ 
  onLocationSelect, 
  currentLat, 
  currentLng,
  currentLanguage = 'en'
}: SearchAndGeocodeProps) {
  const t = translations[currentLanguage];

  // Search state
  const [cityQuery, setCityQuery] = useState('');
  const [isSearching, setIsSearching] = useState(false);
  const [searchError, setSearchError] = useState('');
  const [searchSuccessMsg, setSearchSuccessMsg] = useState('');

  // Manual coordinates state
  const [manualLat, setManualLat] = useState(currentLat.toString());
  const [manualLng, setManualLng] = useState(currentLng.toString());
  const [manualMessage, setManualMessage] = useState('');

  // GPS state
  const [isLocating, setIsLocating] = useState(false);

  // Search cities handler
  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!cityQuery.trim()) return;

    setIsSearching(true);
    setSearchError('');
    setSearchSuccessMsg('');

    try {
      // Fetch geocode coordinates from OSM Nominatim
      const langParam = currentLanguage === 'es' ? 'es,en' : currentLanguage === 'de' ? 'de,en' : 'en';
      const res = await fetch(
        `https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(cityQuery)}&format=json&limit=1&accept-language=${langParam}`
      );
      if (res.ok) {
        const data = await res.json();
        if (data && data.length > 0) {
          const result = data[0];
          const lat = parseFloat(result.lat);
          const lng = parseFloat(result.lon);
          
          // Generate a clean name
          const displayName = result.display_name || cityQuery;
          const parts = displayName.split(',');
          const formattedName = parts.slice(0, 3).join(',').trim();

          onLocationSelect(lat, lng, formattedName);
          setSearchSuccessMsg(`✓ Saved "${formattedName}" for all sessions`);
          setTimeout(() => setSearchSuccessMsg(''), 4000);
          setCityQuery('');
        } else {
          setSearchError(t.search_error_not_found);
        }
      } else {
        setSearchError(t.search_error_service);
      }
    } catch (err) {
      console.error(err);
      setSearchError(t.search_error_network);
    } finally {
      setIsSearching(false);
    }
  };

  // GPS Geolocation trigger
  const handleGPS = () => {
    if (!navigator.geolocation) {
      alert(t.gps_error_unsupported);
      return;
    }

    setIsLocating(true);
    navigator.geolocation.getCurrentPosition(
      async (position) => {
        const { latitude, longitude } = position.coords;
        onLocationSelect(latitude, longitude, t.gps_your_location);
        
        // Reverse geocode to get a nicer name if possible
        try {
          const langParam = currentLanguage === 'es' ? 'es,en' : currentLanguage === 'de' ? 'de,en' : 'en';
          const res = await fetch(
            `https://nominatim.openstreetmap.org/reverse?lat=${latitude}&lon=${longitude}&format=json&accept-language=${langParam}`
          );
          if (res.ok) {
            const data = await res.json();
            const displayName = data.display_name;
            const parts = displayName.split(',');
            const formattedName = parts.slice(0, 3).join(',').trim();
            onLocationSelect(latitude, longitude, formattedName || t.gps_recentered_location);
          }
        } catch {
          // Keep GPS Location fallback
        } finally {
          setIsLocating(false);
        }
      },
      (error) => {
        console.error(error);
        setIsLocating(false);
        let errorMsg = t.gps_error_retrieve;
        if (error.code === error.PERMISSION_DENIED) {
          errorMsg = t.gps_error_permission;
        }
        alert(errorMsg);
      },
      { enableHighAccuracy: true, timeout: 8000 }
    );
  };

  // Manual applying coordinates
  const handleApplyManual = (e: React.FormEvent) => {
    e.preventDefault();
    setManualMessage('');

    const latVal = parseFloat(manualLat);
    const lngVal = parseFloat(manualLng);

    if (isNaN(latVal) || latVal < -90 || latVal > 90) {
      setManualMessage(t.manual_invalid_lat);
      return;
    }
    if (isNaN(lngVal) || lngVal < -180 || lngVal > 180) {
      setManualMessage(t.manual_invalid_lng);
      return;
    }

    onLocationSelect(latVal, lngVal, `Coordinates (${latVal.toFixed(3)}, ${lngVal.toFixed(3)})`);
    setManualMessage(t.manual_applied_success);
    setTimeout(() => setManualMessage(''), 3000);
  };

  // Keep manual coordinates in sync if map modifies them
  const syncManualFields = () => {
    setManualLat(currentLat.toFixed(6));
    setManualLng(currentLng.toFixed(6));
  };

  return (
    <div className="space-y-4">
      {/* 1. City Search */}
      <div className="bg-white/5 border border-white/10 rounded-2xl p-5 shadow-sm">
        <label className="block text-xs font-bold text-slate-500 uppercase tracking-widest mb-2">
          {t.search_title}
        </label>
        <form onSubmit={handleSearch} className="flex gap-2">
          <div className="relative flex-grow">
            <input
              type="text"
              className="w-full text-xs pl-10 pr-3.5 py-2.5 bg-black/40 border border-white/10 rounded-xl focus:outline-none focus:border-emerald-500 focus:bg-black/60 transition-all text-slate-200 placeholder:text-slate-550"
              placeholder={t.search_placeholder}
              value={cityQuery}
              onChange={(e) => setCityQuery(e.target.value)}
            />
            <Search className="w-4.5 h-4.5 text-slate-500 absolute left-3.5 top-3.5" />
          </div>
          <button
            type="submit"
            disabled={isSearching}
            className="bg-emerald-600 hover:bg-emerald-500 disabled:bg-slate-850 text-white px-4.5 py-2.5 rounded-xl text-xs font-semibold transition-all active:scale-[98] flex items-center gap-1.5 shadow-lg shadow-emerald-950/20 shrink-0"
          >
            {isSearching ? t.search_searching : t.search_btn}
          </button>
        </form>

        {searchError && (
          <div className="flex items-start gap-1.5 text-xs text-rose-400 mt-2.5 bg-rose-500/10 p-2.5 rounded-xl border border-rose-500/20">
            <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
            <span>{searchError}</span>
          </div>
        )}

        {searchSuccessMsg && (
          <div className="flex items-center gap-1.5 text-xs text-emerald-300 mt-2.5 bg-emerald-500/15 p-2.5 rounded-xl border border-emerald-500/30">
            <Check className="w-4 h-4 text-emerald-400 shrink-0" />
            <span className="font-semibold">{searchSuccessMsg}</span>
          </div>
        )}

        {/* Quick GPS button */}
        <button
          type="button"
          onClick={handleGPS}
          disabled={isLocating}
          className="w-full mt-3.5 border border-white/10 hover:border-emerald-500/30 hover:bg-emerald-500/10 active:scale-[99] active:bg-emerald-500/15 text-slate-300 hover:text-white px-4 py-2.5 rounded-xl text-xs font-semibold transition-all flex items-center justify-center gap-2"
        >
          <Compass className={`w-4 h-4 ${isLocating ? 'animate-spin text-emerald-400' : 'text-slate-400'}`} />
          {isLocating ? t.gps_locating : t.gps_btn}
        </button>
      </div>

      {/* 2. Manual Inputs */}
      <div className="bg-white/5 border border-white/10 rounded-2xl p-5 shadow-sm">
        <div className="flex items-center justify-between mb-2">
          <label className="block text-xs font-bold text-slate-500 uppercase tracking-widest">
            {t.manual_title}
          </label>
          <button
            type="button"
            onClick={syncManualFields}
            className="text-[10px] text-emerald-400 hover:text-emerald-300 font-bold uppercase tracking-wider"
            title="Sync with current map coordinates"
          >
            {t.manual_sync_map}
          </button>
        </div>

        <form onSubmit={handleApplyManual} className="space-y-3">
          <div className="grid grid-cols-2 gap-3">
            <div>
              <span className="text-[10px] text-slate-500 font-bold block mb-1 uppercase tracking-wider">{t.location_latitude} (-90 to 90)</span>
              <input
                type="text"
                className="w-full text-xs px-3 py-2 bg-black/40 border border-white/10 rounded-xl focus:outline-none focus:border-emerald-500 focus:bg-black/60 font-mono text-slate-200"
                value={manualLat}
                onChange={(e) => setManualLat(e.target.value)}
              />
            </div>
            <div>
              <span className="text-[10px] text-slate-500 font-bold block mb-1 uppercase tracking-wider">{t.location_longitude} (-180 to 180)</span>
              <input
                type="text"
                className="w-full text-xs px-3 py-2 bg-black/40 border border-white/10 rounded-xl focus:outline-none focus:border-emerald-500 focus:bg-black/60 font-mono text-slate-200"
                value={manualLng}
                onChange={(e) => setManualLng(e.target.value)}
              />
            </div>
          </div>
          <button
            type="submit"
            className="w-full bg-slate-800 hover:bg-slate-700 text-white px-4 py-2 rounded-xl text-xs font-semibold transition-colors active:scale-[99]"
          >
            {t.manual_apply}
          </button>
        </form>

        {manualMessage && (
          <p className={`text-[11px] font-semibold text-center mt-2.5 transition-opacity ${manualMessage.includes('❌') ? 'text-rose-400' : 'text-emerald-400'}`}>
            {manualMessage}
          </p>
        )}
      </div>
    </div>
  );
}
