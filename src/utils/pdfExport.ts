import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';
import { DailyPrayerTimes, CalcMethodKey, AsrMadhab } from '../types';
import { METHOD_DETAILS, calculateDailyPrayers, calculateQibla, formatDateLabel, getHijriDate, calculateMoonPhase } from './prayerCalculator';

export interface Export7DayOptions {
  lat: number;
  lng: number;
  placeName: string;
  startDate?: Date;
  methodKey: CalcMethodKey;
  asrMadhab: AsrMadhab;
  use24h?: boolean;
  dateFormat?: string;
  language?: string;
}

/**
 * Generates an array of 7 consecutive DailyPrayerTimes starting from `startDate`
 */
export function generate7DaySchedule(
  lat: number,
  lng: number,
  startDate: Date = new Date(),
  methodKey: CalcMethodKey = 'UmmAlQura',
  asrMadhab: AsrMadhab = 'standard',
  use24h: boolean = false,
  dateFormat: string = 'YYYY-MM-DD',
  language: string = 'en'
): DailyPrayerTimes[] {
  const schedule: DailyPrayerTimes[] = [];
  const base = new Date(startDate);
  // normalize time to noon to avoid daylight saving boundary shifts
  base.setHours(12, 0, 0, 0);

  for (let i = 0; i < 7; i++) {
    const d = new Date(base);
    d.setDate(base.getDate() + i);
    const daily = calculateDailyPrayers(lat, lng, d, methodKey, asrMadhab, use24h, dateFormat);
    daily.hijriDate = getHijriDate(d, language);
    daily.moonPhase = calculateMoonPhase(d);
    schedule.push(daily);
  }

  return schedule;
}

/**
 * Generates and downloads a high-precision, beautifully styled 7-Day Prayer Timetable PDF
 */
export function export7DayTimetablePDF(options: Export7DayOptions): jsPDF {
  const {
    lat,
    lng,
    placeName,
    startDate = new Date(),
    methodKey,
    asrMadhab,
    use24h = false,
    dateFormat = 'YYYY-MM-DD',
    language = 'en',
  } = options;

  const schedule = generate7DaySchedule(lat, lng, startDate, methodKey, asrMadhab, use24h, dateFormat, language);
  const qibla = calculateQibla(lat, lng);
  const methodInfo = METHOD_DETAILS[methodKey] || { name: methodKey, desc: '' };

  // Create A4 portrait document
  const doc = new jsPDF({
    orientation: 'portrait',
    unit: 'mm',
    format: 'a4',
  });

  const pageWidth = doc.internal.pageSize.getWidth();
  const pageHeight = doc.internal.pageSize.getHeight();

  // --- Top Decorative Header Banner ---
  // Dark Emerald Background Box
  doc.setFillColor(4, 120, 87); // #047857
  doc.rect(0, 0, pageWidth, 28, 'F');

  // Gold accent line underneath
  doc.setFillColor(245, 158, 11); // #f59e0b
  doc.rect(0, 28, pageWidth, 1.5, 'F');

  // English & Arabic Header Title
  doc.setTextColor(255, 255, 255);
  doc.setFont('helvetica', 'bold');
  doc.setFontSize(16);
  doc.text('AWKAT AL-SALAH • 7-DAY PRAYER TIMETABLE', 14, 12);

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(9);
  doc.setTextColor(209, 250, 229); // light emerald
  doc.text('High-Precision Solar Ephemeris & Astronomical Timetable', 14, 18);

  // Right-aligned Arabic / Hijri indicator
  const firstHijri = schedule[0]?.hijriDate || '';
  const lastHijri = schedule[6]?.hijriDate || '';
  doc.setFont('helvetica', 'bold');
  doc.setFontSize(10);
  doc.setTextColor(254, 240, 138); // amber-200
  doc.text('أوقات الصلاة الأسبوعية', pageWidth - 14, 12, { align: 'right' });
  doc.setFontSize(8);
  doc.setTextColor(255, 255, 255);
  doc.text(`${firstHijri}`, pageWidth - 14, 18, { align: 'right' });

  // --- Location & Parameters Metadata Grid Card ---
  const metaStartY = 34;
  doc.setFillColor(248, 250, 252); // #f8fafc slate-50
  doc.setDrawColor(226, 232, 240); // slate-200
  doc.roundedRect(14, metaStartY, pageWidth - 28, 26, 2, 2, 'FD');

  // Left Column: Location & Coordinates & Qibla
  doc.setFontSize(9);
  doc.setTextColor(15, 23, 42); // slate-900
  doc.setFont('helvetica', 'bold');
  doc.text(`Location: ${placeName || 'Mecca / Custom Location'}`, 18, metaStartY + 6);

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(8);
  doc.setTextColor(71, 85, 105); // slate-600
  const latStr = `${Math.abs(lat).toFixed(4)}° ${lat >= 0 ? 'N' : 'S'}`;
  const lngStr = `${Math.abs(lng).toFixed(4)}° ${lng >= 0 ? 'E' : 'W'}`;
  doc.text(`Coordinates: ${latStr}, ${lngStr}`, 18, metaStartY + 12);
  doc.text(`Qibla Bearing: ${qibla.bearing}° from True North (${qibla.direction}) • Distance: ${Math.round(qibla.distanceKm).toLocaleString()} km to Kaaba`, 18, metaStartY + 18);
  doc.text(`Time Format: ${use24h ? '24-Hour Military' : '12-Hour Standard (AM/PM)'} • Generated: ${new Date().toLocaleString()}`, 18, metaStartY + 24);

  // Right Column: Calculation Authority & Asr Madhab
  const rightColX = pageWidth / 2 + 10;
  doc.setFont('helvetica', 'bold');
  doc.setFontSize(8.5);
  doc.setTextColor(15, 23, 42);
  doc.text(`Method: ${methodInfo.name}`, rightColX, metaStartY + 6);

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(8);
  doc.setTextColor(71, 85, 105);
  doc.text(`Asr Jurisprudence: ${asrMadhab === 'hanafi' ? 'Hanafi (2x Shadow Multiplier)' : "Standard (1x Shadow - Shafi'i/Maliki/Hanbali)"}`, rightColX, metaStartY + 12);
  doc.text(`Calculation Basis: Jean Meeus Astronomical Ephemeris`, rightColX, metaStartY + 18);
  doc.text(`Hijri Span: ${firstHijri} to ${lastHijri}`, rightColX, metaStartY + 24);

  // --- 7-Day Timetable AutoTable ---
  const tableRows = schedule.map((day) => {
    const d = new Date(day.date + 'T12:00:00');
    const dayOfWeek = d.toLocaleDateString(language === 'es' ? 'es-ES' : language === 'de' ? 'de-DE' : 'en-US', { weekday: 'short' });
    const isFriday = d.getDay() === 5;

    const fajr = day.prayers.find((p) => p.id === 'fajr')?.formattedTime || '--';
    const sunrise = day.prayers.find((p) => p.id === 'sunrise')?.formattedTime || '--';
    const dhuhr = day.prayers.find((p) => p.id === 'dhuhr')?.formattedTime || '--';
    const asr = day.prayers.find((p) => p.id === 'asr')?.formattedTime || '--';
    const maghrib = day.prayers.find((p) => p.id === 'maghrib')?.formattedTime || '--';
    const isha = day.prayers.find((p) => p.id === 'isha')?.formattedTime || '--';

    const moon = day.moonPhase;
    const moonText = moon ? `${moon.icon} ${moon.illumination}%` : '';

    const dateFormatted = d.toLocaleDateString(language === 'es' ? 'es-ES' : language === 'de' ? 'de-DE' : 'en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
    });

    return [
      `${dayOfWeek}, ${dateFormatted}${isFriday ? ' (Jumuah)' : ''}`,
      day.hijriDate || '',
      moonText,
      fajr,
      sunrise,
      dhuhr,
      asr,
      maghrib,
      isha,
    ];
  });

  autoTable(doc, {
    startY: metaStartY + 30,
    head: [[
      'Date (Gregorian)',
      'Hijri Date',
      'Moon Phase',
      'Fajr (الفجر)',
      'Sunrise (الشروق)',
      'Dhuhr (الظهر)',
      'Asr (العصر)',
      'Maghrib (المغرب)',
      'Isha (العشاء)',
    ]],
    body: tableRows,
    theme: 'grid',
    headStyles: {
      fillColor: [4, 120, 87], // Emerald-700
      textColor: [255, 255, 255],
      fontStyle: 'bold',
      fontSize: 8,
      halign: 'center',
      valign: 'middle',
      cellPadding: 2.5,
    },
    columnStyles: {
      0: { halign: 'left', fontStyle: 'bold', cellWidth: 32 },
      1: { halign: 'left', cellWidth: 28 },
      2: { halign: 'center', cellWidth: 20 },
      3: { halign: 'center', fontStyle: 'bold', cellWidth: 16 },
      4: { halign: 'center', textColor: [100, 116, 139], cellWidth: 16 }, // sunrise muted
      5: { halign: 'center', fontStyle: 'bold', cellWidth: 16 },
      6: { halign: 'center', fontStyle: 'bold', cellWidth: 16 },
      7: { halign: 'center', fontStyle: 'bold', cellWidth: 16 },
      8: { halign: 'center', fontStyle: 'bold', cellWidth: 16 },
    },
    styles: {
      fontSize: 7.5,
      cellPadding: 2.5,
      lineColor: [226, 232, 240],
      lineWidth: 0.2,
      valign: 'middle',
    },
    alternateRowStyles: {
      fillColor: [240, 253, 244], // very soft light emerald
    },
    didParseCell: (data) => {
      // Highlight Friday rows in pale golden-emerald
      if (data.section === 'body' && data.row.raw && String(data.row.raw[0]).includes('Jumuah')) {
        data.cell.styles.fillColor = [254, 243, 199]; // amber-100
        if (data.column.index === 0) {
          data.cell.styles.textColor = [180, 83, 9]; // amber-700
        }
      }
    },
    margin: { left: 14, right: 14 },
  });

  // --- Islamic Rules & Sunnah Reminders Callout Box ---
  const finalY = ((doc as unknown as { lastAutoTable?: { finalY?: number } }).lastAutoTable?.finalY || 180) + 6;

  doc.setFillColor(240, 253, 250); // teal-50
  doc.setDrawColor(204, 251, 241); // teal-100
  doc.roundedRect(14, finalY, pageWidth - 28, 30, 2, 2, 'FD');

  doc.setFont('helvetica', 'bold');
  doc.setFontSize(8);
  doc.setTextColor(15, 118, 110); // teal-700
  doc.text('ISLAMIC JURISPRUDENCE & TIMING NOTES', 18, finalY + 5.5);

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(7);
  doc.setTextColor(51, 65, 85);
  doc.text('• Fajr: Begins at true dawn (Subh Sadiq) when twilight illumination starts spreading horizontally across the eastern horizon.', 18, finalY + 11);
  doc.text('• Dhuhr: Commences immediately after solar culmination (Zawal) when the sun passes the meridian.', 18, finalY + 16);
  doc.text(`• Asr: Begins when shadow equals object length (${asrMadhab === 'hanafi' ? 'Hanafi: 2x shadow length' : 'Standard: 1x shadow length'}) plus noon shadow.`, 18, finalY + 21);
  doc.text('• Maghrib: Begins at complete sunset when the solar disc vanishes below the horizon • Isha: Begins after red twilight disappears.', 18, finalY + 26);

  // --- Bottom Footer ---
  const footerY = pageHeight - 12;
  doc.setDrawColor(226, 232, 240);
  doc.line(14, footerY - 4, pageWidth - 14, footerY - 4);

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(7);
  doc.setTextColor(148, 163, 184); // slate-400
  doc.text('Awkat AlSalah • Verified Astronomical Calculations (Jean Meeus Algorithms)', 14, footerY);
  doc.text(`Page 1 of 1 • Local Qibla: ${qibla.bearing}°`, pageWidth - 14, footerY, { align: 'right' });

  // Save/Download PDF document
  const safeCity = (placeName || 'PrayerSchedule').replace(/[^a-zA-Z0-9_-]/g, '_');
  const dateStr = startDate.toISOString().split('T')[0];
  const filename = `Awkat_AlSalah_7Day_${safeCity}_${dateStr}.pdf`;
  doc.save(filename);

  return doc;
}
