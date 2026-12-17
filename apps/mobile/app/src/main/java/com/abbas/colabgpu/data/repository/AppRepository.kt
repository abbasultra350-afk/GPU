package com.abbas.colabgpu.data.repository

import com.abbas.colabgpu.data.api.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository {

    private fun api() = ApiClient.getService()

    var activeRuntimeName: String? = null

    suspend fun fetchAuthStatus(): Result<AuthStatusResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().getAuthStatus()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("خطأ الخادم: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("فشل الاتصال بالخادم: ${e.localizedMessage}"))
        }
    }

    suspend fun startGoogleAuth(): Result<StartAuthResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().startGoogleAuth()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل بدء تسجيل الدخول بـ Google"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun nativeGoogleLogin(serverAuthCode: String): Result<AuthStatusResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().nativeGoogleLogin(mapOf("serverAuthCode" to serverAuthCode))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل تسجيل الدخول بـ Google: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<SimpleApiResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().logout()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل تسجيل الخروج"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchColabStatus(): Result<ColabStatusResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().getColabStatus()
            if (response.isSuccessful && response.body() != null) {
                val status = response.body()!!
                if (status.activeRuntime?.name != null) {
                    activeRuntimeName = status.activeRuntime.name
                }
                Result.success(status)
            } else {
                Result.failure(Exception("فشل جلب حالة بيئة Colab"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createRuntime(): Result<CreateRuntimeResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().createRuntime()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل إنشاء بيئة عمل Colab GPU T4"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRuntime(runtimeName: String): Result<SimpleApiResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().deleteRuntime(runtimeName)
            if (response.isSuccessful) {
                activeRuntimeName = null
                Result.success(response.body() ?: SimpleApiResponse(true, "تم حذف البيئة"))
            } else {
                Result.failure(Exception("فشل حذف بيئة العمل"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun testGpu(): Result<GpuTestResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().testGpu(activeRuntimeName)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل اختبار بطاقة GPU"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setupVoiceEnv(): Result<SetupResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().setupVoiceEnvironment(activeRuntimeName)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل تثبيت مكتبات الأصوات"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setupArabicEngine(): Result<SetupResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().setupArabicEngine(activeRuntimeName)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل تثبيت المحرك العربي"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchVoiceModels(): Result<List<VoiceModelItem>> = withContext(Dispatchers.IO) {
        try {
            val response = api().getVoiceModels(activeRuntimeName)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.models)
            } else {
                Result.failure(Exception("فشل جلب النماذج الصوتية"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateTts(request: TtsRequest): Result<TtsResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().generateTts(activeRuntimeName, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل توليد الصوت بالنص"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun convertAudio(request: ConvertAudioRequest): Result<ConvertAudioResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().convertAudio(activeRuntimeName, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل تحويل الصوت"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun trainModel(request: TrainModelRequest): Result<TrainModelResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api().trainModel(activeRuntimeName, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("فشل بدء تدريب النموذج"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchJobLogs(jobId: String, since: Int = 0): Result<List<JobLogEntry>> = withContext(Dispatchers.IO) {
        try {
            val response = api().getJobLogs(jobId, since)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.entries)
            } else {
                Result.failure(Exception("فشل جلب سجلات التدريب"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchDriveFiles(): Result<List<DriveFile>> = withContext(Dispatchers.IO) {
        try {
            val response = api().getDriveFiles()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.files)
            } else {
                Result.failure(Exception("فشل جلب ملفات Google Drive"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
