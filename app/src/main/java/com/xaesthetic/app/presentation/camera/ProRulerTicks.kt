package com.xaesthetic.app.presentation.camera

import com.xaesthetic.app.domain.FloatValueRange
import com.xaesthetic.app.domain.IntValueRange
import com.xaesthetic.app.domain.LongValueRange
import kotlin.math.abs
import kotlin.math.roundToInt

data class RulerTick(
    val label: String = "",
    val isMajor: Boolean = false,
)

object ProRulerTicks {
    private val STANDARD_ISO_STOPS = listOf(
        50, 64, 80, 100, 125, 160, 200, 250, 320, 400, 500, 640, 800,
        1000, 1250, 1600, 2000, 2500, 3200, 4000, 5000, 6400, 8000, 10000, 12800, 25600,
    )

    private val STANDARD_SHUTTER_DENOMINATORS = listOf(
        8000, 6400, 5000, 4000, 3200, 2500, 2000, 1600, 1250, 1000, 800, 640, 500, 400,
        320, 250, 200, 160, 125, 100, 80, 60, 50, 40, 30, 25, 20, 15, 13, 10, 8, 6, 5, 4, 3, 2,
    )

    fun isoValues(range: IntValueRange): List<Int> {
        val filtered = STANDARD_ISO_STOPS.filter { it in range.min..range.max }
        if (filtered.isNotEmpty()) return filtered
        return listOf(range.min, range.max).distinct()
    }

    fun shutterValuesNs(range: LongValueRange): List<Long> {
        val fastStops = STANDARD_SHUTTER_DENOMINATORS.map { denominator ->
            1_000_000_000L / denominator
        }
        val secondStops = listOf(1L, 2L, 4L, 8L, 15L, 30L).map { seconds ->
            seconds * 1_000_000_000L
        }
        val filtered = (fastStops + secondStops)
            .filter { it in range.min..range.max }
            .distinct()
            .sorted()
        if (filtered.isNotEmpty()) return filtered
        return listOf(range.min, range.max).distinct().sorted()
    }

    fun evValues(range: FloatValueRange, step: Float): List<Float> {
        if (step <= 0f || range.max <= range.min) {
            return listOf(range.min)
        }
        val values = mutableListOf<Float>()
        var value = range.min
        while (value <= range.max + step / 2f) {
            values.add(((value / step).roundToInt() * step).coerceIn(range.min, range.max))
            value += step
        }
        return values.distinct()
    }

    fun kelvinValues(range: IntValueRange, step: Int = 100): List<Int> {
        if (range.max <= range.min) return listOf(range.min)
        val values = mutableListOf<Int>()
        var value = ((range.min + step - 1) / step) * step
        while (value <= range.max) {
            values.add(value)
            value += step
        }
        if (values.isEmpty()) values.add(range.min)
        return values
    }

    fun focusValues(range: FloatValueRange, tickCount: Int = 24): List<Float> {
        if (range.max <= range.min) return listOf(range.min)
        val count = tickCount.coerceAtLeast(2)
        return (0 until count).map { index ->
            val fraction = index.toFloat() / (count - 1).toFloat()
            range.min + (range.max - range.min) * fraction
        }
    }

    fun nearestIndex(values: List<Int>, target: Int): Int {
        if (values.isEmpty()) return 0
        return values.indices.minByOrNull { abs(values[it] - target) } ?: 0
    }

    fun nearestIndex(values: List<Long>, target: Long): Int {
        if (values.isEmpty()) return 0
        return values.indices.minByOrNull { abs(values[it] - target) } ?: 0
    }

    fun nearestIndex(values: List<Float>, target: Float): Int {
        if (values.isEmpty()) return 0
        return values.indices.minByOrNull { abs(values[it] - target) } ?: 0
    }

    fun isoTicks(values: List<Int>): List<RulerTick> =
        values.mapIndexed { index, value ->
            RulerTick(
                label = value.toString(),
                isMajor = index % 2 == 0,
            )
        }

    fun shutterTicks(values: List<Long>): List<RulerTick> =
        values.mapIndexed { index, value ->
            RulerTick(
                label = value.formatShutterSpeed(),
                isMajor = index % 3 == 0,
            )
        }

    fun evTicks(values: List<Float>): List<RulerTick> =
        values.map { value ->
            RulerTick(
                label = "%+.1f".format(value),
                isMajor = abs(value.roundToInt().toFloat() - value) < 0.01f,
            )
        }

    fun kelvinTicks(values: List<Int>): List<RulerTick> =
        values.mapIndexed { index, value ->
            RulerTick(
                label = "${value}K",
                isMajor = index % 5 == 0,
            )
        }

    fun focusTicks(values: List<Float>): List<RulerTick> =
        values.mapIndexed { index, _ ->
            RulerTick(isMajor = index % 4 == 0)
        }
}

fun Long.formatShutterSpeed(): String {
    val seconds = this / 1_000_000_000.0
    return if (seconds >= 1.0) {
        if (seconds == seconds.roundToInt().toDouble()) {
            "${seconds.roundToInt()}s"
        } else {
            "%.1fs".format(seconds)
        }
    } else {
        "1/${(1.0 / seconds).toInt().coerceAtLeast(1)}"
    }
}
