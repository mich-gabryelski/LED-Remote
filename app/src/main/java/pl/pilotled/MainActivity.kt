package pl.pilotled

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.widget.*

// Typowy pilot 24-przyciskowy do taśm RGB (protokół NEC)
private class Key(val label: String, val code: Int, val color: String = "#33363D")

private const val GREY = "#8E9196"

private val keys = listOf(
    Key("☀▲", 0xF700FF, "#E4E5E8"), Key("☀▼", 0xF7807F, "#E4E5E8"), Key("OFF", 0xF740BF, "#111111"), Key("ON", 0xF7C03F, "#E0202A"),
    Key("R", 0xF720DF, "#E5262B"), Key("G", 0xF7A05F, "#169B48"), Key("B", 0xF7609F, "#1F4FB5"), Key("W", 0xF7E01F, "#FFFFFF"),
    Key("", 0xF710EF, "#F0562B"), Key("", 0xF7906F, "#4DB848"), Key("", 0xF750AF, "#2E6FC4"), Key("FLASH", 0xF7D02F, GREY),
    Key("", 0xF730CF, "#F5821F"), Key("", 0xF7B04F, "#16A5B8"), Key("", 0xF7708F, "#5B3A8E"), Key("STROBE", 0xF7F00F, GREY),
    Key("", 0xF708F7, "#FBA919"), Key("", 0xF78877, "#0E8C99"), Key("", 0xF748B7, "#8C3B8F"), Key("FADE", 0xF7C837, GREY),
    Key("", 0xF728D7, "#FFE512"), Key("", 0xF7A857, "#11707C"), Key("", 0xF76897, "#D6418C"), Key("SMOOTH", 0xF7E817, GREY)
)

class MainActivity : Activity() {
    private var ir: ConsumerIrManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ir = getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        val m = resources.displayMetrics
        val d = m.density
        // Bok jednej komórki siatki 4 x 6, tak żeby cały pilot zmieścił się na ekranie
        val cell = minOf(m.widthPixels * 0.84f / 4, m.heightPixels * 0.78f / 6).toInt()
        val pad = (cell * 0.14f).toInt()

        val face = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded("#F7F7F5", cell * 0.28f)
            setPadding(pad, pad * 2, pad, pad * 2)
        }
        keys.chunked(4).forEach { rowKeys ->
            val row = LinearLayout(this)
            rowKeys.forEach { key ->
                val size = (cell * 0.76f).toInt()
                val margin = (cell - size) / 2
                row.addView(button(key, d), LinearLayout.LayoutParams(size, size).apply { setMargins(margin, margin, margin, margin) })
            }
            face.addView(row)
        }
        val body = FrameLayout(this).apply {
            background = rounded("#1B1B1D", cell * 0.4f)
            setPadding(pad, pad, pad, pad)
            addView(face)
        }
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(body, FrameLayout.LayoutParams(-2, -2, android.view.Gravity.CENTER))
        })

        if (ir?.hasIrEmitter() != true) toast("Ten telefon nie ma nadajnika podczerwieni")
    }

    private fun rounded(color: String, radius: Float) = GradientDrawable().apply {
        setColor(Color.parseColor(color))
        cornerRadius = radius
    }

    private fun button(key: Key, d: Float) = Button(this).apply {
        text = key.label
        isAllCaps = false
        textSize = if (key.label.length > 3) 10f else 14f
        setPadding(0, 0, 0, 0)
        minWidth = 0
        minimumWidth = 0
        minHeight = 0
        minimumHeight = 0
        stateListAnimator = null
        setTextColor(if (key.color == "#FFFFFF" || key.color == "#E4E5E8") Color.BLACK else Color.WHITE)
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor(key.color))
            setStroke((1 * d).toInt(), Color.parseColor("#B0B2B6"))
        }
        setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            send(key.code)
        }
        // Jaśniej i ciemniej: przytrzymanie powtarza sygnał aż do puszczenia przycisku
        if (key.code == 0xF700FF || key.code == 0xF7807F) {
            val repeat = object : Runnable {
                override fun run() {
                    if (!isPressed) return
                    send(key.code)
                    postDelayed(this, 200)
                }
            }
            setOnLongClickListener {
                removeCallbacks(repeat)
                repeat.run()
                true
            }
        }
    }

    private fun send(code: Int) {
        val emitter = ir
        if (emitter == null || !emitter.hasIrEmitter()) return toast("Brak nadajnika IR w telefonie")
        val pattern = mutableListOf(9000, 4500)
        for (bit in 31 downTo 0) {
            pattern.add(560)
            pattern.add(if ((code ushr bit) and 1 == 1) 1690 else 560)
        }
        pattern.add(560)
        try {
            emitter.transmit(38000, pattern.toIntArray())
        } catch (e: Exception) {
            toast("Nie udało się wysłać sygnału")
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
