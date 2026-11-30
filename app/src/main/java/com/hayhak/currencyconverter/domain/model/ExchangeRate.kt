package com.hayhak.currencyconverter.domain.model

data class ExchangeRate(
    val baseCurrency: String,
    val rates: Map<String, Double>,
    val timestamp: Long
)

data class HistoricalRate(
    val date: Long,
    val rate: Double
)

/**
 * Upper bound for "yesterday's" rates. It is measured from the latest stored rate, not from now:
 * rates are published once a day, so by the evening "now - 20h" already reaches today's row
 * and every change shows as 0%.
 */
fun previousDayCutoff(latestTimestamp: Long): Long =
    latestTimestamp - java.util.concurrent.TimeUnit.HOURS.toMillis(20)
