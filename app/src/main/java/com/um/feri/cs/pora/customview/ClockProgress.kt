package com.um.feri.cs.pora.costumview

internal const val CLOCK_UNITS = 60.0

/**
 * Moves a 60-part clock forward.
 * [turnDurationMs] is how long one full turn takes. The result stays in `0 .. 60`.
 */
internal fun advanceUnits(progress: Double, elapsedMs: Long, turnDurationMs: Double): Double {
    if (elapsedMs <= 0L || turnDurationMs <= 0.0) return progress
    val advanced = progress + elapsedMs.toDouble() / turnDurationMs * CLOCK_UNITS
    val wrapped = advanced % CLOCK_UNITS
    return if (wrapped < 0.0) wrapped + CLOCK_UNITS else wrapped
}
