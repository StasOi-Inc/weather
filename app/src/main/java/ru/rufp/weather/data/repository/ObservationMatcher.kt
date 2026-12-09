package ru.rufp.weather.data.repository

import ru.rufp.weather.data.local.ObservationEntity

internal object ObservationMatcher {

    const val TOLERANCE_MS = 60L * 60 * 1000

    fun nearest(obsSorted: List<ObservationEntity>, targetHour: Long): ObservationEntity? {
        if (obsSorted.isEmpty()) return null
        val exact = obsSorted.firstOrNull { it.targetHour == targetHour }
        if (exact != null) return exact
        val insertion = insertionPoint(obsSorted, targetHour)
        val candidates = buildList {
            if (insertion > 0) add(obsSorted[insertion - 1])
            if (insertion < obsSorted.size) add(obsSorted[insertion])
        }
        if (candidates.isEmpty()) return null
        val best = candidates.minByOrNull { kotlin.math.abs(it.targetHour - targetHour) }
            ?: return null
        return best.takeIf { kotlin.math.abs(it.targetHour - targetHour) <= TOLERANCE_MS }
    }

    private fun insertionPoint(obsSorted: List<ObservationEntity>, targetHour: Long): Int {
        var lo = 0
        var hi = obsSorted.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (obsSorted[mid].targetHour < targetHour) lo = mid + 1 else hi = mid
        }
        return lo
    }
}
