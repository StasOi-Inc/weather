package ru.rufp.weather.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.rufp.weather.data.local.ObservationEntity

class ObservationMatcherTest {

    private fun obs(hour: Long) = ObservationEntity(
        id = 0,
        locationId = 1,
        targetHour = hour,
        hadPrecipitation = true,
        precipType = null,
        precipIntensity = null,
        temperature = null,
        source = "test",
        recordedAt = 0
    )

    private val HOUR = 60L * 60 * 1000

    @Test
    fun exactMatchPreferred() {
        val list = listOf(obs(10 * HOUR), obs(11 * HOUR))
        assertEquals(11 * HOUR, ObservationMatcher.nearest(list, 11 * HOUR)!!.targetHour)
    }

    @Test
    fun nearestWithinToleranceSelected() {
        val halfHour = 30L * 60 * 1000
        val list = listOf(obs(10 * HOUR), obs(12 * HOUR))
        assertEquals(10 * HOUR, ObservationMatcher.nearest(list, 10 * HOUR + halfHour)!!.targetHour)
    }

    @Test
    fun tieGoesToEarlierHour() {
        val list = listOf(obs(12 * HOUR), obs(10 * HOUR))
        assertEquals(10 * HOUR, ObservationMatcher.nearest(list, 11 * HOUR)!!.targetHour)
    }

    @Test
    fun beyondToleranceReturnsNull() {
        val list = listOf(obs(9 * HOUR), obs(14 * HOUR))
        assertNull(ObservationMatcher.nearest(list, 12 * HOUR))
    }

    @Test
    fun emptyListReturnsNull() {
        assertNull(ObservationMatcher.nearest(emptyList(), 11 * HOUR))
    }

    @Test
    fun nearestAmongThreeCandidates() {
        val list = listOf(obs(10 * HOUR), obs(12 * HOUR), obs(14 * HOUR)).sortedBy { it.targetHour }
        assertEquals(12 * HOUR, ObservationMatcher.nearest(list, 13 * HOUR)!!.targetHour)
    }

    @Test
    fun boundaryAtExactlyToleranceMatches() {
        val list = listOf(obs(10 * HOUR))
        assertEquals(10 * HOUR, ObservationMatcher.nearest(list, 11 * HOUR)!!.targetHour)
    }
}
