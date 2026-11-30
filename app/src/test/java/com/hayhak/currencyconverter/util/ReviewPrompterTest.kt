package com.hayhak.currencyconverter.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class ReviewPrompterTest {

    private val now = 1_800_000_000_000L

    @Test
    fun `does not ask before the app was used on enough days`() {
        assertFalse(ReviewPrompter.shouldAsk(usedDays = 2, lastAskedAt = 0L, now = now))
    }

    @Test
    fun `asks once the app was used on enough days`() {
        assertTrue(ReviewPrompter.shouldAsk(usedDays = 3, lastAskedAt = 0L, now = now))
    }

    @Test
    fun `waits for the interval after the last attempt`() {
        val recently = now - TimeUnit.DAYS.toMillis(10)
        val longAgo = now - TimeUnit.DAYS.toMillis(61)
        assertFalse(ReviewPrompter.shouldAsk(usedDays = 10, lastAskedAt = recently, now = now))
        assertTrue(ReviewPrompter.shouldAsk(usedDays = 10, lastAskedAt = longAgo, now = now))
    }
}
