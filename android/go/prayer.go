package prayer

import (
	"math"
	"time"
)

// Mecca coordinates
const (
	MeccaLat = 21.4225
	MeccaLng = 39.8262
)

// CalculationMethod definitions
type CalculationMethod int

const (
	MuslimWorldLeague CalculationMethod = iota
	Egyptian
	Karachi
	UmmAlQura
	Dubai
	Qatar
	Kuwait
	Singapore
	Turkey
	NorthAmerica
)

// AsrMadhab definitions
type AsrMadhab int

const (
	Standard AsrMadhab = 1 // Shafi'i, Maliki, Hanbali
	Hanafi   AsrMadhab = 2 // Hanafi shadow factor = 2
)

// PrayerParams representation
type PrayerParams struct {
	FajrAngle     float64
	IshaAngle     float64
	IshaInterval  int // in minutes, if > 0 used instead of Angle
}

func GetMethodParams(method CalculationMethod) PrayerParams {
	switch method {
	case MuslimWorldLeague:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.0}
	case Egyptian:
		return PrayerParams{FajrAngle: 19.5, IshaAngle: 17.5}
	case Karachi:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 18.0}
	case UmmAlQura:
		return PrayerParams{FajrAngle: 18.5, IshaInterval: 90}
	case Dubai:
		return PrayerParams{FajrAngle: 18.2, IshaAngle: 18.2}
	case Qatar:
		return PrayerParams{FajrAngle: 18.0, IshaInterval: 90}
	case Kuwait:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.5}
	case Singapore:
		return PrayerParams{FajrAngle: 20.0, IshaAngle: 18.0}
	case Turkey:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.0}
	case NorthAmerica:
		return PrayerParams{FajrAngle: 15.0, IshaAngle: 15.0}
	default:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.0}
	}
}

// Unit conversion helpers
func d2r(d float64) float64 { return d * math.Pi / 180.0 }
func r2d(r float64) float64 { return r * 180.0 / math.Pi }

// GetJulianDay computes Julian Day based on Jean Meeus Astronomical Algorithms
func GetJulianDay(year int, month int, day int, utcHour float64) float64 {
	Y := year
	M := month
	if M <= 2 {
		Y -= 1
		M += 12
	}
	A := math.Floor(float64(Y) / 100.0)
	B := math.Floor(A / 4.0)
	C := 2.0 - A + B
	D := math.Floor(365.25 * float64(Y+4716))
	E := math.Floor(30.6001 * float64(M+1))
	jd := C + float64(day) + D + E + (utcHour / 24.0) - 1524.5
	return jd
}

// SolarParams holds solar parameters (Declination & Equation of Time) in degrees & minutes
type SolarParams struct {
	Declination float64 // in degrees
	EqTime      float64 // in minutes
}

// ComputeSolarParams computes declination and equation of time using NOAA Meeus Algorithms
func ComputeSolarParams(jd float64) SolarParams {
	T := (jd - 2451545.0) / 36525.0

	// Geometric Mean Long of Sun
	L0 := 280.46646 + T*(36000.76983+T*0.0003032)
	L0 = math.Mod(L0, 360.0)
	if L0 < 0 {
		L0 += 360.0
	}

	// Geometric Mean Anomaly Sun
	M := 357.52911 + T*(35999.050291-T*0.0001537)
	M = math.Mod(M, 360.0)
	if M < 0 {
		M += 360.0
	}

	// Eccentricity of Earth Orbit
	e := 0.016708634 - T*(0.000042037+T*0.0000001267)

	mRad := d2r(M)
	// Sun Equation of Center
	C := math.Sin(mRad)*(1.914602-T*(0.004817+T*0.000014)) +
		math.Sin(2.0*mRad)*(0.019993-T*0.000101) +
		math.Sin(3.0*mRad)*0.000289

	trueLong := L0 + C
	omega := 125.04 - 1934.136*T
	lambda := trueLong - 0.00569 - 0.00478*math.Sin(d2r(omega))

	// Mean Obliquity of Ecliptic
	epsilon0 := 23.0 + (26.0+(21.448-T*(46.815+T*(0.00059-T*0.001813)))/60.0)/60.0
	epsilon := epsilon0 + 0.00256*math.Cos(d2r(omega))

	// Solar Declination
	declination := r2d(math.Asin(math.Sin(d2r(epsilon)) * math.Sin(d2r(lambda))))

	yVal := math.Tan(d2r(epsilon)/2.0) * math.Tan(d2r(epsilon)/2.0)
	l0Rad := d2r(L0)
	eqTimeRad := yVal*math.Sin(2.0*l0Rad) -
		2.0*e*math.Sin(mRad) +
		4.0*e*yVal*math.Sin(mRad)*math.Cos(2.0*l0Rad) -
		0.5*yVal*yVal*math.Sin(4.0*l0Rad) -
		1.25*e*e*math.Sin(2.0*mRad)

	eqTime := r2d(eqTimeRad) * 4.0 // in minutes

	return SolarParams{Declination: declination, EqTime: eqTime}
}

// GetHourAngle calculates the hour angle (H) in degrees for a given solar altitude
func GetHourAngle(lat float64, decl float64, alt float64) (float64, bool) {
	latRad := d2r(lat)
	declRad := d2r(decl)
	altRad := d2r(alt)

	mole := math.Sin(altRad) - math.Sin(latRad)*math.Sin(declRad)
	deno := math.Cos(latRad) * math.Cos(declRad)
	cosH := mole / deno

	if cosH > 1.0 || cosH < -1.0 {
		return 0.0, false
	}

	return r2d(math.Acos(cosH)), true
}

// DailyPrayers represents decimal hours of prayer times in local time
type DailyPrayers struct {
	Fajr    float64
	Sunrise float64
	Dhuhr   float64
	Asr     float64
	Maghrib float64
	Isha    float64
}

// CalculatePrayers performs NOAA Meeus computations for given coordinates, date and method key
func CalculatePrayers(lat float64, lng float64, date time.Time, method CalculationMethod, madhab AsrMadhab) DailyPrayers {
	year := date.Year()
	month := int(date.Month())
	day := date.Day()

	// Get offset in hours
	_, tzOffSeconds := date.Zone()
	tzOffset := float64(tzOffSeconds) / 3600.0

	approxUtcHour := 12.0 - (lng / 15.0)
	jdNoon := GetJulianDay(year, month, day, approxUtcHour)
	solar := ComputeSolarParams(jdNoon)

	// Solar Noon (transit) in UTC hours
	noonUTC := 12.0 - (lng / 15.0) - (solar.EqTime / 60.0)

	params := GetMethodParams(method)

	// Fajr Time
	fajr := noonUTC - 1.5 // fallback
	if H_fajr, ok := GetHourAngle(lat, solar.Declination, -params.FajrAngle); ok {
		fajr = noonUTC - (H_fajr / 15.0)
	}

	// Sunrise Time (-0.833 degree solar altitude)
	sunrise := noonUTC - 1.0 // fallback
	if H_sunrise, ok := GetHourAngle(lat, solar.Declination, -0.833); ok {
		sunrise = noonUTC - (H_sunrise / 15.0)
	}

	// Dhuhr: Transit + 1 minute transition buffer
	dhuhr := noonUTC + (1.0 / 60.0)

	// Asr Shadow angle calculation (Shafii vs Hanafi)
	zDiff := math.Abs(lat - solar.Declination)
	sFactor := 1.0
	if madhab == Hanafi {
		sFactor = 2.0
	}
	cotAsr := sFactor + math.Tan(d2r(zDiff))
	asrAlt := r2d(math.Atan(1.0 / cotAsr))
	asr := dhuhr + 3.0 // fallback
	if H_asr, ok := GetHourAngle(lat, solar.Declination, asrAlt); ok {
		asr = noonUTC + (H_asr / 15.0)
	}

	// Maghrib: Sunset + 1 minute safety buffer
	maghrib := dhuhr + 6.0 // fallback
	if H_sunset, ok := GetHourAngle(lat, solar.Declination, -0.833); ok {
		maghrib = noonUTC + (H_sunset / 15.0) + (1.0 / 60.0)
	}

	// Isha calculation
	var isha float64
	if params.IshaInterval > 0 {
		// Interval from Maghrib
		isha = maghrib + (float64(params.IshaInterval) / 60.0)
	} else {
		isha = maghrib + 1.5 // fallback
		if H_isha, ok := GetHourAngle(lat, solar.Declination, -params.IshaAngle); ok {
			isha = noonUTC + (H_isha / 15.0)
		}
	}

	// Convert all to local decimal hours (add tzOffset)
	return DailyPrayers{
		Fajr:    math.Mod(fajr+tzOffset+24.0, 24.0),
		Sunrise: math.Mod(sunrise+tzOffset+24.0, 24.0),
		Dhuhr:   math.Mod(dhuhr+tzOffset+24.0, 24.0),
		Asr:     math.Mod(asr+tzOffset+24.0, 24.0),
		Maghrib: math.Mod(maghrib+tzOffset+24.0, 24.0),
		Isha:    math.Mod(isha+tzOffset+24.0, 24.0),
	}
}

// QiblaResult holds compass bearing and geodesic path dimensions to Mecca
type QiblaResult struct {
	Bearing    float64
	DistanceKm float64
	Direction  string
}

// CalculateQibla computes the exact path bearing and distance from coordinates using Earth sphere calculations
func CalculateQibla(lat float64, lng float64) QiblaResult {
	latRad := d2r(lat)
	lngRad := d2r(lng)
	meccaLatRad := d2r(MeccaLat)
	meccaLngRad := d2r(MeccaLng)

	dLng := meccaLngRad - lngRad

	y := math.Sin(dLng)
	x := math.Cos(latRad)*math.Tan(meccaLatRad) - math.Sin(latRad)*math.Cos(dLng)
	bearing := r2d(math.Atan2(y, x))
	bearing = math.Mod(bearing+360.0, 360.0)

	dLat := meccaLatRad - latRad
	a := math.Sin(dLat/2.0)*math.Sin(dLat/2.0) +
		math.Cos(latRad)*math.Cos(meccaLatRad)*math.Sin(dLng/2.0)*math.Sin(dLng/2.0)
	c := 2.0 * math.Atan2(math.Sqrt(a), math.Sqrt(1.0-a))
	distanceKm := 6371.0 * c

	directions := []string{"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"}
	idx := int(math.Round(bearing/22.5)) % 16

	return QiblaResult{
		Bearing:    math.Round(bearing*10.0) / 10.0,
		DistanceKm: math.Round(distanceKm),
		Direction:  directions[idx],
	}
}
