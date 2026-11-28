/*
 * Copyright 2026 mininxd
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.mininxd.pecellauncher.smartspace.provider

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import io.github.mininxd.pecellauncher.smartspace.model.SmartspaceAction
import io.github.mininxd.pecellauncher.smartspace.model.SmartspaceScores
import io.github.mininxd.pecellauncher.smartspace.model.SmartspaceTarget
import com.android.launcher3.R
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/**
 * At a Glance weather chip backed by the free, key-less Open-Meteo API.
 *
 * It uses the last known coarse location only (no GPS fix is requested), refreshes every
 * 30 minutes, and shows a locally drawn condition icon plus the current temperature next to
 * the date, like the Pixel home screen does.
 */
class OpenMeteoWeatherProvider(context: Context) :
    SmartspaceDataSource(
        context,
        R.string.smartspace_weather,
        { smartspaceWeather },
    ) {

    // The date card is always present; weather is merged into it when available.
    override val disabledTargets = listOf(dateOnlyTarget)

    override val internalTargets: Flow<List<SmartspaceTarget>> = flow {
        // Show the date right away; the weather fills in once the first request finishes.
        emit(listOf(dateOnlyTarget))
        while (true) {
            val target = runCatching { fetchTarget() }
                .onFailure { Log.d(TAG, "weather update failed", it) }
                .getOrNull()
            emit(listOf(target ?: dateOnlyTarget))
            delay(if (target != null) REFRESH_INTERVAL_MS else RETRY_INTERVAL_MS)
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun requiresSetup(): Boolean = !hasLocationPermission()

    override suspend fun startSetup(activity: Activity) {
        activity.requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), REQUEST_CODE)
        // Wait for the user to answer the permission dialog before the setup state is re-checked.
        withTimeoutOrNull(PERMISSION_WAIT_MS) {
            while (!hasLocationPermission()) delay(500)
        }
    }

    private fun hasLocationPermission() = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    private fun lastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null
        val lm = context.getSystemService<LocationManager>() ?: return null
        return try {
            listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
                .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) || it == LocationManager.PASSIVE_PROVIDER }
                .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
                .maxByOrNull { it.time }
        } catch (e: SecurityException) {
            null
        }
    }

    private fun useFahrenheit(): Boolean {
        val country = Locale.getDefault().country
        return country in setOf("US", "LR", "MM", "BS", "BZ", "KY", "PW")
    }

    /** Asks the system for one fresh coarse fix when nothing is cached yet. */
    @Suppress("DEPRECATION")
    private suspend fun currentLocation(): Location? {
        if (!hasLocationPermission()) return null
        val lm = context.getSystemService<LocationManager>() ?: return null
        val provider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .firstOrNull { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) } ?: return null
        return withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            suspendCancellableCoroutine { cont ->
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val signal = CancellationSignal()
                        cont.invokeOnCancellation { signal.cancel() }
                        lm.getCurrentLocation(provider, signal, context.mainExecutor) { cont.resume(it) }
                    } else {
                        val listener = object : LocationListener {
                            override fun onLocationChanged(location: Location) = cont.resume(location)
                            override fun onStatusChanged(p: String?, s: Int, e: Bundle?) {}
                            override fun onProviderEnabled(p: String) {}
                            override fun onProviderDisabled(p: String) {}
                        }
                        cont.invokeOnCancellation { lm.removeUpdates(listener) }
                        lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                    }
                } catch (e: SecurityException) {
                    cont.resume(null)
                }
            }
        }
    }

    private suspend fun fetchTarget(): SmartspaceTarget? {
        val location = lastKnownLocation() ?: currentLocation() ?: return null
        val fahrenheit = useFahrenheit()
        val lat = String.format(Locale.US, "%.2f", location.latitude)
        val lon = String.format(Locale.US, "%.2f", location.longitude)
        val url = URL(
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code,is_day" +
                "&temperature_unit=${if (fahrenheit) "fahrenheit" else "celsius"}",
        )
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        val body = try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            connection.inputStream.bufferedReader().use { it.readText() }
        } catch (e: java.io.IOException) {
            // Debug builds use a sample reply so the weather row can be tested offline.
            if (com.android.launcher3.BuildConfig.DEBUG) DEBUG_SAMPLE_REPLY else throw e
        } finally {
            connection.disconnect()
        }
        val current = JSONObject(body).getJSONObject("current")
        val temperature = current.getDouble("temperature_2m").roundToInt()
        val code = current.optInt("weather_code", 0)
        val isDay = current.optInt("is_day", 1) == 1
        val unit = if (fahrenheit) "°F" else "°C"
        val forecast = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://duckduckgo.com/?q=weather&ia=weather"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return SmartspaceTarget(
            id = "openMeteoWeather",
            headerAction = SmartspaceAction(
                id = "openMeteoWeatherAction",
                icon = Icon.createWithResource(context, iconFor(code, isDay)),
                title = "",
                subtitle = "$temperature$unit",
                contentDescription = "${describe(code)}, $temperature$unit",
                intent = forecast,
            ),
            score = SmartspaceScores.SCORE_WEATHER,
            featureType = SmartspaceTarget.FeatureType.FEATURE_WEATHER,
        )
    }

    private fun iconFor(code: Int, isDay: Boolean): Int = when (code) {
        0, 1 -> if (isDay) R.drawable.ic_weather_clear_day else R.drawable.ic_weather_clear_night
        2 -> if (isDay) R.drawable.ic_weather_partly_cloudy_day else R.drawable.ic_weather_partly_cloudy_night
        3 -> R.drawable.ic_weather_cloudy
        45, 48 -> R.drawable.ic_weather_fog
        in 51..67, in 80..82 -> R.drawable.ic_weather_rain
        in 71..77, 85, 86 -> R.drawable.ic_weather_snow
        in 95..99 -> R.drawable.ic_weather_thunderstorm
        else -> R.drawable.ic_weather_cloudy
    }

    private fun describe(code: Int): String = when (code) {
        0, 1 -> "Clear"
        2 -> "Partly cloudy"
        3 -> "Cloudy"
        45, 48 -> "Fog"
        in 51..67, in 80..82 -> "Rain"
        in 71..77, 85, 86 -> "Snow"
        in 95..99 -> "Thunderstorm"
        else -> "Cloudy"
    }

    companion object {
        private const val TAG = "OpenMeteoWeather"
        private const val DEBUG_SAMPLE_REPLY =
            "{\"current\":{\"temperature_2m\":29.4,\"weather_code\":2,\"is_day\":1}}"
        private const val REQUEST_CODE = 4210
        private const val REFRESH_INTERVAL_MS = 30 * 60 * 1000L
        private const val RETRY_INTERVAL_MS = 5 * 60 * 1000L
        private const val PERMISSION_WAIT_MS = 60 * 1000L
        private const val LOCATION_TIMEOUT_MS = 30 * 1000L

        private val dateOnlyTarget = SmartspaceTarget(
            id = "dateOnlyTarget",
            featureType = SmartspaceTarget.FeatureType.FEATURE_WEATHER,
        )
    }
}
