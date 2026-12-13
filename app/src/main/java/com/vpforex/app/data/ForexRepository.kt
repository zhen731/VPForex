package com.vpforex.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ForexSnapshot(
    val rates: Map<String, Double>,
    val updatedDate: String,
    val baseCurrency: String,
    val baseAmount: String,
    val activeCurrencies: List<String>
)

data class TrendData(
    val labels: List<String>,
    val values: List<Double>
)

enum class TrendRange(val key: String, val label: String) {
    D1("1d", "1天"),
    D3("3d", "3天"),
    W1("1w", "1周"),
    W3("3w", "3周"),
    M1("1m", "1月"),
    Y1("1y", "1年"),
    MAX("max", "全部")
}

class ForexRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadCachedSnapshot(): ForexSnapshot {
        val ratesJson = prefs.getString(KEY_RATES, null)
        val rates = mutableMapOf<String, Double>()
        if (ratesJson != null) {
            try {
                val obj = JSONObject(ratesJson)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    rates[k] = obj.getDouble(k)
                }
            } catch (_: Exception) {
            }
        }
        if (rates.isEmpty()) {
            // Sensible offline fallback so UI & Widget render immediately on first launch
            rates["USD"] = 1.0
            rates["CNY"] = 7.24
            rates["HKD"] = 7.82
            rates["EUR"] = 0.92
            rates["JPY"] = 154.0
            rates["GBP"] = 0.79
        }

        val updatedDate = prefs.getString(KEY_UPDATED, "待更新") ?: "待更新"
        val baseCurrency = prefs.getString(KEY_BASE_CURRENCY, "USD") ?: "USD"
        val baseAmount = prefs.getString(KEY_BASE_AMOUNT, "100") ?: "100"
        val activeJson = prefs.getString(KEY_ACTIVE_CURRENCIES, null)
        val activeList = mutableListOf<String>()
        if (activeJson != null) {
            try {
                val arr = JSONArray(activeJson)
                for (i in 0 until arr.length()) {
                    activeList.add(arr.getString(i))
                }
            } catch (_: Exception) {
            }
        }
        if (activeList.isEmpty()) {
            activeList.addAll(CurrencyMeta.defaultCurrencies)
        }

        return ForexSnapshot(
            rates = rates,
            updatedDate = updatedDate,
            baseCurrency = baseCurrency,
            baseAmount = baseAmount,
            activeCurrencies = activeList
        )
    }

    fun savePreferences(baseCurrency: String, baseAmount: String, activeCurrencies: List<String>) {
        val arr = JSONArray()
        activeCurrencies.forEach { arr.put(it) }
        prefs.edit()
            .putString(KEY_BASE_CURRENCY, baseCurrency)
            .putString(KEY_BASE_AMOUNT, baseAmount)
            .putString(KEY_ACTIVE_CURRENCIES, arr.toString())
            .apply()
    }

    suspend fun fetchLatestRates(): Result<Pair<Map<String, Double>, String>> = withContext(Dispatchers.IO) {
        try {
            val body = httpGet(LATEST_API_URL)
            val json = JSONObject(body)
            val ratesObj = json.getJSONObject("rates")
            val rates = mutableMapOf<String, Double>()
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                rates[k] = ratesObj.getDouble(k)
            }
            val date = json.optString("date", "")
            val timeNow = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)
            val updatedLabel = if (date.isNotEmpty()) "$date $timeNow" else timeNow

            prefs.edit()
                .putString(KEY_RATES, ratesObj.toString())
                .putString(KEY_UPDATED, updatedLabel)
                .apply()

            Result.success(rates to updatedLabel)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchTrend(from: String, to: String, range: TrendRange): Result<TrendData> = withContext(Dispatchers.IO) {
        try {
            val workerUrl = "$WORKER_URL?from=$from&to=$to&range=${range.key}"
            val body = httpGet(workerUrl)
            val json = JSONObject(body)
            val labelsArr = json.getJSONArray("labels")
            val valuesArr = json.getJSONArray("values")
            val labels = ArrayList<String>(labelsArr.length())
            val values = ArrayList<Double>(valuesArr.length())
            for (i in 0 until labelsArr.length()) {
                labels.add(labelsArr.getString(i))
                values.add(valuesArr.getDouble(i))
            }
            if (labels.isEmpty()) throw IllegalStateException("Empty trend data")
            Result.success(downsampleIfNeeded(labels, values))
        } catch (_: Exception) {
            // Fallback directly to Frankfurter API
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val endCal = Calendar.getInstance()
                val startCal = Calendar.getInstance()
                when (range) {
                    TrendRange.D1 -> startCal.add(Calendar.DAY_OF_YEAR, -4)
                    TrendRange.D3 -> startCal.add(Calendar.DAY_OF_YEAR, -5)
                    TrendRange.W1 -> startCal.add(Calendar.DAY_OF_YEAR, -10)
                    TrendRange.W3 -> startCal.add(Calendar.DAY_OF_YEAR, -25)
                    TrendRange.M1 -> startCal.add(Calendar.MONTH, -1)
                    TrendRange.Y1 -> startCal.add(Calendar.YEAR, -1)
                    TrendRange.MAX -> startCal.set(1999, Calendar.JANUARY, 4)
                }
                val url = "https://api.frankfurter.app/${sdf.format(startCal.time)}..${sdf.format(endCal.time)}?from=$from&to=$to"
                val body = httpGet(url)
                val json = JSONObject(body)
                val ratesObj = json.getJSONObject("rates")
                val sortedDates = ratesObj.keys().asSequence().toList().sorted()
                val values = sortedDates.map { d -> ratesObj.getJSONObject(d).getDouble(to) }
                if (sortedDates.isEmpty()) throw IllegalStateException("Empty fallback data")
                Result.success(downsampleIfNeeded(sortedDates, values))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun downsampleIfNeeded(labels: List<String>, values: List<Double>): TrendData {
        if (labels.size <= 160) return TrendData(labels, values)
        val step = (labels.size + 159) / 160
        val sampledLabels = mutableListOf<String>()
        val sampledValues = mutableListOf<Double>()
        for (i in labels.indices step step) {
            sampledLabels.add(labels[i])
            sampledValues.add(values[i])
        }
        if (sampledLabels.last() != labels.last()) {
            sampledLabels.add(labels.last())
            sampledValues.add(values.last())
        }
        return TrendData(sampledLabels, sampledValues)
    }

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                return reader.readText()
            }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val PREFS_NAME = "vpforex_prefs"
        private const val KEY_RATES = "cached_rates"
        private const val KEY_UPDATED = "cached_updated"
        private const val KEY_BASE_CURRENCY = "base_currency"
        private const val KEY_BASE_AMOUNT = "base_amount"
        private const val KEY_ACTIVE_CURRENCIES = "active_currencies"

        private const val LATEST_API_URL = "https://api.exchangerate-api.com/v4/latest/USD"
        private const val WORKER_URL = "https://square-haze-9334.zhen19784563.workers.dev"
    }
}
