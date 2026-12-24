package com.whatskids.tv.feature

import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.DailyUsage
import com.whatskids.tv.domain.usecase.ObserveTimeLeftUseCase
import com.whatskids.tv.feature.screentime.ScreenTimeMonitor
import com.whatskids.tv.testing.FakeChildSettingsRepository
import com.whatskids.tv.testing.FakeUsageRepository
import com.whatskids.tv.testing.RecordingLogger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScreenTimeMonitorTest {

    private val usage = FakeUsageRepository()
    private val settings = FakeChildSettingsRepository(ChildSettings(dailyLimitMinutes = 15))
    private val timeLeft = ObserveTimeLeftUseCase(settings, usage)
    private var warnings = 0
    private var timeUps = 0

    @Test
    fun warnsOnceAtFiveMinutesThenEnds() = runTest {
        watch()
        advanceTimeBy(9 * 60_000L)
        assertEquals(0, warnings)

        advanceTimeBy(2 * 60_000L)
        assertEquals(1, warnings)
        assertEquals(0, timeUps)

        advanceTimeBy(5 * 60_000L)
        assertEquals(1, warnings)
        assertEquals(1, timeUps)
    }

    @Test
    fun timeIsRecordedEvenWithoutALimit() = runTest {
        settings.setDailyLimit(1, null)
        watch()
        advanceTimeBy(60 * 60_000L + 1)

        assertEquals(3_600, usage.saved.single().seconds)
        assertEquals(0, warnings + timeUps)
        assertNull(timeLeft(1).first())
    }

    @Test
    fun bonusCountsOnlyToday() = runTest {
        usage.addSeconds(1, 15 * 60)
        assertEquals(0, timeLeft(1).first())
        usage.addBonus(1, 5 * 60)
        assertEquals(5 * 60, timeLeft(1).first())

        usage.today += 1
        assertEquals(15 * 60, timeLeft(1).first())
    }

    @Test
    fun timeAlreadyUpEndsImmediately() = runTest {
        usage.addSeconds(1, 20 * 60)
        watch()
        advanceTimeBy(1)

        assertEquals(1, timeUps)
        assertEquals(listOf(DailyUsage(usage.today, 20 * 60)), usage.saved)
    }

    private fun TestScope.watch() = backgroundScope.launch {
        ScreenTimeMonitor(usage, timeLeft, RecordingLogger())
            .watch(1, onAlmostUp = { warnings++ }, onTimeUp = { timeUps++ })
    }
}
