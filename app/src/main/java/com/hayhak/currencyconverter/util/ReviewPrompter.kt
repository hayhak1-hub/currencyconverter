package com.hayhak.currencyconverter.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Shows Google Play's in-app review sheet at a calm moment instead of from a button:
 * Play may silently skip the sheet (quota), so a button would sometimes do nothing.
 * The "Rate us" setting keeps opening the store listing for that reason.
 */
object ReviewPrompter {
    private const val TAG = "ReviewPrompter"
    private const val PREFS = "review_prompt"
    private const val KEY_DAYS = "used_days"
    private const val KEY_LAST_ASKED = "last_asked_at"

    const val MIN_USED_DAYS = 3
    val MIN_INTERVAL_MS: Long = TimeUnit.DAYS.toMillis(60)

    fun shouldAsk(usedDays: Int, lastAskedAt: Long, now: Long): Boolean =
        usedDays >= MIN_USED_DAYS && (lastAskedAt == 0L || now - lastAskedAt >= MIN_INTERVAL_MS)

    /** Records today as a day the app was used; only distinct days count. */
    fun recordUse(context: Context, now: Long = System.currentTimeMillis()) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        val days = prefs.getStringSet(KEY_DAYS, emptySet()).orEmpty()
        if (today !in days) {
            // Only the count matters, so keep the set small.
            val next = (days + today).sorted().takeLast(MIN_USED_DAYS * 4).toSet()
            prefs.edit().putStringSet(KEY_DAYS, next).apply()
        }
    }

    suspend fun maybeAsk(activity: Activity, now: Long = System.currentTimeMillis()) {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val usedDays = prefs.getStringSet(KEY_DAYS, emptySet()).orEmpty().size
        if (!shouldAsk(usedDays, prefs.getLong(KEY_LAST_ASKED, 0L), now)) return
        try {
            val manager = ReviewManagerFactory.create(activity)
            val info = manager.requestReviewFlow().await()
            manager.launchReviewFlow(activity, info).await()
            // Play does not say whether the sheet was shown; count the attempt either way.
            prefs.edit().putLong(KEY_LAST_ASKED, now).apply()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.d(TAG, "In-app review unavailable (expected for sideload/debug): ${e.message}")
        }
    }
}
