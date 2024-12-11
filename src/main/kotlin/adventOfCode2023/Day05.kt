package adventOfCode2023

import kotlin.Long.Companion.MAX_VALUE
import kotlin.math.max
import kotlin.math.min

private data class valueMap(
    val map: List<Triple<Long, Long, Long>>
) {
    fun get(key: Long): Long {
        val latestKey = map.findLast { it.second < key } ?: Triple(0L,0L,0L)
        return if ( key < latestKey.second + latestKey.third ) {
            key - latestKey.second + latestKey.first
        } else {
            key
        }
    }

    fun getRange(seedRange: LongRange): List<LongRange> {
        val mapChunk = map.filter { it.second + it.third > seedRange.first && it.second <= seedRange.last }

        val modifiersStart = mapChunk.map { it.second to it.first - it.second }
        val modifiersEnd = mapChunk
            .map { it.second + it.third to 0L }
            .filterNot { it.first in modifiersStart.map { it.first } }
        val mapChanges = (modifiersStart + modifiersEnd + listOf( -1L to 0L, MAX_VALUE to 0L))
            .sortedBy { it.first }

        val mapIntervals = mapChanges
            .zipWithNext()
            .map { (current, next) ->
                (max(current.first, seedRange.first).. min(next.first-1, seedRange.last)) to current.second
            }
            .filterNot { it.first.isEmpty() }

        return mapIntervals.map {(range, modifier) ->
            (range.first + modifier..range.last + modifier)
        }
    }

    fun getRanges(seedRanges: List<LongRange>): List<LongRange> {
        return seedRanges.flatMap { getRange(it) }
    }
}

class Day05 : Puzzle(5) {
    private fun getSeeds(): List<Long> {
        val regex = Regex("""\d+""")
        return regex.findAll(input.split("\n").first()).map { it.value.toLong() }.toList()
    }

    private fun getMaps(): Map<String, valueMap> {
        val regex = Regex("""([\-\w]+) map:\n([\d\s\n]*)""")
        val maps = regex.findAll(input).map { block ->
            val (_, name, values) = block.groupValues
            val ranges = values
                .split("\n")
                .filter{ it.length > 1 }
                .map {
                    val (a, b, c) = it.trim().split(" ")
                    Triple(a.toLong(), b.toLong(), c.toLong())
                }
            name to valueMap(ranges.sortedBy { it.second })
        }
        return maps.toMap()
    }

    override fun solve(): Pair<Long?, Long?> {
        return solve1() to solve2()
    }

    private fun solve1(): Long? {
        val seeds = getSeeds()
        val maps = getMaps()
        val mapsList = listOf("seed-to-soil", "soil-to-fertilizer", "fertilizer-to-water", "water-to-light", "light-to-temperature", "temperature-to-humidity", "humidity-to-location")
        return seeds
            .map { seed->
                var s = seed
                for (m in mapsList) {
                    s = maps[m]!!.get(s)
                }
                s
            }
            .min()
    }

    private fun solve2(): Long? {
        val seeds = getSeeds().chunked(2).map { (it.first()..< it.first() + it.last()) }
        val maps = getMaps()
        val mapsList = listOf("seed-to-soil", "soil-to-fertilizer", "fertilizer-to-water", "water-to-light", "light-to-temperature", "temperature-to-humidity", "humidity-to-location")
        var s = seeds
        mapsList
            .forEach() { m->
                println(s.size)
                println(s.sortedBy { it.first })
                println(m)
                s = maps[m]!!.getRanges(s)
            }
        return s.minOf { it.first }
    }
}