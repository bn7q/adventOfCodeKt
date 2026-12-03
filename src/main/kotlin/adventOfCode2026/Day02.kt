package adventOfCode2026

import java.util.Collections

class Day02 : Puzzle(2) {
    val charIndex = "roygbv".toCharArray().mapIndexed({ i, c -> c to i }).toMap()
    val period = charIndex.size

    override fun solve1(): Long {
        var distance = 0L
        var previousCharIndex = 0
        input.toCharArray().forEach { char ->
            val currentCharIndex = charIndex[char]!!
            distance += currentCharIndex - previousCharIndex
            if (currentCharIndex <= previousCharIndex) {
                distance += period
            }
            previousCharIndex = currentCharIndex
        }
        return distance
    }

    override fun solve2(): Long {
        val charCount =
            input
                .toCharArray()
                .groupBy { it }
                .mapValues { it.value.size }
                .toList()
                .sortedByDescending { (char, _) -> charIndex[char] }

        Collections.rotate(charCount, 1)

        var distance = 0L
        var previousCharIndex = 0
        charCount
            .forEach { (char, count) ->
                printDebug("$char, ${charIndex[char]}, $count")
                val currentCharIndex = charIndex[char]!!
                distance += (count - 1) * period
                distance += currentCharIndex - previousCharIndex
                if (currentCharIndex <= previousCharIndex) {
                    distance += period
                }
                printDebug("$distance")
                previousCharIndex = currentCharIndex
            }

        return distance
    }
}
