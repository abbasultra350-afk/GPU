package com.abbas.colabgpu.ui.screens

import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbas.colabgpu.ui.components.AudioPlayerCard
import com.abbas.colabgpu.ui.components.AudioRecorderDialog
import com.abbas.colabgpu.ui.theme.*
import com.abbas.colabgpu.ui.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceConversionScreen(
    uiState: MainUiState,
    onConvertAudio: (audioBase64: String, modelName: String, pitchShift: Int) -> Unit
) {
    val context = LocalContext.current
    var audioBase64 by remember { mutableStateOf<String?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var selectedModel by remember { mutableStateOf("") }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    var pitchShift by remember { mutableIntStateOf(0) }
    var showRecorderDialog by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bytes = inputStream?.readBytes()
                if (bytes != null) {
                    audioBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    selectedFileName = "ملف صوتی مختار (${bytes.size / 1024} KB)"
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val models = uiState.voiceModels.map { it.name }
    val scrollState = rememberScrollState()

    if (showRecorderDialog) {
        AudioRecorderDialog(
            onDismiss = { showRecorderDialog = false },
            onAudioRecorded = { base64, fileName ->
                audioBase64 = base64
                selectedFileName = "تسجيل مباشر: $fileName"
                showRecorderDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = null,
                tint = AccentPurple,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "استوديو تغيير نبرة وتنسيخ الصوت (RVC)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "تحويل نبرة أي تسجيل صوتی إلى صوت النموذج المختار بسرعة فائقة",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Step 1: Audio Input Selection
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "1. إرفاق أو تسجيل العينة الصوتية:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showRecorderDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تسجيل مباشر", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("audio/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("اختر ملف صوت", fontWeight = FontWeight.Bold)
                    }
                }

                if (selectedFileName != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkSurfaceVariant
                    ) {
                        Text(
                            text = "🟢 $selectedFileName",
                            color = AccentGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 2: Target Model & Pitch
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "2. اختيار النموذج والضبط:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = isDropdownExpanded,
                    onExpandedChange = { isDropdownExpanded = !isDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = if (selectedModel.isNotBlank()) selectedModel else "اختر النموذج الصوتي المطلوب...",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentPurple,
                            unfocusedBorderColor = DarkSurfaceVariant,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false }
                    ) {
                        if (models.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("لا توجد نماذج مجهزة حالياً (قم بالتثبيت أو التدريب أولاً)") },
                                onClick = { isDropdownExpanded = false }
                            )
                        } else {
                            models.forEach { modelName ->
                                DropdownMenuItem(
                                    text = { Text(modelName) },
                                    onClick = {
                                        selectedModel = modelName
                                        isDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "تغيير الطبقة الصوتية (Pitch Shift):", fontSize = 13.sp, color = TextSecondary)
                    Text(text = if (pitchShift > 0) "+$pitchShift semitones" else "$pitchShift semitones", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
                }
                Slider(
                    value = pitchShift.toFloat(),
                    onValueChange = { pitchShift = it.toInt() },
                    valueRange = -12f..12f,
                    steps = 24,
                    colors = SliderDefaults.colors(thumbColor = AccentPurple, activeTrackColor = AccentPurple)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                audioBase64?.let { base64 ->
                    onConvertAudio(base64, selectedModel, pitchShift)
                }
            },
            enabled = !uiState.isConvertingAudio && audioBase64 != null && selectedModel.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = TextPrimary)
        ) {
            if (uiState.isConvertingAudio) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("جاري تحويل الصوت واستنسَاخ النبرة...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("🎵 تحويل وتغيير نبرة الصوت الآن", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        uiState.convertedAudioBase64?.let { base64 ->
            AudioPlayerCard(audioBase64 = base64, title = "النتيجة بعد تغيير الصوت 🎵")
        }
    }
}
