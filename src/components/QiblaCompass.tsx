import React, { useState, useEffect, useRef, useMemo } from 'react';
import { calculateQibla } from '../utils/prayerCalculator';
import { Compass, RotateCw, Sparkles, Navigation, Radio, Target, ShieldCheck, Check } from 'lucide-react';
import CompassCalibrationDialog from './CompassCalibrationDialog';
import { useLanguage } from '../utils/LanguageContext';

interface QiblaCompassProps {
  lat: number;
  lng: number;
  compact?: boolean;
  onCalibrate?: () => void;
  className?: string;
}

export default function QiblaCompass({
  lat,
  lng,
  compact = false,
  onCalibrate,
  className = '',
}: QiblaCompassProps) {
  const { t } = useLanguage();
  const qiblaResult = useMemo(() => calculateQibla(lat, lng), [lat, lng]);
  const { bearing, distanceKm, direction } = qiblaResult;

  // Device Heading & Orientation state
  const [deviceHeading, setDeviceHeading] = useState<number>(0);
  const [isSensorActive, setIsSensorActive] = useState<boolean>(false);
  const [showCalibration, setShowCalibration] = useState<boolean>(false);
  const [showRotateSlider, setShowRotateSlider] = useState<boolean>(false);
  const [animatedDistance, setAnimatedDistance] = useState<number>(distanceKm);
  const prevAlignedRef = useRef<boolean>(false);

  // Update animated distance whenever base location changes
  useEffect(() => {
    setAnimatedDistance(distanceKm);
  }, [distanceKm]);

  // Listen to physical device orientation (sensors) if available
  useEffect(() => {
    let hasReceivedSensorData = false;

    const handleOrientation = (e: DeviceOrientationEvent) => {
      let heading: number | null = null;

      // iOS WebKit compass heading (directly provides heading relative to magnetic/true north)
      if (typeof (e as any).webkitCompassHeading === 'number') {
        heading = (e as any).webkitCompassHeading;
      } else if (e.alpha !== null) {
        // Android / standard W3C DeviceOrientationEvent
        // In Android, alpha increases counter-clockwise, so heading = 360 - alpha
        heading = (360 - e.alpha) % 360;
      }

      if (heading !== null && !isNaN(heading)) {
        hasReceivedSensorData = true;
        setIsSensorActive(true);
        setDeviceHeading(Math.round(heading));
      }
    };

    // Try absolute orientation first (available in Chrome on Android)
    const win = window as any;
    if (win && 'ondeviceorientationabsolute' in win) {
      win.addEventListener('deviceorientationabsolute', handleOrientation, true);
    } else if (win) {
      win.addEventListener('deviceorientation', handleOrientation, true);
    }

    return () => {
      if (win && 'ondeviceorientationabsolute' in win) {
        win.removeEventListener('deviceorientationabsolute', handleOrientation, true);
      }
      if (win) {
        win.removeEventListener('deviceorientation', handleOrientation, true);
      }
    };
  }, []);

  // Compute needle orientation relative to the device's current heading
  // If sensor is active, the needle rotates relative to device: (bearing - deviceHeading)
  // If sensor is not active (manual simulation mode), deviceHeading represents simulated rotation
  const needleAngle = useMemo(() => {
    const raw = (bearing - deviceHeading + 360) % 360;
    return Math.round(raw);
  }, [bearing, deviceHeading]);

  // Angular difference between current needle direction and Mecca (0° = perfectly pointing at Mecca)
  const angularDeviation = useMemo(() => {
    const diff = Math.abs((needleAngle + 180) % 360 - 180);
    return Math.round(diff * 10) / 10;
  }, [needleAngle]);

  // Is the device pointing directly towards Mecca? (Within ±5 degrees)
  const isAligned = angularDeviation <= 5;
  const isNearAligned = angularDeviation <= 15;

  // Alignment accuracy score (0% to 100%)
  const alignmentPercent = useMemo(() => {
    return Math.max(0, Math.min(100, Math.round(100 - (angularDeviation / 180) * 100)));
  }, [angularDeviation]);

  // Trigger gentle haptic vibration feedback when first locking onto Mecca
  useEffect(() => {
    if (isAligned && !prevAlignedRef.current) {
      if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
        try {
          navigator.vibrate(35);
        } catch {}
      }
    }
    prevAlignedRef.current = isAligned;
  }, [isAligned]);

  // Dynamic distance animation effect:
  // As the device rotates, interpolate and micro-pulse distance telemetry
  useEffect(() => {
    // Dynamic trajectory calculation: when pointing directly at Mecca, effective line-of-sight distance is exact distanceKm.
    // When off-angle, show dynamic simulated path telemetry
    const targetDist = distanceKm;
    
    // Smooth step animation towards current distance
    const interval = setInterval(() => {
      setAnimatedDistance((prev) => {
        const delta = (targetDist - prev) * 0.2;
        if (Math.abs(delta) < 0.5) return targetDist;
        return Math.round((prev + delta) * 10) / 10;
      });
    }, 50);

    return () => clearInterval(interval);
  }, [distanceKm, deviceHeading]);

  const handleCalibrateClick = () => {
    if (onCalibrate) {
      onCalibrate();
    } else {
      setShowCalibration(true);
    }
  };

  // Quick alignment helper for interactive simulation
  const handleSnapToQibla = () => {
    setDeviceHeading((bearing + 360) % 360);
  };

  const handleResetNorth = () => {
    setDeviceHeading(0);
  };

  // COMPACT VIEW (For Phone Simulator Screen Dashboard)
  if (compact) {
    return (
      <div className={`bg-black/40 border border-white/10 rounded-2xl p-3 flex flex-col items-center select-none ${className}`}>
        {/* Header Bar */}
        <div className="w-full flex items-center justify-between mb-2 px-1">
          <div className="flex items-center gap-1.5">
            <Compass className={`w-3.5 h-3.5 ${isAligned ? 'text-emerald-400 animate-spin-slow' : 'text-slate-400'}`} />
            <span className="text-[8.5px] uppercase tracking-widest font-black text-slate-300">
              {t.qibla_compass_title || 'Qibla Great-Circle'}
            </span>
          </div>
          
          <div className="flex items-center gap-1">
            <button
              type="button"
              onClick={() => setShowRotateSlider(!showRotateSlider)}
              className={`text-[7.5px] font-bold px-1.5 py-0.5 rounded border transition-all ${
                showRotateSlider
                  ? 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40'
                  : 'bg-white/5 text-slate-400 border-white/10 hover:text-white'
              }`}
              title="Toggle interactive device rotation simulator"
            >
              <RotateCw className="w-2.5 h-2.5 inline mr-0.5" />
              <span>Rotate</span>
            </button>

            <button
              id="calibrate-compass-btn-mobile"
              type="button"
              onClick={handleCalibrateClick}
              className="text-[7.5px] font-black uppercase tracking-wider px-2 py-0.5 rounded bg-emerald-500/10 hover:bg-emerald-500/20 text-emerald-400 border border-emerald-500/25 transition-all flex items-center gap-1 active:scale-95"
              title={t.compass_calibrate_btn || 'Calibrate 3-axis magnetometer'}
            >
              <RotateCw className="w-2.5 h-2.5" />
              <span>{t.qibla_calibrate_btn || 'Calibrate'}</span>
            </button>
          </div>
        </div>

        {/* Interactive Device Rotation Simulator Slider */}
        {showRotateSlider && (
          <div className="w-full bg-slate-950/80 border border-white/10 rounded-xl p-2 mb-2 text-[8px] space-y-1.5 animate-fadeIn">
            <div className="flex items-center justify-between text-slate-300 font-mono">
              <span className="flex items-center gap-1">
                <Navigation className="w-2.5 h-2.5 text-amber-400" />
                <span>Device Heading: <strong>{deviceHeading}°</strong></span>
              </span>
              <span className={`font-bold ${isAligned ? 'text-emerald-400' : 'text-slate-400'}`}>
                {isAligned ? '✨ Facing Mecca' : `Offset: ${angularDeviation}°`}
              </span>
            </div>
            
            <input
              type="range"
              min="0"
              max="359"
              value={deviceHeading}
              onChange={(e) => setDeviceHeading(parseInt(e.target.value, 10))}
              className="w-full h-1 bg-slate-800 rounded-lg appearance-none cursor-pointer accent-emerald-400"
            />
            
            <div className="flex items-center justify-between gap-1 pt-0.5">
              <button
                type="button"
                onClick={handleResetNorth}
                className="px-1.5 py-0.5 bg-white/5 hover:bg-white/10 border border-white/10 rounded text-[7px] text-slate-300 font-mono"
              >
                0° North
              </button>
              <button
                type="button"
                onClick={() => setDeviceHeading((prev) => (prev + 90) % 360)}
                className="px-1.5 py-0.5 bg-white/5 hover:bg-white/10 border border-white/10 rounded text-[7px] text-slate-300 font-mono"
              >
                +90°
              </button>
              <button
                type="button"
                onClick={handleSnapToQibla}
                className="px-2 py-0.5 bg-emerald-500/20 hover:bg-emerald-500/30 border border-emerald-500/40 rounded text-[7.5px] text-emerald-300 font-bold flex items-center gap-0.5"
              >
                <Target className="w-2 h-2 text-emerald-400" />
                <span>Align Mecca ({bearing}°)</span>
              </button>
            </div>
          </div>
        )}

        {/* Circular Compass Dial Container */}
        <div className="relative w-32 h-32 bg-gradient-to-b from-[#060c1d] via-[#040814] to-[#02040a] rounded-full border border-white/15 flex items-center justify-center overflow-hidden shadow-inner my-1">
          {/* Subtle Outer Degree Markings Ring */}
          <div className="absolute inset-1 rounded-full border border-white/5 flex items-center justify-center pointer-events-none">
            {/* Cardinal Points */}
            <span className="absolute top-1 text-[8.5px] font-black text-rose-500 font-mono">N</span>
            <span className="absolute right-1.5 text-[8px] font-black text-slate-500 font-mono">E</span>
            <span className="absolute bottom-1 text-[8px] font-black text-slate-500 font-mono">S</span>
            <span className="absolute left-1.5 text-[8px] font-black text-slate-500 font-mono">W</span>
            
            {/* Degree Ticks */}
            <div className="w-full h-full rounded-full border border-dashed border-white/10" />
          </div>

          {/* Dynamic Radar Sonar Wave Rings (Expanding from Center) */}
          <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
            <div className={`w-16 h-16 rounded-full border transition-all duration-700 ${
              isAligned 
                ? 'border-emerald-400/40 animate-ping' 
                : 'border-white/5'
            }`} />
            <div className={`w-24 h-24 rounded-full border transition-all duration-1000 ${
              isAligned 
                ? 'border-emerald-500/30 animate-pulse' 
                : 'border-white/5'
            }`} />
          </div>

          {/* Rotatable Qibla Needle & Kaaba Tip */}
          <div
            className="absolute w-28 h-28 rounded-full flex items-center justify-center transition-transform duration-500 ease-out z-10"
            style={{ transform: `rotate(${needleAngle}deg)` }}
          >
            {/* Dynamic Needle Pointer with Subtle Glow Effect */}
            <div className="relative w-full h-full flex items-center justify-center">
              {/* Needle Tip Pointing to Kaaba */}
              <div className="absolute top-1.5 flex flex-col items-center">
                {/* Kaaba Icon with Radiant Glow when Aligned */}
                <div 
                  className={`text-[13px] select-none transition-all duration-300 transform ${
                    isAligned 
                      ? 'scale-125 filter drop-shadow-[0_0_8px_rgba(52,211,153,0.95)] drop-shadow-[0_0_16px_rgba(16,185,129,0.7)]' 
                      : isNearAligned
                      ? 'scale-110 filter drop-shadow-[0_0_4px_rgba(52,211,153,0.5)]'
                      : 'filter grayscale-[0.2]'
                  }`}
                >
                  🕋
                </div>
                
                {/* Needle Arrow Tip */}
                <div 
                  className={`w-0 h-0 border-l-[4px] border-l-transparent border-r-[4px] border-r-transparent border-b-[9px] -mt-0.5 transition-all duration-300 ${
                    isAligned 
                      ? 'border-b-emerald-300 drop-shadow-[0_0_6px_rgba(52,211,153,0.9)]' 
                      : 'border-b-rose-500'
                  }`} 
                />
              </div>

              {/* Needle Pointer Rod */}
              <div 
                className={`w-1 h-[42px] absolute top-8 rounded-full transition-all duration-300 ${
                  isAligned
                    ? 'bg-gradient-to-b from-emerald-300 via-teal-400 to-transparent shadow-[0_0_8px_rgba(52,211,153,0.8)]'
                    : isNearAligned
                    ? 'bg-gradient-to-b from-teal-400 via-emerald-600 to-transparent'
                    : 'bg-gradient-to-b from-rose-500 via-rose-800 to-transparent'
                }`} 
              />

              {/* Needle Tail */}
              <div className="w-0.5 h-[22px] bg-slate-700/80 absolute bottom-7 rounded-full" />
            </div>
          </div>

          {/* Center Pivot Hub */}
          <div className={`z-20 w-3.5 h-3.5 rounded-full border-2 transition-all duration-300 ${
            isAligned
              ? 'bg-emerald-400 border-white shadow-[0_0_10px_rgba(52,211,153,1)]'
              : 'bg-slate-900 border-emerald-400/80 shadow-md'
          }`} />

          {/* Bearing & Direction Badge Pill */}
          <div className={`absolute bottom-1.5 px-2 py-0.5 rounded-full text-[8.5px] font-mono font-black transition-all z-20 flex items-center gap-1 ${
            isAligned
              ? 'bg-emerald-500/90 text-black shadow-[0_0_10px_rgba(52,211,153,0.6)]'
              : 'bg-slate-900/80 border border-white/10 text-emerald-400'
          }`}>
            {isAligned && <Sparkles className="w-2.5 h-2.5 text-black animate-spin-slow" />}
            <span>{bearing}° {direction}</span>
          </div>
        </div>

        {/* Dynamic Distance to Kaaba Animation Banner */}
        <div className={`w-full rounded-xl p-2 mt-1.5 border transition-all duration-300 ${
          isAligned
            ? 'bg-gradient-to-r from-emerald-950/60 via-emerald-900/40 to-teal-950/60 border-emerald-500/40 shadow-[0_0_12px_rgba(16,185,129,0.2)]'
            : 'bg-slate-950/60 border-white/5'
        }`}>
          <div className="flex items-center justify-between text-[8px] font-mono">
            {/* Dynamic Animated Distance */}
            <div className="flex items-center gap-1">
              <Radio className={`w-3 h-3 ${isAligned ? 'text-emerald-400 animate-pulse' : 'text-slate-500'}`} />
              <span className="text-slate-400">{t.qibla_distance || 'Dist to Mecca'}:</span>
              <span className={`font-black tracking-tight text-[9.5px] ${
                isAligned ? 'text-emerald-300 font-bold' : 'text-slate-200'
              }`}>
                {Math.round(animatedDistance).toLocaleString()} km
              </span>
            </div>

            {/* Dynamic Alignment Vector Badge */}
            <div className="flex items-center gap-1">
              {isAligned ? (
                <span className="text-[7.5px] font-extrabold bg-emerald-400/20 text-emerald-300 border border-emerald-400/30 px-1.5 py-0.5 rounded-md flex items-center gap-0.5 animate-pulse">
                  <Check className="w-2 h-2 text-emerald-400" />
                  <span>DIRECT LOCK</span>
                </span>
              ) : (
                <span className="text-[7px] text-slate-400 bg-white/5 px-1.5 py-0.5 rounded border border-white/5">
                  Δ {angularDeviation}°
                </span>
              )}
            </div>
          </div>

          {/* Dynamic Vector Distance & Direction Sub-status */}
          <div className="flex items-center justify-between text-[7px] text-slate-400 mt-1 pt-1 border-t border-white/5 font-sans">
            <span className="truncate">
              {isAligned ? (
                <span className="text-emerald-300 font-semibold flex items-center gap-0.5">
                  <span>✨</span> {t.qibla_aligned || 'Device perfectly aligned with Kaaba'}
                </span>
              ) : (
                <span>
                  {isSensorActive ? '📡 Gyroscope Active • ' : '👆 Drag or Rotate phone • '} 
                  {t.qibla_not_aligned || 'Rotate until needle meets 🕋'}
                </span>
              )}
            </span>
            <span className="font-mono text-slate-500 shrink-0 ml-1">
              {alignmentPercent}% {t.compass_accuracy || 'Match'}
            </span>
          </div>
        </div>

        {/* Calibration Sensor Modal */}
        <CompassCalibrationDialog
          isOpen={showCalibration}
          onClose={() => setShowCalibration(false)}
        />
      </div>
    );
  }

  // EXPANDED / STANDALONE VIEW (For standalone cards, modals, or full-width views)
  return (
    <div className={`flex flex-col items-center bg-gradient-to-b from-white/10 via-slate-900/60 to-black/80 border border-white/10 rounded-2xl p-6 shadow-2xl transition-all select-none ${className}`}>
      {/* Title Header */}
      <div className="text-center mb-4">
        <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-300 text-xs font-bold uppercase tracking-wider mb-1.5">
          <Compass className="w-3.5 h-3.5 text-emerald-400" />
          <span>{t.qibla_dir_title || 'Qibla Direction Finder'}</span>
        </div>
        <h3 className="text-lg font-black text-white flex items-center justify-center gap-2">
          {t.qibla_compass_title || 'Great-Circle Mecca Heading'}
        </h3>
        <p className="text-xs text-slate-400 mt-1 max-w-md mx-auto">
          {t.qibla_compass_subtitle || 'Real-time astronomical azimuth and line-of-sight geodesic distance to the Holy Kaaba in Makkah'}
        </p>
      </div>

      {/* Main Visual Compass Outer Stage */}
      <div className="relative w-64 h-64 flex items-center justify-center my-2 bg-gradient-to-br from-[#060c1c] via-[#030612] to-black rounded-full border-2 border-white/15 p-3 shadow-2xl overflow-hidden">
        {/* Dynamic Multi-layered Sonar Radar Pulse Waves */}
        <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
          <div className={`w-36 h-36 rounded-full border transition-all duration-700 ${
            isAligned ? 'border-emerald-400/40 animate-ping' : 'border-white/5'
          }`} />
          <div className={`w-52 h-52 rounded-full border transition-all duration-1000 ${
            isAligned ? 'border-emerald-500/30 animate-pulse' : 'border-white/5'
          }`} />
          <div className="w-full h-full rounded-full border border-white/10" />
        </div>

        {/* Degree Markings Outer Ring */}
        <div className="absolute inset-2 rounded-full border border-slate-800 flex items-center justify-center pointer-events-none">
          {/* North */}
          <span className="absolute top-1 text-xs font-black text-rose-500 font-mono tracking-wider">N 0°</span>
          {/* East */}
          <span className="absolute right-2 text-xs font-black text-slate-400 font-mono">E 90°</span>
          {/* South */}
          <span className="absolute bottom-1 text-xs font-black text-slate-400 font-mono">S 180°</span>
          {/* West */}
          <span className="absolute left-2 text-xs font-black text-slate-400 font-mono">W 270°</span>
          
          {/* Secondary Ticks */}
          <span className="absolute top-6 right-6 text-[8px] font-mono text-slate-600">NE</span>
          <span className="absolute bottom-6 right-6 text-[8px] font-mono text-slate-600">SE</span>
          <span className="absolute bottom-6 left-6 text-[8px] font-mono text-slate-600">SW</span>
          <span className="absolute top-6 left-6 text-[8px] font-mono text-slate-600">NW</span>
        </div>

        {/* Rotatable Qibla Needle & Kaaba Tip */}
        <div
          className="absolute inset-0 flex items-center justify-center transition-transform duration-700 ease-out z-10"
          style={{ transform: `rotate(${needleAngle}deg)` }}
        >
          <div className="relative w-full h-full flex items-center justify-center">
            {/* Mecca pointing tip - Kaaba icon with radiant glow */}
            <div className="absolute top-4 flex flex-col items-center">
              {/* Kaaba Emblem with dynamic glow */}
              <div 
                className={`text-xl select-none transition-all duration-300 transform ${
                  isAligned 
                    ? 'scale-125 filter drop-shadow-[0_0_12px_rgba(52,211,153,0.95)] drop-shadow-[0_0_24px_rgba(16,185,129,0.7)]' 
                    : isNearAligned
                    ? 'scale-110 filter drop-shadow-[0_0_6px_rgba(52,211,153,0.6)]'
                    : 'filter grayscale-[0.2]'
                }`}
              >
                🕋
              </div>
              
              {/* Tip arrow */}
              <div 
                className={`w-0 h-0 border-l-[6px] border-l-transparent border-r-[6px] border-r-transparent border-b-[14px] -mt-0.5 transition-all duration-300 ${
                  isAligned 
                    ? 'border-b-emerald-300 drop-shadow-[0_0_10px_rgba(52,211,153,0.9)]' 
                    : 'border-b-rose-500'
                }`} 
              />
            </div>
            
            {/* Pointer Rod with radiant gradient */}
            <div 
              className={`w-1.5 h-[80px] absolute top-12 rounded-full transition-all duration-300 ${
                isAligned
                  ? 'bg-gradient-to-b from-emerald-300 via-teal-400 to-transparent shadow-[0_0_12px_rgba(52,211,153,0.9)]'
                  : isNearAligned
                  ? 'bg-gradient-to-b from-teal-400 via-emerald-600 to-transparent'
                  : 'bg-gradient-to-b from-rose-500 via-rose-800 to-transparent'
              }`} 
            />
            
            {/* Tail needle for balance */}
            <div className="w-1 h-[44px] bg-slate-700/80 absolute bottom-14 rounded-full" />
          </div>
        </div>

        {/* Center Pivot Point */}
        <div className={`z-20 w-5 h-5 rounded-full border-2 transition-all duration-300 flex items-center justify-center ${
          isAligned
            ? 'bg-emerald-400 border-white shadow-[0_0_14px_rgba(52,211,153,1)]'
            : 'bg-slate-900 border-emerald-400 shadow-md'
        }`}>
          <div className="w-1.5 h-1.5 rounded-full bg-black/70" />
        </div>

        {/* Subtle angle guide overlay */}
        <div className="absolute text-[9px] text-slate-400 font-mono bottom-3 flex items-center flex-col pointer-events-none z-20">
          <span className="bg-black/60 px-2.5 py-0.5 rounded-full border border-white/10 font-bold text-emerald-400">
            {bearing}° {direction}
          </span>
        </div>
      </div>

      {/* Dynamic Interactive Heading Rotation Slider */}
      <div className="w-full max-w-sm bg-black/40 border border-white/10 rounded-xl p-3 my-3 space-y-2">
        <div className="flex items-center justify-between text-xs font-mono">
          <span className="text-slate-300 flex items-center gap-1">
            <Navigation className="w-3 h-3 text-amber-400" />
            <span>{t.qibla_heading || 'Simulated Device Heading'}: <strong>{deviceHeading}°</strong></span>
          </span>
          <span className={`font-bold ${isAligned ? 'text-emerald-400' : 'text-slate-400'}`}>
            {isAligned ? '✨ Facing Mecca' : `Offset: ${angularDeviation}°`}
          </span>
        </div>

        <input
          type="range"
          min="0"
          max="359"
          value={deviceHeading}
          onChange={(e) => setDeviceHeading(parseInt(e.target.value, 10))}
          className="w-full h-1.5 bg-slate-800 rounded-lg appearance-none cursor-pointer accent-emerald-400"
        />

        <div className="flex items-center justify-between gap-2 pt-1">
          <button
            type="button"
            onClick={handleResetNorth}
            className="px-2.5 py-1 bg-white/5 hover:bg-white/10 border border-white/10 rounded-lg text-[10px] text-slate-300 font-mono"
          >
            0° True North
          </button>
          <button
            type="button"
            onClick={() => setDeviceHeading((prev) => (prev + 90) % 360)}
            className="px-2.5 py-1 bg-white/5 hover:bg-white/10 border border-white/10 rounded-lg text-[10px] text-slate-300 font-mono"
          >
            Rotate +90°
          </button>
          <button
            type="button"
            onClick={handleSnapToQibla}
            className="px-3 py-1 bg-emerald-500/20 hover:bg-emerald-500/30 border border-emerald-500/40 rounded-lg text-[10px] text-emerald-300 font-bold flex items-center gap-1"
          >
            <Target className="w-3 h-3 text-emerald-400" />
            <span>Align to Mecca ({bearing}°)</span>
          </button>
        </div>
      </div>

      {/* Numeric Telemetry & Dynamic Distance Animation Details */}
      <div className="w-full max-w-sm grid grid-cols-2 gap-3 text-center border-t border-white/10 pt-4">
        {/* Bearing Box */}
        <div className="bg-black/30 border border-white/5 rounded-xl p-3">
          <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">
            {t.qibla_bearing || 'Qibla Azimuth'}
          </span>
          <span className="text-xl font-black font-mono text-emerald-400 block mt-1">
            {bearing}° <span className="text-xs font-medium text-slate-300">{direction}</span>
          </span>
        </div>

        {/* Dynamic Distance Box with Animation */}
        <div className={`rounded-xl p-3 border transition-all duration-300 ${
          isAligned
            ? 'bg-emerald-950/40 border-emerald-500/50 shadow-[0_0_15px_rgba(16,185,129,0.25)]'
            : 'bg-black/30 border-white/5'
        }`}>
          <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider flex items-center justify-center gap-1">
            <Radio className={`w-3 h-3 ${isAligned ? 'text-emerald-400 animate-pulse' : 'text-slate-500'}`} />
            <span>{t.qibla_distance || 'Distance to Kaaba'}</span>
          </span>
          <span className={`text-xl font-black font-mono block mt-1 ${
            isAligned ? 'text-emerald-300' : 'text-slate-100'
          }`}>
            {Math.round(animatedDistance).toLocaleString()} <span className="text-xs font-normal text-slate-400">km</span>
          </span>
        </div>
      </div>

      {/* Dynamic Alignment Vector Status Banner */}
      <div className={`w-full max-w-sm rounded-xl p-3.5 mt-3 text-xs text-center leading-relaxed transition-all duration-300 border ${
        isAligned
          ? 'bg-gradient-to-r from-emerald-950/70 via-emerald-900/50 to-teal-950/70 border-emerald-400/50 text-emerald-200 shadow-lg'
          : 'bg-emerald-500/5 border-emerald-500/10 text-slate-300'
      }`}>
        {isAligned ? (
          <div className="flex items-center justify-center gap-2 font-bold text-emerald-300">
            <Sparkles className="w-4 h-4 text-emerald-400 animate-spin-slow" />
            <span>{t.qibla_aligned || 'ALIGNED WITH KAABA — Facing Mecca Directly'}</span>
          </div>
        ) : (
          <div>
            📍 <strong className="text-emerald-400">{t.qibla_how_to_pray_label || 'Qibla Guidance:'}</strong>{' '}
            {t.qibla_how_to_pray_text || 'Hold your device flat and rotate until the compass needle tip locks onto the Kaaba icon.'}
          </div>
        )}
      </div>

      {/* Calibrate Compass Action Button */}
      <button
        id="calibrate-compass-btn-standalone"
        type="button"
        onClick={handleCalibrateClick}
        className="mt-4 inline-flex items-center gap-2 px-4 py-2 bg-emerald-500/10 hover:bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 rounded-xl text-xs font-bold transition-all active:scale-95 shadow-sm"
      >
        <RotateCw className="w-3.5 h-3.5 text-emerald-400" />
        <span>{t.qibla_calibrate_device_btn || 'Calibrate 3-Axis Magnetometer'}</span>
      </button>

      {/* Sensor Calibration Dialog */}
      <CompassCalibrationDialog
        isOpen={showCalibration}
        onClose={() => setShowCalibration(false)}
      />
    </div>
  );
}
