package com.parkcircus.prayerapp.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.core.IslamicGreeting

@Composable
fun IslamicGreetingDialog(greeting: IslamicGreeting, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val appLocale = LocalConfiguration.current.locales[0]
    var copied by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${greeting.icon} ${greeting.localized(appLocale)}") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(greeting.arabic, fontSize = 20.sp)
                Text("Wa alaykumu s-salam wa rahmatullahi wa barakatuh\nSurah An-Nisa 4:86")
                Text(greeting.remembrance, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Islamic greeting", "${greeting.arabic}\n${greeting.localized(appLocale)}"))
                        copied = true
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (copied) "Copied" else "Copy")
                    }
                    OutlinedButton(onClick = { speak(context, greeting.arabic) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Listen")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

private fun speak(context: Context, text: String) {
    var speaker: TextToSpeech? = null
    speaker = TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) {
            speaker?.language = java.util.Locale.forLanguageTag("ar")
            speaker?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "islamic-greeting")
        }
    }
}
