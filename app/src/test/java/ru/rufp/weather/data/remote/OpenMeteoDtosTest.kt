package ru.rufp.weather.data.remote

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.rufp.weather.data.remote.dto.OpenMeteoForecastResponse

class OpenMeteoDtosTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Test
    fun decodeMapsSnakeCaseUtcOffset() {
        val payload = """
            {
              "latitude": 55.75,
              "longitude": 37.62,
              "utc_offset_seconds": 10800,
              "timezone": "Europe/Moscow",
              "hourly": {
                "time": ["2026-12-09T10:00", "2026-12-09T11:00"],
                "temperature_2m": [-1.2, null],
                "precipitation": [0.0, 0.4],
                "weather_code": [0, 61]
              }
            }
        """.trimIndent()
        val response = json.decodeFromString(OpenMeteoForecastResponse.serializer(), payload)
        assertEquals(10800L, response.utcOffsetSeconds)
        assertEquals(55.75, response.latitude, 1e-9)
        assertEquals(2, response.hourly.time.size)
        assertEquals(listOf(-1.2, null), response.hourly.temperature_2m)
    }

    @Test
    fun decodeWithoutUtcOffsetFallsBackToZero() {
        val payload = """
            {
              "latitude": 55.75,
              "longitude": 37.62,
              "hourly": { "time": [] }
            }
        """.trimIndent()
        val response = json.decodeFromString(OpenMeteoForecastResponse.serializer(), payload)
        assertEquals(0L, response.utcOffsetSeconds)
    }
}
