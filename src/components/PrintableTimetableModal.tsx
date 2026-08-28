import React, { useState, useMemo } from 'react';
import { CalcMethodKey, AsrMadhab } from '../types';
import { useLanguage } from '../utils/LanguageContext';
import { generate7DaySchedule, export7DayTimetablePDF } from '../utils/pdfExport';
import { calculateQibla, METHOD_DETAILS } from '../utils/prayerCalculator';
import { Printer, Download, Copy, Check, X, Calendar, MapPin, Compass, Sliders, Moon, Sparkles, FileText } from 'lucide-react';

interface PrintableTimetableModalProps {
  isOpen: boolean;
  onClose: () => void;
  lat: number;
  lng: number;
  placeName: string;
  methodKey: CalcMethodKey;
  asrMadhab: AsrMadhab;
  use24h: boolean;
  dateFormat: string;
}

export const PrintableTimetableModal: React.FC<PrintableTimetableModalProps> = ({
  isOpen,
  onClose,
  lat,
  lng,
  placeName,
  methodKey,
  asrMadhab,
  use24h,
  dateFormat,
}) => {
  const { t, language } = useLanguage();
  const [startDateStr, setStartDateStr] = useState<string>(() => {
    return new Date().toISOString().split('T')[0];
  });
  const [copied, setCopied] = useState(false);
  const [isExporting, setIsExporting] = useState(false);

  const parsedStartDate = useMemo(() => {
    if (!startDateStr) return new Date();
    const parts = startDateStr.split('-').map(Number);
    if (parts.length === 3) {
      return new Date(parts[0], parts[1] - 1, parts[2], 12, 0, 0);
    }
    return new Date();
  }, [startDateStr]);

  const schedule = useMemo(() => {
    return generate7DaySchedule(lat, lng, parsedStartDate, methodKey, asrMadhab, use24h, dateFormat, language);
  }, [lat, lng, parsedStartDate, methodKey, asrMadhab, use24h, dateFormat, language]);

  const qibla = useMemo(() => {
    return calculateQibla(lat, lng);
  }, [lat, lng]);

  const methodInfo = METHOD_DETAILS[methodKey] || { name: methodKey, desc: '' };

  if (!isOpen) return null;

  // Handler for PDF Export Download
  const handleExportPDF = () => {
    setIsExporting(true);
    try {
      export7DayTimetablePDF({
        lat,
        lng,
        placeName,
        startDate: parsedStartDate,
        methodKey,
        asrMadhab,
        use24h,
        dateFormat,
        language,
      });
    } catch (err) {
      console.error('Failed to export PDF:', err);
    } finally {
      setTimeout(() => setIsExporting(false), 500);
    }
  };

  // Handler for Window Print
  const handlePrint = () => {
    window.print();
  };

  // Handler to copy Markdown/CSV Table
  const handleCopyTable = () => {
    try {
      let text = `AWKAT AL-SALAH • 7-DAY PRAYER TIMETABLE\n`;
      text += `Location: ${placeName} (${lat.toFixed(4)}°, ${lng.toFixed(4)}°)\n`;
      text += `Qibla: ${qibla.bearing}° | Method: ${methodInfo.name} | Asr: ${asrMadhab}\n\n`;
      text += `Date (Gregorian) | Hijri Date | Fajr | Sunrise | Dhuhr | Asr | Maghrib | Isha\n`;
      text += `---|---|---|---|---|---|---|---\n`;

      schedule.forEach((day) => {
        const fajr = day.prayers.find((p) => p.id === 'fajr')?.formattedTime || '--';
        const sunrise = day.prayers.find((p) => p.id === 'sunrise')?.formattedTime || '--';
        const dhuhr = day.prayers.find((p) => p.id === 'dhuhr')?.formattedTime || '--';
        const asr = day.prayers.find((p) => p.id === 'asr')?.formattedTime || '--';
        const maghrib = day.prayers.find((p) => p.id === 'maghrib')?.formattedTime || '--';
        const isha = day.prayers.find((p) => p.id === 'isha')?.formattedTime || '--';

        text += `${day.dateLabel.split(',').slice(0, 2).join(',')} | ${day.hijriDate || ''} | ${fajr} | ${sunrise} | ${dhuhr} | ${asr} | ${maghrib} | ${isha}\n`;
      });

      navigator.clipboard.writeText(text);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch (e) {
      console.error(e);
    }
  };

  return (
    <div
      id="modal-backdrop"
      className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-5 bg-black/80 backdrop-blur-sm animate-fade-in overflow-y-auto"
      onClick={onClose}
    >
      <div
        className="bg-[#0b101f] border border-emerald-500/30 rounded-2xl w-full max-w-4xl max-h-[92vh] flex flex-col shadow-2xl overflow-hidden relative"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Modal Top Bar */}
        <div className="bg-gradient-to-r from-[#022c22] via-[#064e3b] to-[#0f172a] px-5 py-3.5 border-b border-emerald-500/20 flex items-center justify-between no-print">
          <div className="flex items-center gap-2.5">
            <div className="p-2 bg-emerald-500/20 text-emerald-300 rounded-xl border border-emerald-400/30">
              <FileText className="w-5 h-5 text-emerald-400" />
            </div>
            <div>
              <h2 className="text-sm sm:text-base font-black text-white uppercase tracking-tight flex items-center gap-2">
                <span>{t.export_7day_pdf || '7-Day Prayer Timetable'}</span>
                <span className="text-[10px] font-mono font-bold bg-amber-500/20 text-amber-300 border border-amber-500/30 px-2 py-0.5 rounded-full uppercase">
                  PDF & Print
                </span>
              </h2>
              <p className="text-[10.5px] text-emerald-200/80">
                {t.export_pdf_subtitle || 'Printable formatted schedule with dual Gregorian, Hijri, Moon phase & Qibla'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={onClose}
              className="p-1.5 rounded-lg bg-white/5 hover:bg-white/15 text-slate-400 hover:text-white transition-colors"
              title="Close modal (Esc)"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Modal Controls Row */}
        <div className="bg-[#050914] px-5 py-3 border-b border-white/10 flex flex-wrap items-center justify-between gap-3 no-print">
          {/* Start Date Selector */}
          <div className="flex items-center gap-2 text-xs">
            <label htmlFor="modal-start-date" className="text-[11px] font-bold text-slate-300 flex items-center gap-1">
              <Calendar className="w-3.5 h-3.5 text-emerald-400" />
              <span>{t.range_start_date || 'Start Date'}:</span>
            </label>
            <input
              id="modal-start-date"
              type="date"
              value={startDateStr}
              onChange={(e) => setStartDateStr(e.target.value)}
              className="bg-slate-900 border border-white/15 rounded-lg px-2.5 py-1 text-xs text-white outline-none focus:border-emerald-400"
            />
            <button
              type="button"
              onClick={() => setStartDateStr(new Date().toISOString().split('T')[0])}
              className="text-[10px] font-extrabold uppercase px-2 py-1 rounded bg-white/5 hover:bg-white/10 text-slate-300 transition-colors"
            >
              Today
            </button>
          </div>

          {/* Export Action Buttons */}
          <div className="flex items-center gap-2 flex-wrap">
            <button
              type="button"
              onClick={handleCopyTable}
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white/5 hover:bg-white/10 text-slate-200 border border-white/10 text-xs font-bold transition-all active:scale-95"
              title="Copy markdown table to clipboard"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copied ? 'Copied!' : (t.copy_schedule || 'Copy')}</span>
            </button>

            <button
              type="button"
              onClick={handlePrint}
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-100 border border-white/15 text-xs font-bold transition-all active:scale-95"
              title="Print document"
            >
              <Printer className="w-3.5 h-3.5 text-amber-400" />
              <span>{t.print_timetable || 'Print'}</span>
            </button>

            <button
              type="button"
              onClick={handleExportPDF}
              disabled={isExporting}
              className="flex items-center gap-1.5 px-4 py-1.5 rounded-xl bg-gradient-to-r from-emerald-600 to-emerald-500 hover:from-emerald-500 hover:to-emerald-400 text-white shadow-lg text-xs font-black transition-all active:scale-95 disabled:opacity-50"
              title="Generate and download vector PDF"
            >
              <Download className="w-3.5 h-3.5" />
              <span>{isExporting ? 'Generating...' : (t.download_pdf_btn || 'Save as PDF')}</span>
            </button>
          </div>
        </div>

        {/* Modal Scrollable Document Preview Area */}
        <div className="flex-1 overflow-y-auto p-4 sm:p-6 bg-[#040711]">
          {/* Printable Styled Sheet Container */}
          <div className="print-only-container max-w-3xl mx-auto bg-white text-slate-900 rounded-xl shadow-2xl p-5 sm:p-8 border border-slate-200 printable-card">
            
            {/* 1. Document Header Banner */}
            <div className="border-b-2 border-emerald-700 pb-3 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <div>
                <div className="flex items-center gap-2">
                  <span className="text-xl">🕌</span>
                  <h1 className="text-lg sm:text-xl font-black tracking-tight text-emerald-800 uppercase">
                    Awkat AlSalah • أوقات الصلاة
                  </h1>
                </div>
                <p className="text-[11px] font-semibold text-emerald-700 mt-0.5">
                  7-Day Islamic Prayer Timetable • Astronomical Solar Ephemeris
                </p>
              </div>

              <div className="text-left sm:text-right bg-emerald-50 sm:bg-transparent p-2 sm:p-0 rounded-lg">
                <span className="text-xs font-black text-amber-800 block">
                  {schedule[0]?.hijriDate}
                </span>
                <span className="text-[10px] text-slate-500 font-mono">
                  {schedule[0]?.dateLabel.split(',').slice(0, 2).join(',')} — {schedule[6]?.dateLabel.split(',').slice(0, 2).join(',')}
                </span>
              </div>
            </div>

            {/* 2. Metadata Box: Coordinates, Qibla & Calculation Method */}
            <div className="my-3.5 bg-slate-50 border border-slate-200 rounded-lg p-3 grid grid-cols-1 sm:grid-cols-2 gap-2 text-[10.5px]">
              <div className="space-y-0.5">
                <div className="font-bold text-slate-800 flex items-center gap-1">
                  <MapPin className="w-3 h-3 text-emerald-600" />
                  <span><strong>Location:</strong> {placeName || 'Mecca / Custom Location'}</span>
                </div>
                <div className="text-slate-600 font-mono text-[9.5px]">
                  Coordinates: {Math.abs(lat).toFixed(4)}° {lat >= 0 ? 'N' : 'S'}, {Math.abs(lng).toFixed(4)}° {lng >= 0 ? 'E' : 'W'}
                </div>
                <div className="text-slate-700 flex items-center gap-1 font-semibold">
                  <Compass className="w-3 h-3 text-amber-600" />
                  <span>Qibla: <strong>{qibla.bearing}°</strong> ({qibla.direction}) • {Math.round(qibla.distanceKm).toLocaleString()} km to Kaaba</span>
                </div>
              </div>

              <div className="space-y-0.5">
                <div className="font-bold text-slate-800 flex items-center gap-1">
                  <Sliders className="w-3 h-3 text-emerald-600" />
                  <span><strong>Method:</strong> {methodInfo.name}</span>
                </div>
                <div className="text-slate-600 text-[9.5px]">
                  Asr Madhab: <strong>{asrMadhab === 'hanafi' ? 'Hanafi (2x Shadow)' : "Standard (1x - Shafi'i/Maliki/Hanbali)"}</strong>
                </div>
                <div className="text-slate-500 text-[9px] font-mono">
                  Time Format: {use24h ? '24h Military' : '12h Standard'} • Meeus Ephemeris
                </div>
              </div>
            </div>

            {/* 3. 7-Day Table */}
            <div className="overflow-x-auto my-3">
              <table className="w-full text-left text-xs border-collapse border border-slate-200">
                <thead>
                  <tr className="bg-emerald-800 text-white font-bold text-[10.5px]">
                    <th className="p-2 border border-emerald-900">Date (Gregorian)</th>
                    <th className="p-2 border border-emerald-900">Hijri Date</th>
                    <th className="p-2 border border-emerald-900 text-center">Moon</th>
                    <th className="p-2 border border-emerald-900 text-center bg-emerald-900/60">Fajr</th>
                    <th className="p-2 border border-emerald-900 text-center text-emerald-200">Sunrise</th>
                    <th className="p-2 border border-emerald-900 text-center bg-emerald-900/60">Dhuhr</th>
                    <th className="p-2 border border-emerald-900 text-center bg-emerald-900/60">Asr</th>
                    <th className="p-2 border border-emerald-900 text-center bg-emerald-900/60">Maghrib</th>
                    <th className="p-2 border border-emerald-900 text-center bg-emerald-900/60">Isha</th>
                  </tr>
                </thead>
                <tbody>
                  {schedule.map((day, idx) => {
                    const d = new Date(day.date + 'T12:00:00');
                    const isFriday = d.getDay() === 5;
                    const fajr = day.prayers.find((p) => p.id === 'fajr')?.formattedTime || '--';
                    const sunrise = day.prayers.find((p) => p.id === 'sunrise')?.formattedTime || '--';
                    const dhuhr = day.prayers.find((p) => p.id === 'dhuhr')?.formattedTime || '--';
                    const asr = day.prayers.find((p) => p.id === 'asr')?.formattedTime || '--';
                    const maghrib = day.prayers.find((p) => p.id === 'maghrib')?.formattedTime || '--';
                    const isha = day.prayers.find((p) => p.id === 'isha')?.formattedTime || '--';
                    const moon = day.moonPhase;

                    return (
                      <tr
                        key={day.date}
                        className={`border-b border-slate-200 text-[10px] ${
                          isFriday
                            ? 'bg-amber-50 font-semibold'
                            : idx % 2 === 0
                            ? 'bg-white'
                            : 'bg-emerald-50/40'
                        }`}
                      >
                        <td className="p-2 border border-slate-200 whitespace-nowrap font-bold text-slate-900">
                          {day.dateLabel.split(',').slice(0, 2).join(',')}
                          {isFriday && <span className="ml-1 text-[9px] text-amber-700 font-extrabold">(Jumuah)</span>}
                        </td>
                        <td className="p-2 border border-slate-200 whitespace-nowrap text-slate-700">
                          {day.hijriDate || ''}
                        </td>
                        <td className="p-2 border border-slate-200 text-center whitespace-nowrap text-slate-700">
                          {moon && (
                            <span title={`${moon.phaseName} (${moon.illumination}%)`}>
                              {moon.icon} <strong className="text-[9px]">{moon.illumination}%</strong>
                            </span>
                          )}
                        </td>
                        <td className="p-2 border border-slate-200 text-center font-mono font-bold text-slate-900">
                          {fajr}
                        </td>
                        <td className="p-2 border border-slate-200 text-center font-mono text-slate-500">
                          {sunrise}
                        </td>
                        <td className="p-2 border border-slate-200 text-center font-mono font-bold text-slate-900">
                          {dhuhr}
                        </td>
                        <td className="p-2 border border-slate-200 text-center font-mono font-bold text-slate-900">
                          {asr}
                        </td>
                        <td className="p-2 border border-slate-200 text-center font-mono font-bold text-slate-900">
                          {maghrib}
                        </td>
                        <td className="p-2 border border-slate-200 text-center font-mono font-bold text-slate-900">
                          {isha}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>

            {/* 4. Jurisprudential Explanatory Footnotes */}
            <div className="bg-emerald-50 border border-emerald-200 rounded-lg p-2.5 text-[9px] text-emerald-950 leading-relaxed mt-3 space-y-1">
              <div className="font-bold uppercase tracking-wider text-emerald-900 flex items-center gap-1">
                <Sparkles className="w-3 h-3 text-emerald-700" />
                <span>Jurisprudence & Timing Notes:</span>
              </div>
              <p>
                <strong>Fajr:</strong> True astronomical dawn. • <strong>Dhuhr:</strong> Solar culmination (Zawal). • <strong>Asr:</strong> {asrMadhab === 'hanafi' ? 'Hanafi 2x shadow ratio' : 'Standard 1x shadow ratio'}. • <strong>Maghrib:</strong> Sunset. • <strong>Isha:</strong> Nightfall twilight disappearance.
              </p>
            </div>

            {/* 5. Document Stamp & Footer */}
            <div className="pt-3 mt-3 border-t border-slate-200 flex items-center justify-between text-[9px] text-slate-500 font-mono">
              <span>Awkat AlSalah • Jean Meeus Astronomical Solar Ephemeris Engine</span>
              <span>Qibla Bearing: {qibla.bearing}° ({qibla.direction})</span>
            </div>

          </div>
        </div>

        {/* Modal Bottom Status Bar */}
        <div className="bg-[#050914] px-5 py-2.5 border-t border-white/10 flex items-center justify-between text-[10px] text-slate-400 no-print">
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
            <span>Ready for A4/Letter export or direct paper printing</span>
          </div>
          <button
            onClick={onClose}
            className="text-[10px] font-bold text-slate-400 hover:text-white transition-colors"
          >
            {t.about_close || 'Close'}
          </button>
        </div>
      </div>
    </div>
  );
};
export default PrintableTimetableModal;
