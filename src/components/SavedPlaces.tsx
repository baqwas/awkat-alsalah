import React, { useState } from 'react';
import { SavedLocation } from '../types';
import { Bookmark, Plus, Trash2, MapPin } from 'lucide-react';
import { useLanguage } from '../utils/LanguageContext';
import { SupportedLanguage } from '../data/translations';

interface SavedPlacesProps {
  currentLat: number;
  currentLng: number;
  currentPlaceName: string;
  savedLocations: SavedLocation[];
  onSaveLocation: (name: string, lat: number, lng: number) => void;
  onDeleteLocation: (id: string) => void;
  onSelectLocation: (location: SavedLocation) => void;
  currentLanguage?: SupportedLanguage;
}

export default function SavedPlaces({
  currentLat,
  currentLng,
  currentPlaceName,
  savedLocations,
  onSaveLocation,
  onDeleteLocation,
  onSelectLocation,
}: SavedPlacesProps) {
  const [nickname, setNickname] = useState('');
  const { t } = useLanguage();

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    const finalName = nickname.trim() || currentPlaceName || `Location (${currentLat.toFixed(2)}, ${currentLng.toFixed(2)})`;
    onSaveLocation(finalName, currentLat, currentLng);
    setNickname('');
  };

  return (
    <div className="bg-white/5 border border-white/10 rounded-2xl p-5 shadow-sm">
      <h3 className="text-sm font-bold text-white flex items-center gap-2 mb-3">
        <Bookmark className="w-5 h-5 text-emerald-400 fill-emerald-400/10" />
        {t.saved_title}
      </h3>
      
      {/* Save current location form */}
      <form onSubmit={handleSave} className="flex gap-2 mb-5">
        <div className="relative flex-grow">
          <input
            type="text"
            className="w-full text-xs px-3.5 py-2.5 bg-black/40 border border-white/10 rounded-xl focus:outline-none focus:border-emerald-500 focus:bg-black/60 transition-colors placeholder:text-slate-500 text-slate-200"
            placeholder={t.saved_placeholder}
            value={nickname}
            onChange={(e) => setNickname(e.target.value)}
          />
        </div>
        <button
          type="submit"
          className="bg-emerald-600 text-white p-2.5 rounded-xl hover:bg-emerald-500 active:scale-95 transition-all flex items-center justify-center shadow-lg shadow-emerald-900/20 shrink-0"
          title={t.saved_add_btn}
        >
          <Plus className="w-5 h-5" />
        </button>
      </form>

      {/* List of saved locations */}
      <div className="max-h-[220px] overflow-y-auto pr-1 space-y-2">
        {savedLocations.length === 0 ? (
          <p className="text-xs text-slate-500 text-center py-4 font-medium">{t.saved_empty}</p>
        ) : (
          savedLocations.map((loc) => {
            const isMatch = Math.abs(loc.lat - currentLat) < 0.0001 && Math.abs(loc.lng - currentLng) < 0.0001;
            return (
              <div
                key={loc.id}
                className={`group flex items-center justify-between p-3 rounded-xl transition-all border ${
                  isMatch
                    ? 'bg-emerald-500/10 border-emerald-500/30'
                    : 'bg-black/20 hover:bg-white/5 border-transparent'
                }`}
              >
                <button
                  type="button"
                  onClick={() => onSelectLocation(loc)}
                  className="flex items-start gap-2.5 text-left flex-grow mr-2"
                >
                  <MapPin className={`w-4 h-4 shrink-0 mt-0.5 ${isMatch ? 'text-emerald-400' : 'text-slate-500'}`} />
                  <div>
                    <span className={`text-xs font-semibold block leading-tight ${isMatch ? 'text-emerald-400' : 'text-slate-300'}`}>
                      {loc.name}
                    </span>
                    <span className="text-[10px] font-mono text-slate-500 mt-0.5 block">
                      {loc.lat.toFixed(4)}°, {loc.lng.toFixed(4)}°
                    </span>
                  </div>
                </button>
                <button
                  type="button"
                  onClick={() => onDeleteLocation(loc.id)}
                  className="text-slate-500 hover:text-rose-400 p-1.5 rounded-lg hover:bg-white/5 transition-colors opacity-80 group-hover:opacity-100"
                  aria-label={`Delete ${loc.name}`}
                  title={t.saved_remove_btn || 'Remove Location'}
                >
                  <Trash2 className="w-3.5 h-3.5" />
                </button>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
}
