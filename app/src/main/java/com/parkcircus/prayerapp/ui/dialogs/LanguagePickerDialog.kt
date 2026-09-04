package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.parkcircus.prayerapp.R

data class LanguageOption(
    val tag: String,
    val label: String,
    val nativeLabel: String
)

val supportedLanguageOptions = listOf(
    LanguageOption("", "English", "English"),
    LanguageOption("es-US", "Spanish", "Español"),
    LanguageOption("de-DE", "German", "Deutsch"),
    LanguageOption("ar", "Arabic", "العربية"),
    LanguageOption("bn", "Bengali", "বাংলা"),
    LanguageOption("fr", "French", "Français"),
    LanguageOption("zh-CN", "Simplified Chinese", "简体中文"),
    LanguageOption("ml", "Malayalam", "മലയാളം"),
    LanguageOption("tr", "Turkish", "Türkçe"),
    LanguageOption("ur", "Urdu", "اردو")
)

@Composable
fun LanguagePickerDialog(
    selectedTag: String,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = Color(0xFF67E8F9),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(R.string.language),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = stringResource(R.string.language_choose),
                        color = Color(0xFF9CB0C9),
                        fontSize = 10.sp
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                supportedLanguageOptions.forEach { option ->
                    val selected = option.tag == selectedTag
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLanguageSelected(option.tag)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) Color(0xFF064E3B) else Color(0xFF0F172A)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = option.nativeLabel,
                                    color = if (selected) Color(0xFF6EE7B7) else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = option.label,
                                    color = Color(0xFF9CB0C9),
                                    fontSize = 10.sp
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}
