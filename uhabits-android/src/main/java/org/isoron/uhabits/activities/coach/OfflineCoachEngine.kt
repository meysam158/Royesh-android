package org.isoron.uhabits.activities.coach

/**
 * Deterministic, fully offline fallback for the Royesh coach.
 *
 * This is deliberately not presented as a language model. It keeps the coach useful
 * when no model has been downloaded or the device cannot safely run local inference.
 */
data class CoachSnapshot(
    val activeHabits: Int,
    val completedToday: Int,
    val activeDaysLast7: Int = 0
)

class OfflineCoachEngine {

    fun reply(message: String, snapshot: CoachSnapshot): String {
        val normalized = message.trim()
        if (normalized.isEmpty()) {
            return "سؤالت را بنویس تا بتوانم راهنمایی‌ات کنم."
        }

        val total = snapshot.activeHabits.coerceAtLeast(0)
        val completed = snapshot.completedToday.coerceIn(0, total)
        val activeDays = snapshot.activeDaysLast7.coerceIn(0, 7)

        if (total == 0) {
            return "هنوز عادتی ثبت نکرده‌ای. برای شروع، یک کار کوچک و مشخص انتخاب کن؛ کاری که انجام دادنش در بیشتر روزها واقع‌بینانه باشد."
        }

        if (normalized.contains("برنامه") || normalized.contains("از کجا شروع")) {
            return "برای امروز فقط یک قدم انتخاب کن: از میان $total عادت فعال، ساده‌ترین مورد را انجام بده و همان را ثبت کن. بعد سراغ قدم بعدی برو."
        }

        if (completed == total) {
            return "امروز هر $total عادت فعال را انجام داده‌ای. لازم نیست حجم کار را بیشتر کنی؛ استمرار آرام و قابل‌تکرار مهم‌تر از فشار آوردن به خودت است."
        }

        if (completed == 0) {
            return "امروز هنوز عادتی ثبت نشده است. از کوچک‌ترین عادت شروع کن و اگر انجام کاملش سخت است، نسخه دو دقیقه‌ای آن را انجام بده."
        }

        return "امروز $completed مورد از $total عادت را انجام داده‌ای و در $activeDays روز از هفت روز اخیر فعالیت ثبت شده است. حالا فقط یک عادت باقی‌مانده را انتخاب کن؛ لازم نیست همه را یک‌باره جبران کنی."
    }
}
