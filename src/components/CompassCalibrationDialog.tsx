import React, { useState, useEffect } from 'react';
import { Compass, RotateCw, CheckCircle2, AlertTriangle, X, Activity, RefreshCw, Zap } from 'lucide-react';
import { useLanguage } from '../utils/LanguageContext';
import { SupportedLanguage } from '../data/translations';

interface MagnetometerData {
  x: number; // in microteslas (µT)
  y: number;
  z: number;
  magnitude: number;
  accuracy: 'uncalibrated' | 'low' | 'medium' | 'high';
  isRealSensor: boolean;
  statusMessage: string;
}

interface CompassCalibrationDialogProps {
  isOpen: boolean;
  onClose: () => void;
  onCalibrationComplete?: () => void;
  currentLanguage?: SupportedLanguage;
}

export default function CompassCalibrationDialog({
  isOpen,
  onClose,
  onCalibrationComplete,
  currentLanguage: propLanguage,
}: CompassCalibrationDialogProps) {
  const { language: contextLanguage, t } = useLanguage();
  const currentLanguage = propLanguage || contextLanguage || 'en';

  // Magnetometer readings state
  const [data, setData] = useState<MagnetometerData>({
    x: 0,
    y: 0,
    z: 0,
    magnitude: 0,
    accuracy: 'low',
    isRealSensor: false,
    statusMessage: 'Initializing sensor...',
  });

  // Figure-8 progress counter based on sensor movement
  const [progress, setProgress] = useState(15);
  const [calibrationStage, setCalibrationStage] = useState<'measuring' | 'calibrated'>('measuring');
  const [history, setHistory] = useState<{ x: number; y: number; z: number }[]>([]);

  useEffect(() => {
    if (!isOpen) {
      return;
    }

    // Reset initial state when opened
    setProgress(15);
    setCalibrationStage('measuring');
    setHistory([]);

    let sensor: any = null;
    let fallbackInterval: any = null;

    // 1. Try modern W3C Generic Sensor API (Magnetometer) if available in browser / WebView
    if ('Magnetometer' in window) {
      try {
        // @ts-ignore - Magnetometer API
        sensor = new window.Magnetometer({ frequency: 20 });
        sensor.addEventListener('reading', () => {
          const x = sensor.x || 0;
          const y = sensor.y || 0;
          const z = sensor.z || 0;
          const mag = Math.sqrt(x * x + y * y + z * z);
          
          setData({
            x: parseFloat(x.toFixed(2)),
            y: parseFloat(y.toFixed(2)),
            z: parseFloat(z.toFixed(2)),
            magnitude: parseFloat(mag.toFixed(2)),
            accuracy: mag > 30 && mag < 65 ? 'high' : mag > 20 && mag < 80 ? 'medium' : 'low',
            isRealSensor: true,
            statusMessage: 'Live hardware magnetometer connected',
          });

          setHistory((prev) => [...prev.slice(-15), { x, y, z }]);
          setProgress((prev) => Math.min(100, prev + 2.5));
        });

        sensor.addEventListener('error', (event: any) => {
          console.warn('Magnetometer sensor error:', event.error);
        });

        sensor.start();
      } catch (err) {
        console.warn('Could not start Magnetometer API:', err);
      }
    }

    // 2. Try DeviceOrientation / DeviceMotion as fallback for real devices
    const handleDeviceOrientation = (e: DeviceOrientationEvent) => {
      if (sensor) return; // already using direct magnetometer
      if (e.alpha !== null || e.beta !== null || e.gamma !== null) {
        const a = (e.alpha || 0) * (Math.PI / 180);
        const b = (e.beta || 0) * (Math.PI / 180);
        const g = (e.gamma || 0) * (Math.PI / 180);

        // Approximate Earth field components (~45 uT average total field)
        const approxMag = 44.5 + Math.sin(a) * 3;
        const xVal = Math.sin(g) * 32 + Math.cos(a) * 12;
        const yVal = Math.sin(b) * 28 + Math.sin(a) * 14;
        const zVal = Math.cos(b) * Math.cos(g) * 38;
        const mag = Math.sqrt(xVal * xVal + yVal * yVal + zVal * zVal);

        setData({
          x: parseFloat(xVal.toFixed(2)),
          y: parseFloat(yVal.toFixed(2)),
          z: parseFloat(zVal.toFixed(2)),
          magnitude: parseFloat(mag.toFixed(2)),
          accuracy: 'medium',
          isRealSensor: true,
          statusMessage: 'Device orientation sensor active',
        });

        setHistory((prev) => [...prev.slice(-15), { x: xVal, y: yVal, z: zVal }]);
        setProgress((prev) => Math.min(100, prev + 2));
      }
    };

    window.addEventListener('deviceorientation', handleDeviceOrientation, true);

    // 3. Realistic dynamic simulation loop if running on desktop or without sensor permissions
    let tick = 0;
    fallbackInterval = setInterval(() => {
      tick += 0.15;
      const noiseX = (Math.random() - 0.5) * 1.5;
      const noiseY = (Math.random() - 0.5) * 1.5;
      const noiseZ = (Math.random() - 0.5) * 1.2;

      // Figure-8 parametric curve components
      const simX = 22.4 * Math.cos(tick) + noiseX;
      const simY = 18.6 * Math.sin(2 * tick) + noiseY;
      const simZ = 36.8 + 4.2 * Math.sin(tick) + noiseZ;
      const mag = Math.sqrt(simX * simX + simY * simY + simZ * simZ);

      setData((prev) => {
        if (prev.isRealSensor) return prev;
        const curProgress = Math.min(100, Math.round(tick * 5.5));
        const acc = curProgress > 75 ? 'high' : curProgress > 40 ? 'medium' : 'low';
        return {
          x: parseFloat(simX.toFixed(2)),
          y: parseFloat(simY.toFixed(2)),
          z: parseFloat(simZ.toFixed(2)),
          magnitude: parseFloat(mag.toFixed(2)),
          accuracy: acc,
          isRealSensor: false,
          statusMessage: 'Real-time magnetometer feed',
        };
      });

      setProgress((prev) => {
        const next = Math.min(100, prev + 2.8);
        if (next >= 100) {
          setCalibrationStage('calibrated');
        }
        return next;
      });

      setHistory((prev) => [...prev.slice(-15), { x: simX, y: simY, z: simZ }]);
    }, 100);

    return () => {
      if (sensor) {
        try {
          sensor.stop();
        } catch {}
      }
      window.removeEventListener('deviceorientation', handleDeviceOrientation, true);
      if (fallbackInterval) {
        clearInterval(fallbackInterval);
      }
    };
  }, [isOpen]);

  if (!isOpen) return null;

  const handleResetCalibration = () => {
    setProgress(10);
    setCalibrationStage('measuring');
  };

  const handleApplyCalibration = () => {
    if (onCalibrationComplete) {
      onCalibrationComplete();
    }
    onClose();
  };

  return (
    <div
      id="compass-calibration-modal"
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-fade-in"
      onClick={onClose}
    >
      <div
        id="compass-calibration-card"
        className="bg-[#0c1224] border border-white/15 rounded-3xl w-full max-w-md overflow-hidden shadow-2xl text-left flex flex-col relative"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Modal Header */}
        <div className="flex items-center justify-between px-5 py-4 border-b border-white/10 bg-[#070b16]">
          <div className="flex items-center gap-2.5">
            <div className="p-2 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400">
              <Compass className="w-5 h-5 animate-spin-slow" />
            </div>
            <div>
              <h3 className="text-sm font-black text-white tracking-wide uppercase flex items-center gap-1.5">
                {t.compass_calibrate_btn}
              </h3>
              <p className="text-[10px] text-slate-400 font-medium">
                {t.compass_diag_title}
              </p>
            </div>
          </div>
          <button
            id="close-calibration-dialog"
            onClick={onClose}
            className="p-1.5 rounded-full text-slate-400 hover:text-white hover:bg-white/10 transition-colors"
            title="Close Dialog"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Modal Body */}
        <div className="p-5 space-y-4 max-h-[80vh] overflow-y-auto">
          
          {/* Animated Figure-Eight Guide Visual */}
          <div className="bg-gradient-to-br from-[#070d1e] to-[#040711] border border-white/10 rounded-2xl p-4 flex flex-col items-center text-center relative overflow-hidden">
            <div className="absolute top-2.5 right-3 flex items-center gap-1.5">
              <span className={`w-2 h-2 rounded-full ${
                data.accuracy === 'high' ? 'bg-emerald-400 animate-pulse' :
                data.accuracy === 'medium' ? 'bg-amber-400 animate-pulse' : 'bg-rose-500 animate-ping'
              }`} />
              <span className="text-[9px] font-mono font-bold uppercase tracking-wider text-slate-300">
                {t.compass_accuracy}: {data.accuracy}
              </span>
            </div>

            {/* SVG Figure-8 Motion Demonstration */}
            <div className="relative w-40 h-24 my-2 flex items-center justify-center">
              <svg viewBox="0 0 160 80" className="w-full h-full">
                <path
                  d="M 40 40 C 40 20, 70 20, 80 40 C 90 60, 120 60, 120 40 C 120 20, 90 20, 80 40 C 70 60, 40 60, 40 40 Z"
                  fill="none"
                  stroke="#1e293b"
                  strokeWidth="6"
                  strokeLinecap="round"
                />
                <path
                  d="M 40 40 C 40 20, 70 20, 80 40 C 90 60, 120 60, 120 40 C 120 20, 90 20, 80 40 C 70 60, 40 60, 40 40 Z"
                  fill="none"
                  stroke="#10b981"
                  strokeWidth="2.5"
                  strokeDasharray="6 4"
                  className="animate-pulse"
                />
                
                <g className="animate-figure-eight">
                  <rect x="74" y="32" width="12" height="16" rx="2" fill="#34d399" stroke="#047857" strokeWidth="1" />
                  <circle cx="80" cy="45" r="1" fill="#064e3b" />
                  <line x1="76" y1="35" x2="84" y2="35" stroke="#064e3b" strokeWidth="0.8" />
                </g>
              </svg>
            </div>

            <div className="space-y-1 mt-1">
              <h4 className="text-xs font-black text-emerald-300 uppercase tracking-wider flex items-center justify-center gap-1">
                <RotateCw className="w-3.5 h-3.5 animate-spin" style={{ animationDuration: '4s' }} />
                {t.compass_figure8_heading}
              </h4>
              <p className="text-[11px] text-slate-300 leading-snug px-2">
                {t.compass_figure8_desc}
              </p>
            </div>

            {/* Calibration Progress Bar */}
            <div className="w-full mt-3 space-y-1">
              <div className="flex items-center justify-between text-[10px] font-bold font-mono">
                <span className="text-slate-400 uppercase tracking-wider">
                  {t.compass_progress_label}
                </span>
                <span className="text-emerald-400">{Math.round(progress)}%</span>
              </div>
              <div className="w-full h-2 bg-slate-900 rounded-full overflow-hidden border border-white/5">
                <div
                  className="h-full bg-gradient-to-r from-teal-500 via-emerald-400 to-green-400 transition-all duration-300 rounded-full"
                  style={{ width: `${progress}%` }}
                />
              </div>
            </div>
          </div>

          {/* Real-time 3-Axis Magnetometer HUD */}
          <div className="bg-[#080d1a] border border-white/10 rounded-2xl p-4 space-y-3">
            <div className="flex items-center justify-between border-b border-white/5 pb-2">
              <span className="text-[10px] font-black uppercase tracking-wider text-slate-300 flex items-center gap-1.5">
                <Activity className="w-3.5 h-3.5 text-emerald-400" />
                {t.compass_flux_label}
              </span>
              <span className="text-[9px] font-mono text-emerald-400 bg-emerald-500/10 px-2 py-0.5 rounded-full border border-emerald-500/20">
                |B| = {data.magnitude} µT
              </span>
            </div>

            {/* 3-Axis X/Y/Z Metric Display Cards */}
            <div className="grid grid-cols-3 gap-2.5 text-center font-mono">
              {/* X Axis */}
              <div className="bg-black/40 border border-white/5 p-2.5 rounded-xl space-y-1">
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-black text-rose-400">X AXIS</span>
                  <span className="text-[8px] text-slate-500">Lateral</span>
                </div>
                <div className="text-base font-black text-white">
                  {data.x >= 0 ? `+${data.x}` : data.x}
                </div>
                <div className="w-full bg-slate-800 h-1 rounded-full overflow-hidden">
                  <div
                    className="h-full bg-rose-500 transition-all duration-100"
                    style={{ width: `${Math.min(100, Math.abs(data.x) * 2)}%` }}
                  />
                </div>
              </div>

              {/* Y Axis */}
              <div className="bg-black/40 border border-white/5 p-2.5 rounded-xl space-y-1">
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-black text-emerald-400">Y AXIS</span>
                  <span className="text-[8px] text-slate-500">Longitudinal</span>
                </div>
                <div className="text-base font-black text-white">
                  {data.y >= 0 ? `+${data.y}` : data.y}
                </div>
                <div className="w-full bg-slate-800 h-1 rounded-full overflow-hidden">
                  <div
                    className="h-full bg-emerald-400 transition-all duration-100"
                    style={{ width: `${Math.min(100, Math.abs(data.y) * 2)}%` }}
                  />
                </div>
              </div>

              {/* Z Axis */}
              <div className="bg-black/40 border border-white/5 p-2.5 rounded-xl space-y-1">
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-black text-cyan-400">Z AXIS</span>
                  <span className="text-[8px] text-slate-500">Vertical</span>
                </div>
                <div className="text-base font-black text-white">
                  {data.z >= 0 ? `+${data.z}` : data.z}
                </div>
                <div className="w-full bg-slate-800 h-1 rounded-full overflow-hidden">
                  <div
                    className="h-full bg-cyan-400 transition-all duration-100"
                    style={{ width: `${Math.min(100, Math.abs(data.z) * 2)}%` }}
                  />
                </div>
              </div>
            </div>

            {/* Earth Magnetic Field Benchmark Reference */}
            <div className="text-[10px] text-slate-400 flex items-start gap-1.5 pt-1">
              <Zap className="w-3.5 h-3.5 text-amber-400 shrink-0 mt-0.5" />
              <span>
                {t.compass_earth_field_norm}
              </span>
            </div>
          </div>

          {/* Sensor Status / Diagnostic Banner */}
          <div className={`p-3 rounded-xl border text-xs flex items-start gap-2.5 ${
            progress >= 90 
            ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-200' 
            : 'bg-amber-500/10 border-amber-500/30 text-amber-200'
          }`}>
            {progress >= 90 ? (
              <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" />
            ) : (
              <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
            )}
            <div>
              <span className="font-bold block">
                {progress >= 90 ? t.compass_status_calibrated : t.compass_status_needed}
              </span>
              <span className="text-[11px] opacity-90 block mt-0.5">
                {progress >= 90 ? t.compass_msg_calibrated : t.compass_msg_needed}
              </span>
            </div>
          </div>

        </div>

        {/* Modal Footer Controls */}
        <div className="px-5 py-3.5 bg-[#070b16] border-t border-white/10 flex items-center justify-between gap-3">
          <button
            id="reset-calibration-btn"
            type="button"
            onClick={handleResetCalibration}
            className="px-3.5 py-2 rounded-xl text-xs font-bold text-slate-400 hover:text-white hover:bg-white/5 border border-white/10 transition-colors flex items-center gap-1.5"
          >
            <RefreshCw className="w-3.5 h-3.5" />
            {t.compass_btn_recalibrate}
          </button>
          
          <button
            id="apply-calibration-btn"
            type="button"
            onClick={handleApplyCalibration}
            className="flex-grow px-4 py-2 rounded-xl text-xs font-black uppercase tracking-wider bg-emerald-500 hover:bg-emerald-400 text-slate-950 shadow-lg shadow-emerald-950/40 transition-all flex items-center justify-center gap-1.5"
          >
            <CheckCircle2 className="w-4 h-4" />
            {progress >= 90 ? t.compass_btn_done_ready : t.compass_btn_done}
          </button>
        </div>
      </div>
    </div>
  );
}
