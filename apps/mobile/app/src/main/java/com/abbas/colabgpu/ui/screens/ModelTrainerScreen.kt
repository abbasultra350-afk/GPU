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
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbas.colabgpu.ui.components.AudioRecorderDialog
import com.abbas.colabgpu.ui.theme.*
import com.abbas.colabgpu.ui.viewmodel.MainUiState

@Composable
fun ModelTrainerScreen(
    uiState: MainUiState,
    onTrainModel: (modelName: String, epochs: Int, batchSize: Int, audioBase64: String) -> Unit,
    onStopTrainingPolling: () -> Unit
) {
    val context = LocalContext.current
    var modelName by remember { mutableStateOf("") }
    var epochs by remember { mutableIntStateOf(50) }
    var batchSize by remember { mutableIntStateOf(8) }
    var audioBase64 by remember { mutableStateOf<String?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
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
                    selectedFileName = "عينة التدريب: (${bytes.size / 1024} KB)"
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val scrollState = rememberScrollState()
    val logScrollState = rememberScrollState()

    if (showRecorderDialog) {
        AudioRecorderDialog(
            onDismiss = { showRecorderDialog = false },
            onAudioRecorded = { base64, fileName ->
                audioBase64 = base64
                selectedFileName = "عينة مسجلة: $fileName"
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
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = AccentBlue,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "تدريب نموذج صوت مخصص (RVC Training)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "قم برفع عينة صوتية لتنظيفها وتدريب نموذج جديد على بطاقة T4 GPU",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Step 1: Model Info & Settings
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "إعدادات النموذج الجديد:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = modelName,
                    onValueChange = { modelName = it },
                    label = { Text("اسم النموذج (مثال: my_voice_model)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "عدد دورات التدريب (Epochs):", fontSize = 13.sp, color = TextSecondary)
                    Text(text = "$epochs epoch", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                }
                Slider(
                    value = epochs.toFloat(),
                    onValueChange = { epochs = it.toInt() },
                    valueRange = 10f..300f,
                    steps = 28,
                    colors = SliderDefaults.colors(thumbColor = AccentBlue, activeTrackColor = AccentBlue)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 2: Audio Dataset
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "عينة الصوت المطلوبة للتدريب:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showRecorderDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تسجيل عينة", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("audio/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("رفع ملف صوت", fontWeight = FontWeight.Bold)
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

        Spacer(modifier = Modifier.height(20.dp))

        // Start Training Button
        Button(
            onClick = {
                audioBase64?.let { base64 ->
                    onTrainModel(modelName, epochs, batchSize, base64)
                }
            },
            enabled = !uiState.isTraining && modelName.isNotBlank() && audioBase64 != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = TextPrimary)
        ) {
            if (uiState.isTraining) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("جاري التدريب في Colab GPU...", fontWeight = FontWeight.Bold)
            } else {
                Text("⚡ بدء تدريب النموذج الآن في GPU", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live Training Logs Terminal
        if (uiState.trainingLogs.isNotEmpty() || uiState.isTraining) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkBackground)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "سجلات التدريب المباشرة ⚙️", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentGreen)

                        if (uiState.isTraining) {
                            TextButton(onClick = onStopTrainingPolling) {
                                Text("إيقاف المتابعة", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                            .verticalScroll(logScrollState)
                    ) {
                        Column {
                            uiState.trainingLogs.forEach { log ->
                                Text(
                                    text = log.text,
                                    color = if (log.type == "error") AccentRed else AccentGreen,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
