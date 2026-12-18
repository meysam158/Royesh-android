package org.isoron.uhabits.activities.coach

/**
 * Deterministic, fully offline expert guide for Royesh.
 *
 * Not a language model: it matches the question to a topic (workout scheduling, work sessions,
 * habit psychology, ...) and answers with practical Persian guidance, adapted to the user's real
 * habit status. Works with no internet, no account and no API key.
 */
data class CoachSnapshot(
    val activeHabits: Int,
    val completedToday: Int,
    val activeDaysLast7: Int = 0
)

private enum class Topic { WORKOUT, WORK, FOCUS, PROCRASTINATION, MOTIVATION, RELAPSE, SLEEP, START, STACKING, STATUS, MORNING, EVENING, STRESS }

class OfflineCoachEngine {

    fun reply(message: String, snapshot: CoachSnapshot): String {
        val text = normalize(message)
        if (text.isEmpty()) return "سؤالت را بنویس تا بتوانم راهنمایی‌ات کنم."

        val total = snapshot.activeHabits.coerceAtLeast(0)
        val completed = snapshot.completedToday.coerceIn(0, total)
        val activeDays = snapshot.activeDaysLast7.coerceIn(0, 7)

        return when (detect(text)) {
            Topic.WORKOUT -> workout(text)
            Topic.WORK -> workSessions()
            Topic.FOCUS -> focus()
            Topic.PROCRASTINATION -> procrastination()
            Topic.MOTIVATION -> motivation(activeDays)
            Topic.RELAPSE -> relapse()
            Topic.SLEEP -> sleep()
            Topic.STACKING -> stacking()
            Topic.MORNING -> morning()
            Topic.EVENING -> evening()
            Topic.STRESS -> stress()
            Topic.START -> start(total)
            Topic.STATUS, null -> status(total, completed, activeDays)
        }
    }

    private fun detect(t: String): Topic? {
        fun has(vararg k: String) = k.any { t.contains(it) }
        return when {
            has("تمرین", "ورزش", "باشگاه", "دویدن", "نرمش", "بدنسازی", "عضله") -> Topic.WORKOUT
            has("پومودورو", "جلسه کاری", "جلسه کار", "ساعت کار", "برنامه کار", "کار عمیق", "پروژه") -> Topic.WORK
            has("تمرکز", "حواس", "پرت", "گوشی") -> Topic.FOCUS
            has("تعلل", "عقب انداز", "امروز و فردا", "شروع نمیکنم", "تنبل", "کسل") -> Topic.PROCRASTINATION
            has("انگیزه", "بی حوصله", "دلسرد", "خسته شدم") -> Topic.MOTIVATION
            has("شکست", "ترک شد", "نشد", "زنجیره", "یک روز نکردم", "رها کردم", "جا انداختم") -> Topic.RELAPSE
            has("خواب", "بیدار", "دیر میخوابم") -> Topic.SLEEP
            has("صبح") -> Topic.MORNING
            Regex("(^| )(شب|عصر)( |$)").containsMatchIn(t) || has("قبل از خواب") -> Topic.EVENING
            has("استرس", "اضطراب", "فشار", "آرامش") -> Topic.STRESS
            has("زنجیره عادت", "ترکیب", "بعد از", "قلاب") -> Topic.STACKING
            has("وضعیت", "پیشرفت") -> Topic.STATUS
            has("برنامه", "از کجا شروع", "شروع", "عادت جدید", "چطور") -> Topic.START
            has("امروز", "چند") -> Topic.STATUS
            else -> null
        }
    }

    private fun workout(t: String): String {
        val days = when {
            t.contains("مبتدی") || t.contains("تازه") -> 3
            t.contains("هر روز") -> 5
            else -> 3
        }
        return "برنامه پیشنهادی تمرین (قابل‌تنظیم):\n" +
            "• $days جلسه در هفته با یک روز استراحت میان جلسه‌ها؛ مثلاً شنبه، دوشنبه، چهارشنبه.\n" +
            "• هر جلسه ۲۰ تا ۴۰ دقیقه: ۵ دقیقه گرم‌کردن، بدنهٔ اصلی، ۵ دقیقه کشش.\n" +
            "• هفتهٔ اول فقط حضور را هدف بگیر، نه شدت. بعد از دو هفته، هر بار کمی (حدود ۵ تا ۱۰ درصد) به حجم اضافه کن.\n" +
            "• تمرین را در همان ساعت ثابت بگذار و لباس ورزشی را شب قبل آماده کن.\n" +
            "• اگر بیماری، درد یا سابقهٔ پزشکی داری، پیش از شروع با پزشک مشورت کن.\n" +
            "همین الان یک عادت «تمرین» با یادآور بساز تا ثبت‌کردنش راحت شود."
    }

    private fun workSessions(): String =
        "برای جلسه‌های کاری:\n" +
            "• ۲۵ دقیقه کار متمرکز + ۵ دقیقه استراحت؛ بعد از چهار دور، ۱۵ تا ۲۰ دقیقه استراحت بلند.\n" +
            "• اول هر جلسه، یک خروجی مشخص بنویس (مثلاً «بخش دوم گزارش تمام شود»).\n" +
            "• سخت‌ترین کار را در ساعت‌های پرانرژی روز بگذار و کارهای سبک را برای بعدازظهر نگه دار.\n" +
            "• در طول جلسه اعلان‌ها را ببند و گوشی را دور از دست بگذار.\n" +
            "• آخر روز ۲ دقیقه بنویس فردا اول از کجا شروع می‌کنی."

    private fun focus(): String =
        "برای تمرکز بهتر:\n" +
            "• محیط را تغییر بده، نه فقط اراده را: گوشی خارج از دید، یک تب باز، یک کار.\n" +
            "• هر وقت حواست پرت شد، موضوع مزاحم را روی یک کاغذ بنویس و برگرد؛ بعداً به آن می‌رسی.\n" +
            "• جلسه‌های کوتاه (۲۰ تا ۲۵ دقیقه) از جلسه‌های طولانی و نیمه‌تمرکز مؤثرترند.\n" +
            "• اگر مدام خسته‌ای، اول خواب و آب و حرکت را بررسی کن."

    private fun procrastination(): String =
        "برای شکستن تعلل:\n" +
            "• قانون دو دقیقه: کار را آن‌قدر کوچک کن که دو دقیقه‌ای شروع شود (فقط فایل را باز کن، فقط لباس را بپوش).\n" +
            "• به‌جای «کی؟»، «کجا و بعد از چه کاری؟» را مشخص کن: «بعد از چای صبح، پشت میز می‌نشینم و ۱۰ دقیقه می‌نویسم».\n" +
            "• شروع‌کردن را جشن بگیر، نه تمام‌کردن را؛ احساس پیشرفت انگیزه می‌آورد.\n" +
            "• کار بزرگ را به سه قدم تقسیم کن و فقط قدم اول را برای امروز بگذار."

    private fun motivation(activeDays: Int): String {
        val extra = if (activeDays >= 4) " در ${activeDays} روز از هفت روز اخیر فعال بوده‌ای؛ این خودش نشانهٔ استمرار توست." else ""
        return "انگیزه آمد و رفتنی است؛ سیستم پایدارتر است.$extra\n" +
            "• هدف را کوچک و قابل‌انجام در روزهای بد تعریف کن (نسخهٔ حداقلی).\n" +
            "• دلیل شخصی‌ات را در یک جمله بنویس و کنار عادت بگذار.\n" +
            "• هر هفته یک بار پیشرفتت را مرور کن؛ دیدن روند، انگیزه می‌سازد."
    }

    private fun relapse(): String =
        "یک روز جاافتادن شکست نیست. قانون «هرگز دو بار پشت‌سرهم» را بگذار: اگر یک روز نشد، فردا حتماً نسخهٔ حداقلی را انجام بده.\n" +
            "• به‌جای سرزنش، بپرس چه چیزی مانع شد (خستگی، زمان، فراموشی) و همان مانع را حل کن.\n" +
            "• هدف را موقتاً سبک‌تر کن تا زنجیره دوباره راه بیفتد؛ بعد کم‌کم برگرد."

    private fun sleep(): String =
        "برای خواب بهتر:\n" +
            "• ساعت خواب و بیداری را ثابت نگه دار، حتی آخر هفته‌ها.\n" +
            "• یک ساعت پیش از خواب نور صفحه و کافئین را کم کن.\n" +
            "• اتاق خنک، تاریک و ساکت؛ یک آیین آرام (دوش، کتاب، نفس عمیق) قبل از خواب بگذار.\n" +
            "اگر مشکل خواب ادامه‌دار است، با پزشک مشورت کن."

    private fun stacking(): String =
        "ترکیب عادت‌ها: عادت جدید را به یک کار ثابت روزانه بچسبان.\n" +
            "فرمول: «بعد از [کار ثابت]، [عادت کوچک] را انجام می‌دهم.»\n" +
            "مثلاً: بعد از مسواک صبح، ۲ دقیقه نرمش؛ بعد از شام، ۵ دقیقه مرور برنامهٔ فردا."

    private fun morning(): String =
        "روتین صبح ساده: ۱) یک لیوان آب ۲) ۲ تا ۵ دقیقه حرکت یا نرمش ۳) نوشتن یک کار اصلی روز.\n" +
            "همین سه قدم کوچک، روز را با حس کنترل شروع می‌کند. بیشتر از این را از هفتهٔ دوم اضافه کن."

    private fun evening(): String =
        "روتین شب: ۱) مرور سه‌دقیقه‌ای عادت‌های امروز ۲) انتخاب کار اصلی فردا ۳) دور کردن گوشی از تخت.\n" +
            "ثبت عادت‌ها پیش از خواب، حس پیشرفت و آرامش می‌دهد."

    private fun stress(): String =
        "برای کاهش استرس: چند نفس آهسته (۴ ثانیه دم، ۶ ثانیه بازدم) به مدت ۲ دقیقه، یک پیاده‌روی کوتاه، و نوشتن نگرانی‌ها روی کاغذ.\n" +
            "اگر استرس یا اضطراب شدید و ادامه‌دار است، حتماً با یک متخصص سلامت روان صحبت کن."

    private fun start(total: Int): String =
        if (total == 0) {
            "هنوز عادتی ثبت نکرده‌ای. یک کار کوچک و مشخص انتخاب کن که در بیشتر روزها واقع‌بینانه باشد؛ مثلاً «۲ دقیقه نرمش بعد از مسواک». همان را اضافه کن و چند روز ادامه بده."
        } else {
            "برای امروز فقط یک قدم انتخاب کن: از میان $total عادت فعال، ساده‌ترین مورد را انجام بده و ثبت کن. بعد سراغ قدم بعدی برو."
        }

    private fun status(total: Int, completed: Int, activeDays: Int): String {
        if (total == 0) return start(0)
        return when {
            completed == total ->
                "امروز هر $total عادت فعال را انجام داده‌ای. حجم کار را بیشتر نکن؛ استمرار آرام و قابل‌تکرار مهم‌تر از فشار است."
            completed == 0 ->
                "امروز هنوز عادتی ثبت نشده است. از کوچک‌ترین عادت شروع کن و اگر انجام کاملش سخت است، نسخهٔ دو‌دقیقه‌ای آن را انجام بده."
            else ->
                "امروز $completed مورد از $total عادت را انجام داده‌ای و در $activeDays روز از هفت روز اخیر فعالیت ثبت شده است. حالا فقط یک عادت دیگر را انتخاب کن؛ لازم نیست همه را یک‌باره جبران کنی."
        }
    }

    private fun normalize(s: String): String = s.trim()
        .replace('ي', 'ی').replace('ك', 'ک')
        .replace("\u200c", " ")
        .replace(Regex("[\\u064B-\\u065F]"), "")
        .replace(Regex("\\s+"), " ")
}
