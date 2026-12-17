package com.abbas.colabgpu.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbas.colabgpu.data.api.ColabRuntime
import com.abbas.colabgpu.data.api.GPUVerificationResult
import com.abbas.colabgpu.ui.theme.*

@Composable
fun GpuStatusCard(
    activeRuntime: ColabRuntime?,
    gpuResult: GPUVerificationResult?,
    isTesting: Boolean,
    isProvisioning: Boolean,
    onTestGpu: () -> Unit,
    onProvisionGpu: () -> Unit,
    onDeleteRuntime: () -> Unit
) {
    val isRunning = activeRuntime != null && activeRuntime.state == "RUNNING"
    val isCudaVerified = gpuResult?.cudaAvailable == true

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                1.dp,
                if (isRunning) AccentGreen.copy(alpha = 0.5f) else DarkSurfaceVariant,
                RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = "GPU Icon",
                        tint = if (isRunning) AccentGreen else TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "حالة بيئة Colab GPU T4",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isRunning) activeRuntime?.name ?: "نشط" else "غير متصلة",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isRunning) AccentGreen.copy(alpha = 0.2f) else AccentRed.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isRunning) AccentGreen else AccentRed)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) "متصلة 🟢" else "غير متصلة 🔴",
                            color = if (isRunning) AccentGreen else AccentRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // GPU Details if running
            if (isRunning) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBackground, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "البطاقة الحالية:", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = gpuResult?.gpuName ?: "NVIDIA Tesla T4",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "الذاكرة العشوائية (VRAM):", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = if (gpuResult?.gpuMemoryGb != null) "${gpuResult.gpuMemoryGb} GB" else "15.0 GB (T4)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "تسريع CUDA:", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = if (isCudaVerified) "جاهز ومفعل ⚡" else "جاري الفحص...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCudaVerified) AccentGreen else AccentOrange
                        )
                    }
                }
            } else {
                Text(
                    text = "قم بحجز بيئة T4 GPU مخصصة من Google Colab لتسريع المعالجة والتدريب الصوتي بكفاءة عاليّة.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isRunning) {
                    Button(
                        onClick = onProvisionGpu,
                        enabled = !isProvisioning,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                    ) {
                        if (isProvisioning) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("⚡ حجز بيئة T4 الآن", color = DarkBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onTestGpu,
                        enabled = !isTesting,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("فحص GPU", fontSize = 12.sp)
                        }
                    }

                    OutlinedButton(
                        onClick = onDeleteRuntime,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentRed)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إنهاء البيئة", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
