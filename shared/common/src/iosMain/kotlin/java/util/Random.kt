package java.util

import kotlin.random.Random as KotlinRandom

// The seed MUST be honored: Chimaera and Wizard's Castle create seeded generators.
// (The sequence differs from java.util.Random's LCG, but the same seed gives the same sequence on iOS.)
class Random {
    private val rnd: KotlinRandom

    constructor() {
        rnd = KotlinRandom.Default
    }

    constructor(seed: Long) {
        rnd = KotlinRandom(seed)
    }

    fun nextInt(): Int = rnd.nextInt()
    fun nextInt(bound: Int): Int = rnd.nextInt(bound)
    fun nextDouble(): Double = rnd.nextDouble()
    fun nextFloat(): Float = rnd.nextFloat()
    fun nextLong(): Long = rnd.nextLong()
    fun nextBoolean(): Boolean = rnd.nextBoolean()
}

class Locale {
    companion object {
        fun getDefault(): Locale = Locale()
    }
    val language: String get() = "en"
}
