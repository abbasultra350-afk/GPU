package com.abbas.colabgpu.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abbas.colabgpu.AbbasApp
import com.abbas.colabgpu.data.api.*
import com.abbas.colabgpu.data.repository.AppRepository
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: AppRepository = AppRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState(serverUrl = AbbasApp.getSavedServerUrl()))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var logPollingJob: Job? = null

    init {
        refreshAll()
    }

    fun updateServerUrl(url: String) {
        AbbasApp.saveServerUrl(url)
        ApiClient.resetClient()
        _uiState.update { it.copy(serverUrl = url, userMessage = "تم حفظ رابط الخادم الجديد") }
        refreshAll()
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }

    fun refreshAll() {
        fetchAuthStatus()
        fetchColabStatus()
        fetchVoiceModels()
    }

    fun fetchAuthStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAuth = true) }
            val res = repository.fetchAuthStatus()
            res.onSuccess { status ->
                _uiState.update { it.copy(authStatus = status, isLoadingAuth = false) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingAuth = false, errorMessage = err.message) }
            }
        }
    }

    fun getGoogleSignInClient(context: Context): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestServerAuthCode("858967413956-j68dhjr10u08ltv81ktb571d1ue4f1d0.apps.googleusercontent.com")
            .requestEmail()
            .requestProfile()
            .requestScopes(
                Scope("https://www.googleapis.com/auth/colaboratory"),
                Scope("https://www.googleapis.com/auth/drive.file")
            )
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun handleGoogleSignInCode(authCode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAuth = true, userMessage = "جاري الاتصال وتوثيق حساب Google مع الخادم...") }
            val res = repository.nativeGoogleLogin(authCode)
            res.onSuccess { status ->
                _uiState.update {
                    it.copy(
                        authStatus = status,
                        isLoadingAuth = false,
                        userMessage = "تم تسجيل الدخول بـ Google بنجاح! 🟢"
                    )
                }
                refreshAll()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingAuth = false, errorMessage = "فشل توثيق الحساب: ${err.message}") }
            }
        }
    }

    fun launchGoogleOAuthWeb(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAuth = true, userMessage = "جاري فتح صفحة تسجيل الدخول بـ Google...") }
            val res = repository.startGoogleAuth()
            res.onSuccess { response ->
                val url = response.url
                if (!url.isNullOrEmpty()) {
                    _uiState.update { it.copy(isLoadingAuth = false) }
                    try {
                        val customTabsIntent = CustomTabsIntent.Builder().build()
                        customTabsIntent.launchUrl(context, Uri.parse(url))
                    } catch (e: Exception) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }
                } else {
                    _uiState.update { it.copy(isLoadingAuth = false, errorMessage = "لم يتم إرجاع رابط المصادقة من الخادم") }
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingAuth = false, errorMessage = err.message) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAuth = true, userMessage = "جاري تسجيل الخروج...") }
            val res = repository.logout()
            res.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        authStatus = AuthStatusResponse(authenticated = false),
                        isLoadingAuth = false,
                        userMessage = "تم تسجيل الخروج بنجاح"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingAuth = false, errorMessage = err.message) }
            }
        }
    }

    fun fetchColabStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingColabStatus = true) }
            val res = repository.fetchColabStatus()
            res.onSuccess { status ->
                _uiState.update { it.copy(colabStatus = status, isLoadingColabStatus = false) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingColabStatus = false) }
            }
        }
    }

    fun provisionGpu() {
        viewModelScope.launch {
            _uiState.update { it.copy(isProvisioningGpu = true, userMessage = "جاري طلب وحجز بيئة GPU T4...") }
            val res = repository.createRuntime()
            res.onSuccess {
                _uiState.update { state -> state.copy(isProvisioningGpu = false, userMessage = "تم إنشاء بيئة GPU بنجاح!") }
                delay(2000)
                fetchColabStatus()
            }.onFailure { err ->
                _uiState.update { it.copy(isProvisioningGpu = false, errorMessage = err.message) }
            }
        }
    }

    fun deleteRuntime() {
        val runtimeName = repository.activeRuntimeName ?: _uiState.value.colabStatus?.activeRuntime?.name ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(userMessage = "جاري إنهاء بيئة العمل...") }
            val res = repository.deleteRuntime(runtimeName)
            res.onSuccess {
                _uiState.update { state -> state.copy(gpuVerification = null, userMessage = "تم إنهاء بيئة العمل وحذفها") }
                fetchColabStatus()
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun testGpu() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGpuTesting = true, userMessage = "جاري فحص بطاقة T4 في Colab...") }
            val res = repository.testGpu()
            res.onSuccess { testRes ->
                _uiState.update { state ->
                    state.copy(
                        isGpuTesting = false,
                        gpuVerification = testRes.result,
                        userMessage = if (testRes.result?.verified == true) "تم التحقق من GPU بنجاح (CUDA 🟢)" else "فشل التحقق من GPU"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isGpuTesting = false, errorMessage = err.message) }
            }
        }
    }

    fun setupVoiceEnv() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSettingUpVoiceEnv = true, userMessage = "جاري تثبيت مكتبات RVC الصوتية في البيئة...") }
            val res = repository.setupVoiceEnv()
            res.onSuccess { setupRes ->
                _uiState.update { state ->
                    state.copy(isSettingUpVoiceEnv = false, userMessage = setupRes.message.ifEmpty { "تم تثبيت بيئة RVC بنجاح!" })
                }
                fetchVoiceModels()
            }.onFailure { err ->
                _uiState.update { it.copy(isSettingUpVoiceEnv = false, errorMessage = err.message) }
            }
        }
    }

    fun setupArabicEngine() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSettingUpArabicEngine = true, userMessage = "جاري تثبيت المحرك العربي (XTTS-v2 + Whisper)...") }
            val res = repository.setupArabicEngine()
            res.onSuccess { setupRes ->
                _uiState.update { state ->
                    state.copy(isSettingUpArabicEngine = false, userMessage = setupRes.message.ifEmpty { "تم تثبيت المحرك العربي بنجاح!" })
                }
                fetchVoiceModels()
            }.onFailure { err ->
                _uiState.update { it.copy(isSettingUpArabicEngine = false, errorMessage = err.message) }
            }
        }
    }

    /**
     * One-Tap Auto Wizard for effortless setup!
     */
    fun runAutoQuickStartWizard() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRunningAutoWizard = true,
                    autoWizardStep = "1/5 فحص الاتصال وتوفر بيئة T4...",
                    autoWizardProgress = 0.1f
                )
            }

            // Step 1: Check Colab Status
            val statusRes = repository.fetchColabStatus()
            val status = statusRes.getOrNull()
            _uiState.update { it.copy(colabStatus = status) }

            // Step 2: Provision GPU runtime if not running
            if (status?.activeRuntime == null || status.activeRuntime.state != "RUNNING") {
                _uiState.update {
                    it.copy(
                        autoWizardStep = "2/5 جاري طلب وحجز بيئة Colab GPU T4 تلقائياً...",
                        autoWizardProgress = 0.3f
                    )
                }
                val provRes = repository.createRuntime()
                if (provRes.isFailure) {
                    _uiState.update {
                        it.copy(
                            isRunningAutoWizard = false,
                            errorMessage = "فشل التجهيز التلقائي: ${provRes.exceptionOrNull()?.message}"
                        )
                    }
                    return@launch
                }
                // wait for runtime initialization
                delay(4000)
                fetchColabStatus()
            }

            // Step 3: Test GPU
            _uiState.update {
                it.copy(
                    autoWizardStep = "3/5 التحقق من بطاقة T4 والذاكرة VRAM...",
                    autoWizardProgress = 0.5f
                )
            }
            val gpuRes = repository.testGpu()
            _uiState.update { it.copy(gpuVerification = gpuRes.getOrNull()?.result) }

            // Step 4: Setup RVC Voice Env
            _uiState.update {
                it.copy(
                    autoWizardStep = "4/5 جاري تثبيت وتحديث مكتبات الأصوات في البيئة...",
                    autoWizardProgress = 0.75f
                )
            }
            repository.setupVoiceEnv()

            // Step 5: Setup Arabic Engine
            _uiState.update {
                it.copy(
                    autoWizardStep = "5/5 تثبيت المحرك العربي XTTS-v2 وتجهيز الصوت...",
                    autoWizardProgress = 0.95f
                )
            }
            repository.setupArabicEngine()

            fetchVoiceModels()

            _uiState.update {
                it.copy(
                    isRunningAutoWizard = false,
                    autoWizardStep = "اكتمل التجهيز التلقائي بنجاح! البيئة جاهزة 🚀",
                    autoWizardProgress = 1.0f,
                    userMessage = "تطبيق عباس جاهز للاستخدام والتوليد الصوتي 🎉"
                )
            }
        }
    }

    fun fetchVoiceModels() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingModels = true) }
            val res = repository.fetchVoiceModels()
            res.onSuccess { models ->
                _uiState.update { it.copy(voiceModels = models, isLoadingModels = false) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingModels = false) }
            }
        }
    }

    fun generateTts(text: String, speakerModel: String?, lang: String = "ar", speed: Float = 1.0f, pitch: Int = 0) {
        if (text.isBlank()) {
            _uiState.update { it.copy(errorMessage = "يرجى كتابة النص المطلوب توليده") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingTts = true, ttsAudioBase64 = null, userMessage = "جاري معالجة وتوليد الصوت العربي...") }
            val req = TtsRequest(text = text, speakerModel = speakerModel, lang = lang, speed = speed, pitch = pitch)
            val res = repository.generateTts(req)
            res.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isGeneratingTts = false,
                        ttsAudioBase64 = response.audioBase64,
                        userMessage = "تم توليد الصوت بنجاح 🔊"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isGeneratingTts = false, errorMessage = err.message) }
            }
        }
    }

    fun convertAudio(audioBase64: String, modelName: String, pitchShift: Int = 0) {
        if (audioBase64.isBlank() || modelName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "يرجى اختيار ملف الصوت والنموذج المطلوب") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isConvertingAudio = true, convertedAudioBase64 = null, userMessage = "جاري تغيير النبرة وتطبيق نموذج الصوت...") }
            val req = ConvertAudioRequest(audioBase64 = audioBase64, modelName = modelName, pitchShift = pitchShift)
            val res = repository.convertAudio(req)
            res.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isConvertingAudio = false,
                        convertedAudioBase64 = response.audioBase64,
                        userMessage = "تم تحويل الصوت بنجاح! 🎵"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isConvertingAudio = false, errorMessage = err.message) }
            }
        }
    }

    fun trainModel(modelName: String, epochs: Int, batchSize: Int, audioBase64: String) {
        if (modelName.isBlank() || audioBase64.isBlank()) {
            _uiState.update { it.copy(errorMessage = "يرجى إدخال اسم النموذج وإرفاق العينة الصوتية") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isTraining = true, userMessage = "جاري رفع عينة الصوت وبدء عملية التدريب في GPU...") }
            val req = TrainModelRequest(modelName = modelName, epochs = epochs, batchSize = batchSize, audioBase64 = audioBase64)
            val res = repository.trainModel(req)
            res.onSuccess { response ->
                val jobId = response.jobId
                _uiState.update {
                    it.copy(
                        isTraining = true,
                        trainingJobId = jobId,
                        userMessage = "بدأت عملية التدريب. جاري متابعة السجلات مباشرة..."
                    )
                }
                if (jobId != null) {
                    startLogPolling(jobId)
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isTraining = false, errorMessage = err.message) }
            }
        }
    }

    private fun startLogPolling(jobId: String) {
        logPollingJob?.cancel()
        logPollingJob = viewModelScope.launch {
            var since = 0
            while (_uiState.value.isTraining) {
                val res = repository.fetchJobLogs(jobId, since)
                res.onSuccess { entries ->
                    if (entries.isNotEmpty()) {
                        since = entries.last().seq
                        _uiState.update { state ->
                            val combined = state.trainingLogs + entries
                            state.copy(trainingLogs = combined)
                        }
                    }
                }
                delay(3000)
            }
        }
    }

    fun stopTrainingPolling() {
        logPollingJob?.cancel()
        _uiState.update { it.copy(isTraining = false) }
    }

    fun fetchDriveFiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDriveFiles = true) }
            val res = repository.fetchDriveFiles()
            res.onSuccess { files ->
                _uiState.update { it.copy(driveFiles = files, isLoadingDriveFiles = false) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingDriveFiles = false, errorMessage = err.message) }
            }
        }
    }
}
