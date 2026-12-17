package com.abbas.colabgpu.data.api

import com.google.gson.annotations.SerializedName

data class UserProfile(
    val email: String,
    val name: String? = null,
    val picture: String? = null,
    val sub: String? = null
)

data class AuthStatusResponse(
    val authenticated: Boolean,
    val user: UserProfile? = null,
    val hasColabScope: Boolean = false,
    val hasDriveScope: Boolean? = false,
    val expiresInSeconds: Long? = null
)

data class StartAuthResponse(
    val url: String? = null,
    val state: String? = null,
    val message: String? = null
)

data class ColabRuntimeSpec(
    val name: String? = null,
    val displayName: String? = null,
    val description: String? = null,
    val variant: String? = null,
    val accelerator: String? = null,
    val shape: String? = null,
    val eligible: Boolean? = true,
    val ineligibilityReason: String? = null
)

data class ColabRuntimeConnectionInfo(
    val url: String? = null,
    val token: String? = null,
    val expiresAt: String? = null
)

data class ColabRuntime(
    val name: String,
    val state: String? = null,
    val connectionInfo: ColabRuntimeConnectionInfo? = null,
    val createTime: String? = null,
    val updateTime: String? = null,
    val runtimeSpec: ColabRuntimeSpec? = null
)

data class ColabStatusResponse(
    val apiConnected: Boolean = false,
    val t4Eligible: Boolean = false,
    val t4Spec: ColabRuntimeSpec? = null,
    val activeRuntime: ColabRuntime? = null,
    val runtimesCount: Int = 0
)

data class GPUVerificationResult(
    @SerializedName("cuda_available") val cudaAvailable: Boolean = false,
    @SerializedName("gpu_name") val gpuName: String? = null,
    @SerializedName("gpu_memory_gb") val gpuMemoryGb: Double? = null,
    @SerializedName("raw_output") val rawOutput: String? = null,
    val error: String? = null,
    val verified: Boolean = false
)

data class GpuTestResponse(
    val success: Boolean = false,
    val result: GPUVerificationResult? = null,
    val message: String? = null
)

data class CreateRuntimeResponse(
    val message: String? = null,
    val operation: Any? = null,
    val requestId: String? = null
)

data class SetupResponse(
    val success: Boolean = false,
    val message: String = "",
    val stdout: String? = null,
    val stderr: String? = null
)

data class VoiceModelItem(
    val name: String,
    @SerializedName("has_model") val hasModel: Boolean = false,
    @SerializedName("training_slices") val trainingSlices: Int = 0,
    @SerializedName("model_file") val modelFile: String? = null,
    @SerializedName("in_colab") val inColab: Boolean? = false,
    @SerializedName("in_drive") val inDrive: Boolean? = false,
    @SerializedName("drive_file_id") val driveFileId: String? = null
)

data class VoiceModelsResponse(
    val models: List<VoiceModelItem> = emptyList()
)

data class TtsRequest(
    val text: String,
    @SerializedName("speaker_model") val speakerModel: String? = null,
    val lang: String = "ar",
    val speed: Float = 1.0f,
    val pitch: Int = 0
)

data class TtsResponse(
    val success: Boolean = false,
    @SerializedName("audio_base64") val audioBase64: String? = null,
    val message: String? = null,
    @SerializedName("audio_url") val audioUrl: String? = null
)

data class ConvertAudioRequest(
    @SerializedName("audio_base64") val audioBase64: String,
    @SerializedName("model_name") val modelName: String,
    @SerializedName("pitch_shift") val pitchShift: Int = 0,
    @SerializedName("f0_method") val f0Method: String = "rmvpe"
)

data class ConvertAudioResponse(
    val success: Boolean = false,
    @SerializedName("audio_base64") val audioBase64: String? = null,
    val message: String? = null
)

data class TrainModelRequest(
    @SerializedName("model_name") val modelName: String,
    val epochs: Int = 50,
    @SerializedName("batch_size") val batchSize: Int = 8,
    @SerializedName("audio_base64") val audioBase64: String
)

data class TrainModelResponse(
    val success: Boolean = false,
    val jobId: String? = null,
    val message: String? = null
)

data class JobLogEntry(
    val seq: Int = 0,
    val type: String = "stdout",
    val text: String = "",
    val ts: String = ""
)

data class JobLogsResponse(
    val entries: List<JobLogEntry> = emptyList()
)

data class DriveFile(
    val id: String,
    val name: String,
    val mimeType: String? = null
)

data class DriveFilesResponse(
    val files: List<DriveFile> = emptyList()
)

data class SimpleApiResponse(
    val success: Boolean = true,
    val message: String? = null
)
