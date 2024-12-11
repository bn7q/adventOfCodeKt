package adventOfCode2024

import utils.plane.fitsDimensions
import utils.plane.neighbours

class Day10 : Puzzle(10) {
    private fun getHeads(field: Array<Array<Int>>): List<Pair<Int, Int>> {
        val heads = mutableListOf<Pair<Int, Int>>()
        for (x in field.indices) {
            for (y in field[x].indices) {
                if (field[x][y] == 0) {
                    heads.add(x to y)
                }
            }
        }
        return heads
    }

    override fun solve1(): Long? {
        val field = inputIntArrays()
        val dimensions = field.size to field[0].size
        val heads = getHeads(field)

        var points = heads.withIndex().map { (i, d) -> d to setOf(i) }

        for (i in 1..9) {
            val map = mutableMapOf<Pair<Int, Int>, Set<Int>>()
            points.forEach { (coord, heads) ->
                coord.neighbours().forEach { neighbour ->
                    if (neighbour.fitsDimensions(dimensions) && field[neighbour.first][neighbour.second] == i) {
                        map[neighbour] = (map[neighbour] ?: setOf()).plus(heads)
                    }
                }
            }
            points = map.toList()
        }
        return points.unzip().second.map { it.size.toLong() }.sum()
    }

    override fun solve2(): Long? {
        val field = inputIntArrays()
        val dimensions = field.size to field[0].size
        val heads = getHeads(field)

        var points = heads.map { it to 1L }

        for (i in 1..9) {
            val map = mutableMapOf<Pair<Int, Int>, Long>()
            points.forEach { (coord, n) ->
                coord.neighbours().forEach { neighbour ->
                    if (neighbour.fitsDimensions(dimensions) && field[neighbour.first][neighbour.second] == i) {
                        map[neighbour] = (map[neighbour] ?: 0L) + n
                    }
                }
            }
            points = map.toList()
        }
        return points.unzip().second.sum()
    }
}