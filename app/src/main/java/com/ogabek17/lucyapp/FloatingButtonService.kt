package com.ogabek17.lucyapp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.CalendarContract
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import androidx.core.app.NotificationCompat
import java.util.Calendar
import java.util.Locale
import android.graphics.drawable.GradientDrawable
import android.view.ViewConfiguration
import kotlin.math.abs

class FloatingButtonService : Service(), TextToSpeech.OnInitListener {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingButton: Button
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
        startForegroundServiceNotification()
        setupSpeechRecognizer()
        setupFloatingButton()
    }

override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
        val uzResult = tts?.setLanguage(Locale("uz", "UZ"))
        val hasUz = uzResult != TextToSpeech.LANG_MISSING_DATA &&
            uzResult != TextToSpeech.LANG_NOT_SUPPORTED

        if (!hasUz) {
            val ruResult = tts?.setLanguage(Locale("ru", "RU"))
            if (ruResult == TextToSpeech.LANG_MISSING_DATA ||
                ruResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                tts?.language = Locale.US
            }
        }
        ttsReady = true
    }
}

        
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lucy_utt")
        }
    }

    private fun startForegroundServiceNotification() {
        val channelId = "lucy_overlay_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Lucy Overlay Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Lucy faol")
            .setContentText("Gapirish uchun tugmani bosib turing")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                1,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1, notification)
                }
                
    }

    private fun setupSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
    resetButton()
    speechRecognizer?.destroy()
    speechRecognizer = null
    setupSpeechRecognizer()
            }
            
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                handleCommand(spoken)
                resetButton()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun handleCommand(rawText: String) {
        val text = rawText.lowercase(Locale.ROOT).trim()
        if (text.isEmpty()) return

        if (
    text.contains("kim yozgan") ||
    text.contains("kim yaratgan") ||
    text.contains("ким ёзган") ||
    text.contains("ким яратган")
) {
    speak("Meni Ogʻabek va AI yordamida loyihalashgan.")
    return
        }
        
        // 1. Kalkulyator
        val calcMatch = Regex("""(-?\d+(?:[.,]\d+)?)\s*([+\-*/xX×÷]|qo'sh|ayir|ko'paytir|bo'l)\s*(-?\d+(?:[.,]\d+)?)""")
            .find(text)
        if (calcMatch != null) {
            val a = calcMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            val op = calcMatch.groupValues[2]
            val b = calcMatch.groupValues[3].replace(',', '.').toDoubleOrNull()
            if (a != null && b != null) {
                val res = when (op) {
                    "+", "qo'sh" -> a + b
                    "-", "ayir" -> a - b
                    "*", "x", "X", "×", "ko'paytir" -> a * b
                    "/", "÷", "bo'l" -> if (b != 0.0) a / b else Double.NaN
                    else -> Double.NaN
                }
                speak(if (res.isNaN()) "Nolga bo'lib bo'lmaydi" else "Javob: $res")
                return
            }
        }

        // 2. Music (boshqaruv + qidiruv/ochish)
        val audio = getSystemService(AUDIO_SERVICE) as AudioManager
        when {
            text.contains("to'xtat") || text.contains("pause") -> {
                sendMediaKey(audio, KeyEvent.KEYCODE_MEDIA_PAUSE)
                speak("Musiqa to'xtatildi")
                return
            }
            text.contains("keyingi") || text.contains("next") -> {
                sendMediaKey(audio, KeyEvent.KEYCODE_MEDIA_NEXT)
                speak("Keyingi qo'shiq")
                return
            }
            text.contains("oldingi") || text.contains("previous") -> {
                sendMediaKey(audio, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                speak("Oldingi qo'shiq")
                return
            }
            text.contains("musiqa") || text.contains("qo'shiq") || text.contains("play") -> {
                val query = text.replace("musiqa", "")
                    .replace("qo'shiq", "")
                    .replace("qo'y", "")
                    .replace("och", "")
                    .trim()
                if (query.isNotEmpty()) {
                    val searchIntent = Intent(Intent.ACTION_MAIN).apply {
                        action = "android.intent.action.MEDIA_SEARCH"
                        putExtra("query", query)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { startActivity(searchIntent) }
                    speak("$query ni qidiryapman")
                } else {
                    sendMediaKey(audio, KeyEvent.KEYCODE_MEDIA_PLAY)
                    speak("Musiqa yoqildi")
                }
                return
            }
        }

        // 3. Telegram / WhatsApp / Instagram / SMS xabarlari
        if (text.contains("xabar") || text.contains("sms") || text.contains("telegram") ||
            text.contains("whatsapp") || text.contains("instagram")
        ) {
            val filterPkg = when {
                text.contains("telegram") -> "org.telegram.messenger"
                text.contains("whatsapp") -> "com.whatsapp"
                text.contains("instagram") -> "com.instagram.android"
                else -> null
            }
            val summary = if (filterPkg != null) {
                NotificationBuffer.lastByPackage(filterPkg)
            } else {
                NotificationBuffer.lastSummary()
            }
            speak(if (summary.isBlank()) "Yangi xabar ko'rinmadi" else summary)
            return
        }

        // 4. Telefon qo'ng'iroq
        if (text.contains("qo'ng'iroq") || text.contains("tel qil") || text.contains("telefon")) {
            val digits = text.filter { it.isDigit() || it == '+' }
            if (digits.length >= 5) {
                val callIntent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$digits")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { startActivity(callIntent) }
                speak("$digits raqamiga qo'ng'iroq qilyapman")
            } else {
                speak("Qaysi raqamga qo'ng'iroq qilay?")
            }
            return
        }

        // 5. Kalendar (bugungi rejalar)
        if (text.contains("kalendar") || text.contains("reja") || text.contains("eslatma")) {
            speak(readTodayEvents())
            return
        }

        speak("Eshitdim: $rawText")
    }

    private fun readTodayEvents(): String {
        val calStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis
        val calEnd = calStart + 24L * 60L * 60L * 1000L

        val cursor = runCatching {
            contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                arrayOf(CalendarContract.Events.TITLE),
                "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} < ?",
                arrayOf(calStart.toString(), calEnd.toString()),
                "${CalendarContract.Events.DTSTART} ASC"
            )
        }.getOrNull() ?: return "Kalendarni o'qishga ruxsat yo'q"

        cursor.use {
            val titles = mutableListOf<String>()
            while (it.moveToNext()) {
                it.getString(0)?.takeIf { t -> t.isNotBlank() }?.let { t -> titles.add(t) }
            }
            return if (titles.isEmpty()) "Bugun kalendarda reja yo'q"
            else "Bugungi rejalar: ${titles.joinToString(", ")}"
        }
    }

    private fun sendMediaKey(audio: AudioManager, keyCode: Int) {
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun setupFloatingButton() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        floatingButton = Button(this).apply {
            text = "LUCY"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2196F3"))
        }

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            180,
            180,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 400
        }
                        val touchSlop = ViewConfiguration.get(floatingButton.context).scaledTouchSlop
        val screenWidth = resources.displayMetrics.widthPixels
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isDragging = false

        setLucyCircleColor(Color.parseColor("#0288D1"))

        floatingButton.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isDragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()

                    if (!isDragging && (abs(dx) > touchSlop || abs(dy) > touchSlop)) {
                        isDragging = true
                    }

                    if (isDragging) {
                        params.x = initialX + dx
                        params.y = initialY + dy
                        windowManager.updateViewLayout(floatingButton, params)
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (isDragging) {
                        val centerX = params.x + floatingButton.width / 2
                        params.x = if (centerX < screenWidth / 2) {
                            0
                        } else {
                            (screenWidth - floatingButton.width).coerceAtLeast(0)
                        }
                        windowManager.updateViewLayout(floatingButton, params)
                    } else {
                        view.performClick()
                        startListening()
                    }
                    true
                }

                MotionEvent.ACTION_CANCEL -> {
                    isDragging = false
                    true
                }

                else -> false
            }
        }


        windowManager.addView(floatingButton, params)
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
        }
        speechRecognizer?.startListening(intent)
    }

    private fun resetButton() {
    setLucyCircleColor(Color.parseColor("#0288D1"))
    }
    

    override fun onDestroy() {
        super.onDestroy()
        if (::floatingButton.isInitialized) windowManager.removeView(floatingButton)
        speechRecognizer?.destroy()
        tts?.shutdown()
    }

        override fun onBind(intent: Intent?): IBinder? = null

    private fun setLucyCircleColor(color: Int) {
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
        floatingButton.background = drawable
    }
}
