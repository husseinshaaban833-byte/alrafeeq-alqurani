package com.example.radio.livetracking

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

/**
 * Multimodal Gemini recitation analyzer powered by Firebase AI Logic (`Firebase.ai`).
 *
 * Strictly transcribes what is actually heard in the real radio audio chunk and provides
 * optional surah/ayah hints. Its output is NEVER displayed directly as authoritative Quran
 * text — it is always verified against the trusted local Quran database via [QuranVerseMatcher].
 */
class GeminiRecitationAnalyzer(private val context: Context) {

    data class AnalysisOutput(
        val isQuranRecitation: Boolean,
        val heardArabicText: String,
        val surahNumberHint: Int,
        val ayahNumberHint: Int,
        val signal: RecitationSignal,
        val confidence: Float
    )

    sealed interface AnalysisResult {
        data class Success(val output: AnalysisOutput) : AnalysisResult
        data class Error(val messageArabic: String, val isAuthOrConfigIssue: Boolean = false) : AnalysisResult
    }

    private val responseSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "isQuranRecitation" to Schema.boolean(
                    "true فقط إذا كان المقطع الصوتي يحتوي على تلاوة قرآنية مسموعة بوضوح؛ false للإعلانات أو الدروس أو الفواصل أو الصمت"
                ),
                "heardArabicText" to Schema.string(
                    "النص العربي الحرفي للكلمات القرآنية المسموعة فعلياً في هذا المقطع فقط دون إكمال أو تأليف من الذاكرة"
                ),
                "surahNumberHint" to Schema.integer(
                    "رقم السورة المحتمل من 1 إلى 114 أو 0 إذا لم تكن متأكداً"
                ),
                "ayahNumberHint" to Schema.integer(
                    "رقم الآية المحتمل أو 0 إذا لم تكن متأكداً"
                ),
                "recitationSignal" to Schema.enumeration(
                    values = listOf("normal", "repeated", "backtracked", "stopped_mid_ayah", "surah_transition", "non_quran", "unclear"),
                    description = "حالة التلاوة المسموعة"
                ),
                "confidence" to Schema.double(
                    "درجة الثقة من 0.0 إلى 1.0 بناءً على وضوح الصوت وتطابق الكلمات"
                )
            )
        )
    }

    private fun systemInstruction() = content {
        text(
            """
            أنت محلل صوتي متخصص في التعرف على التلاوات القرآنية المباشرة من البث الإذاعي.
            قواعد صارمة لا يجوز مخالفتها:
            1. اكتب في heardArabicText الكلمات التي سمعتها فعلياً في المقطع الصوتي فقط.
            2. ممنوع منعاً باتاً إكمال الآية من الذاكرة أو تخمين كلمات غير مسموعة.
            3. إذا كان الصوت فاصلاً إذاعياً، أذاناً، حديثاً، شرحاً دينياً، تشويشاً أو صمتاً، اجعل isQuranRecitation=false و heardArabicText فارغاً و recitationSignal="non_quran".
            4. إذا كانت الكلمات غير واضحة بما يكفي، خفّض confidence واجعل surahNumberHint=0 و ayahNumberHint=0.
            5. راعِ اختلاف أصوات القراء، سرعة التلاوة، المدود، الغنة، الوقف والابتداء، والتكرار.
            """.trimIndent()
        )
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = responseSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = systemInstruction()
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = responseSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = systemInstruction()
        )
    }

    private fun isFirebaseReady(): Boolean = try {
        FirebaseApp.getApps(context).isNotEmpty()
    } catch (_: Exception) {
        false
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary recitation model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary recitation model transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeAudioChunk(
        chunk: LiveStreamAudioCapturer.CapturedAudioChunk,
        previousConfirmed: Pair<Int, Int>?
    ): AnalysisResult {
        if (!isFirebaseReady()) {
            return AnalysisResult.Error(
                "خدمة التعرف الذكي السحابية غير مفعلة في هذا الإصدار.",
                isAuthOrConfigIssue = true
            )
        }

        val contextNote = if (previousConfirmed != null) {
            "آخر موضع مؤكد سابقاً في نفس الجلسة: سورة رقم ${previousConfirmed.first} آية رقم ${previousConfirmed.second}. " +
                "اعتمد على ما تسمعه فعلياً فقط فقد يكون القارئ قد انتقل أو كرر أو عاد لآية سابقة أو انتهت التلاوة."
        } else {
            "لا يوجد موضع مؤكد سابق في هذه الجلسة."
        }

        val inputContent = content {
            inlineData(chunk.bytes, chunk.mimeType)
            text(
                """
                حلّل هذا المقطع الصوتي المباشر من إذاعة القرآن الكريم وأعد النتيجة بصيغة JSON وفق المخطط المحدد.
                $contextNote
                """.trimIndent()
            )
        }

        return try {
            val rawJson = runWithFallback(primaryModel, fallbackModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(inputContent).collect { part ->
                    buffer.append(part.text.orEmpty())
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return AnalysisResult.Error("لم تُستلم نتيجة واضحة من محرك التحليل.")
            }

            val obj = JSONObject(rawJson)
            val isQuran = obj.optBoolean("isQuranRecitation", false)
            val heardText = obj.optString("heardArabicText", "").trim()
            val surahHint = obj.optInt("surahNumberHint", 0).let { if (it in 1..114) it else 0 }
            val ayahHint = obj.optInt("ayahNumberHint", 0).let { if (it >= 1) it else 0 }
            val signal = RecitationSignal.fromRaw(obj.optString("recitationSignal", "unclear"))
            val confidence = obj.optDouble("confidence", 0.0).toFloat().coerceIn(0f, 1f)

            AnalysisResult.Success(
                AnalysisOutput(
                    isQuranRecitation = isQuran,
                    heardArabicText = heardText,
                    surahNumberHint = surahHint,
                    ayahNumberHint = ayahHint,
                    signal = signal,
                    confidence = confidence
                )
            )
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Recitation audio analysis timed out", e)
            AnalysisResult.Error("انتهت مهلة تحليل الصوت، جارٍ إعادة المحاولة...")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Recitation audio analysis failed", e)
            val raw = e.message.orEmpty().lowercase()
            val isAuth = "app check" in raw || "403" in raw || "401" in raw
            val friendly = when {
                isAuth -> "تعذر التحقق من صلاحية خدمة الذكاء الاصطناعي (App Check)."
                "unknownhost" in raw || "network" in raw || "unable to resolve" in raw ->
                    "لا يوجد اتصال بالإنترنت لتحليل البث المباشر."
                "quota" in raw || "429" in raw || "resource" in raw ->
                    "الخدمة السحابية مشغولة مؤقتاً، سيُعاد التحليل تلقائياً."
                else -> "تعذر تحليل المقطع الصوتي حالياً."
            }
            AnalysisResult.Error(friendly, isAuthOrConfigIssue = isAuth)
        }
    }

    companion object {
        private const val TAG = "GeminiRecitationAnalyzer"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 22_000L
        private const val FALLBACK_TIMEOUT_MS = 30_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand",
            "resource exhausted", "resource_exhausted",
            "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }
}
