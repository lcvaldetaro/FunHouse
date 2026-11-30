package kotlin

import java.io.PrintWriter
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import kotlin.math.pow as kotlinPow
import kotlin.math.round as kotlinRound

// iOS version of wasmJsMain/kotlin/kotlin/SystemAndThread.kt.
// Text games run their loop on Dispatchers.Default, so sleep() blocks a worker thread, not the UI thread.
class Thread {
    private var interrupted = false
    fun interrupt() {
        interrupted = true
    }
    val isInterrupted: Boolean get() = interrupted

    companion object {
        fun sleep(millis: Long) {
            if (millis <= 0) return
            // Sleep in chunks below 1 s: usleep() may reject values >= 1,000,000 µs.
            var remaining = millis
            while (remaining > 0) {
                val chunk = minOf(remaining, 900L)
                platform.posix.usleep((chunk * 1000L).toUInt())
                remaining -= chunk
            }
        }
        fun currentThread(): Thread = Thread()
    }
}

// Games call both forms, e.g. throw InterruptedException("Game Restarted") in CastleKotlin.myExit().
class InterruptedException : Exception {
    constructor() : super()
    constructor(message: String) : super(message)
}

object System {
    fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()
    val err = PrintWriter(null)   // used by AdventureKotlin.kt (System.err.println)
    fun exit(status: Int) {}
}

object Math {
    fun abs(x: Int): Int = kotlin.math.abs(x)
    fun abs(x: Long): Long = kotlin.math.abs(x)
    fun abs(x: Float): Float = kotlin.math.abs(x)
    fun abs(x: Double): Double = kotlin.math.abs(x)

    fun min(a: Int, b: Int): Int = kotlin.math.min(a, b)
    fun min(a: Long, b: Long): Long = kotlin.math.min(a, b)
    fun min(a: Float, b: Float): Float = kotlin.math.min(a, b)
    fun min(a: Double, b: Double): Double = kotlin.math.min(a, b)

    fun max(a: Int, b: Int): Int = kotlin.math.max(a, b)
    fun max(a: Long, b: Long): Long = kotlin.math.max(a, b)
    fun max(a: Float, b: Float): Float = kotlin.math.max(a, b)
    fun max(a: Double, b: Double): Double = kotlin.math.max(a, b)

    fun pow(a: Double, b: Double): Double = a.kotlinPow(b)
    fun sqrt(x: Double): Double = kotlin.math.sqrt(x)
    fun random(): Double = kotlin.random.Random.nextDouble()
    fun round(x: Double): Long = kotlinRound(x).toLong()
    fun floor(x: Double): Double = kotlin.math.floor(x)
    fun ceil(x: Double): Double = kotlin.math.ceil(x)
    fun toRadians(angdeg: Double): Double = angdeg / 180.0 * kotlin.math.PI
}
