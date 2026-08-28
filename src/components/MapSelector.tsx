import { useEffect, useRef, useState } from 'react';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { MECCA_LAT, MECCA_LNG, calculateQibla } from '../utils/prayerCalculator';
import { Compass, Navigation, Maximize2, Crosshair, Loader2, Plus, Minus } from 'lucide-react';
import { SupportedLanguage, translations } from '../data/translations';

interface MapSelectorProps {
  lat: number;
  lng: number;
  onLocationSelect: (lat: number, lng: number, placeName?: string) => void;
  currentLanguage?: SupportedLanguage;
}

/**
 * Creates the SVG HTML for the custom Islamic Mosque Marker Pin
 */
function createMosqueMarkerHtml(lat: number, lng: number, isDragging = false, markerLabel = 'Selected Location'): string {
  return `
    <div class="relative flex flex-col items-center justify-center -translate-x-1/2 -translate-y-full cursor-pointer select-none group">
      <!-- Animated radar pulse wave on ground -->
      <span class="absolute bottom-0 w-10 h-10 -mb-2 rounded-full bg-emerald-400/40 animate-ping pointer-events-none"></span>
      <span class="absolute bottom-0 w-6 h-6 -mb-1 rounded-full bg-emerald-500/60 pointer-events-none"></span>
      
      <!-- Top floating label pill -->
      <div class="mb-1.5 px-2 py-0.5 rounded-md bg-slate-950/95 border border-emerald-500/50 shadow-xl flex items-center gap-1 backdrop-blur-md transition-transform duration-150 ${isDragging ? 'scale-110 shadow-emerald-500/20' : ''}">
        <span class="text-xs">🕌</span>
        <span class="text-[9px] font-black tracking-wider text-emerald-300 uppercase whitespace-nowrap">${markerLabel}</span>
      </div>

      <!-- Main Mosque Pin Body (Teardrop shape with Mosque Dome & Crescent) -->
      <div class="relative w-11 h-14 filter drop-shadow-[0_4px_12px_rgba(16,185,129,0.45)] transition-transform duration-150 ${isDragging ? 'scale-110 -translate-y-1' : ''}">
        <svg viewBox="0 0 44 56" class="w-full h-full fill-current" xmlns="http://www.w3.org/2000/svg">
          <defs>
            <linearGradient id="mosquePinGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#10B981" />
              <stop offset="60%" stop-color="#059669" />
              <stop offset="100%" stop-color="#047857" />
            </linearGradient>
            <linearGradient id="goldAccentGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#FDE047" />
              <stop offset="100%" stop-color="#D97706" />
            </linearGradient>
          </defs>
          
          <!-- Outer Teardrop Pin Shape -->
          <path d="M22 0C9.85 0 0 9.85 0 22C0 35.5 18 52 22 56C26 52 44 35.5 44 22C44 9.85 34.15 0 22 0Z" 
                fill="url(#mosquePinGrad)" 
                stroke="#34D399" 
                stroke-width="1.5" />
          
          <!-- Inner Dark Disc Background -->
          <circle cx="22" cy="20" r="16" fill="#064E3B" stroke="url(#goldAccentGrad)" stroke-width="1.2" />

          <!-- Mosque Architectural Silhouette (Central Dome + Crescent + Minarets) -->
          <!-- Left Minaret -->
          <rect x="11.5" y="16" width="2.5" height="12" rx="0.5" fill="#E2E8F0" />
          <polygon points="12.75,12 11,16 14.5,16" fill="url(#goldAccentGrad)" />
          
          <!-- Right Minaret -->
          <rect x="30" y="16" width="2.5" height="12" rx="0.5" fill="#E2E8F0" />
          <polygon points="31.25,12 29.5,16 33,16" fill="url(#goldAccentGrad)" />

          <!-- Central Main Dome (Ogee / Onion Arch) -->
          <path d="M15.5 28C15.5 22 18.5 17 22 13C25.5 17 28.5 22 28.5 28Z" fill="#F8FAFC" />
          
          <!-- Arch Doorway -->
          <path d="M19.5 28V24C19.5 22.5 20.5 21.5 22 21.5C23.5 21.5 24.5 22.5 24.5 24V28Z" fill="#064E3B" />
          
          <!-- Golden Crescent Finial on top of Dome -->
          <path d="M22 8.5C23.2 8.5 24.2 9.2 24.5 10.2C24.1 10.1 23.6 10 23.2 10C21.8 10 20.7 11.1 20.7 12.5C20.7 12.8 20.8 13.1 20.9 13.4C19.8 13.1 19 12 19 10.8C19 9.5 20.3 8.5 22 8.5Z" 
                fill="url(#goldAccentGrad)" />
        </svg>

        <!-- Pin Tip Glow Dot -->
        <div class="absolute bottom-0 left-1/2 -translate-x-1/2 w-1.5 h-1.5 rounded-full bg-amber-400 shadow-[0_0_8px_#FBBF24]"></div>
      </div>
    </div>
  `;
}

/**
 * Creates the HTML popup content for the Mosque Marker
 */
function createMosquePopupHtml(lat: number, lng: number, placeName?: string, t?: any): string {
  const qibla = calculateQibla(lat, lng);
  const mosqueTitle = t?.map_mosque_popup || 'Selected Location';
  const qiblaHeadingLabel = t?.qibla_heading || 'Qibla Heading';
  const distLabel = t?.qibla_distance || 'Distance to Mecca';
  const hintLabel = t?.map_hint || 'Click anywhere on map to relocate';

  return `
    <div class="p-2 min-w-[200px] text-slate-100 bg-[#0F172A] rounded-lg text-left select-none">
      <div class="flex items-center gap-1.5 pb-1 mb-1.5 border-b border-white/10">
        <span class="text-base">🕌</span>
        <div>
          <h4 class="text-xs font-black text-emerald-400 uppercase tracking-tight">${mosqueTitle}</h4>
          <p class="text-[9px] text-slate-400 truncate max-w-[170px]">${placeName || 'Current Coordinates'}</p>
        </div>
      </div>
      
      <div class="space-y-1 text-[10px] font-mono">
        <div class="flex justify-between text-slate-300">
          <span class="text-slate-500">Lat/Lng:</span>
          <span class="font-bold text-white">${lat.toFixed(4)}°, ${lng.toFixed(4)}°</span>
        </div>
        <div class="flex justify-between text-slate-300">
          <span class="text-slate-500">${qiblaHeadingLabel}:</span>
          <span class="font-bold text-amber-400">${qibla.bearing}° (${qibla.direction})</span>
        </div>
        <div class="flex justify-between text-slate-300">
          <span class="text-slate-500">${distLabel}:</span>
          <span class="font-bold text-emerald-300">${qibla.distanceKm.toLocaleString()} km</span>
        </div>
      </div>

      <div class="mt-2 pt-1.5 border-t border-white/10 text-[8.5px] text-slate-400 flex items-center gap-1">
        <span class="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse"></span>
        <span>${hintLabel}</span>
      </div>
    </div>
  `;
}

export default function MapSelector({ lat, lng, onLocationSelect, currentLanguage = 'en' }: MapSelectorProps) {
  const t = translations[currentLanguage];
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<L.Map | null>(null);
  const markerRef = useRef<L.Marker | null>(null);
  const meccaMarkerRef = useRef<L.Marker | null>(null);
  const qiblaLineRef = useRef<L.Polyline | null>(null);
  const isInternalUpdateRef = useRef<boolean>(false);
  const updateCoordsFnRef = useRef<((targetLat: number, targetLng: number, skipPan?: boolean) => void) | null>(null);

  const [currentCoords, setCurrentCoords] = useState<{ lat: number; lng: number }>({ lat, lng });
  const [activeQibla, setActiveQibla] = useState<{ bearing: number; distanceKm: number; direction: string }>(() =>
    calculateQibla(lat, lng)
  );
  const [isLocatingGps, setIsLocatingGps] = useState<boolean>(false);
  const [gpsMessage, setGpsMessage] = useState<string | null>(null);
  const [currentZoom, setCurrentZoom] = useState<number>(13);

  // Initialize Leaflet Map
  useEffect(() => {
    if (!mapContainerRef.current) return;

    // Create Leaflet Map Instance
    const map = L.map(mapContainerRef.current, {
      center: [lat, lng],
      zoom: 13,
      zoomControl: true,
      maxZoom: 18,
      minZoom: 2,
    });

    mapInstanceRef.current = map;

    // Sync zoom level state on map zoom change
    map.on('zoomend', () => {
      setCurrentZoom(map.getZoom());
    });

    // Add OpenStreetMap tiles with high reliability settings
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      minZoom: 2,
      subdomains: ['a', 'b', 'c'],
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors',
    }).addTo(map);

    // Schedule multiple invalidateSize calls to ensure tiles load when container finishes rendering/animating
    const timer1 = setTimeout(() => map.invalidateSize(), 50);
    const timer2 = setTimeout(() => map.invalidateSize(), 150);
    const timer3 = setTimeout(() => map.invalidateSize(), 350);
    const timer4 = setTimeout(() => map.invalidateSize(), 700);

    // ResizeObserver to automatically invalidate map size on container resize
    let resizeObserver: ResizeObserver | null = null;
    if (typeof ResizeObserver !== 'undefined' && mapContainerRef.current) {
      resizeObserver = new ResizeObserver(() => {
        map.invalidateSize();
      });
      resizeObserver.observe(mapContainerRef.current);
    }

    // Custom Mosque Marker Icon
    const mosqueIcon = L.divIcon({
      className: 'mosque-custom-marker-icon',
      html: createMosqueMarkerHtml(lat, lng, false, t.map_mosque_popup),
      iconSize: [44, 56],
      iconAnchor: [22, 56],
      popupAnchor: [0, -56],
    });

    // Custom Kaaba icon for Mecca
    const meccaIcon = L.divIcon({
      className: 'mecca-pin-icon',
      html: `
        <div class="flex flex-col items-center justify-center text-center -translate-x-1/2 -translate-y-1/2">
          <div class="text-3xl filter drop-shadow-[0_4px_8px_rgba(245,158,11,0.5)] animate-bounce" style="animation-duration: 3s">🕋</div>
          <div class="bg-amber-600/95 text-[9.5px] text-amber-100 font-bold px-2 py-0.5 rounded-full shadow-lg whitespace-nowrap mt-1 border border-amber-400 flex items-center gap-1">
            <span>${t.kaaba_label}</span>
            <span class="text-[7.5px] bg-black/40 px-1 rounded text-amber-200">Mecca</span>
          </div>
        </div>
      `,
      iconSize: [80, 60],
      iconAnchor: [40, 30],
      popupAnchor: [0, -30],
    });

    // Add Mosque marker with dragging and popup
    const marker = L.marker([lat, lng], {
      icon: mosqueIcon,
      draggable: true,
      autoPan: true,
    }).addTo(map);
    markerRef.current = marker;

    // Bind rich popup to Mosque Marker
    marker.bindPopup(createMosquePopupHtml(lat, lng, undefined, t), {
      className: 'custom-dark-leaflet-popup',
      closeButton: false,
      autoPan: true,
    });

    // Add Mecca marker
    const meccaMarker = L.marker([MECCA_LAT, MECCA_LNG], { icon: meccaIcon }).addTo(map);
    meccaMarker.bindPopup(`
      <div class="p-2 text-slate-100 bg-[#0F172A] rounded-lg text-left">
        <div class="font-bold text-amber-400 text-xs">🕋 ${t.kaaba_label} (Al-Masjid al-Haram)</div>
        <div class="text-[10px] text-slate-300 font-mono mt-1">Mecca, Kingdom of Saudi Arabia</div>
        <div class="text-[9px] text-slate-400 font-mono">21.4225° N, 39.8262° E</div>
      </div>
    `, {
      className: 'custom-dark-leaflet-popup',
      closeButton: false,
    });
    meccaMarkerRef.current = meccaMarker;

    // Add Qibla Geodesic Line connecting selected mosque to Mecca
    const qiblaLine = L.polyline([[lat, lng], [MECCA_LAT, MECCA_LNG]], {
      color: '#F59E0B', // Amber-500
      weight: 3,
      dashArray: '8, 8',
      opacity: 0.85,
    }).addTo(map);
    qiblaLineRef.current = qiblaLine;

    // Updates marker, qibla line, state, and calls callback
    function updateToNewCoords(targetLat: number, targetLng: number, skipPan = false) {
      isInternalUpdateRef.current = true;
      setCurrentCoords({ lat: targetLat, lng: targetLng });
      const newQibla = calculateQibla(targetLat, targetLng);
      setActiveQibla(newQibla);

      const newPos = L.latLng(targetLat, targetLng);
      marker.setLatLng(newPos);
      qiblaLine.setLatLngs([newPos, L.latLng(MECCA_LAT, MECCA_LNG)]);

      marker.setPopupContent(createMosquePopupHtml(targetLat, targetLng, undefined, t));

      if (!skipPan && mapInstanceRef.current) {
        mapInstanceRef.current.panTo(newPos, { animate: true, duration: 0.5 });
      }

      onLocationSelect(targetLat, targetLng);
    }

    updateCoordsFnRef.current = updateToNewCoords;

    // Drag start animation feedback
    marker.on('dragstart', () => {
      marker.setIcon(
        L.divIcon({
          className: 'mosque-custom-marker-icon',
          html: createMosqueMarkerHtml(currentCoords.lat, currentCoords.lng, true, t.map_mosque_popup),
          iconSize: [44, 56],
          iconAnchor: [22, 56],
          popupAnchor: [0, -56],
        })
      );
    });

    // Real-time drag update
    marker.on('drag', () => {
      const pos = marker.getLatLng();
      setCurrentCoords({ lat: pos.lat, lng: pos.lng });
      qiblaLine.setLatLngs([pos, L.latLng(MECCA_LAT, MECCA_LNG)]);
      setActiveQibla(calculateQibla(pos.lat, pos.lng));
    });

    // Drag end: commit location and reverse geocode
    marker.on('dragend', async () => {
      marker.setIcon(
        L.divIcon({
          className: 'mosque-custom-marker-icon',
          html: createMosqueMarkerHtml(currentCoords.lat, currentCoords.lng, false, t.map_mosque_popup),
          iconSize: [44, 56],
          iconAnchor: [22, 56],
          popupAnchor: [0, -56],
        })
      );

      const pos = marker.getLatLng();
      updateToNewCoords(pos.lat, pos.lng, true);

      // Async reverse-geocode for human readable name
      try {
        const langParam = currentLanguage === 'es' ? 'es,en' : currentLanguage === 'de' ? 'de,en' : 'en';
        const res = await fetch(
          `https://nominatim.openstreetmap.org/reverse?lat=${pos.lat}&lon=${pos.lng}&format=json&accept-language=${langParam}`
        );
        if (res.ok) {
          const data = await res.json();
          if (data.display_name) {
            const shortName = data.display_name.split(',').slice(0, 3).join(',').trim();
            onLocationSelect(pos.lat, pos.lng, shortName);
            marker.setPopupContent(createMosquePopupHtml(pos.lat, pos.lng, shortName, t));
          }
        }
      } catch {
        // Keep coordinates fallback
      }
    });

    // Click anywhere on map to reposition marker
    map.on('click', async (e: L.LeafletMouseEvent) => {
      const { lat: clickLat, lng: clickLng } = e.latlng;
      updateToNewCoords(clickLat, clickLng);

      // Async reverse geocode on click
      try {
        const langParam = currentLanguage === 'es' ? 'es,en' : currentLanguage === 'de' ? 'de,en' : 'en';
        const res = await fetch(
          `https://nominatim.openstreetmap.org/reverse?lat=${clickLat}&lon=${clickLng}&format=json&accept-language=${langParam}`
        );
        if (res.ok) {
          const data = await res.json();
          if (data.display_name) {
            const shortName = data.display_name.split(',').slice(0, 3).join(',').trim();
            onLocationSelect(clickLat, clickLng, shortName);
            marker.setPopupContent(createMosquePopupHtml(clickLat, clickLng, shortName, t));
          }
        }
      } catch {
        // Keep coordinates fallback
      }
    });

    // Clean up on unmount
    return () => {
      clearTimeout(timer1);
      clearTimeout(timer2);
      clearTimeout(timer3);
      clearTimeout(timer4);
      if (resizeObserver) {
        resizeObserver.disconnect();
      }
      map.remove();
      mapInstanceRef.current = null;
    };
  }, [currentLanguage]);

  // Sync with external coordinates changes
  useEffect(() => {
    if (isInternalUpdateRef.current) {
      isInternalUpdateRef.current = false;
      return;
    }

    setCurrentCoords({ lat, lng });
    const newQibla = calculateQibla(lat, lng);
    setActiveQibla(newQibla);

    if (mapInstanceRef.current && markerRef.current && qiblaLineRef.current) {
      const newPos = L.latLng(lat, lng);
      markerRef.current.setLatLng(newPos);
      qiblaLineRef.current.setLatLngs([newPos, L.latLng(MECCA_LAT, MECCA_LNG)]);
      markerRef.current.setPopupContent(createMosquePopupHtml(lat, lng, undefined, t));
      mapInstanceRef.current.panTo(newPos, { animate: true, duration: 0.5 });
    }
  }, [lat, lng, t]);

  // Fit view to encompass both the selected location and Mecca
  const handleFitQiblaRoute = () => {
    if (!mapInstanceRef.current) return;
    const bounds = L.latLngBounds([
      [currentCoords.lat, currentCoords.lng],
      [MECCA_LAT, MECCA_LNG],
    ]);
    mapInstanceRef.current.fitBounds(bounds, {
      padding: [40, 40],
      animate: true,
      maxZoom: 14,
    });
  };

  // Center view on the Mosque marker
  const handleCenterOnMosque = () => {
    if (!mapInstanceRef.current) return;
    mapInstanceRef.current.setView([currentCoords.lat, currentCoords.lng], 14, { animate: true });
    if (markerRef.current) {
      markerRef.current.openPopup();
    }
  };

  // Center view on Mecca (Holy Kaaba)
  const handleCenterOnMecca = () => {
    if (!mapInstanceRef.current) return;
    mapInstanceRef.current.setView([MECCA_LAT, MECCA_LNG], 16, { animate: true });
    if (meccaMarkerRef.current) {
      meccaMarkerRef.current.openPopup();
    }
  };

  // Zoom in control handler
  const handleZoomIn = () => {
    if (mapInstanceRef.current) {
      mapInstanceRef.current.zoomIn();
    }
  };

  // Zoom out control handler
  const handleZoomOut = () => {
    if (mapInstanceRef.current) {
      mapInstanceRef.current.zoomOut();
    }
  };

  // Reset to default zoom (level 13)
  const handleResetZoom = () => {
    if (mapInstanceRef.current) {
      mapInstanceRef.current.setView([currentCoords.lat, currentCoords.lng], 13, { animate: true });
    }
  };

  // GPS Geolocation trigger
  const handleSnapToCurrentLocation = () => {
    if (!navigator.geolocation) {
      setGpsMessage(currentLanguage === 'es' ? 'Geolocalización no compatible' : currentLanguage === 'de' ? 'GPS nicht unterstützt' : 'Geolocation not supported');
      setTimeout(() => setGpsMessage(null), 3000);
      return;
    }

    setIsLocatingGps(true);
    setGpsMessage(currentLanguage === 'es' ? 'Adquiriendo fijación GPS...' : currentLanguage === 'de' ? 'Erfasse GPS-Position...' : 'Acquiring GPS fix...');

    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const { latitude, longitude } = pos.coords;
        if (updateCoordsFnRef.current) {
          updateCoordsFnRef.current(latitude, longitude);
        }

        // Reverse geocode to get a clean place name
        try {
          const langParam = currentLanguage === 'es' ? 'es,en' : currentLanguage === 'de' ? 'de,en' : 'en';
          const res = await fetch(
            `https://nominatim.openstreetmap.org/reverse?lat=${latitude}&lon=${longitude}&format=json&accept-language=${langParam}`
          );
          if (res.ok) {
            const data = await res.json();
            const shortName = data.display_name ? data.display_name.split(',').slice(0, 3).join(',').trim() : (currentLanguage === 'es' ? 'Ubicación GPS' : currentLanguage === 'de' ? 'GPS-Standort' : 'GPS Location');
            onLocationSelect(latitude, longitude, shortName);
            if (markerRef.current) {
              markerRef.current.setPopupContent(createMosquePopupHtml(latitude, longitude, shortName, t));
            }
          }
        } catch {
          onLocationSelect(latitude, longitude, currentLanguage === 'es' ? 'Ubicación GPS' : currentLanguage === 'de' ? 'GPS-Standort' : 'GPS Location');
        }

        setIsLocatingGps(false);
        setGpsMessage(currentLanguage === 'es' ? `¡GPS fijado! (±${Math.round(pos.coords.accuracy || 10)}m)` : currentLanguage === 'de' ? `GPS fixiert! (±${Math.round(pos.coords.accuracy || 10)}m)` : `GPS Locked! (±${Math.round(pos.coords.accuracy || 10)}m)`);
        setTimeout(() => setGpsMessage(null), 3500);
      },
      (err) => {
        console.error('GPS error:', err);
        setIsLocatingGps(false);
        setGpsMessage(currentLanguage === 'es' ? 'Permiso GPS denegado' : currentLanguage === 'de' ? 'GPS-Zugriff verweigert' : 'GPS Permission Denied');
        setTimeout(() => setGpsMessage(null), 3500);
      },
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
    );
  };

  return (
    <div
      className="relative w-full rounded-2xl overflow-hidden shadow-2xl border border-white/15 bg-[#0B0F1C] select-none"
      style={{ minHeight: '340px', height: '100%' }}
    >
      {/* Leaflet Map Target Element */}
      <div
        ref={mapContainerRef}
        className="w-full h-full"
        style={{ width: '100%', height: '100%', minHeight: '340px' }}
        id="leaflet-map"
      />

      {/* Top Left: Sleek Floating Zoom Control Widget */}
      <div className="absolute top-2 left-2 z-20 flex flex-col items-center bg-slate-900/90 backdrop-blur-md border border-white/15 rounded-xl shadow-xl p-1 gap-1">
        {/* Zoom In Button */}
        <button
          type="button"
          onClick={handleZoomIn}
          disabled={currentZoom >= 18}
          className="w-7 h-7 rounded-lg bg-slate-800/90 hover:bg-emerald-600 active:bg-emerald-700 text-slate-200 hover:text-white flex items-center justify-center transition-all duration-150 disabled:opacity-35 disabled:hover:bg-slate-800 disabled:cursor-not-allowed shadow-sm"
          title={t.map_zoom_in}
          aria-label="Zoom in"
        >
          <Plus className="w-4 h-4 stroke-[2.5]" />
        </button>

        {/* Zoom Level Indicator / Reset Button */}
        <button
          type="button"
          onClick={handleResetZoom}
          className="px-1.5 py-0.5 rounded text-[8px] font-mono font-bold text-emerald-300 hover:bg-white/10 transition-colors"
          title={`Zoom Level: ${currentZoom} (Click to reset)`}
        >
          {currentZoom}x
        </button>

        {/* Zoom Out Button */}
        <button
          type="button"
          onClick={handleZoomOut}
          disabled={currentZoom <= 2}
          className="w-7 h-7 rounded-lg bg-slate-800/90 hover:bg-emerald-600 active:bg-emerald-700 text-slate-200 hover:text-white flex items-center justify-center transition-all duration-150 disabled:opacity-35 disabled:hover:bg-slate-800 disabled:cursor-not-allowed shadow-sm"
          title={t.map_zoom_out}
          aria-label="Zoom out"
        >
          <Minus className="w-4 h-4 stroke-[2.5]" />
        </button>
      </div>

      {/* Top Map Quick Control Toolbar */}
      <div className="absolute top-2 right-2 flex items-center gap-1.5 z-20 flex-wrap justify-end">
        {/* Snap to Current Location Button */}
        <button
          type="button"
          onClick={handleSnapToCurrentLocation}
          disabled={isLocatingGps}
          className="px-2.5 py-1 rounded-lg bg-emerald-600 hover:bg-emerald-500 active:bg-emerald-700 text-slate-950 border border-emerald-400 text-[9.5px] font-black uppercase tracking-wider backdrop-blur-md shadow-lg flex items-center gap-1.5 transition-all duration-150 disabled:opacity-75 disabled:cursor-not-allowed hover:shadow-emerald-500/25"
          title={t.map_snap_gps}
        >
          {isLocatingGps ? (
            <Loader2 className="w-3 h-3 animate-spin text-slate-950" />
          ) : (
            <Crosshair className="w-3 h-3 text-slate-950 stroke-[2.5]" />
          )}
          <span>{isLocatingGps ? (currentLanguage === 'es' ? 'Localizando...' : currentLanguage === 'de' ? 'Ermittle...' : 'Locating...') : t.map_snap_gps}</span>
        </button>

        <button
          type="button"
          onClick={handleCenterOnMosque}
          className="px-2 py-1 rounded-lg bg-slate-900/90 hover:bg-emerald-950/90 text-emerald-300 border border-emerald-500/30 text-[9px] font-black uppercase tracking-wider backdrop-blur-md shadow-md flex items-center gap-1 transition-colors"
          title={t.map_center_mosque}
        >
          <Navigation className="w-3 h-3" />
          <span>{t.map_center_mosque}</span>
        </button>

        <button
          type="button"
          onClick={handleCenterOnMecca}
          className="px-2 py-1 rounded-lg bg-slate-900/90 hover:bg-amber-950/90 text-amber-300 border border-amber-500/30 text-[9px] font-black uppercase tracking-wider backdrop-blur-md shadow-md flex items-center gap-1 transition-colors"
          title={t.map_center_kaaba}
        >
          <span>🕋</span>
          <span>{t.kaaba_label}</span>
        </button>

        <button
          type="button"
          onClick={handleFitQiblaRoute}
          className="p-1 rounded-lg bg-slate-900/90 hover:bg-slate-800 text-slate-300 border border-white/15 text-[9px] backdrop-blur-md shadow-md transition-colors"
          title={t.map_fit_route}
        >
          <Maximize2 className="w-3.5 h-3.5" />
        </button>
      </div>

      {/* GPS Status Notification Banner */}
      {gpsMessage && (
        <div className="absolute top-12 left-1/2 -translate-x-1/2 z-20 px-3 py-1.5 rounded-lg bg-slate-900/95 border border-emerald-500/50 shadow-xl backdrop-blur-md text-[10px] text-emerald-300 font-semibold flex items-center gap-1.5 animate-in fade-in slide-in-from-top-2 duration-200">
          <Crosshair className="w-3 h-3 text-emerald-400 animate-pulse" />
          <span>{gpsMessage}</span>
        </div>
      )}

      {/* Dynamic Bottom Info Hud */}
      <div className="absolute bottom-2 left-2 right-2 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-1.5 bg-slate-950/90 backdrop-blur-md border border-white/10 px-3 py-2 rounded-xl shadow-lg text-[9.5px] text-slate-300 z-20 pointer-events-auto">
        <div className="flex items-center gap-2">
          <span className="text-sm">🕌</span>
          <div className="font-mono">
            <span className="text-emerald-400 font-bold">{currentCoords.lat.toFixed(4)}°N</span>,{' '}
            <span className="text-emerald-400 font-bold">{currentCoords.lng.toFixed(4)}°E</span>
          </div>
        </div>

        <div className="flex items-center gap-3 font-mono text-[9px]">
          <div className="flex items-center gap-1 text-amber-300">
            <Compass className="w-3 h-3 text-amber-400" />
            <span>{t.qibla}: <strong>{activeQibla.bearing}° ({activeQibla.direction})</strong></span>
          </div>
          <div className="text-slate-400">
            {t.qibla_distance}: <strong className="text-slate-200">{activeQibla.distanceKm.toLocaleString()} km</strong>
          </div>
        </div>
      </div>
    </div>
  );
}
