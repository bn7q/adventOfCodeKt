package adventOfCode2023

import kotlin.math.abs

class Day11 : Puzzle(11) {
    private val emptyColumns = (0..<input.lines().first().length)
        .filter { i->
            input.lines().all { it[i] == '.' }
        }

    private val emptyRows = input.lines()
        .mapIndexedNotNull{ i, line ->
            if (line.all { it == '.' }) {
                i
            } else {
                null
            }
        }

    override fun solve(): Pair<Long?, Long?> {
        return solve1() to solve2()
    }

    private fun solve1(): Long? {
        println(emptyColumns)
        println(emptyRows)

        val galaxyCoords = input
            .lines()
            .flatMapIndexed { i, line ->
                line.mapIndexedNotNull { j, char ->
                    (i to j).takeIf { char == '#' }
                }
            }.also { println(it) }
            .map { afterExpansion(it) }

        println(galaxyCoords)

        return galaxyCoords
            .sumOf{ galaxy1 ->
                galaxyCoords
                    .sumOf { galaxy2 ->
                        distance(galaxy1, galaxy2)
                    }
            }/2
    }

    private fun solve2(): Long? {

        val galaxyCoords = input
            .lines()
            .flatMapIndexed { i, line ->
                line.mapIndexedNotNull { j, char ->
                    (i to j).takeIf { char == '#' }
                }
            }
            .map { afterBigExpansion(it) }

        println(galaxyCoords)

        return galaxyCoords
            .sumOf{ galaxy1 ->
                galaxyCoords
                    .sumOf { galaxy2 ->
                        distance(galaxy1, galaxy2)
                    }
            }/2
    }

    fun afterExpansion(pair: Pair<Int, Int>): Pair<Int, Int> {
        val (x, y) = pair
        return x + emptyRows.filter { it < x }.size to y + emptyColumns.filter { it < y }.size
    }

    fun afterBigExpansion(pair: Pair<Int, Int>): Pair<Int, Int> {
        val (x, y) = pair
        return x + emptyRows.filter { it < x }.size * 999999 to y + emptyColumns.filter { it < y }.size * 999999
    }

    fun distance(pair1: Pair<Int, Int>, pair2: Pair<Int, Int>): Long {
        val (x1, y1) = pair1
        val (x2, y2) = pair2
        return (abs(x1 - x2) + abs(y1 - y2)).toLong()
    }
}