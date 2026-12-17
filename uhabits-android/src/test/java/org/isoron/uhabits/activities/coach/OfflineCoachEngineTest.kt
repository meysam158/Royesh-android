package org.isoron.uhabits.activities.coach

import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineCoachEngineTest {

    private val engine = OfflineCoachEngine()

    @Test
    fun blankMessagePromptsForAQuestion() {
        assertTrue(engine.reply("   ", CoachSnapshot(2, 0)).contains("سؤالت"))
    }

    @Test
    fun noHabitsSuggestsStartingSmall() {
        assertTrue(engine.reply("کمکم کن", CoachSnapshot(0, 0)).contains("یک کار کوچک"))
    }

    @Test
    fun completedDayReinforcesSustainablePace() {
        val answer = engine.reply("امروز چه کنم؟", CoachSnapshot(3, 3))
        assertTrue(answer.contains("هر 3 عادت"))
        assertTrue(answer.contains("استمرار"))
    }

    @Test
    fun partialProgressClampsRecentActivityToSevenDays() {
        val answer = engine.reply("وضعیتم چطور است؟", CoachSnapshot(4, 3, 9))
        assertTrue(answer.contains("3 مورد از 4"))
        assertTrue(answer.contains("7 روز"))
    }

    @Test
    fun completionCountCannotExceedActiveHabits() {
        val answer = engine.reply("وضعیتم چطور است؟", CoachSnapshot(3, 8))
        assertTrue(answer.contains("هر 3 عادت"))
    }

    @Test
    fun planningRequestSuggestsOneSmallAction() {
        val answer = engine.reply("برای امروز برنامه بده", CoachSnapshot(4, 1))
        assertTrue(answer.contains("ساده‌ترین مورد"))
    }
}
