package com.claivemakes.customlauncher.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import com.claivemakes.customlauncher.domain.model.WeatherInfo
import com.claivemakes.customlauncher.domain.model.WeatherLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import kotlin.coroutines.resume

class WeatherRepository(context: Context) {

    private val appContext = context.applicationContext

    suspend fun searchCities(query: String): Result<List<WeatherLocation>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = query.trim()
                if (trimmed.length < 2) return@runCatching emptyList()

                val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
                val url = URL(
                    "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=en&format=json"
                )
                val body = httpGet(url)
                val root = JSONObject(body)
                val results = root.optJSONArray("results") ?: return@runCatching emptyList()

                buildList(results.length()) {
                    for (i in 0 until results.length()) {
                        val item = results.optJSONObject(i) ?: continue
                        val name = item.optString("name").trim()
                        if (name.isEmpty()) continue
                        val lat = item.optDouble("latitude", Double.NaN)
                        val lon = item.optDouble("longitude", Double.NaN)
                        if (lat.isNaN() || lon.isNaN()) continue
                        val admin1 = item.optString("admin1").trim()
                        val country = item.optString("country").trim()
                        val subtitle = listOf(admin1, country)
                            .filter { it.isNotEmpty() && !it.equals(name, ignoreCase = true) }
                            .joinToString(", ")
                            .ifEmpty { null }
                        add(
                            WeatherLocation(
                                name = name,
                                latitude = lat,
                                longitude = lon,
                                subtitle = subtitle
                            )
                        )
                    }
                }
            }
        }

    suspend fun fetchWeather(location: WeatherLocation): Result<WeatherInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(
                    String.format(
                        Locale.US,
                        "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code&temperature_unit=celsius",
                        location.latitude,
                        location.longitude
                    )
                )
                val body = httpGet(url)
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val temp = current.getDouble("temperature_2m")
                val code = current.getInt("weather_code")

                WeatherInfo(
                    temperatureCelsius = temp,
                    weatherCode = code,
                    locationName = location.name,
                    updatedAtMillis = System.currentTimeMillis()
                )
            }
        }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentCoarseLocation(): Result<WeatherLocation> =
        withContext(Dispatchers.IO) {
            runCatching {
                val lm = appContext.getSystemService(LocationManager::class.java)
                    ?: throw IllegalStateException("Location service unavailable")

                val location: Location? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    requestCurrentLocationApi30(lm)
                        ?: getBestLastKnownLocation(lm)
                } else {
                    getBestLastKnownLocation(lm)
                }

                val resolved = location
                    ?: throw IllegalStateException("Could not determine coarse location")

                val cityName = resolveCityName(resolved.latitude, resolved.longitude)
                    ?: "Current location"

                WeatherLocation(
                    name = cityName,
                    latitude = resolved.latitude,
                    longitude = resolved.longitude,
                    subtitle = null
                )
            }
        }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )
        return providers.firstNotNullOfOrNull { provider ->
            runCatching {
                if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
            }.getOrNull()
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestCurrentLocationApi30(lm: LocationManager): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val provider = when {
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            lm.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) -> LocationManager.PASSIVE_PROVIDER
            else -> return null
        }
        return suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                lm.getCurrentLocation(
                    provider,
                    signal,
                    appContext.mainExecutor
                ) { loc ->
                    if (cont.isActive) {
                        cont.resume(loc)
                    }
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private suspend fun resolveCityName(latitude: Double, longitude: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(appContext, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        val name = extractCityFromAddress(addresses.firstOrNull())
                        if (cont.isActive) cont.resume(name)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            runCatching {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                extractCityFromAddress(addresses?.firstOrNull())
            }.getOrNull()
        }
    }

    private fun extractCityFromAddress(address: Address?): String? {
        if (address == null) return null
        return address.locality
            ?.takeIf { it.isNotBlank() }
            ?: address.subAdminArea?.takeIf { it.isNotBlank() }
            ?: address.adminArea?.takeIf { it.isNotBlank() }
    }

    private fun httpGet(url: URL): String {
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Weather request failed ($code)")
            }
            return conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val TIMEOUT_MS = 6_000
        const val STALE_THRESHOLD_MS = 30 * 60 * 1000L
    }
}
