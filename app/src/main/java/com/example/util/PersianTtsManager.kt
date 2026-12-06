package com.example.util

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsPlaybackStatus(val labelFa: String) {
    IDLE("آماده پخش صوتی"),
    INITIALIZING("در حال آماده‌سازی راوی صوتی..."),
    PLAYING("در حال خواندن متن"),
    PAUSED("مکث شده"),
    UNSUPPORTED("موتور صدای فارسی روی این دستگاه نصب یا فعال نیست."),
    ERROR("خطا در پخش صوتی متن"),
}

data class TtsUiState(
    val status: TtsPlaybackStatus = TtsPlaybackStatus.IDLE,
    val activeFactId: String? = null,
    val currentChunkIndex: Int = 0,
    val totalChunks: Int = 0,
    val speechRate: Float = 1.0f,
    val statusMessage: String? = null,
)

class PersianTtsManager(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isPersianSupported = false
    private var pendingChunks: List<String> = emptyList()
    private var pendingFactId: String? = null
    private var currentIndex: Int = 0
    private var speechRate: Float = 1.0f

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    fun setSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.6f, 1.8f)
        tts?.setSpeechRate(speechRate)
        _state.value = _state.value.copy(speechRate = speechRate)
    }

    fun start(factId: String, paragraphs: List<String>, rate: Float) {
        val cleaned = paragraphs.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isEmpty()) return

        speechRate = rate.coerceIn(0.6f, 1.8f)
        pendingFactId = factId
        pendingChunks = cleaned
        currentIndex = 0

        if (tts == null) {
            _state.value = TtsUiState(
                status = TtsPlaybackStatus.INITIALIZING,
                activeFactId = factId,
                currentChunkIndex = 0,
                totalChunks = cleaned.size,
                speechRate = speechRate,
                statusMessage = TtsPlaybackStatus.INITIALIZING.labelFa,
            )
            initTtsEngine(autoSpeakOnReady = true)
            return
        }

        if (!isInitialized) {
            _state.value = _state.value.copy(
                status = TtsPlaybackStatus.INITIALIZING,
                activeFactId = factId,
                totalChunks = cleaned.size,
                speechRate = speechRate,
            )
            return
        }

        if (!isPersianSupported) {
            _state.value = TtsUiState(
                status = TtsPlaybackStatus.UNSUPPORTED,
                activeFactId = factId,
                totalChunks = cleaned.size,
                speechRate = speechRate,
                statusMessage = "پشتیبانی صدای فارسی (fa-IR) در موتور گفتار این دستگاه فعال نیست؛ می‌توانید از تنظیمات دستگاه بسته زبان فارسی را اضافه کنید.",
            )
            return
        }

        speakCurrentChunk()
    }

    fun pause() {
        if (_state.value.status == TtsPlaybackStatus.PLAYING) {
            tts?.stop()
            _state.value = _state.value.copy(
                status = TtsPlaybackStatus.PAUSED,
                statusMessage = "پخش موقتاً متوقف شد (بخش ${PersianTextNormalizer.toPersianDigits(currentIndex + 1)} از ${PersianTextNormalizer.toPersianDigits(pendingChunks.size)})",
            )
        }
    }

    fun resume() {
        if (_state.value.status == TtsPlaybackStatus.PAUSED && pendingChunks.isNotEmpty()) {
            speakCurrentChunk()
        }
    }

    fun stop() {
        tts?.stop()
        pendingChunks = emptyList()
        currentIndex = 0
        _state.value = TtsUiState(
            status = TtsPlaybackStatus.IDLE,
            activeFactId = null,
            currentChunkIndex = 0,
            totalChunks = 0,
            speechRate = speechRate,
            statusMessage = null,
        )
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isInitialized = false
        isPersianSupported = false
    }

    private fun initTtsEngine(autoSpeakOnReady: Boolean) {
        try {
            tts = TextToSpeech(context.applicationContext) { initStatus ->
                if (initStatus != TextToSpeech.SUCCESS) {
                    isInitialized = true
                    isPersianSupported = false
                    _state.value = _state.value.copy(
                        status = TtsPlaybackStatus.UNSUPPORTED,
                        statusMessage = "امکان راه‌اندازی موتور گفتار آفلاین در این دستگاه وجود ندارد.",
                    )
                    return@TextToSpeech
                }

                val engine = tts ?: return@TextToSpeech
                val persianLocale = Locale.forLanguageTag("fa-IR")
                val fallbackLocale = Locale.forLanguageTag("fa")
                val res = when {
                    isLangAvailable(engine.setLanguage(persianLocale)) -> {
                        true
                    }
                    isLangAvailable(engine.setLanguage(fallbackLocale)) -> {
                        true
                    }
                    else -> false
                }

                isInitialized = true
                isPersianSupported = res
                engine.setSpeechRate(speechRate)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}

                    override fun onDone(utteranceId: String?) {
                        if (_state.value.status != TtsPlaybackStatus.PLAYING) return
                        val nextIdx = currentIndex + 1
                        if (nextIdx < pendingChunks.size) {
                            currentIndex = nextIdx
                            speakCurrentChunk()
                        } else {
                            _state.value = TtsUiState(
                                status = TtsPlaybackStatus.IDLE,
                                activeFactId = null,
                                currentChunkIndex = 0,
                                totalChunks = 0,
                                speechRate = speechRate,
                                statusMessage = "خواندن مقاله به پایان رسید.",
                            )
                        }
                    }

                    @Deprecated("Deprecated in API 21")
                    override fun onError(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            status = TtsPlaybackStatus.ERROR,
                            statusMessage = TtsPlaybackStatus.ERROR.labelFa,
                        )
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _state.value = _state.value.copy(
                            status = TtsPlaybackStatus.ERROR,
                            statusMessage = "خطا در خواندن متن (کد $errorCode)",
                        )
                    }
                })

                if (autoSpeakOnReady && pendingChunks.isNotEmpty()) {
                    if (isPersianSupported) {
                        speakCurrentChunk()
                    } else {
                        _state.value = _state.value.copy(
                            status = TtsPlaybackStatus.UNSUPPORTED,
                            statusMessage = "بسته صدای فارسی در موتور گفتار دستگاه یافت نشد. سایر امکانات برنامه بدون محدودیت کار می‌کنند.",
                        )
                    }
                }
            }
        } catch (_: Exception) {
            isInitialized = true
            isPersianSupported = false
            _state.value = _state.value.copy(
                status = TtsPlaybackStatus.UNSUPPORTED,
                statusMessage = "موتور گفتار صوتی روی این دستگاه در دسترس نیست.",
            )
        }
    }

    private fun isLangAvailable(code: Int): Boolean {
        return code != TextToSpeech.LANG_MISSING_DATA && code != TextToSpeech.LANG_NOT_SUPPORTED
    }

    private fun speakCurrentChunk() {
        val engine = tts ?: return
        val chunk = pendingChunks.getOrNull(currentIndex) ?: return
        engine.setSpeechRate(speechRate)
        val params = Bundle()
        val utteranceId = "factland_${pendingFactId}_$currentIndex"
        _state.value = TtsUiState(
            status = TtsPlaybackStatus.PLAYING,
            activeFactId = pendingFactId,
            currentChunkIndex = currentIndex,
            totalChunks = pendingChunks.size,
            speechRate = speechRate,
            statusMessage = "بخش ${PersianTextNormalizer.toPersianDigits(currentIndex + 1)} از ${PersianTextNormalizer.toPersianDigits(pendingChunks.size)}",
        )
        engine.speak(chunk, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }
}
