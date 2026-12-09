package adventOfCode2026

import kotlin.math.sqrt

class Day08 : Puzzle(8) {
    override fun solve1(): String {
        val (seed, start, len) = getInput()

        var str = seed
        var n = 1
        while(str.length <= start+len) {
            str += str.substring(n-1, n+n-1).reversed()
            n+=1
        }
        printDebug(str)

        return str.substring(start.toInt()-1, (start+len-1).toInt())
    }

    override fun solve2(): String {
        val addition = 100000000000000
        val (seed, start, len) = getInput()

        val password = (start + addition ..< start + addition + len).map { n ->
            var source = n
            while (source > seed.length) {
                val nextSource = getSource(source - seed.length)
                source = if (nextSource == source) {
                    printDebug("-")
                    getSource(source - seed.length)
                } else {
                    nextSource
                }
            }
            printDebug("$n => $source")
            seed[source.toInt()-1]
        }

        return password.joinToString("")
    }

    fun getInput(): Triple<String, Long, Long> {
        val (seed, start, len) = inputLines().map { it.split(' ').last() }
        return Triple(seed, start.toLong(), len.toLong())
    }

    fun getSource(p: Long): Long {
        val block = ((-1 + sqrt(8 * p.toDouble() - 7)) / 2).toLong()
        val offset = p - (block * block + block + 2) / 2
        val source = block * 2 - offset + 1
        return source
    }
}
