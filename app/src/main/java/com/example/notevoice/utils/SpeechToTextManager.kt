package com.example.notevoice.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener

class SpeechToTextManager(private val context: Context) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var recognitionListener: RecognitionListener? = null

    fun startListening(onResult: (String) -> Unit) {
        // Проверяем доступность распознавания
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onResult("Распознавание речи недоступно")
            return
        }

        // Останавливаем предыдущий экземпляр
        speechRecognizer?.destroy()

        // Создаем новый SpeechRecognizer
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

        // Настраиваем Intent для распознавания речи
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Говорите...")
        }

        // Создаем и устанавливаем слушатель
        recognitionListener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                // Готов к прослушиванию
            }

            override fun onBeginningOfSpeech() {
                // Начало речи
            }

            override fun onRmsChanged(rmsdB: Float) {
                // Изменение громкости
            }

            override fun onBufferReceived(buffer: ByteArray?) {
                // Получение буфера аудио
            }

            override fun onEndOfSpeech() {
                // Конец речи
            }

            override fun onError(error: Int) {
                val errorMsg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Не распознано. Попробуйте еще раз."
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Микрофон занят"
                    SpeechRecognizer.ERROR_NETWORK -> "Ошибка сети"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Таймаут сети"
                    SpeechRecognizer.ERROR_AUDIO -> "Ошибка аудио"
                    SpeechRecognizer.ERROR_SERVER -> "Ошибка сервера"
                    SpeechRecognizer.ERROR_CLIENT -> "Ошибка клиента"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Таймаут речи"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Недостаточно прав"
                    else -> "Ошибка распознавания ($error)"
                }
                onResult(errorMsg)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                if (text.isNotBlank()) {
                    onResult(text)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partialText = matches?.firstOrNull() ?: ""
                if (partialText.isNotBlank()) {
                    onResult(partialText)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {
                // События от распознавателя
            }
        }

        speechRecognizer?.setRecognitionListener(recognitionListener)
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
    }

    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        recognitionListener = null
    }
}