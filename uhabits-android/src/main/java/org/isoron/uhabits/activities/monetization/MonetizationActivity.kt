package org.isoron.uhabits.activities.monetization

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Iran-first VIP information screen. Checkout is never simulated locally. */
class MonetizationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "رویش VIP"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        render()
    }
    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun render() {
        val dark = (resources.configuration.uiMode and 0x30) == 0x20
        val bg = if (dark) Color.rgb(19, 25, 22) else Color.rgb(247, 245, 237)
        val surface = if (dark) Color.rgb(37, 46, 41) else Color.WHITE
        val primary = if (dark) Color.rgb(245, 247, 243) else Color.rgb(35, 43, 38)
        val secondary = if (dark) Color.rgb(197, 207, 199) else Color.rgb(99, 107, 101)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(18), dp(18), dp(18), dp(28))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { addView(content) }
        content.addView(label("رویش VIP", 28, true, primary))
        content.addView(label("ابزارهای حرفه‌ای برای ادامه مسیر رشدت", 14, false, secondary))
        content.addView(space(16))
        val hero = card(surface).apply { background = rounded(Color.rgb(38, 91, 65), 22) }
        hero.addView(label("🌱 تجربه کامل‌تر رویش", 21, true, Color.WHITE))
        hero.addView(label("نسخه رایگان برای عادت‌سازی روزانه همیشه در دسترس می‌ماند. VIP امکانات پیشرفته را اضافه می‌کند، نه اینکه مسیر اصلی را قفل کند.", 14, false, Color.WHITE))
        content.addView(hero)
        content.addView(space(14))
        val free = card(surface)
        free.addView(label("رایگان", 19, true, primary))
        free.addView(label("• ثبت و پیگیری عادت‌ها\n• مرکز رشد و آمار پایه\n• مربی پایه و گفت‌وگوی آفلاین\n• یادآورها و ابزارهای اصلی", 14, false, secondary))
        content.addView(free)
        content.addView(space(12))
        val vip = card(surface)
        vip.addView(label("VIP", 20, true, Color.rgb(38, 130, 86)))
        vip.addView(label("• حذف کامل تبلیغات\n• گزارش‌های پیشرفته هفتگی و ماهانه\n• تحلیل روند و الگوهای عادت‌ها\n• برنامه‌های رشد و هدف‌گذاری پیشرفته\n• شخصی‌سازی و تم‌های بیشتر\n• قابلیت‌های ابری پس از راه‌اندازی زیرساخت", 14, false, secondary))
        vip.addView(space(8))
        vip.addView(label("پلن‌های قابل ارائه", 16, true, primary))
        vip.addView(label("ماهانه  |  سه‌ماهه  |  سالانه", 15, true, primary))
        vip.addView(label("قیمت از فروشگاه فعال دریافت می‌شود؛ قیمت ساختگی داخل برنامه نمایش داده نمی‌شود.", 12, false, secondary))
        content.addView(vip)
        content.addView(space(14))
        val setup = card(surface)
        setup.addView(label("اتصال پرداخت در مرحله راه‌اندازی فروشگاه", 16, true, primary))
        setup.addView(label("خرید واقعی پس از ثبت محصولات رویش در پنل کافه‌بازار و مایکت و افزودن کلید عمومی هر فروشگاه فعال می‌شود. هیچ دکمه یا تنظیم محلی، VIP جعلی ایجاد نمی‌کند.", 13, false, secondary))
        content.addView(setup)
        content.addView(Button(this).apply {
            text = "خرید VIP پس از اتصال فروشگاه فعال می‌شود"
            isEnabled = false
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(14) })
        content.addView(Button(this).apply {
            text = "بازیابی خرید پس از اتصال فروشگاه فعال می‌شود"
            isEnabled = false
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        content.addView(space(16))
        content.addView(label("تبلیغات رویش", 18, true, primary))
        content.addView(label("تبلیغ ویدیویی جایزه‌ای فقط با انتخاب خود کاربر نمایش داده خواهد شد. تبلیغ تمام‌صفحه هنگام ثبت عادت، یادداشت، تمرکز یا گفت‌وگو با مربی نمایش داده نمی‌شود. جایزه نیز فقط پس از تأیید موفق SDK تبلیغات ثبت می‌شود.", 13, false, secondary))
        setContentView(scroll)
    }
    private fun card(color: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = rounded(color, 18)
        elevation = dp(2).toFloat()
    }
    private fun label(value: String, size: Int, bold: Boolean, color: Int) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        gravity = android.view.Gravity.RIGHT
        textDirection = View.TEXT_DIRECTION_RTL
        setPadding(0, dp(3), 0, dp(3))
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
