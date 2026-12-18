package org.isoron.uhabits.activities.coach

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.isoron.platform.time.getToday
import org.isoron.uhabits.HabitsApplication
import java.util.Base64

/** Private, Persian-first coach conversation. The rule-based engine remains the offline fallback. */
class CoachActivity : AppCompatActivity() {
    private val green = Color.rgb(38, 91, 65)
    private val orange = Color.rgb(230, 139, 62)
    private lateinit var messages: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private val prefs by lazy { getSharedPreferences("ro_yesh_coach_chat", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "مربی رشد رویش"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        buildScreen()
        restoreConversation()
        if (messages.childCount == 0) {
            addMessage(false, "سلام! من مربی رشد رویش هستم. درباره عادت‌ها، استمرار و برنامه روزانه‌ات بپرس. گفت‌وگو در همین گوشی ذخیره می‌شود.")
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(14), dp(10), dp(14), dp(12))
            setBackgroundColor(resolveColor(android.R.attr.colorBackground, Color.WHITE))
        }
        val intro = TextView(this).apply {
            text = "راهنمایی فارسی، بر پایه وضعیت واقعی عادت‌هایت"
            textSize = 14f
            setTextColor(resolveColor(android.R.attr.textColorSecondary, Color.DKGRAY))
            setPadding(dp(4), dp(4), dp(4), dp(10))
        }
        root.addView(intro)
        scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }
        messages = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(2), dp(4), dp(2), dp(12))
        }
        scroll.addView(messages)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(0, dp(8), 0, 0)
        }
        input = EditText(this).apply {
            hint = "پیامت را بنویس..."
            textSize = 15f
            minLines = 1
            maxLines = 4
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
            textDirection = View.TEXT_DIRECTION_RTL
            imeOptions = EditorInfo.IME_ACTION_SEND
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = rounded(resolveColor(android.R.attr.colorBackgroundFloating, 0xFFF2F2F2.toInt()), 18, true)
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_SEND) { sendMessage(); true } else false
            }
        }
        composer.addView(input, LinearLayout.LayoutParams(0, dp(52), 1f))
        val send = Button(this).apply {
            text = "ارسال"
            setTextColor(Color.WHITE)
            background = rounded(green, 16)
            setOnClickListener { sendMessage() }
        }
        composer.addView(send, LinearLayout.LayoutParams(dp(78), dp(50)).apply { marginStart = dp(8) })
        root.addView(composer)
        setContentView(root)
    }

    private fun sendMessage() {
        val question = input.text.toString().trim()
        if (question.isEmpty()) return
        input.text.clear()
        addMessage(true, question)
        val habits = (applicationContext as HabitsApplication).component.habitList.filter { !it.isArchived }
        val today = getToday()
        val completed = habits.count { it.isCompletedOn(today) }
        val activeDays = (0..6).count { offset ->
            val date = today.plus(-offset)
            habits.any { it.isCompletedOn(date) }
        }
        val answer = OfflineCoachEngine().reply(
            question,
            CoachSnapshot(activeHabits = habits.size, completedToday = completed, activeDaysLast7 = activeDays)
        )
        addMessage(false, answer)
    }

    private fun addMessage(fromUser: Boolean, value: String) {
        val bubble = TextView(this).apply {
            text = value
            textSize = 15f
            setTextColor(if (fromUser) Color.WHITE else resolveColor(android.R.attr.textColorPrimary, Color.BLACK))
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            gravity = Gravity.RIGHT
            textDirection = View.TEXT_DIRECTION_RTL
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = rounded(if (fromUser) green else resolveColor(android.R.attr.colorBackgroundFloating, 0xFFF1F1F1.toInt()), 18)
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (fromUser) Gravity.START else Gravity.END
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(0, dp(4), 0, dp(4))
            addView(bubble, LinearLayout.LayoutParams(-2, -2).apply { width = (resources.displayMetrics.widthPixels * 0.78f).toInt() })
        }
        messages.addView(row)
        saveConversation()
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun saveConversation() {
        val lines = mutableListOf<String>()
        for (i in 0 until messages.childCount) {
            val row = messages.getChildAt(i) as? LinearLayout ?: continue
            val bubble = row.getChildAt(0) as? TextView ?: continue
            val fromUser = row.gravity == Gravity.START
            val encoded = Base64.getEncoder().encodeToString(bubble.text.toString().toByteArray(Charsets.UTF_8))
            lines.add((if (fromUser) "U:" else "A:") + encoded)
        }
        prefs.edit().putString("transcript", lines.joinToString("\n")).apply()
    }

    private fun restoreConversation() {
        val transcript = prefs.getString("transcript", "").orEmpty()
        if (transcript.isBlank()) return
        transcript.lineSequence().forEach { line ->
            if (line.length < 3 || line[1] != ':') return@forEach
            runCatching { String(Base64.getDecoder().decode(line.substring(2)), Charsets.UTF_8) }
                .getOrNull()?.let { addMessage(line[0] == 'U', it) }
        }
    }

    private fun rounded(color: Int, radius: Int, stroke: Boolean = false) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroke) setStroke(dp(1), if (isNight()) 0xFF454545.toInt() else 0xFFE5E1D8.toInt())
    }

    private fun resolveColor(attribute: Int, fallback: Int): Int {
        val value = android.util.TypedValue()
        return if (theme.resolveAttribute(attribute, value, true)) {
            if (value.resourceId != 0) getColor(value.resourceId) else value.data
        } else fallback
    }

    private fun isNight() = (resources.configuration.uiMode and 0x30) == 0x20
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
