import React, { useState } from 'react';
import Markdown from 'react-markdown';
import { useLanguage } from '../utils/LanguageContext';
import { SupportedLanguage } from '../data/translations';
import { 
  X, 
  Globe, 
  Compass, 
  BookOpen, 
  HelpCircle, 
  Calculator, 
  CheckCircle2, 
  Sparkles,
  ShieldCheck,
  Languages
} from 'lucide-react';

interface UserGuideModalProps {
  isOpen: boolean;
  onClose: () => void;
  currentLanguage?: SupportedLanguage;
  onLanguageChange?: (lang: SupportedLanguage) => void;
}

interface GuideContent {
  title: string;
  subtitle: string;
  calcGuideMarkdown: string;
  qiblaGuideMarkdown: string;
  faqGuideMarkdown: string;
  roadmapMarkdown: string;
}

const GUIDE_DATA: Record<SupportedLanguage, GuideContent> = {
  en: {
    title: 'Awkat AlSalah Knowledge & User Guide',
    subtitle: 'Astronomical Fiqh, Regional Calculation Standards & Geodesic Qibla Navigation',
    calcGuideMarkdown: `
# 📐 Regional Islamic Calculation Methods Guide

Islamic prayer times rely on precise celestial mechanics and solar geometry calculated using Jean Meeus astronomical algorithms. Each worldwide regional Islamic authority adopts specific solar twilight depression angles suited to its geographical latitude and atmospheric conditions.

---

## 🏛️ Comprehensive Regional Calculation Standards

| Geographic Region | Recommended Authority | Twilight Angles / Calculation Rules | Key Juristic Notes |
| :--- | :--- | :--- | :--- |
| **🇺🇸 🇨🇦 North America** | **ISNA (Islamic Society of North America)** | Fajr: \`15.0°\` • Isha: \`15.0°\` | Prevents excessive hardship during short winter nights and high-latitude summers across the USA & Canada. |
| **🇪🇺 🌍 Europe, Americas, Global** | **Muslim World League (MWL / Rabita)** | Fajr: \`18.0°\` • Isha: \`17.0°\` | Widely endorsed standard across the global Muslim diaspora and European mosques. |
| **🇩🇪 🇹🇷 Germany & Turkey** | **Diyanet İşleri Başkanlığı** | Fajr: \`18.0°\` • Isha: \`17.0°\` (with Ihtiyat adjustments) | Official standard for Turkish-Islamic and German community centers (DITIB, IGMG, etc.). |
| **🇸🇦 🇦🇪 Arabian Peninsula** | **Umm Al-Qura University (Makkah)** | Fajr: \`18.5°\` • Isha: \`90 min post-Maghrib\` (\`120 min\` during Ramadan) | Standard calendar for Saudi Arabia, UAE, Kuwait, Qatar, Bahrain, and Oman. |
| **🇵🇰 🇮🇳 🇧🇩 South Asia** | **University of Islamic Sciences, Karachi** | Fajr: \`18.0°\` • Isha: \`18.0°\` | Official method in Pakistan, India, Bangladesh, and Afghanistan. |
| **🇪🇬 🇸🇩 🇱🇾 Africa, Levant & Middle East** | **Egyptian General Authority of Survey** | Fajr: \`19.5°\` • Isha: \`17.5°\` | Widely utilized in Egypt, Sudan, Libya, Jordan, Lebanon, Syria, and Palestine. |
| **🇮🇷 🇮🇶 Shia Ithna-Ashari** | **Institute of Geophysics, University of Tehran** | Fajr: \`17.7°\` • Maghrib: \`4.5°\` • Isha: \`14.0°\` | Features sunset twilight disappearance (4.5°) before Maghrib prayer. |
| **🌐 Global Moon Watch** | **Moonsighting Committee Worldwide** | Fajr: \`18.0°\` • Isha: \`18.0°\` (with seasonal twilight interpolation) | Rigorous observational astronomy for temperate and high-latitude zones. |

---

## ⏳ Asr Jurisprudence (Madhab Shadow Ratios)

The onset of the **Asr (Afternoon)** prayer is determined by the length of an object's shadow relative to its midday noon shadow (*Zill al-Zawal*):

* **Standard / Jumhur (Shafi'i, Maliki, Hanbali, Ja'fari & Two Disciples of Abu Hanifa)**:
  $$\\text{Shadow Length} = \\text{Midday Shadow} + 1.0 \\times \\text{Object Height}$$
* **Hanafi School (Asr al-Thani)**:
  $$\\text{Shadow Length} = \\text{Midday Shadow} + 2.0 \\times \\text{Object Height}$$
  *Under the Hanafi method, Asr begins approximately 45 to 65 minutes later than the standard time.*

---

## 🌐 High Latitude Twilight Solutions

In extreme latitudes (above $48.5^\\circ\\text{ N/S}$ such as Scandinavia, UK, Northern Europe, Canada, and Alaska), genuine astronomical twilight may never cease during midsummer (the "White Nights"). The app provides three classical juristic mitigation rules:

1. **Angle-Based Rule (*Aqrab al-Balad*)**: Divides the night proportionally according to twilight angles.
2. **One-Seventh Rule (*Sub' al-Layl*)**: Fajr begins at the last $1/7\\text{th}$ of the night, while Isha begins after the first $1/7\\text{th}$.
3. **Middle of the Night (*Nisf al-Layl*)**: Limits twilight to a maximum of $50\\%$ of the total nocturnal duration between sunset and sunrise.
`,
    qiblaGuideMarkdown: `
# 🧭 Qibla Great-Circle Geodesic Compass Guide

The Qibla is the exact direction from any coordinates on Earth towards the holy **Kaaba in Makkah Al-Mukarramah** ($21.4225^{\\circ}\\text{ N}, 39.8262^{\\circ}\\text{ E}$).

---

## 🧮 Great-Circle Spherical Trigonometry

Because Earth is an oblate spheroid, calculating the authentic directional heading to Makkah requires **Great-Circle Forward Azimuth Spherical Trigonometry**:

$$\\theta = \\operatorname{atan2}\\left(\\sin(\\Delta\\lambda) \\cdot \\cos(\\phi_2), \\cos(\\phi_1)\\sin(\\phi_2) - \\sin(\\phi_1)\\cos(\\phi_2)\\cos(\\Delta\\lambda)\\right)$$

Where:
* $\\phi_1, \\lambda_1$ = User's current latitude and longitude in radians
* $\\phi_2, \\lambda_2$ = Kaaba coordinates ($21.4225^{\\circ}\\text{ N}, 39.8262^{\\circ}\\text{ E}$)
* $\\Delta\\lambda = \\lambda_2 - \\lambda_1$ (Longitudinal delta)

---

## 📱 How to Use the Live Interactive Compass

1. **Hold Your Phone Flat**: Place the smartphone horizontally in the palm of your hand like an authentic magnetic lensatic compass.
2. **Rotate Slowly**: Turn your body until the dynamic green needle points directly upwards to the **Kaaba Symbol (12 o'clock / Zenith)**.
3. **Alignment Lock & Haptic Feedback**: When aligned within $\\pm 3^{\\circ}$, the dial highlights with an energetic emerald beacon, and your device triggers a gentle haptic confirmation pulse.

---

## 🔄 Sensor Calibration Procedure (Figure-8 Technique)

Smartphones utilize internal 3-axis magnetometers that can become distorted by metallic objects, laptops, and steel rebar:

* **Wave in a Figure-8**: Hold the device securely and smoothly wave it through the air in a figure-8 infinity motion ($\\infty$) for **3 to 5 seconds**.
* **Check Sensor Health Badge**: The compass badge will elevate from *Calibrating* to *High Accuracy (±1°)*.
* **Keep Clear of Magnets**: Keep the phone at least 30 cm (1 ft) away from magnetic phone case clasps, speakers, and large ferrous metals.
`,
    faqGuideMarkdown: `
# ❓ Frequently Asked Questions (FAQ)

### 1. Calculation Methods & Twilight Angles
#### Q: Why do different calculation methods give different times for Fajr and Isha?
**A:** The entry of **Fajr (Dawn)** corresponds to the first appearance of astronomical morning twilight (*al-Fajr al-Sadiq*), and **Isha (Nightfall)** corresponds to the complete disappearance of evening twilight (*al-Shafaq*). Because atmospheric clarity and horizons vary worldwide, different Islamic authorities have established different solar depression angles beneath the horizon:
* **ISNA (North America)**: Uses $15.0^{\\circ}$ for both Fajr and Isha to avoid excessive hardship during long summer days and short winter nights.
* **Muslim World League (MWL)**: Uses $18.0^{\\circ}$ for Fajr and $17.0^{\\circ}$ for Isha, which is widely adopted across Europe and international communities.
* **Egyptian Survey Authority**: Uses $19.5^{\\circ}$ for Fajr and $17.5^{\\circ}$ for Isha, common in Africa and the Levant.
* **Umm Al-Qura (Makkah)**: Uses $18.5^{\\circ}$ for Fajr and a fixed 90-minute interval (120 minutes in Ramadan) after Maghrib for Isha.

#### Q: How should I choose the best calculation method for my location?
**A:** As a general rule, select the authority established for your geographical region (e.g., **ISNA** in North America, **Diyanet** in Germany/Turkey, **MWL** across Europe, **Umm Al-Qura** in the Gulf, **Karachi** in South Asia, and **Egyptian Authority** in North Africa and the Middle East).

---

### 2. Mosque Schedules & Precautionary Buffers (*Ihtiyat*)
#### Q: Why does the app time differ by 1 to 3 minutes from my local mosque schedule?
**A:** Many local mosques incorporate a traditional precautionary safety buffer called ***Ihtiyat*** (usually adding 2–3 minutes to Maghrib/Fajr or subtracting a minute from Imsak) before publishing printed schedules. This ensures congregation members do not begin prayers prematurely or fast late. 
**Awkat AlSalah** computes exact astronomical event thresholds to the second according to pure NOAA solar ephemeris algorithms. If your local mosque follows a specific buffer, you can apply manual minute offsets under the **Params (Parameters)** tab.

#### Q: Why does Diyanet in Germany differ slightly from other European timetables?
**A:** Diyanet applies standardized table adjustments and safety buffers to ensure uniform prayer schedules across entire municipal districts rather than individual rooftop coordinates.

---

### 3. Qibla Compass Accuracy & Geodesic Navigation
#### Q: Is the Qibla calculated as a straight line on a flat map or as a Great-Circle arc?
**A:** It computes the true **Great-Circle (orthodromic) geodesic azimuth** across Earth's curved spherical geoid. On a standard 2D flat map (Mercator projection), a Great-Circle route appears as a curved line, but it represents the shortest direct spherical distance to the Holy Kaaba in Makkah ($21.4225^{\\circ}\\text{ N}, 39.8262^{\\circ}\\text{ E}$).

#### Q: What is the difference between True North and Magnetic North?
**A:** A magnetic compass points toward Earth's magnetic north pole, which shifts over time and deviates from the geographic True North (geographic North Pole). **Awkat AlSalah** corrects for this magnetic declination angle in real time using your GPS coordinates to deliver True Qibla alignment.

#### Q: Why is my compass needle erratic or spinning?
**A:** Smartphone magnetometers are sensitive to electromagnetic interference (EMI) and ferromagnetic materials. Common causes include:
* Magnetic phone cases, folio clasps, or metal kickstands.
* Proximity to laptop batteries, speakers, or reinforced concrete structures with steel rebar.
* **Solution**: Step away from metallic objects and wave the device smoothly in a figure-8 motion ($\\infty$) for 3–5 seconds to calibrate the sensor.

---

### 4. Asr Jurisprudence (Madhab Shadow Ratios)
#### Q: Why are there two different times available for Asr?
**A:** The classical schools of Islamic jurisprudence define the start of Asr by measuring the length of an object's shadow relative to its midday minimum shadow:
* **Standard / Jumhur (Shafi'i, Maliki, Hanbali, Ja'fari)**: Asr begins when the shadow equals the object's height plus its noon shadow ($1\\times$ shadow ratio).
* **Hanafi (Asr al-Thani)**: Asr begins when the shadow equals twice the object's height plus its noon shadow ($2\\times$ shadow ratio), starting roughly 45–65 minutes later.

---

### 5. High Latitude Twilight Solutions
#### Q: How does the app calculate Fajr and Isha in Northern Europe or Scandinavia during summer?
**A:** In regions above $48.5^{\\circ}\\text{ N}$ (e.g., UK, Germany, Scandinavia, Canada), true astronomical twilight may not disappear during summer ("White Nights"). The app includes three classical fiqh adaptation rules:
1. **Angle-Based Rule (*Aqrab al-Balad*)**: Proportional division of nocturnal duration.
2. **One-Seventh Rule (*Sub' al-Layl*)**: Sets Fajr at the final $1/7\\text{th}$ of the night.
3. **Middle of the Night (*Nisf al-Layl*)**: Sets twilight at a maximum of $50\\%$ of the duration between sunset and sunrise.

---

### 6. Time Synchronization & Offline Operation
#### Q: Why does the app connect to NTP network servers?
**A:** Device clocks can drift by several seconds or minutes. Awkat AlSalah measures network round-trip time (RTT) against global atomic time servers to compute sub-second time offsets, ensuring your prayer notifications and Adhan alarms trigger at the exact celestial second.

#### Q: Can I use Awkat AlSalah without an internet connection?
**A:** Yes! All astronomical algorithms (solar declination, equation of time, solar altitude angles, and geodesic Qibla azimuths) and audio synthesizers execute 100% locally on your device.
`,
    roadmapMarkdown: `
# 🌐 Language Localization & Community Roadmap

Awkat AlSalah is dedicated to serving the global Islamic Ummah by providing accurate prayer calculations and geodesic navigation in every major world language.

---

## 🚀 Active Roadmap & Release Timeline

| Phase & Milestone | Supported Languages | Status & Expected Availability | Key Focus Areas |
| :--- | :--- | :--- | :--- |
| **Phase 1: Foundation** | 🇺🇸 English (US) | ✅ **Released & Live** | Core ephemeris engine, Great-Circle compass, and NTP synchronization. |
| **Phase 2: Western European & Hispanic Expansion** | 🇪🇸 Español (Spanish)<br/>🇩🇪 Deutsch (German) | 🟢 **Available Now** (Full UI & Guides) | Complete translation of UI strings, regional calculation guidelines, compass dial HUD, and alerts. |
| **Phase 3: Middle Eastern & Islamic Core** | 🇸🇦 العربية (Arabic)<br/>🇹🇷 Türkçe (Turkish)<br/>🇮🇷 فارسی (Persian/Farsi) | 🟡 **Q4 2026 Target** | Full RTL (Right-to-Left) UI layout support, Arabic typography, and Diyanet method presets. |
| **Phase 4: Asian & African Expansion** | 🇵🇰 اردو (Urdu)<br/>🇮🇩 Bahasa Indonesia<br/>🇫🇷 Français (French) | ⚪ **Q1 2027 Target** | Hanafi Asr default presets, localized Adhan phonetics, and African survey methods. |

---

## 🤝 How You Can Contribute to Translations

We invite developers, linguists, and community members to collaborate on refining and expanding translations.

### 1. Contributing Translation Dictionaries
All application strings are organized within standard JSON locale files:
* \`src/locales/en.json\` *(English reference source)*
* \`src/locales/es.json\` *(Spanish locale dictionary)*
* \`src/locales/de.json\` *(German locale dictionary)*

### 2. Adding a New Language (Step-by-Step)
1. Fork or download the repository.
2. Copy \`src/locales/en.json\` to \`src/locales/<locale_code>.json\` (e.g. \`fr.json\` or \`ar.json\`).
3. Translate all values while preserving parameter placeholders (such as \`{time}\` or \`{degree}\`).
4. Register the new language code in \`src/data/translations.ts\` and \`src/components/LanguageSwitcher.tsx\`.
5. Submit a pull request or feedback proposal with your updated locale file.

### 3. Reviewing Regional Islamic Terminology
If you observe nuanced jurisprudential terminology (*Fajr*, *Shuruq*, *Zawal*, *Asr al-Thani*, *Ihtiyat*, *Qibla Geodesic Azimuth*) that could be expressed more accurately in your local dialect, please open a review ticket with recommended terminology references.
`
  },
  es: {
    title: 'Guía del Usuario y Métodos de Awkat AlSalah',
    subtitle: 'Fiqh Astronómico, Estándares de Cálculo Regionales y Navegación Geodésica de la Quibla',
    calcGuideMarkdown: `
# 📐 Guía de Métodos Regionales de Cálculo Islámico

Los horarios de oración islámicos dependen de la mecánica celeste precisa y la geometría solar calculada según los algoritmos astronómicos de Jean Meeus. Cada autoridad regional adopta ángulos específicos de depresión solar adaptados a su latitud geográfica.

---

## 🏛️ Estándares Regionales de Cálculo

| Región Geográfica | Autoridad Recomendada | Ángulos / Reglas de Cálculo | Notas Jurisprudenciales Clave |
| :--- | :--- | :--- | :--- |
| **🇺🇸 🇨🇦 América del Norte** | **ISNA (Sociedad Islámica de América del Norte)** | Fajr: \`15.0°\` • Isha: \`15.0°\` | Evita dificultades durante las noches cortas de invierno y veranos en latitudes altas en EE. UU. y Canadá. |
| **🇪🇺 🌍 Europa, América Latina y Global** | **Liga del Mundo Islámico (MWL / Rabita)** | Fajr: \`18.0°\` • Isha: \`17.0°\` | Estándar ampliamente respaldado en la diáspora musulmana y mezquitas hispanohablantes. |
| **🇩🇪 🇹🇷 Alemania y Turquía** | **Diyanet İşleri Başkanlığı** | Fajr: \`18.0°\` • Isha: \`17.0°\` (con ajustes de Ihtiyat) | Estándar oficial para centros comunitarios en Alemania y Turquía. |
| **🇸🇦 🇦🇪 Península Arábiga** | **Universidad Umm Al-Qura (La Meca)** | Fajr: \`18.5°\` • Isha: \`90 min tras Maghrib\` (\`120 min\` en Ramadán) | Calendario oficial de Arabia Saudita, EAU, Kuwait, Catar, Baréin y Omán. |
| **🇵🇰 🇮🇳 🇧🇩 Sur de Asia** | **Universidad de Ciencias Islámicas, Karachi** | Fajr: \`18.0°\` • Isha: \`18.0°\` | Método oficial en Pakistán, India, Bangladés y Afganistán. |
| **🇪🇬 🇸🇩 🇱🇾 África, Levante y Medio Oriente** | **Autoridad General Egipcia de Topografía** | Fajr: \`19.5°\` • Isha: \`17.5°\` | Utilizado ampliamente en Egipto, Sudán, Libia, Jordania, Líbano y Siria. |
| **🇮🇷 🇮🇶 Chiita Duodecimana** | **Instituto de Geofísica, Univ. de Teherán** | Fajr: \`17.7°\` • Maghrib: \`4.5°\` • Isha: \`14.0°\` | Requiere la desaparición del crepúsculo vespertino (4.5°) antes del rezo de Maghrib. |

---

## ⏳ Jurisprudencia de Asr (Proporción de Sombras del Madhab)

El inicio de la oración de **Asr (Tarde)** se determina midiendo la longitud de la sombra de un objeto en relación con la sombra del mediodía (*Zill al-Zawal*):

* **Estándar / Yumhur (Shafi'i, Maliki, Hanbali y Chiita)**:
  $$\\text{Longitud de la Sombra} = \\text{Sombra del Mediodía} + 1.0 \\times \\text{Altura del Objeto}$$
* **Escuela Hanafí (Asr al-Thani)**:
  $$\\text{Longitud de la Sombra} = \\text{Sombra del Mediodía} + 2.0 \\times \\text{Altura del Objeto}$$
  *Con el método Hanafí, el Asr comienza entre 45 y 65 minutos más tarde que con el estándar.*
`,
    qiblaGuideMarkdown: `
# 🧭 Guía de la Brújula Geodésica Ortodrómica de la Quibla

La Quibla es la dirección exacta desde cualquier punto de la Tierra hacia la **Sagrada Kaaba en La Meca** ($21.4225^{\\circ}\\text{ N}, 39.8262^{\\circ}\\text{ E}$).

---

## 🧮 Trigonometría Esférica Ortodrómica

Dado que la Tierra es un esferoide, el cálculo exacto del rumbo a La Meca requiere **Trigonometría Esférica de Gran Círculo**:

$$\\theta = \\operatorname{atan2}\\left(\\sin(\\Delta\\lambda) \\cdot \\cos(\\phi_2), \\cos(\\phi_1)\\sin(\\phi_2) - \\sin(\\phi_1)\\cos(\\phi_2)\\cos(\\Delta\\lambda)\\right)$$

---

## 📱 Cómo Utilizar la Brújula Interactiva

1. **Sostenga el teléfono plano**: Coloque el dispositivo horizontalmente en la palma de su mano.
2. **Gire despacio**: Rote su cuerpo hasta que la aguja verde apunte directamente al **Icono de la Kaaba (las 12 en punto)**.
3. **Bloqueo y Pulso Háptico**: Cuando se alinee a menos de $\\pm 3^{\\circ}$, el dial se iluminará en verde esmeralda y el dispositivo vibrará brevemente confirmando el objetivo.

---

## 🔄 Calibración del Sensor (Movimiento en Forma de 8)

* Mueva su teléfono dibujando en el aire un ocho infinito ($\\infty$) durante **3 a 5 segundos**.
* Manténgase alejado de fundas magnéticas y estructuras metálicas pesadas.
`,
    faqGuideMarkdown: `
# ❓ Preguntas Frecuentes (FAQ)

### 1. Métodos de Cálculo y Ángulos Crepusculares
#### P: ¿Por qué diferentes métodos calculan horarios distintos para Fajr e Isha?
**R:** La entrada de **Fajr (Amanecer)** corresponde a la primera aparición del crepúsculo astronómico matutino (*al-Fajr al-Sadiq*), y la de **Isha (Noche)** a la desaparición total del crepúsculo vespertino. Debido a variaciones atmosféricas y geográficas, las autoridades han fijado distintos ángulos de depresión solar:
* **ISNA (América del Norte)**: Emplea $15.0^{\\circ}$ para Fajr e Isha para evitar dificultades en latitudes altas.
* **Liga del Mundo Islámico (MWL)**: Utiliza $18.0^{\\circ}$ para Fajr y $17.0^{\\circ}$ para Isha (estándar global y europeo).
* **Autoridad Egipcia**: Utiliza $19.5^{\\circ}$ para Fajr y $17.5^{\\circ}$ para Isha (común en África y Oriente Medio).
* **Umm Al-Qura (La Meca)**: Utiliza $18.5^{\\circ}$ para Fajr y un intervalo fijo de 90 minutos tras Maghrib (120 min en Ramadán) para Isha.

#### P: ¿Cómo elijo el método adecuado para mi ciudad?
**R:** Seleccione la autoridad recomendada para su región (ej. **ISNA** en Norteamérica, **Diyanet** en Alemania/Turquía, **MWL** en Europa y Latinoamérica, **Umm Al-Qura** en el Golfo, **Karachi** en Asia del Sur).

---

### 2. Horarios de Mezquitas y Márgenes de Seguridad (*Ihtiyat*)
#### P: ¿Por qué la aplicación difiere por 1 a 3 minutos de mi mezquita local?
**R:** Muchas mezquitas aplican un margen de precaución tradicional llamado ***Ihtiyat*** (habitualmente 2 a 3 minutos adicionales en Maghrib/Fajr o 1 minuto antes en Imsak) para evitar que los fieles comiencen la oración o rompan el ayuno antes de tiempo.
**Awkat AlSalah** calcula el momento astronómico exacto al segundo según las fórmulas solares de la NOAA. Puede ajustar márgenes por minuto en la pestaña **Parámetros**.

---

### 3. Precisión de la Brújula de la Quibla y Navegación Geodésica
#### P: ¿La distancia y dirección a La Meca se calculan en línea recta o por curva ortodrómica?
**R:** Se calcula mediante la **ruta ortodrómica de Gran Círculo** sobre la superficie esférica terrestre hacia la Sagrada Kaaba ($21.4225^{\\circ}\\text{ N}, 39.8262^{\\circ}\\text{ E}$). En un mapa plano bidimensional esta ruta parece curvada, pero constituye la distancia esférica real más corta.

#### P: ¿Qué diferencia existe entre el Norte Verdadero y el Norte Magnético?
**R:** Las brújulas magnéticas apuntan al Polo Norte Magnético, el cual difiere del Norte Geográfico Verdadero. **Awkat AlSalah** compensa automáticamente la declinación magnética local utilizando su posición GPS para una alineación exacta hacia la Kaaba.

#### P: ¿Por qué la aguja de la brújula oscila o no se estabiliza?
**R:** Los magnetómetros de los teléfonos sufren interferencias electromagnéticas generadas por fundas con imanes, altavoces o estructuras de hormigón armado.
* **Solución**: Aléjese de fuentes metálicas y mueva el teléfono en el aire describiendo un ocho ($\\infty$) durante 3 a 5 segundos.

---

### 4. Jurisprudencia del Asr (Cálculo Hanafí vs Estándar)
#### P: ¿Por qué existen dos opciones para la oración de Asr?
**R:**
* **Estándar / Yumhur (Shafi'i, Maliki, Hanbali y Chiita)**: El Asr comienza cuando la sombra de un objeto equivale a su propia altura más la sombra del mediodía ($1\\times$).
* **Hanafí (Asr al-Thani)**: Comienza cuando la sombra equivale al doble de su altura ($2\\times$), comenzando entre 45 y 65 minutos más tarde.

---

### 5. Sincronización NTP y Modo Fuera de Línea
#### P: ¿Por qué se sincroniza la hora con servidores NTP?
**R:** Los relojes de los dispositivos móviles pueden desfasarse varios segundos o minutos. Awkat AlSalah consulta servidores atómicos NTP para aplicar correcciones al milisegundo y garantizar que las alertas y el Adhan suenen con total puntualidad.

#### P: ¿Puedo usar la aplicación sin conexión a Internet?
**R:** ¡Sí! Todos los motores astronómicos y la brújula funcionan 100% de manera local en su dispositivo sin necesidad de conexión continua.
`,
    roadmapMarkdown: `
# 🌐 Hoja de Ruta de Localización y Colaboración Comunitaria

Awkat AlSalah está comprometido a servir a la comunidad islámica global proporcionando cálculos de oración precisos y navegación geodésica en los principales idiomas del mundo.

---

## 🚀 Calendario de Fases y Disponibilidad

| Fase y Hito | Idiomas Soportados | Estado y Disponibilidad | Áreas de Enfoque |
| :--- | :--- | :--- | :--- |
| **Fase 1: Fundación** | 🇺🇸 English (Inglés) | ✅ **Lanzado** | Motor de efemérides principal, brújula ortodrómica y sincronización NTP. |
| **Fase 2: Expansión Europea y en Español** | 🇪🇸 Español<br/>🇩🇪 Deutsch (Alemán) | 🟢 **Disponible Ahora** | Traducción completa de la interfaz, guía de métodos de cálculo, brújula y alarmas. |
| **Fase 3: Núcleo de Medio Oriente e Islámico** | 🇸🇦 العربية (Árabe)<br/>🇹🇷 Türkçe (Turco)<br/>🇮🇷 فارسی (Persa/Farsi) | 🟡 **Meta: Q4 2026** | Compatibilidad completa con interfaz RTL (derecha a izquierda) y tipografía árabe. |
| **Fase 4: Expansión Asiática y Africana** | 🇵🇰 اردو (Urdu)<br/>🇮🇩 Bahasa Indonesia<br/>🇫🇷 Français (Francés) | ⚪ **Meta: Q1 2027** | Ajustes predeterminados para el cálculo Hanafí de Asr y fonética localizada del Adhan. |

---

## 🤝 Cómo Contribuir a las Traducciones

Invitamos a desarrolladores, lingüistas y miembros de la comunidad a colaborar en la traducción y revisión de textos.

### 1. Diccionarios de Traducción
Todos los textos de la interfaz residen en archivos JSON estándar:
* \`src/locales/en.json\` *(Archivo base en inglés)*
* \`src/locales/es.json\` *(Diccionario en español)*
* \`src/locales/de.json\` *(Diccionario en alemán)*

### 2. Cómo Agregar un Nuevo Idioma
1. Clone o descargue el repositorio del proyecto.
2. Copie \`src/locales/en.json\` a \`src/locales/<código_idioma>.json\` (por ejemplo: \`fr.json\` o \`ar.json\`).
3. Traduzca los valores manteniendo los marcadores de posición como \`{time}\` o \`{degree}\`.
4. Registre el nuevo idioma en \`src/data/translations.ts\` y \`src/components/LanguageSwitcher.tsx\`.
`
  },
  de: {
    title: 'Awkat AlSalah Benutzerhandbuch & Leitfaden',
    subtitle: 'Astronomisches Fiqh, Regionale Berechnungsmethoden & Geodätische Qibla-Navigation',
    calcGuideMarkdown: `
# 📐 Leitfaden für regionale islamische Berechnungsmethoden

Islamische Gebetszeiten basieren auf präziser Himmelsmechanik und Sonnengeometrie nach den Algorithmen von Jean Meeus. Jede regionale islamische Autorität legt spezifische Dämmerungswinkel fest, die an die jeweilige geografische Breite angepasst sind.

---

## 🏛️ Regionale Berechnungsmethoden im Überblick

| Region | Empfohlene Autorität | Dämmerungswinkel / Regeln | Wichtige juristische Hinweise |
| :--- | :--- | :--- | :--- |
| **🇩🇪 🇹🇷 Deutschland & Türkei** | **Diyanet İşleri Başkanlığı** | Fajr: \`18.0°\` • Isha: \`17.0°\` (mit Ihtiyat-Anpassung) | Offizieller Standard für DITIB-, IGMG- und deutsch-islamische Gemeinden. |
| **🇪🇺 🌍 Europa, Amerika, Weltweit** | **Islamische Weltliga (MWL / Rabita)** | Fajr: \`18.0°\` • Isha: \`17.0°\` | Weit verbreiteter Standard für Moscheen in Mitteleuropa und weltweit. |
| **🇺🇸 🇨🇦 Nordamerika** | **ISNA (Islamic Society of North America)** | Fajr: \`15.0°\` • Isha: \`15.0°\` | Verhindert übermäßige Härte in den Sommermonaten hoher Breiten. |
| **🇸🇦 🇦🇪 Arabische Halbinsel** | **Umm Al-Qura Universität (Mekka)** | Fajr: \`18.5°\` • Isha: \`90 Min nach Maghrib\` (\`120 Min\` im Ramadan) | Standardkalender für Saudi-Arabien und die Golfstaaten. |
| **🇵🇰 🇮🇳 🇧🇩 Südasien** | **Univ. of Islamic Sciences, Karachi** | Fajr: \`18.0°\` • Isha: \`18.0°\` | Offizielle Methode in Pakistan, Indien und Bangladesch. |
| **🇪🇬 🇸🇩 🇱🇾 Ägypten & Nordafrika** | **Egyptian General Authority of Survey** | Fajr: \`19.5°\` • Isha: \`17.5°\` | Standard für Ägypten, Sudan, Jordanien und Syrien. |
| **🇮🇷 🇮🇶 Schiitisch (Ithna-Ashari)** | **Geophysik-Institut Universität Teheran** | Fajr: \`17.7°\` • Maghrib: \`4.5°\` • Isha: \`14.0°\` | Berücksichtigt das Vergehen des Abendrots (4.5°) vor dem Maghrib-Gebet. |

---

## ⏳ Asr-Rechtsschulen (Schattenverhältnis)

Der Beginn des **Asr (Nachmittag)**-Gebets richtet sich nach der Schattenlänge eines Gegenstands im Verhältnis zum Mittagsschatten (*Zill al-Zawal*):

* **Standard / Dschumhur (Schafi'i, Maliki, Hanbali, Dscha'fari)**:
  $$\\text{Schattenlänge} = \\text{Mittagsschatten} + 1.0 \\times \\text{Gegenstandshöhe}$$
* **Hanafitische Rechtsschule (Asr al-Thani)**:
  $$\\text{Schattenlänge} = \\text{Mittagsschatten} + 2.0 \\times \\text{Gegenstandshöhe}$$
  *Nach hanafitischer Methode tritt Asr ca. 45 bis 65 Minuten später ein.*
`,
    qiblaGuideMarkdown: `
# 🧭 Geodätischer Großkreis-Qibla-Kompass

Die Qibla ist die exakte Richtung von jedem Punkt der Erde zur **Heiligen Kaaba in Mekka** ($21.4225^{\\circ}\\text{ N}, 39.8262^{\\circ}\\text{ E}$).

---

## 🧮 Sphärische Großkreis-Trigonometrie

Da die Erde ein Ellipsoid ist, erfordert die exakte Peilung nach Mekka die **sphärische Vorwärts-Azimut-Formel**:

$$\\theta = \\operatorname{atan2}\\left(\\sin(\\Delta\\lambda) \\cdot \\cos(\\phi_2), \\cos(\\phi_1)\\sin(\\phi_2) - \\sin(\\phi_1)\\cos(\\phi_2)\\cos(\\Delta\\lambda)\\right)$$

---

## 📱 Verwendung des Live-Kompasses

1. **Smartphone flach halten**: Halten Sie das Gerät horizontal in der Handfläche wie einen traditionellen Magnetkompass.
2. **Langsam drehen**: Drehen Sie sich, bis die grüne Nadel exakt nach oben auf das **Kaaba-Symbol (12 Uhr)** zeigt.
3. **Ausrichtungs-Lock & Haptik**: Bei einer Genauigkeit von $\\pm 3^{\\circ}$ leuchtet das Zifferblatt smaragdgrün auf und das Smartphone vibriert kurz zur Bestätigung.

---

## 🔄 Sensorkalibrierung (Achter-Bewegung)

* Schwenken Sie das Smartphone **3 bis 5 Sekunden** lang in einer fließenden Achterform ($\\infty$) durch die Luft.
* Vermeiden Sie magnetische Hüllen und metallische Gegenstände in der Nähe.
`,
    faqGuideMarkdown: `
# ❓ Häufig gestellte Fragen (FAQ)

### 1. Berechnungsmethoden & Dämmerungswinkel
#### F: Warum weichen die Gebetszeiten für Fajr und Isha zwischen verschiedenen Methoden voneinander ab?
**A:** Der Beginn von **Fajr (Morgendämmerung)** entspricht dem ersten Auftreten der astronomischen Morgendämmerung (*al-Fajr al-Sadiq*), und **Isha (Nacht)** dem vollständigen Verschwinden des Abendrots. Da atmosphärische Bedingungen und Horizonte weltweit variieren, haben regionale islamische Institutionen unterschiedliche Tiefenwinkel der Sonne festgelegt:
* **Diyanet (Deutschland & Türkei)**: Nutzt $18.0^{\\circ}$ für Fajr und $17.0^{\\circ}$ für Isha mit behördlich abgestimmten Kalendertabellen.
* **Islamische Weltliga (MWL)**: Nutzt $18.0^{\\circ}$ für Fajr und $17.0^{\\circ}$ für Isha (Standard für viele Moscheen in Mitteleuropa).
* **ISNA (Nordamerika)**: Nutzt $15.0^{\\circ}$ für Fajr und Isha zur Vermeidung übermäßiger Härte in den Sommermonaten.
* **Umm Al-Qura (Mekka)**: Nutzt $18.5^{\\circ}$ für Fajr und einen festen 90-Minuten-Abstand (120 Min im Ramadan) nach Maghrib für Isha.

#### F: Welche Methode sollte ich für meine Stadt wählen?
**A:** Für Deutschland, Österreich und die Schweiz wird primär **Diyanet** oder die **Islamische Weltliga (MWL)** empfohlen.

---

### 2. Moschee-Zeitpläne & Sicherheitspuffer (*Ihtiyat*)
#### F: Warum weicht die App um 1–3 Minuten von den gedruckten Plänen meiner Moschee ab?
**A:** Viele Moscheegemeinden fügen vor dem Druck ihrer Tabellen einen traditionellen Sicherheitspuffer (*Ihtiyat*, meist 2–3 Minuten zu Maghrib/Fajr oder 1 Minute vor Imsak) hinzu, um sicherzustellen, dass Gebete nicht verfrüht verrichtet werden.
**Awkat AlSalah** berechnet den exakten astronomischen Eintrittszeitpunkt sekundengenau nach NOAA-Sonnenalgorithmen. Bei Bedarf können Sie unter **Params (Parameter)** manuelle Minuten-Offsets konfigurieren.

---

### 3. Qibla-Genauigkeit & Geodätische Großkreis-Navigation
#### F: Wird die Qibla als ebene Luftlinie oder Großkreisbahn berechnet?
**A:** Die Richtung wird als **orthodromische Großkreis-Peilung** über die gekrümmte Erdoberfläche direkt zur Heiligen Kaaba in Mekka ($21.4225^{\\circ}\\text{ N}, 39.8262^{\\circ}\\text{ E}$) berechnet. Auf einer 2D-Karte erscheint dieser Großkreisbogen gekrümmt, ist jedoch die kürzeste Verbindung auf der Erdkugel.

#### F: Was ist der Unterschied zwischen geographischem und magnetischem Nordpol?
**A:** Ein herkömmlicher Magnetkompass zeigt zum magnetischen Nordpol, der vom geographischen Nordpol abweicht. **Awkat AlSalah** berechnet anhand Ihrer GPS-Koordinaten in Echtzeit die magnetische Missweisung (Deklination) und korrigiert die Nadel auf die wahre Qibla-Richtung.

#### F: Warum zittert oder dreht sich meine Kompassnadel?
**A:** Smartphone-Sensoren reagieren empfindlich auf elektromagnetische Felder und Metalle (z. B. magnetische Schutzhüllen, Laptop-Akkus oder Stahlbeton).
* **Lösung**: Bewegen Sie das Smartphone für 3–5 Sekunden in einer fließenden Achterform ($\\infty$) durch die Luft, um den Sensor zu kalibrieren.

---

### 4. Asr-Berechnung (Hanafitisch vs. Standard)
#### F: Warum gibt es zwei verschiedene Asr-Zeiten?
**A:** Die Rechtsschulen definieren Asr nach dem Schattenwurf eines Objekts im Verhältnis zum Mittagsschatten:
* **Standard / Dschumhur (Schafi'i, Maliki, Hanbali, Dscha'fari)**: Asr beginnt bei einfacher Schattenlänge ($1\\times$).
* **Hanafitisch (Asr al-Thani)**: Asr beginnt bei doppelter Schattenlänge ($2\\times$), ca. 45–65 Minuten später.

---

### 5. NTP-Zeitsynchronisation & Offline-Nutzung
#### F: Warum synchronisiert die App mit NTP-Netzwerkuhren?
**A:** Uhren von Smartphones können um mehrere Sekunden oder Minuten abweichen. Awkat AlSalah gleicht die Systemzeit mit globalen Atomzeit-Servern ab, damit Benachrichtigungen und der Adhan exakt zur astronomischen Sekunde erklingen.

#### F: Funktioniert die App auch ohne Internetverbindung?
**A:** Ja! Alle astronomischen Algorithmen und der Qibla-Kompass laufen vollständig lokal auf Ihrem Gerät.
`,
    roadmapMarkdown: `
# 🌐 Lokalisierungs-Roadmap & Community-Mitarbeit

Awkat AlSalah hat sich zum Ziel gesetzt, Muslimen weltweit präzise Gebetszeitenberechnungen und geodätische Navigation in allen bedeutenden Sprachen bereitzustellen.

---

## 🚀 Zeitplan & Phasen der Sprachunterstützung

| Phase & Meilenstein | Unterstützte Sprachen | Status & Verfügbarkeit | Schwerpunktbereiche |
| :--- | :--- | :--- | :--- |
| **Phase 1: Grundlagen** | 🇺🇸 English (Englisch) | ✅ **Veröffentlicht** | Ephemeriden-Kernrechner, Großkreis-Kompass und NTP-Zeitsynchronisation. |
| **Phase 2: Westeuropa & Spanisch** | 🇪🇸 Español (Spanisch)<br/>🇩🇪 Deutsch (German) | 🟢 **Jetzt verfügbar** | Vollständige Übersetzung aller Oberflächenelemente, Berechnungshandbücher, Kompassanzeigen und Alarme. |
| **Phase 3: Nahost & Islamische Kernsprachen** | 🇸🇦 العربية (Arabisch)<br/>🇹🇷 Türkçe (Türkisch)<br/>🇮🇷 فارسی (Persisch/Farsi) | 🟡 **Ziel: Q4 2026** | Vollständige RTL-Unterstützung (Rechts-nach-Links), arabische Typografie und Diyanet-Voreinstellungen. |
| **Phase 4: Asien & Afrika** | 🇵🇰 اردو (Urdu)<br/>🇮🇩 Bahasa Indonesia<br/>🇫🇷 Français (Französisch) | ⚪ **Ziel: Q1 2027** | Standardeinstellungen für hanafitische Asr-Berechnung und angepasste Adhan-Aussprachen. |

---

## 🤝 So können Sie bei Übersetzungen mithelfen

Wir freuen uns über die Unterstützung von Entwicklern, Sprachwissenschaftlern und Gemeindemitgliedern bei der Pflege und Erweiterung von Übersetzungen.

### 1. Lokalisierungsdateien
Alle Benutzeroberflächen-Texte sind in strukturierten JSON-Dateien abgelegt:
* \`src/locales/en.json\` *(Englische Referenzdatei)*
* \`src/locales/es.json\` *(Spanisches Sprachwörterbuch)*
* \`src/locales/de.json\` *(Deutsches Sprachwörterbuch)*

### 2. Neue Sprache hinzufügen (Schritt-für-Schritt)
1. Repository forken oder Quellcode herunterladen.
2. \`src/locales/en.json\` nach \`src/locales/<sprachcode>.json\` kopieren (z. B. \`fr.json\` oder \`ar.json\`).
3. Werte übersetzen, während Platzhalter wie \`{time}\` oder \`{degree}\` unverändert bleiben.
4. Neuen Sprachcode in \`src/data/translations.ts\` und \`src/components/LanguageSwitcher.tsx\` eintragen.
`
  }
};

export const UserGuideModal: React.FC<UserGuideModalProps> = ({
  isOpen,
  onClose,
  currentLanguage: propLanguage,
  onLanguageChange: propOnLanguageChange,
}) => {
  const { language: contextLanguage, setLanguage: contextSetLanguage, t } = useLanguage();
  const [activeTab, setActiveTab] = useState<'calc' | 'qibla' | 'faq' | 'roadmap'>('calc');

  const activeLanguage = propLanguage || contextLanguage || 'en';
  const handleLanguageChange = (lang: SupportedLanguage) => {
    if (propOnLanguageChange) {
      propOnLanguageChange(lang);
    }
    contextSetLanguage(lang);
  };

  if (!isOpen) return null;

  const content = GUIDE_DATA[activeLanguage] || GUIDE_DATA.en;

  const getActiveMarkdown = () => {
    switch (activeTab) {
      case 'calc':
        return content.calcGuideMarkdown;
      case 'qibla':
        return content.qiblaGuideMarkdown;
      case 'faq':
        return content.faqGuideMarkdown;
      case 'roadmap':
        return content.roadmapMarkdown;
      default:
        return content.calcGuideMarkdown;
    }
  };

  return (
    <div 
      id="user-guide-modal-overlay"
      className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/85 backdrop-blur-md animate-fadeIn"
      role="dialog"
      aria-modal="true"
      aria-labelledby="user-guide-modal-title"
    >
      <div 
        id="user-guide-modal-container"
        className="relative w-full max-w-4xl max-h-[92vh] bg-[#070D1F] border border-emerald-500/30 rounded-2xl shadow-2xl shadow-emerald-950/50 flex flex-col overflow-hidden text-slate-100"
      >
        {/* Top Header Bar */}
        <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-white/10 bg-[#040816]">
          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-xl bg-emerald-500/15 border border-emerald-500/30 text-emerald-400 shadow-sm">
              <BookOpen className="w-5 h-5" />
            </div>
            <div>
              <h2 id="user-guide-modal-title" className="text-base sm:text-lg font-black text-white tracking-wide flex items-center gap-2">
                <span>{content.title}</span>
                <span className="hidden sm:inline-flex text-[10px] font-mono uppercase bg-emerald-500/20 text-emerald-300 px-2 py-0.5 rounded-md border border-emerald-500/30">
                  {activeLanguage.toUpperCase()}
                </span>
              </h2>
              <p className="text-xs text-slate-400 font-medium line-clamp-1">
                {content.subtitle}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2.5 sm:gap-3">
            {/* Dynamic Locale Selector */}
            <div className="flex items-center gap-1 bg-slate-900 border border-slate-700/80 rounded-xl px-2 py-1 shadow-inner">
              <Globe className="w-3.5 h-3.5 text-emerald-400" />
              <select
                id="guide-language-select"
                value={activeLanguage}
                onChange={(e) => handleLanguageChange(e.target.value as SupportedLanguage)}
                className="bg-transparent text-xs font-bold text-slate-200 outline-none cursor-pointer pr-1 py-0.5"
                aria-label="Select Guide Language"
              >
                <option value="en" className="bg-slate-900 text-white font-semibold">🇺🇸 English</option>
                <option value="es" className="bg-slate-900 text-white font-semibold">🇪🇸 Español</option>
                <option value="de" className="bg-slate-900 text-white font-semibold">🇩🇪 Deutsch</option>
              </select>
            </div>

            {/* Close Button */}
            <button
              id="guide-modal-close-btn"
              onClick={onClose}
              className="p-1.5 text-slate-400 hover:text-white rounded-xl hover:bg-slate-800 transition-colors border border-transparent hover:border-slate-700"
              aria-label={t.guide_close || 'Close Guide'}
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Tab Navigation & Subheader */}
        <div className="flex items-center justify-between border-b border-white/10 bg-[#0A1128] px-4 sm:px-6 overflow-x-auto">
          <div className="flex space-x-1 sm:space-x-2 shrink-0">
            <button
              id="guide-tab-calc"
              type="button"
              onClick={() => setActiveTab('calc')}
              className={`flex items-center gap-2 py-3 px-3 sm:px-4 text-xs font-bold border-b-2 transition-all whitespace-nowrap ${
                activeTab === 'calc'
                  ? 'border-emerald-500 text-emerald-400 bg-emerald-500/10'
                  : 'border-transparent text-slate-400 hover:text-slate-200'
              }`}
            >
              <Calculator className="w-3.5 h-3.5" />
              <span>{t.guide_tab_calc || 'Calculation Methods'}</span>
            </button>
            <button
              id="guide-tab-qibla"
              type="button"
              onClick={() => setActiveTab('qibla')}
              className={`flex items-center gap-2 py-3 px-3 sm:px-4 text-xs font-bold border-b-2 transition-all whitespace-nowrap ${
                activeTab === 'qibla'
                  ? 'border-emerald-500 text-emerald-400 bg-emerald-500/10'
                  : 'border-transparent text-slate-400 hover:text-slate-200'
              }`}
            >
              <Compass className="w-3.5 h-3.5" />
              <span>{t.guide_tab_qibla || 'Qibla Compass'}</span>
            </button>
            <button
              id="guide-tab-faq"
              type="button"
              onClick={() => setActiveTab('faq')}
              className={`flex items-center gap-2 py-3 px-3 sm:px-4 text-xs font-bold border-b-2 transition-all whitespace-nowrap ${
                activeTab === 'faq'
                  ? 'border-emerald-500 text-emerald-400 bg-emerald-500/10'
                  : 'border-transparent text-slate-400 hover:text-slate-200'
              }`}
            >
              <HelpCircle className="w-3.5 h-3.5" />
              <span>{t.guide_tab_faq || 'FAQ & Accuracy'}</span>
            </button>
            <button
              id="guide-tab-roadmap"
              type="button"
              onClick={() => setActiveTab('roadmap')}
              className={`flex items-center gap-2 py-3 px-3 sm:px-4 text-xs font-bold border-b-2 transition-all whitespace-nowrap ${
                activeTab === 'roadmap'
                  ? 'border-emerald-500 text-emerald-400 bg-emerald-500/10'
                  : 'border-transparent text-slate-400 hover:text-slate-200'
              }`}
            >
              <Languages className="w-3.5 h-3.5" />
              <span>{t.guide_tab_roadmap || 'Localization & Roadmap'}</span>
            </button>
          </div>

          <div className="hidden md:flex items-center gap-2 text-[11px] text-slate-400 shrink-0 pl-4">
            <Sparkles className="w-3.5 h-3.5 text-amber-400" />
            <span>Interactive Documentation</span>
          </div>
        </div>

        {/* Scrollable Markdown Document Content Area */}
        <div 
          id="guide-modal-content-area"
          className="flex-1 overflow-y-auto p-5 sm:p-7 space-y-6 text-sm text-slate-200 leading-relaxed custom-scrollbar bg-gradient-to-b from-[#070D1F] to-[#040816]"
        >
          <div className="prose prose-invert prose-emerald max-w-none prose-headings:text-slate-100 prose-headings:font-bold prose-h1:text-xl sm:prose-h1:text-2xl prose-h1:text-emerald-400 prose-h2:text-lg sm:prose-h2:text-xl prose-h2:text-slate-200 prose-h3:text-base prose-h3:text-sky-300 prose-h4:text-sm prose-h4:text-emerald-300 prose-table:text-xs prose-th:text-slate-300 prose-th:bg-slate-900/90 prose-th:p-3 prose-td:p-3 prose-td:border-b prose-td:border-white/10 prose-hr:border-white/10">
            <Markdown>{getActiveMarkdown()}</Markdown>
          </div>
        </div>

        {/* Bottom Footer Bar */}
        <div className="px-5 sm:px-6 py-3.5 border-t border-white/10 bg-[#040816] flex items-center justify-between">
          <div className="flex items-center gap-2 text-xs text-slate-400">
            <ShieldCheck className="w-4 h-4 text-emerald-400" />
            <span className="hidden sm:inline">Awkat AlSalah Ephemeris & Compass Engine &bull; v2.4.0</span>
            <span className="sm:hidden font-mono text-[11px]">v2.4.0 High-Precision</span>
          </div>

          <div className="flex items-center gap-2">
            <button
              id="guide-modal-confirm-btn"
              onClick={onClose}
              className="px-5 py-2 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-bold text-xs transition-all shadow-md active:scale-95 flex items-center gap-1.5"
            >
              <CheckCircle2 className="w-3.5 h-3.5 stroke-[2.5]" />
              <span>{t.guide_close || 'Done'}</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default UserGuideModal;
