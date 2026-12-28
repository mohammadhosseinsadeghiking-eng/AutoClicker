package com.example.autoclicker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private lateinit var speed: SeekBar
    private lateinit var speedLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        root.addView(TextView(this).apply {
            text = "Auto Clicker"
            textSize = 25f
        })
        root.addView(TextView(this).apply {
            text = "مختصات نقطه روی صفحه (بر حسب پیکسل)"
            textSize = 16f
            setPadding(0, 24, 0, 8)
        })
        xInput = field("X")
        yInput = field("Y")
        root.addView(xInput)
        root.addView(yInput)

        speedLabel = TextView(this).apply { textSize = 16f; setPadding(0, 20, 0, 4) }
        root.addView(speedLabel)
        speed = SeekBar(this).apply {
            max = 9
            progress = 4
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, user: Boolean) { updateSpeed() }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        root.addView(speed)
        updateSpeed()

        val accessibility = Button(this).apply {
            text = "۱) فعال‌کردن دسترسی لازم"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        root.addView(accessibility)

        root.addView(Button(this).apply {
            text = "شروع کلیک"
            setOnClickListener {
                val x = xInput.text.toString().toFloatOrNull()
                val y = yInput.text.toString().toFloatOrNull()
                if (x == null || y == null || x < 0 || y < 0) {
                    Toast.makeText(this@MainActivity, "مختصات معتبر وارد کن", Toast.LENGTH_SHORT).show()
                } else {
                    val i = Intent("com.example.autoclicker.START")
                    i.setPackage(packageName)
                    i.putExtra("x", x); i.putExtra("y", y)
                    i.putExtra("interval", 100L + speed.progress * 100L)
                    sendBroadcast(i)
                    Toast.makeText(this@MainActivity, "درخواست شروع ارسال شد", Toast.LENGTH_SHORT).show()
                }
            }
        })
        root.addView(Button(this).apply {
            text = "توقف"
            setOnClickListener {
                val i = Intent("com.example.autoclicker.STOP").setPackage(packageName)
                sendBroadcast(i)
            }
        })
        root.addView(TextView(this).apply {
            text = "برای توقف، دوباره به این برنامه برگرد و «توقف» را بزن. مختصات از گوشهٔ بالا-چپ صفحه محاسبه می‌شود."
            textSize = 14f
            setPadding(0, 22, 0, 0)
        })
        setContentView(root)
    }

    private fun field(hintText: String) = EditText(this).apply {
        hint = hintText
        inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        setSingleLine(true)
    }

    private fun updateSpeed() {
        val ms = 100 + speed.progress * 100
        speedLabel.text = "فاصله بین لمس‌ها: ${ms} میلی‌ثانیه"
    }
}
