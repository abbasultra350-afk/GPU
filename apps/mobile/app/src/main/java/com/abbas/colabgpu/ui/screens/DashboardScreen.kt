package com.abbas.colabgpu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbas.colabgpu.ui.components.GpuStatusCard
import com.abbas.colabgpu.ui.components.QuickStartWizardCard
import com.abbas.colabgpu.ui.theme.*
import com.abbas.colabgpu.ui.viewmodel.MainUiState

@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onStartWizard: () -> Unit,
    onTestGpu: () -> Unit,
    onProvisionGpu: () -> Unit,
    onDeleteRuntime: () -> Unit,
    onNavigateToTts: () -> Unit,
    onNavigateToConversion: () -> Unit,
    onNavigateToTraining: () -> Unit,
    onNavigateToDrive: () -> Unit,
    onGoogleSignIn: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // App Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "عباس Colab GPU ⚡",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "منصة توليد واستنسَاخ الأصوات الذكية ببطاقات T4",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        tint = AccentGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (uiState.authStatus?.authenticated == true) "مسجل الدخول" else "زائر",
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.authStatus?.authenticated != true) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ربط حساب Google مطلوب 🔐",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "سجل الدخول بحساب Google لمنح صلاحية Colab GPU وDrive",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = onGoogleSignIn,
                        colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF4285F4))
                    ) {
                        Text("دخول Google", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 1-Tap Quick Start Wizard
        QuickStartWizardCard(
            isRunningWizard = uiState.isRunningAutoWizard,
            wizardStep = uiState.autoWizardStep,
            wizardProgress = uiState.autoWizardProgress,
            onStartWizard = onStartWizard
        )

        Spacer(modifier = Modifier.height(16.dp))

        // GPU Status Card
        GpuStatusCard(
            activeRuntime = uiState.colabStatus?.activeRuntime,
            gpuResult = uiState.gpuVerification,
            isTesting = uiState.isGpuTesting,
            isProvisioning = uiState.isProvisioningGpu,
            onTestGpu = onTestGpu,
            onProvisionGpu = onProvisionGpu,
            onDeleteRuntime = onDeleteRuntime
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "الخدمات السريعة",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickServiceCard(
                title = "تحويل النص لصوت",
                subtitle = "XTTS-v2 محرك عربي",
                icon = Icons.Default.RecordVoiceOver,
                color = AccentGreen,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToTts
            )
            QuickServiceCard(
                title = "تغيير نبرة الصوت",
                subtitle = "RVC Model Infer",
                icon = Icons.Default.GraphicEq,
                color = AccentPurple,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToConversion
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickServiceCard(
                title = "تدريب نموذج جديد",
                subtitle = "تدريب RVC مخصص",
                icon = Icons.Default.Psychology,
                color = AccentBlue,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToTraining
            )
            QuickServiceCard(
                title = "النماذج والملفات",
                subtitle = "مزامنة Google Drive",
                icon = Icons.Default.FolderZip,
                color = AccentOrange,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToDrive
            )
        }
    }
}

@Composable
private fun QuickServiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.clip(RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 11.sp, color = TextSecondary)
        }
    }
}
