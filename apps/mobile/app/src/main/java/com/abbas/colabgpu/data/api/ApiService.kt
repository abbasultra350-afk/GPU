package com.abbas.colabgpu.data.api

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @GET("auth/status")
    suspend fun getAuthStatus(): Response<AuthStatusResponse>

    @POST("auth/google/start")
    suspend fun startGoogleAuth(): Response<StartAuthResponse>

    @POST("auth/google/native-login")
    suspend fun nativeGoogleLogin(@Body body: Map<String, String>): Response<AuthStatusResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<SimpleApiResponse>

    // Colab GPU
    @GET("colab/status")
    suspend fun getColabStatus(): Response<ColabStatusResponse>

    @POST("colab/runtime")
    suspend fun createRuntime(@Body body: Map<String, String> = emptyMap()): Response<CreateRuntimeResponse>

    @DELETE("colab/runtime/{runtimeName}")
    suspend fun deleteRuntime(@Path("runtimeName", encoded = true) runtimeName: String): Response<SimpleApiResponse>

    @POST("colab/test-gpu")
    suspend fun testGpu(
        @Header("X-Colab-Runtime-Name") runtimeHeader: String? = null,
        @Body body: Map<String, String> = emptyMap()
    ): Response<GpuTestResponse>

    // Voice Environment Setup
    @POST("voice/setup")
    suspend fun setupVoiceEnvironment(
        @Header("X-Colab-Runtime-Name") runtimeHeader: String? = null,
        @Body body: Map<String, String> = emptyMap()
    ): Response<SetupResponse>

    @POST("voice/setup-arabic")
    suspend fun setupArabicEngine(
        @Header("X-Colab-Runtime-Name") runtimeHeader: String? = null,
        @Body body: Map<String, String> = emptyMap()
    ): Response<SetupResponse>

    // Voice Studio
    @GET("voice/models")
    suspend fun getVoiceModels(
        @Header("X-Colab-Runtime-Name") runtimeHeader: String? = null
    ): Response<VoiceModelsResponse>

    @POST("voice/generate-tts")
    suspend fun generateTts(
        @Header("X-Colab-Runtime-Name") runtimeHeader: String? = null,
        @Body request: TtsRequest
    ): Response<TtsResponse>

    @POST("voice/convert")
    suspend fun convertAudio(
        @Header("X-Colab-Runtime-Name") runtimeHeader: String? = null,
        @Body request: ConvertAudioRequest
    ): Response<ConvertAudioResponse>

    @POST("voice/train")
    suspend fun trainModel(
        @Header("X-Colab-Runtime-Name") runtimeHeader: String? = null,
        @Body request: TrainModelRequest
    ): Response<TrainModelResponse>

    @GET("voice/job-logs")
    suspend fun getJobLogs(
        @Query("jobId") jobId: String,
        @Query("since") since: Int = 0
    ): Response<JobLogsResponse>

    // Drive
    @GET("drive/files")
    suspend fun getDriveFiles(): Response<DriveFilesResponse>
}
