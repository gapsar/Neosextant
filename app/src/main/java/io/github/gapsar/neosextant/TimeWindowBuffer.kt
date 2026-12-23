package io.github.gapsar.neosextant

/**
 * Keeps the samples of the last [spanNs] nanoseconds.
 *
 * The limit is a duration, not a number of samples, because the sensor rate is
 * not fixed: a Pixel 8a gives ~120 Hz in normal use and 483 Hz while the debug
 * CSV records. A limit of 150 samples held only 0.31 s then, less than the time
 * between an exposure and the moment its gravity is read.
 */
class TimeWindowBuffer<T>(private val spanNs: Long, private val timeNs: (T) -> Long) {
    private val samples = ArrayDeque<T>()

    @Synchronized
    fun add(sample: T) {
        samples.addLast(sample)
        val oldest = timeNs(sample) - spanNs
        while (timeNs(samples.first()) < oldest) samples.removeFirst()
    }

    @Synchronized
    fun snapshot(): List<T> = samples.toList()
}
