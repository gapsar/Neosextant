package io.github.gapsar.neosextant

import android.content.Context
import android.util.Log
import java.io.File

/** One unfiltered sensor event. [sensor] is 'A' (accelerometer, m/s^2) or 'G' (gyroscope, rad/s). */
class RawSensorSample(
    val sensor: Char,
    val timeNs: Long,   // elapsedRealtime clock, same as the camera exposure window
    val x: Float,
    val y: Float,
    val z: Float
)

/**
 * The unfiltered accelerometer and gyroscope around one burst, one CSV per
 * burst in files/burst_sensors/. With the star attitude of each shot (history
 * export), it lets another way to measure the vertical be tested offline on
 * the same burst. The history image keeps the file name.
 */
object BurstSensorLog {
    private const val DIR = "burst_sensors"

    /** How much is kept: the burst (~7 s) and more than one wave period before it. */
    const val HISTORY_NS = 30_000_000_000L

    const val HEADER = "Sensor,Event_Time_ns,X,Y,Z"

    private fun dir(context: Context) = File(context.getExternalFilesDir(null), DIR)

    /** Writes the samples in time order. Returns the file name, or null if that failed. */
    fun write(context: Context, burstId: Long, samples: List<RawSensorSample>): String? {
        if (samples.isEmpty()) return null
        return try {
            val dir = dir(context).apply { mkdirs() }
            val file = File(dir, "burst_$burstId.csv")
            file.bufferedWriter().use { it.write(toCsv(samples)) }
            Log.d("BurstSensorLog", "Wrote ${samples.size} samples to $file")
            file.name
        } catch (e: Exception) {
            Log.w("BurstSensorLog", "Could not write the burst sensor file", e)
            null
        }
    }

    fun toCsv(samples: List<RawSensorSample>): String = buildString {
        append(HEADER).append('\n')
        for (s in samples.sortedBy { it.timeNs }) {
            append(s.sensor).append(',').append(s.timeNs).append(',')
            append(s.x).append(',').append(s.y).append(',').append(s.z).append('\n')
        }
    }

    fun delete(context: Context, name: String) {
        File(dir(context), name).delete()
    }

    fun deleteAll(context: Context) {
        dir(context).listFiles()?.forEach { it.delete() }
    }
}
