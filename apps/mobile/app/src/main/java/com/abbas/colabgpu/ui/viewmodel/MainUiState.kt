package com.abbas.colabgpu.ui.viewmodel

import com.abbas.colabgpu.data.api.*

data class MainUiState(
    val serverUrl: String = "http://10.0.2.2:3000",
    val authStatus: AuthStatusResponse? = null,
    val isLoadingAuth: Boolean = false,
    val colabStatus: ColabStatusResponse? = null,
    val isLoadingColabStatus: Boolean = false,
    val gpuVerification: GPUVerificationResult? = null,
    val isGpuTesting: Boolean = false,
    val isProvisioningGpu: Boolean = false,
    val isSettingUpVoiceEnv: Boolean = false,
    val isSettingUpArabicEngine: Boolean = false,
    val isRunningAutoWizard: Boolean = false,
    val autoWizardStep: String? = null,
    val autoWizardProgress: Float = 0f,
    val voiceModels: List<VoiceModelItem> = emptyList(),
    val isLoadingModels: Boolean = false,
    val isGeneratingTts: Boolean = false,
    val ttsAudioBase64: String? = null,
    val isConvertingAudio: Boolean = false,
    val convertedAudioBase64: String? = null,
    val isTraining: Boolean = false,
    val trainingJobId: String? = null,
    val trainingLogs: List<JobLogEntry> = emptyList(),
    val driveFiles: List<DriveFile> = emptyList(),
    val isLoadingDriveFiles: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
