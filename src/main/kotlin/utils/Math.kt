package utils

object Math {
    fun <N: Number> gcd(a: N, b: N): Long {
        val aLong = a.toLong()
        val bLong = b.toLong()

        if (bLong == 0L) return aLong
        return gcd(bLong, aLong % bLong)
    }

    fun <N: Number> lcm(a: N, b: N): Long {
        val aLong = a.toLong()
        val bLong = b.toLong()

        return aLong / gcd(aLong, bLong) * bLong
    }
}
