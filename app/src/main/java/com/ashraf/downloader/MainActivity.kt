
package com.ashraf.downloader

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var urlInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 35, 24, 24)
            setBackgroundColor(Color.rgb(15, 23, 42))
        }

        val title = TextView(this).apply {
            text = "ASHRAF DOWNLOADER"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        layout.addView(title)

        val subtitle = TextView(this).apply {
            text = "تنزيل الفيديوهات والموسيقى مجاناً"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        layout.addView(subtitle)

        urlInput = EditText(this).apply {
            hint = "الصق رابط الفيديو هنا"
            textSize = 16f
            setSingleLine(false)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(14, 14, 14, 14)
        }
        layout.addView(urlInput)

        val qualityTitle = TextView(this).apply {
            text = "اختيار جودة الفيديو"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(0, 25, 0, 8)
        }
        layout.addView(qualityTitle)

        val quality = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        val qualities = listOf("1080p عالية", "720p متوسطة", "480p منخفضة", "360p منخفضة جداً")

        qualities.forEachIndexed { index, name ->
            val radio = RadioButton(this).apply {
                text = name
                textSize = 16f
                setTextColor(Color.WHITE)
                id = index + 1
            }
            quality.addView(radio)
        }
        quality.check(1)
        layout.addView(quality)

        val mode = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
        }

        val video = RadioButton(this).apply {
            text = "فيديو MP4"
            setTextColor(Color.WHITE)
            id = 10
        }

        val audio = RadioButton(this).apply {
            text = "موسيقى MP3"
            setTextColor(Color.WHITE)
            id = 11
        }

        mode.addView(video)
        mode.addView(audio)
        mode.check(10)
        layout.addView(mode)

        val download = Button(this).apply {
            text = "تنزيل الآن"
            textSize = 18f
        }
        layout.addView(download)

        status = TextView(this).apply {
            text = "جاهز لاستقبال الرابط"
            textSize = 15f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 0)
        }
        layout.addView(status)

        download.setOnClickListener {
            val url = urlInput.text.toString().trim()

            if (!url.startsWith("http")) {
                status.text = "يرجى إدخال رابط صحيح"
            } else {
                val selectedQuality = quality.checkedRadioButtonId
                val selectedMode = mode.checkedRadioButtonId

                status.text = "تم اختيار الرابط والإعدادات. محرك التنزيل قيد الربط."
            }
        }

        setContentView(ScrollView(this).apply {
            addView(layout)
        })

        if (intent?.action == Intent.ACTION_SEND) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                urlInput.setText(sharedText)
                status.text = "تم استقبال الرابط بنجاح"
            }
        }
    }
}
