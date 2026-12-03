
package com.ashraf.downloader

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private lateinit var urlInput: EditText
    private lateinit var status: TextView
    private lateinit var quality: RadioGroup
    private lateinit var mode: RadioGroup
    private lateinit var downloadButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 20, 24, 24)
            setBackgroundColor(Color.rgb(15, 23, 42))
        }

        fun label(value: String, size: Float): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(0, 12, 0, 12)
            }
        }

        val splash = ImageView(this).apply {
            setImageResource(R.drawable.ashraf_splash)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }

        val imageHeight =
            (220 * resources.displayMetrics.density).toInt()

        layout.addView(
            splash,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                imageHeight
            )
        )

        layout.addView(label("ASHRAF DOWNLOADER", 25f))
        layout.addView(label("تنزيل الفيديوهات والموسيقى", 17f))

        urlInput = EditText(this).apply {
            hint = "الصق رابط الفيديو هنا"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            textSize = 16f
            setSingleLine(true)
        }

        layout.addView(
            urlInput,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        layout.addView(label("اختر جودة الفيديو", 18f))

        quality = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        listOf("1080p", "720p", "480p", "360p")
            .forEachIndexed { index, item ->
                quality.addView(
                    RadioButton(this).apply {
                        text = item
                        id = index + 1
                        setTextColor(Color.WHITE)
                        textSize = 16f
                    }
                )
            }

        quality.check(2)
        layout.addView(quality)

        layout.addView(label("نوع التنزيل", 18f))

        mode = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            gravity = Gravity.CENTER
        }

        mode.addView(
            RadioButton(this).apply {
                text = "فيديو MP4"
                id = 10
                setTextColor(Color.WHITE)
            }
        )

        mode.addView(
            RadioButton(this).apply {
                text = "صوت MP3"
                id = 11
                setTextColor(Color.WHITE)
            }
        )

        mode.check(10)
        layout.addView(mode)

        downloadButton = Button(this).apply {
            text = "تنزيل الآن"
            textSize = 17f
        }

        layout.addView(
            downloadButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        val permissionsButton = Button(this).apply {
            text = "أذونات الملفات"
            textSize = 16f
        }

        layout.addView(
            permissionsButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        permissionsButton.setOnClickListener {
            val settingsIntent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")
            )
            startActivity(settingsIntent)
        }

        status = label("جاهز لاستقبال الرابط", 15f)
        layout.addView(status)

        setContentView(
            ScrollView(this).apply {
                addView(layout)
            }
        )

        downloadButton.setOnClickListener {
            val link = urlInput.text.toString().trim()

            if (!isValidLink(link)) {
                status.text = "يرجى إدخال رابط صحيح"
                return@setOnClickListener
            }

            downloadButton.isEnabled = false
            status.text = "جارٍ تجهيز التنزيل..."

            startDownload(link)
        }

        receiveSharedLink(intent)
    }

    private fun isValidLink(link: String): Boolean {
        return try {
            val uri = Uri.parse(link)
            (uri.scheme == "https" || uri.scheme == "http") &&
                !uri.host.isNullOrBlank()
        } catch (e: Exception) {
            false
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receiveSharedLink(intent)
    }

    private fun receiveSharedLink(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND) {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)

            if (!shared.isNullOrBlank()) {
                val link = Regex("https?://\\S+")
                    .find(shared)?.value
                    ?.trimEnd('.', ',', ')', ']', ' ')

                if (link != null && isValidLink(link)) {
                    urlInput.setText(link)
                    status.text = "تم استقبال الرابط بنجاح"
                }
            }
        }
    }

    private fun startDownload(link: String) {
        val selected = quality.checkedRadioButtonId

        val heights = mapOf(
            1 to "1080",
            2 to "720",
            3 to "480",
            4 to "360"
        )

        val audio = mode.checkedRadioButtonId == 11

        thread {
            var connection: HttpURLConnection? = null

            try {
                val endpoint =
                    BuildConfig.COBALT_API_BASE.trimEnd('/') + "/"

                connection =
                    URL(endpoint).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 30000
                connection.readTimeout = 60000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                val body = JSONObject().apply {
                    put("url", link)
                    put("videoQuality", heights[selected] ?: "720")
                    put("downloadMode", if (audio) "audio" else "auto")
                    put("audioFormat", "mp3")
                    put("audioBitrate", "128")
                    put("youtubeVideoCodec", "h264")
                    put("filenameStyle", "pretty")
                }

                connection.outputStream.use {
                    it.write(body.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode

                val stream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val response = stream?.bufferedReader()?.use {
                    it.readText()
                } ?: ""

                if (responseCode !in 200..299) {
                    throw Exception("خطأ من الخادم: $responseCode")
                }

                val json = JSONObject(response)
                val state = json.optString("status")

                val fileUrl = when (state) {
                    "tunnel", "redirect" -> {
                        json.optString("url")
                    }

                    "picker" -> {
                        val items = json.optJSONArray("picker")

                        if (items != null && items.length() > 0) {
                            items.getJSONObject(0).optString("url")
                        } else {
                            ""
                        }
                    }

                    else -> ""
                }

                if (fileUrl.isBlank() ||
                    !fileUrl.startsWith("https://") &&
                    !fileUrl.startsWith("http://")) {
                    throw Exception(
                        json.optString(
                            "error",
                            "لم يرجع الخادم رابط تنزيل صالح"
                        )
                    )
                }

                runOnUiThread {
                    try {
                        enqueueDownload(fileUrl, audio)
                        status.text =
                            "بدأ التنزيل. تابع التقدم من إشعارات الهاتف"
                    } catch (e: Exception) {
                        status.text = "تعذر بدء التنزيل: ${e.message}"
                    }

                    downloadButton.isEnabled = true
                }

            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "تعذر التنزيل: ${e.message}"
                    downloadButton.isEnabled = true
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun enqueueDownload(
        fileUrl: String,
        audio: Boolean
    ) {
        val extension = if (audio) "mp3" else "mp4"

        val fileName =
            "ASHRAF_${System.currentTimeMillis()}.$extension"

        val request = DownloadManager.Request(
            Uri.parse(fileUrl)
        )
            .setTitle("ASHRAF DOWNLOADER")
            .setDescription("جارٍ تنزيل الملف")
            .setMimeType(
                if (audio) "audio/mpeg" else "video/mp4"
            )
            .setNotificationVisibility(
                DownloadManager.Request
                    .VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )
            .setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                fileName
            )
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val manager =
            getSystemService(Context.DOWNLOAD_SERVICE)
                as DownloadManager

        manager.enqueue(request)
    }
}
