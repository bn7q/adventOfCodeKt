package adventOfCode2026

class Day04 : Puzzle(4) {
    val UNKNOWN = '?'

    override fun solve1(): Int {
        return inputLines().sumOf { fewestInstructions(it) }
    }

    override fun solve2(): Int {
        return fewestInstructions(inputLines().reduce { a, b -> a + b })
    }

    fun fewestInstructions(barcode: String): Int {
        printDebug(barcode)
        val charCount = barcode.groupBy { it }.mapValues { it.value.size }
        val unique = if (UNKNOWN in charCount && charCount.size>1) charCount.size - 1 else charCount.size

        nCheck@ for (n in (unique .. barcode.length)) {
            printDebug("pattern size $n")
            val split = barcode.chunked(n).map { it.toCharArray() }
            var pat = split.first()
            printDebug(split.map { it.concatToString() })

            split.drop(1).forEach { source ->
                val merged = merge(pat, source) ?: continue@nCheck
                pat = merged
            }

            printDebug("-> $n\n")
            return n
        }

        printDebug("no match (${barcode.length})\n")
        return barcode.length
    }

    fun merge(pattern: CharArray, source: CharArray): CharArray? {
        printDebug("${pattern.concatToString()} <> ${source.concatToString()}")
        val result = pattern.zip(source).map { (pChar, sChar) ->
            if (pChar == sChar || sChar == UNKNOWN) pChar
            else if (pChar == UNKNOWN) sChar
            else return null
        }.toCharArray()

        return result
    }
}
