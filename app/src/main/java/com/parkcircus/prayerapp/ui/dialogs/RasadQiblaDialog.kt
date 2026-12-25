package com.parkcircus.prayerapp.ui.dialogs

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.core.RasadQiblaEngine
import com.parkcircus.prayerapp.core.RasadQiblaSnapshot
import com.parkcircus.prayerapp.sensor.PlumbLineSensor
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private enum class ExportType { SVG, PNG }
private enum class ExportAspect(val label: String, val width: Int, val height: Int) {
    SQUARE("1:1", 1000, 1000),
    LANDSCAPE("16:9", 1600, 900)
}

@Composable
fun RasadQiblaDialog(
    latitude: Double,
    longitude: Double,
    epochMs: Long,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val snapshot = remember(latitude, longitude, epochMs) {
        RasadQiblaEngine.calculate(latitude, longitude, epochMs)
    }
    val sensor = remember { PlumbLineSensor(context) }
    val plumb by sensor.reading.collectAsState()
    var pendingExport by remember { mutableStateOf<ExportType?>(null) }
    var exportAspect by remember { mutableStateOf(ExportAspect.SQUARE) }
    var exportFontScale by remember { mutableFloatStateOf(1f) }
    val svgLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/svg+xml")
    ) { uri: Uri? ->
        uri?.let { exportRasad(context, it, pendingExport ?: ExportType.SVG, snapshot, plumb.pitch, plumb.roll, exportAspect, exportFontScale) }
        pendingExport = null
    }
    val pngLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri: Uri? ->
        uri?.let { exportRasad(context, it, pendingExport ?: ExportType.PNG, snapshot, plumb.pitch, plumb.roll, exportAspect, exportFontScale) }
        pendingExport = null
    }

    DisposableEffect(sensor) {
        sensor.start()
        onDispose { sensor.stop() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Straighten, contentDescription = null) },
        title = { Text("Rasad al-Qibla", fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Solar alignment guide — no magnetic compass required.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RasadView(snapshot, plumb.pitch, plumb.roll, Modifier.fillMaxWidth().height(250.dp))
                Text(
                    if (snapshot.isZenithWindow) {
                        "Zenith window: point a vertical plumb line at the shadow. Its opposite direction is absolute Qibla."
                    } else {
                        "Use the zenith dates below for the absolute shadow method; the live solar vector is shown now."
                    },
                    fontSize = 11.sp
                )
                Text(
                    "Sun ${"%.1f".format(Locale.US, snapshot.position.azimuth)}° · " +
                        "alt ${"%.1f".format(Locale.US, snapshot.position.altitude)}° · " +
                        "Qibla ${"%.1f".format(Locale.US, snapshot.qiblaBearing)}°",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Bi-annual zenith dates: ${snapshot.zenithDates.joinToString { it.format(DateTimeFormatter.ISO_LOCAL_DATE) }}",
                    fontSize = 11.sp
                )
                Text("Export figure", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExportAspect.entries.forEach { aspect ->
                        FilterChip(
                            selected = exportAspect == aspect,
                            onClick = { exportAspect = aspect },
                            label = { Text(aspect.label, fontSize = 10.sp) }
                        )
                    }
                }
                Text("Publication label size", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Slider(
                    value = exportFontScale,
                    onValueChange = { exportFontScale = it },
                    valueRange = 0.8f..1.8f,
                    steps = 4
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            pendingExport = ExportType.SVG
                            svgLauncher.launch("rasad-qibla.svg")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("SVG")
                    }
                    OutlinedButton(
                        onClick = {
                            pendingExport = ExportType.PNG
                            pngLauncher.launch("rasad-qibla.png")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PNG")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun RasadView(
    snapshot: RasadQiblaSnapshot,
    pitch: Float,
    roll: Float,
    modifier: Modifier
) {
    val alignmentError = abs(((snapshot.shadowBearing - snapshot.qiblaBearing + 540.0) % 360.0) - 180.0)
    Box(modifier.background(Color(0xFF06131E), RoundedCornerShape(14.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.34f
            drawCircle(Color(0xFF102A3A), radius, center, style = Stroke(2.dp.toPx()))
            drawLine(Color(0xFF29465A), Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1.dp.toPx())
            drawLine(Color(0xFF29465A), Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.dp.toPx())
            val shadowAngle = Math.toRadians(snapshot.shadowBearing - 90.0)
            drawLine(
                Color(0xFFFFC857),
                center,
                Offset(center.x + radius * cos(shadowAngle).toFloat(), center.y + radius * sin(shadowAngle).toFloat()),
                5.dp.toPx(),
                StrokeCap.Round
            )
            val qiblaAngle = Math.toRadians(snapshot.qiblaBearing - 90.0)
            drawLine(
                Color(0xFF5EEAD4),
                center,
                Offset(center.x + radius * cos(qiblaAngle).toFloat(), center.y + radius * sin(qiblaAngle).toFloat()),
                3.dp.toPx(),
                StrokeCap.Round
            )
            drawCircle(Color(0xFFF8FAFC), 7.dp.toPx(), center)
            drawLine(Color(0xFFF8FAFC), Offset(center.x, 12.dp.toPx()), Offset(center.x, size.height - 12.dp.toPx()), 2.dp.toPx())
        }
        Text(
            "KAABA",
            color = Color(0xFF06131E),
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.Center)
                .background(Color(0xFFF8FAFC), RoundedCornerShape(3.dp))
                .padding(horizontal = 3.dp, vertical = 1.dp)
        )
        Column(Modifier.align(Alignment.TopStart).padding(12.dp)) {
            Text("SOLAR / PLUMB", color = Color(0xFFB8D5E8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("Plumb ${"%.1f".format(Locale.US, abs(roll))}°", color = Color.White, fontSize = 11.sp)
        }
        Text(
            "SHADOW → QIBLA  ${"%.1f".format(Locale.US, alignmentError)}°",
            color = if (alignmentError < 5.0) Color(0xFF6EE7B7) else Color(0xFFFFC857),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
        )
    }
}

private fun exportRasad(
    context: Context,
    uri: Uri,
    type: ExportType,
    snapshot: RasadQiblaSnapshot,
    pitch: Float,
    roll: Float,
    aspect: ExportAspect,
    fontScale: Float
) {
    val content = when (type) {
        ExportType.SVG -> createSvg(snapshot, pitch, roll, aspect, fontScale)
        ExportType.PNG -> null
    }
    if (content != null) {
        context.contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
        return
    }
    val bitmap = Bitmap.createBitmap(aspect.width, aspect.height, Bitmap.Config.ARGB_8888)
    drawBitmap(bitmap, snapshot, pitch, roll, fontScale)
    context.contentResolver.openOutputStream(uri)?.use {
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
    }
    bitmap.recycle()
}

private fun createSvg(
    snapshot: RasadQiblaSnapshot,
    pitch: Float,
    roll: Float,
    aspect: ExportAspect,
    fontScale: Float
): String {
    val width = aspect.width.toDouble()
    val height = aspect.height.toDouble()
    val centerX = width / 2.0
    val centerY = height / 2.0
    val radius = minOf(width, height) * 0.35
    val shadow = snapshot.shadowBearing
    val qibla = snapshot.qiblaBearing
    fun point(angle: Double, length: Double): Pair<Double, Double> {
        val radians = Math.toRadians(angle - 90.0)
        return centerX + length * cos(radians) to centerY + length * sin(radians)
    }
    val (sx, sy) = point(shadow, radius)
    val (qx, qy) = point(qibla, radius)
    val titleSize = 28.0 * fontScale
    val bodySize = 22.0 * fontScale
    return """<svg xmlns="http://www.w3.org/2000/svg" width="$width" height="$height" viewBox="0 0 $width $height">
<rect width="$width" height="$height" fill="#06131E"/><circle cx="$centerX" cy="$centerY" r="$radius" fill="none" stroke="#29465A" stroke-width="4"/>
<line x1="$centerX" y1="${centerY - radius}" x2="$centerX" y2="${centerY + radius}" stroke="#29465A"/><line x1="${centerX - radius}" y1="$centerY" x2="${centerX + radius}" y2="$centerY" stroke="#29465A"/>
<line x1="$centerX" y1="$centerY" x2="$sx" y2="$sy" stroke="#FFC857" stroke-width="10" stroke-linecap="round"/>
<line x1="$centerX" y1="$centerY" x2="$qx" y2="$qy" stroke="#5EEAD4" stroke-width="7" stroke-linecap="round"/>
<line x1="$centerX" y1="40" x2="$centerX" y2="${height - 40}" stroke="#F8FAFC" stroke-width="4"/><text x="${centerX - 23}" y="${centerY + 5}" fill="#06131E" font-family="sans-serif" font-size="12" font-weight="bold">KAABA</text>
<text x="40" y="60" fill="#FFFFFF" font-family="sans-serif" font-size="$titleSize">Rasad al-Qibla · Meeus solar alignment</text>
<text x="40" y="105" fill="#B8D5E8" font-family="sans-serif" font-size="$bodySize">Qibla ${"%.1f".format(Locale.US, qibla)}° · Shadow ${"%.1f".format(Locale.US, shadow)}° · Plumb roll ${"%.1f".format(Locale.US, roll)}°</text>
<text x="40" y="145" fill="#B8D5E8" font-family="sans-serif" font-size="$bodySize">Zenith dates: ${snapshot.zenithDates.joinToString()}</text></svg>"""
}

private fun drawBitmap(bitmap: Bitmap, snapshot: RasadQiblaSnapshot, pitch: Float, roll: Float, fontScale: Float) {
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(android.graphics.Color.rgb(6, 19, 30))
    val centerX = bitmap.width / 2f
    val centerY = bitmap.height / 2f
    val radius = minOf(bitmap.width, bitmap.height) * 0.35f
    val circle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = android.graphics.Color.rgb(41, 70, 90)
    }
    canvas.drawCircle(centerX, centerY, radius, circle)
    fun drawRay(angle: Double, color: Int, width: Float) {
        val radians = Math.toRadians(angle - 90.0)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = width; strokeCap = Paint.Cap.ROUND }
        canvas.drawLine(centerX, centerY, centerX + radius * cos(radians).toFloat(), centerY + radius * sin(radians).toFloat(), paint)
    }
    drawRay(snapshot.shadowBearing, android.graphics.Color.rgb(255, 200, 87), 10f)
    drawRay(snapshot.qiblaBearing, android.graphics.Color.rgb(94, 234, 212), 7f)
    val plumb = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE; strokeWidth = 4f }
    canvas.drawLine(centerX, 40f, centerX, bitmap.height - 40f, plumb)
    val kaaba = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(6, 19, 30)
        textSize = 12f * fontScale
        typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText("KAABA", centerX - 23f, centerY + 5f, kaaba)
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE; textSize = 28f * fontScale; typeface = Typeface.DEFAULT_BOLD }
    canvas.drawText("Rasad al-Qibla · Meeus solar alignment", 40f, 60f, text)
    text.textSize = 22f * fontScale
    canvas.drawText("Qibla %.1f° · Shadow %.1f° · Plumb roll %.1f°".format(Locale.US, snapshot.qiblaBearing, snapshot.shadowBearing, roll), 40f, 105f, text)
    canvas.drawText("Zenith dates: ${snapshot.zenithDates.joinToString()}", 40f, 145f, text)
}
