package adventOfCode2024

import utils.Grid.at
import utils.Grid.fitsDimensions
import utils.Grid.minus
import utils.Grid.neighbours
import utils.Grid.toTableString

class Day18 : Puzzle(18) {
    private val dimensions = if (isTestInput) 7 to 7 else 71 to 71
    private val start = 0 to 0
    private val end = dimensions - (1 to 1)
    private val grid = Array(dimensions.first) { CharArray(dimensions.second) { '.' } }

    private val bytes by lazy {
        inputLines()
            .map { it.split(',') }
            .map { it[0].toInt() to it[1].toInt() }
    }

    private fun populateGrid(bytes: Set<Pair<Int, Int>>) {
        for (x in grid.indices) {
            for (y in grid[0].indices) {
                grid[x][y] = if (x to y in bytes) '#' else '.'
            }
        }
    }

    private fun bestPathLength(): Long {
        val dist = mutableMapOf(start to 0L)
        var points = setOf(start)
        var n = 0L

        while (points.isNotEmpty() && !points.contains(end)) {
            n++
            points = points
                .flatMap { it.neighbours() }
                .filter { it.fitsDimensions(dimensions) }
                .filter { grid.at(it) == '.' }
                .filter { !dist.containsKey(it) }
                .toSet()

            points.forEach { dist[it] = n }
        }

        return dist[end]!!
    }

    override fun solve1(): Long? {
        val cutoff = if (isTestInput) 12 else 1024
        populateGrid(bytes.take(cutoff).toSet())
        return bestPathLength()
    }

    override fun solve2(): Any? {
        val firstFailure = bytes.indices.toList().binarySearchBy(0) { i ->
            populateGrid(bytes.take(i+1).toSet())
            try {
                printDebug("$i, ${bytes[i]}")
                bestPathLength()
                -1
            } catch (e: Exception) {
                1
            }
        }.unaryMinus().minus(1)

        return bytes[firstFailure].toList().joinToString(",")
    }
}