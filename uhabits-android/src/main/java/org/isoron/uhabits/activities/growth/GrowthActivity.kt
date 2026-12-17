package org.isoron.uhabits.activities.growth

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.isoron.platform.time.getToday
import org.isoron.platform.time.LocalDate
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R

/** Growth hub. Progress is calculated from existing habit entries only. */
class GrowthActivity : AppCompatActivity() {
    private var focusTimer: CountDownTimer? = null
    private var focusButton: Button? = null
    private val green = Color.rgb(38, 91, 65)
    private val orange = Color.rgb(230, 139, 62)
    private val cream = Color.rgb(247, 245, 237)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getString(R.string.growth_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        render()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
    override fun onDestroy() { focusTimer?.cancel(); super.onDestroy() }

    private fun render() {
        val habits = (applicationContext as HabitsApplication).component.habitList.filter { !it.isArchived }
        val today = getToday()
        val completedToday = habits.count { it.isCompletedOn(today) }
        val total30 = (0 until 30).sumOf { offset ->
            val date = today.plus(-offset)
            habits.count { it.isCompletedOn(date) }
        }
        val xp = total30 * 10
        val level = xp / 100 + 1
        val levelProgress = xp % 100
        val percent = if (habits.isEmpty()) 0 else completedToday * 100 / habits.size

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(24))
            setBackgroundColor(screenBackground())
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val scroll = ScrollView(this).apply { addView(root) }
        root.addView(label("هر روز، یک قدم بهتر", 25, true, primaryText()))
        root.addView(label("مسیر رشدت را با قدم‌های کوچک بساز.", 14, false, mutedText()))
        root.addView(space(16))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            background = rounded(green, 22)
        }
        hero.addView(label(treeEmoji(completedToday, habits.size), 42, true, Color.WHITE))
        hero.addView(label(treeTitle(completedToday, habits.size), 21, true, Color.WHITE))
        hero.addView(label("$completedToday از " + habits.size + " عادت امروز تکمیل شده", 14, false, Color.WHITE))
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            this.progress = percent
            progressTintList = android.content.res.ColorStateList.valueOf(orange)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(0x55777777)
        }
        hero.addView(progress, LinearLayout.LayoutParams(-1, dp(9)).apply { topMargin = dp(14) })
        root.addView(hero)

        root.addView(space(12))
        val vipEntry = Button(this).apply {
            text = "⭐ آشنایی با رویش VIP و امکانات حرفه‌ای"
            setOnClickListener {
                startActivity(android.content.Intent(this@GrowthActivity, org.isoron.uhabits.activities.monetization.MonetizationActivity::class.java))
            }
        }
        root.addView(vipEntry, LinearLayout.LayoutParams(-1, dp(50)))

        root.addView(space(14))
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.addView(statCard("عادت‌های فعال", habits.size.toString()), LinearLayout.LayoutParams(0, -2, 1f))
        stats.addView(spaceHorizontal(9))
        stats.addView(statCard("انجام امروز", completedToday.toString()), LinearLayout.LayoutParams(0, -2, 1f))
        stats.addView(spaceHorizontal(9))
        stats.addView(statCard("امتیاز ۳۰ روز", xp.toString()), LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(stats)

        root.addView(space(14))
        val goalPrefs = getSharedPreferences("ro_yesh_growth", MODE_PRIVATE)
        val maxDailyGoal = habits.size.coerceAtLeast(1)
        val dailyGoal = goalPrefs.getInt("daily_goal_count", minOf(3, maxDailyGoal)).coerceIn(1, maxDailyGoal)
        val goalCard = card()
        goalCard.addView(label("هدف روزانه", 19, true, primaryText()))
        goalCard.addView(label("امروز " + completedToday.coerceAtMost(dailyGoal) + " از " + dailyGoal + " عادت هدف‌گذاری‌شده را انجام داده‌ای.", 13, false, mutedText()))
        val goalProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = dailyGoal
            this.progress = completedToday.coerceAtMost(dailyGoal)
            progressTintList = android.content.res.ColorStateList.valueOf(orange)
        }
        goalCard.addView(goalProgress, LinearLayout.LayoutParams(-1, dp(8)).apply { topMargin = dp(10) })
        val goalButton = Button(this).apply {
            text = "تنظیم هدف روزانه"
            setOnClickListener {
                val picker = NumberPicker(this@GrowthActivity).apply {
                    minValue = 1
                    maxValue = maxDailyGoal
                    value = dailyGoal
                    wrapSelectorWheel = false
                }
                AlertDialog.Builder(this@GrowthActivity)
                    .setTitle("چند عادت را در روز هدف بگیری؟")
                    .setView(picker)
                    .setPositiveButton("ذخیره") { _, _ ->
                        goalPrefs.edit().putInt("daily_goal_count", picker.value).apply()
                        render()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }
        goalCard.addView(goalButton, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        root.addView(goalCard)

        root.addView(space(14))
        val levelCard = card()
        levelCard.addView(label("سطح رشد  " + level, 19, true, primaryText()))
        levelCard.addView(label("هر ثبت موفق ۱۰ امتیاز رشد دارد. امتیاز از سوابق واقعی ۳۰ روز اخیر محاسبه می‌شود.", 13, false, mutedText()))
        val levelBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            this.progress = levelProgress
            progressTintList = android.content.res.ColorStateList.valueOf(green)
        }
        levelCard.addView(levelBar, LinearLayout.LayoutParams(-1, dp(8)).apply { topMargin = dp(10) })
        levelCard.addView(label(levelProgress.toString() + " از ۱۰۰ امتیاز تا سطح بعدی", 12, false, mutedText()))
        root.addView(levelCard)

        root.addView(space(14))
        val coachCard = card()
        coachCard.addView(label("راهنمای رشد امروز", 19, true, primaryText()))
        val coachMessage = when {
            habits.isEmpty() -> "برای شروع، فقط یک عادت کوچک و قابل انجام تعریف کن."
            completedToday == habits.size -> "امروز همه عادت‌هایت را انجام داده‌ای. فردا هم با یک قدم کوچک ادامه بده."
            completedToday == 0 -> "لازم نیست همه‌چیز را یک‌باره جبران کنی. ساده‌ترین عادت را انتخاب و از همان شروع کن."
            else -> "تا اینجا " + completedToday + " عادت را انجام داده‌ای. روی یک مورد باقی‌مانده تمرکز کن."
        }
        coachCard.addView(label(coachMessage, 14, false, mutedText()))
        val openCoach = Button(this).apply {
            text = "گفت‌وگو با مربی هوشمند"
            setOnClickListener {
                startActivity(android.content.Intent(this@GrowthActivity, org.isoron.uhabits.activities.coach.CoachActivity::class.java))
            }
        }
        coachCard.addView(openCoach, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
        root.addView(coachCard)

        root.addView(space(14))
        val challengeCard = card()
        val challengePrefs = getSharedPreferences("ro_yesh_growth", MODE_PRIVATE)
        val savedStartDay = challengePrefs.getInt("challenge_start_day", today.daysSince2000)
        val challengeStart = if (savedStartDay <= today.daysSince2000) LocalDate(savedStartDay) else today
        val challengeDuration = when (challengePrefs.getInt("challenge_duration", 7)) {
            14 -> 14
            30 -> 30
            else -> 7
        }
        val elapsedDays = challengeStart.daysUntil(today).coerceAtLeast(0)
        val daysInChallenge = (elapsedDays + 1).coerceAtMost(challengeDuration)
        val activeDays = (0 until daysInChallenge).count { offset ->
            val date = challengeStart.plus(offset)
            habits.any { it.isCompletedOn(date) }
        }
        challengeCard.addView(label("چالش استمرار " + challengeDuration + " روزه", 19, true, primaryText()))
        challengeCard.addView(label(activeDays.toString() + " روز فعال از " + challengeDuration + " روز؛ روز " + daysInChallenge + " از مسیر", 13, false, mutedText()))
        val challengeProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = challengeDuration
            this.progress = activeDays
            progressTintList = android.content.res.ColorStateList.valueOf(orange)
        }
        challengeCard.addView(challengeProgress, LinearLayout.LayoutParams(-1, dp(8)).apply { topMargin = dp(10) })
        val challengeButton = Button(this).apply {
            text = "انتخاب چالش ۷، ۱۴ یا ۳۰ روزه"
            setOnClickListener {
                AlertDialog.Builder(this@GrowthActivity)
                    .setTitle("مدت چالش جدید")
                    .setItems(arrayOf("۷ روز", "۱۴ روز", "۳۰ روز")) { _, which ->
                        val duration = listOf(7, 14, 30)[which]
                        challengePrefs.edit()
                            .putInt("challenge_duration", duration)
                            .putInt("challenge_start_day", today.daysSince2000)
                            .apply()
                        render()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }
        challengeCard.addView(challengeButton, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        root.addView(challengeCard)

        root.addView(space(14))
        val journalCard = card()
        journalCard.addView(label("یادداشت روزانه", 19, true, primaryText()))
        val journalPrefs = getSharedPreferences("ro_yesh_growth", MODE_PRIVATE)
        val journalKey = "journal_" + today.unixTime
        val journalPreview = label(journalPrefs.getString(journalKey, "امروز چه چیزی خوب پیش رفت؟") ?: "", 13, false, mutedText())
        journalCard.addView(journalPreview)
        val journalButton = Button(this).apply {
            text = "ثبت یا ویرایش یادداشت"
            setOnClickListener {
                val input = android.widget.EditText(this@GrowthActivity).apply {
                    setText(journalPrefs.getString(journalKey, ""))
                    hint = "چند خط درباره امروز..."
                    setTextColor(primaryText())
                    setHintTextColor(mutedText())
                    minLines = 3
                    gravity = Gravity.TOP or Gravity.RIGHT
                }
                AlertDialog.Builder(this@GrowthActivity)
                    .setTitle("یادداشت امروز")
                    .setView(input)
                    .setPositiveButton("ذخیره") { _, _ ->
                        val note = input.text.toString().trim()
                        journalPrefs.edit().putString(journalKey, note).apply()
                        journalPreview.text = if (note.isBlank()) "هنوز یادداشتی ثبت نکرده‌ای." else note
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }
        journalCard.addView(journalButton, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        root.addView(journalCard)

        root.addView(space(14))
        val focusCard = card()
        focusCard.addView(label("⏱ تمرکز و کار عمیق", 19, true, primaryText()))
        focusCard.addView(label("یک بازه را فقط به یک کار اختصاص بده. زمان‌سنج هنگام بازبودن این صفحه فعال می‌ماند.", 13, false, mutedText()))
        focusButton = Button(this).apply {
            text = "شروع تمرکز"
            setTextColor(Color.WHITE)
            background = rounded(green, 14)
            setOnClickListener { chooseFocusDuration() }
        }
        focusCard.addView(focusButton, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(12) })
        root.addView(focusCard)

        root.addView(space(14))
        val weekCard = card()
        weekCard.addView(label("روند هفت روز اخیر", 19, true, primaryText()))
        for (offset in 6 downTo 0) {
            val date = today.plus(-offset)
            val count = habits.count { it.isCompletedOn(date) }
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutDirection = View.LAYOUT_DIRECTION_RTL
                setPadding(0, dp(7), 0, dp(7))
            }
            row.addView(label(if (offset == 0) "امروز" else "روز " + (7 - offset), 13, true, mutedText()), LinearLayout.LayoutParams(dp(54), -2))
            val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = habits.size.coerceAtLeast(1)
                this.progress = count
                progressTintList = android.content.res.ColorStateList.valueOf(if (offset == 0) orange else green)
                progressBackgroundTintList = android.content.res.ColorStateList.valueOf(0x22777777)
            }
            row.addView(bar, LinearLayout.LayoutParams(0, dp(7), 1f))
            row.addView(label(count.toString(), 13, true, primaryText()).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(dp(34), -2))
            weekCard.addView(row)
        }
        root.addView(weekCard)
        root.addView(space(14))
        root.addView(label("یادآوری: یک روز ضعیف، مسیر رشدت را باطل نمی‌کند. فردا فقط یک قدم کوچک بردار.", 13, false, mutedText()))
        setContentView(scroll)
    }

    private fun chooseFocusDuration() {
        if (focusTimer != null) {
            focusTimer?.cancel()
            focusTimer = null
            focusButton?.text = "شروع تمرکز"
            focusButton?.setOnClickListener { chooseFocusDuration() }
            return
        }
        AlertDialog.Builder(this).setTitle("مدت تمرکز")
            .setItems(arrayOf("۱۵ دقیقه", "۲۵ دقیقه", "۴۵ دقیقه", "۶۰ دقیقه")) { _, which ->
                runFocus(listOf(15, 25, 45, 60)[which])
            }.setNegativeButton(android.R.string.cancel, null).show()
    }

    private fun runFocus(minutes: Int) {
        focusButton?.setOnClickListener {
            focusTimer?.cancel()
            focusTimer = null
            focusButton?.text = "شروع تمرکز"
            focusButton?.setOnClickListener { chooseFocusDuration() }
        }
        focusTimer = object : CountDownTimer(minutes * 60_000L, 1000L) {
            override fun onTick(left: Long) {
                val seconds = left / 1000
                focusButton?.text = String.format(java.util.Locale.US, "%02d:%02d  ·  توقف", seconds / 60, seconds % 60)
            }
            override fun onFinish() {
                focusTimer = null
                focusButton?.text = "شروع تمرکز"
                focusButton?.setOnClickListener { chooseFocusDuration() }
                AlertDialog.Builder(this@GrowthActivity)
                    .setTitle("آفرین! زمان تمرکز تمام شد 🌱")
                    .setMessage("یک استراحت کوتاه داشته باش و بعد، در صورت تمایل یک دور دیگر شروع کن.")
                    .setPositiveButton(android.R.string.ok, null).show()
            }
        }.start()
    }

    private fun treeEmoji(done: Int, total: Int) = when {
        total == 0 -> "🌱"
        done == 0 -> "🌰"
        done * 4 < total -> "🌱"
        done * 2 < total -> "🌿"
        done < total -> "🪴"
        else -> "🌳"
    }
    private fun treeTitle(done: Int, total: Int) = when {
        total == 0 -> "اولین عادتت را بکار"
        done == 0 -> "شروع رشد، با اولین قدم"
        done == total -> "امروز باغت شکوفا شده!"
        else -> "رشدت ادامه دارد"
    }
    private fun statCard(title: String, value: String) = card().apply {
        gravity = Gravity.CENTER
        addView(label(value, 23, true, accentText()))
        addView(label(title, 11, false, mutedText()))
    }
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(15), dp(15), dp(15), dp(15))
        background = rounded(cardBackground(), 18, true)
    }
    private fun label(value: String, size: Int, bold: Boolean, color: Int) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        gravity = Gravity.RIGHT
        textDirection = View.TEXT_DIRECTION_RTL
        setPadding(0, dp(3), 0, dp(3))
    }
    private fun rounded(color: Int, radius: Int, stroke: Boolean = false) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroke) setStroke(dp(1), if (isNight()) 0xFF454545.toInt() else 0xFFE5E1D8.toInt())
    }
    // Explicit day/night colors avoid theme attributes resolving to black on dark surfaces.
    private fun screenBackground() = if (isNight()) Color.rgb(19, 25, 22) else cream
    private fun cardBackground() = if (isNight()) Color.rgb(37, 46, 41) else cream
    private fun primaryText() = if (isNight()) Color.rgb(245, 247, 243) else Color.rgb(35, 43, 38)
    private fun mutedText() = if (isNight()) Color.rgb(197, 207, 199) else Color.rgb(99, 107, 101)
    private fun accentText() = if (isNight()) Color.rgb(174, 222, 187) else green
    private fun resolveColor(attribute: Int, fallback: Int): Int {
        val value = TypedValue()
        return if (theme.resolveAttribute(attribute, value, true)) {
            if (value.resourceId != 0) getColor(value.resourceId) else value.data
        } else fallback
    }
    private fun isNight() = (resources.configuration.uiMode and 0x30) == 0x20
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun spaceHorizontal(width: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(width), 1) }
}
