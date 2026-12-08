package com.example.data.firebase

import android.util.Log
import com.example.data.model.Ayah
import com.google.firebase.Firebase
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

sealed interface AiUiState<out T> {
    data object Idle : AiUiState<Nothing>
    data object Loading : AiUiState<Nothing>
    data class Streaming(val partialText: String) : AiUiState<Nothing>
    data class Success<T>(val data: T) : AiUiState<T>
    data class Error(val message: String) : AiUiState<Nothing>
}

data class SemanticVerseSuggestion(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahText: String,
    val reflection: String,
    val practicalAction: String
)

data class SemanticVerseResponse(
    val guidanceSummary: String,
    val verses: List<SemanticVerseSuggestion>
)

data class HifzQuizQuestion(
    val questionType: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class HifzQuizResponse(
    val surahName: String,
    val questions: List<HifzQuizQuestion>
)

class QuranAiRepository {

    companion object {
        private const val TAG = "QuranAiRepo"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand",
            "resource exhausted", "resource_exhausted",
            "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }

    private val semanticSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "guidanceSummary" to Schema.string("ملخص توجيهي قرآني لطيف في سطرين باللغة العربية"),
                "verses" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "surahNumber" to Schema.integer("رقم السورة من 1 إلى 114"),
                            "surahName" to Schema.string("اسم السورة بالعربية بدون كلمة سورة"),
                            "ayahNumber" to Schema.integer("رقم الآية"),
                            "ayahText" to Schema.string("نص الآية القرآنية بالرسم العثماني المشكول بدقة"),
                            "reflection" to Schema.string("ومضة تفسيرية وتدبرية في سطرين تربط الآية بواقع السائل"),
                            "practicalAction" to Schema.string("خطوة عملية تطبيقية واحدة ليوم المستخدم")
                        )
                    ),
                    description = "قائمة من 3 آيات قرآنية دقيقة ومناسبة للسؤال أو الشعور"
                )
            )
        )
    }

    private val quizSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "surahName" to Schema.string("اسم السورة"),
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "questionType" to Schema.string("نوع السؤال مثل: إكمال الآية، الآية التالية، أو المتشابهات"),
                            "prompt" to Schema.string("نص السؤال باللغة العربية مع نص الآية المشكول"),
                            "options" to Schema.array(Schema.string(), description = "أربعة خيارات دقيقة"),
                            "correctIndex" to Schema.integer("فهرس الإجابة الصحيحة من 0 إلى 3"),
                            "explanation" to Schema.string("شرح مختصر يثبت الحفظ ويوضح الفروق أو الربط")
                        )
                    ),
                    description = "ثلاثة أسئلة لاختبار حفظ السورة"
                )
            )
        )
    }

    private fun systemRules() = content {
        text(
            """
            أنت باحث ومعلم متخصص في القرآن الكريم وعلومه باللغة العربية الفصحى الهادئة الموثوقة.
            قواعد صارمة:
            1. التزم بدقة النص القرآني ورواية حفص عن عاصم وعدم تأليف أي آيات.
            2. اعتمد في التفسير على التفسير الميسر وابن كثير والسعدي بدون اختلاق.
            3. اجعل الأسلوب وقوراً ومختصراً ومفيداً للقارئ والحافظ.
            """.trimIndent()
        )
    }

    private val primaryTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = systemRules()
        )
    }

    private val fallbackTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = systemRules()
        )
    }

    private val primarySemanticModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = semanticSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = systemRules()
        )
    }

    private val fallbackSemanticModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = semanticSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = systemRules()
        )
    }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = systemRules()
        )
    }

    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = systemRules()
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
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
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamAyahTadabbur(ayah: Ayah): Flow<AiUiState<String>> = flow {
        emit(AiUiState.Loading)
        val prompt = """
            قدّم بطاقة تدبر مختصرة وموثوقة للآية التالية من سورة ${ayah.surahName} (الآية ${ayah.numberInSurah}):
            ﴿${ayah.textUthmani}﴾

            قسّم الإجابة بعناوين واضحة ومختصرة:
            1. المحور التفسيري والهداية (سطران).
            2. سبب النزول أو السياق (إن صح وثبت، وإلا فبيّن السياق الموضوعي في السورة).
            3. لطيفة لغوية أو جذر كلمة محورية في الآية.
            4. تطبيق عملي لليوم.
        """.trimIndent()

        try {
            val fullText = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(AiUiState.Streaming(buffer.toString()))
                    }
                }
                buffer.toString()
            }
            if (fullText.isNotBlank()) {
                emit(AiUiState.Success(fullText))
            } else {
                emit(AiUiState.Error("لم يتم استلام استجابة من خدمة التدبر."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Tadabbur timed out", e)
            emit(AiUiState.Error("انتهت مهلة الاتصال بخدمة التدبر. يرجى المحاولة مرة أخرى."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tadabbur failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "تعذر تحميل التدبر الذكي."))
        }
    }

    fun findVersesByMoodOrQuery(query: String): Flow<AiUiState<SemanticVerseResponse>> = flow {
        emit(AiUiState.Loading)
        val prompt = """
            يبحث المستخدم في القرآن الكريم عن: "$query"
            اختر أدق 3 آيات قرآنية تعالج هذا المعنى أو الشعور، مع ذكر رقم السورة واسمها ورقم الآية بدقة ونصها المشكول، وومضة تفسيرية وتطبيق عملي.
        """.trimIndent()

        try {
            val jsonString = runWithFallback(primarySemanticModel, fallbackSemanticModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                emit(AiUiState.Error("لم يتم استلام نتائج للبحث الدلالي."))
                return@flow
            }
            val root = JSONObject(jsonString)
            val summary = root.optString("guidanceSummary", "")
            val arr = root.optJSONArray("verses")
            val verses = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            SemanticVerseSuggestion(
                                surahNumber = o.optInt("surahNumber", 1).coerceIn(1, 114),
                                surahName = o.optString("surahName", "الفاتحة"),
                                ayahNumber = o.optInt("ayahNumber", 1).coerceAtLeast(1),
                                ayahText = o.optString("ayahText", ""),
                                reflection = o.optString("reflection", ""),
                                practicalAction = o.optString("practicalAction", "")
                            )
                        )
                    }
                }
            }
            emit(AiUiState.Success(SemanticVerseResponse(summary, verses)))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Semantic search timed out", e)
            emit(AiUiState.Error("انتهت مهلة البحث الدلالي. يرجى المحاولة مجدداً."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Semantic search failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "تعذر تنفيذ البحث الدلالي."))
        }
    }

    fun generateHifzQuiz(surahName: String, surahNumber: Int): Flow<AiUiState<HifzQuizResponse>> = flow {
        emit(AiUiState.Loading)
        val prompt = """
            أنشئ اختبار حفظ تفاعلي من 3 أسئلة دقيقة في سورة $surahName (رقم السورة $surahNumber).
            نوّع بين: إكمال الآية، تحديد الآية التالية، أو تمييز موضع متشابه، مع 4 خيارات لكل سؤال وشرح مختصر للتثبيت.
        """.trimIndent()

        try {
            val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                emit(AiUiState.Error("لم يتم استلام أسئلة الاختبار."))
                return@flow
            }
            val root = JSONObject(jsonString)
            val arr = root.optJSONArray("questions")
            val questions = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val optsArr = o.optJSONArray("options")
                        val options = buildList {
                            if (optsArr != null) {
                                for (j in 0 until optsArr.length()) {
                                    add(optsArr.getString(j))
                                }
                            }
                        }
                        if (options.isNotEmpty()) {
                            add(
                                HifzQuizQuestion(
                                    questionType = o.optString("questionType", "اختبار حفظ"),
                                    prompt = o.optString("prompt", ""),
                                    options = options,
                                    correctIndex = o.optInt("correctIndex", 0).coerceIn(0, options.lastIndex),
                                    explanation = o.optString("explanation", "")
                                )
                            )
                        }
                    }
                }
            }
            emit(AiUiState.Success(HifzQuizResponse(root.optString("surahName", surahName), questions)))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Hifz quiz timed out", e)
            emit(AiUiState.Error("انتهت مهلة إنشاء الاختبار. حاول مرة أخرى."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Hifz quiz failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "تعذر إنشاء اختبار الحفظ."))
        }
    }
}
