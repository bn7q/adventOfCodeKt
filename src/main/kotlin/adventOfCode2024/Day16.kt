package adventOfCode2024

import utils.Grid.Direction
import utils.Grid.Direction.*
import utils.Grid.at
import utils.Grid.findChar
import utils.Grid.plus
import kotlin.Long.Companion.MAX_VALUE

class Day16 : Puzzle(16) {
    private val stepScore = 1
    private val rotateScore = 1000

    private val grid by lazy { inputCharArrays() }
    private val start by lazy { grid.findChar('S')!! }
    private val end by lazy { grid.findChar('E')!! }

    private val points = mutableListOf<Pair<Int, Int>>()
    private val bestScores = mutableMapOf<Pair<Int, Int>, Scores>()

    data class Scores(
        val l: Long,
        val r: Long,
        val u: Long,
        val d: Long,
    ) {
        constructor(): this(MAX_VALUE, MAX_VALUE, MAX_VALUE, MAX_VALUE)

        fun update(other: Scores) = Scores(
            minOf(this.l, other.l),
            minOf(this.r, other.r),
            minOf(this.u, other.u),
            minOf(this.d, other.d),
        )
    }

    private fun Scores.at(direction: Direction) = when (direction) {
        LEFT -> this.l
        RIGHT -> this.r
        UP -> this.u
        DOWN -> this.d
    }

    private fun Scores.best() = entries.minOf { this.at(it) }

    private fun calcScores(direction: Direction, score: Long): Scores {
        val map = mapOf(
            direction to score,
            direction.rotate(true) to score + rotateScore,
            direction.rotate(false) to score + rotateScore,
            direction.opposite() to score + 2 * rotateScore,
        )
        return Scores(
            l = map[LEFT]!!,
            r = map[RIGHT]!!,
            u = map[UP]!!,
            d = map[DOWN]!!
        )
    }

    override fun solve1(): Long? {
        points.add(start)
        bestScores[start] = calcScores(RIGHT, 0)

        while (points.isNotEmpty()) {
            val nextPoints = points.flatMap { point ->
                Direction.entries
                    .mapNotNull { d ->
                        val newPoint = point + d.d
                        if (grid.at(newPoint) != '#') {
                            val currScores = bestScores[newPoint] ?: Scores()
                            val newScores = (currScores).update(calcScores(d, bestScores[point]!!.at(d) + 1))
                            if (newScores != currScores) {
                                bestScores[newPoint] = newScores
                                newPoint
                            } else {
                                null
                            }
                        } else {
                            null
                        }
                    }
            }
            points.clear()
            points.addAll(nextPoints)
        }

        return bestScores[end]!!.best()
    }

    override fun solve2(): Long? {
        var paths = Direction.entries
            .map { it to bestScores[end]!!.at(it) }
            .groupBy { it.second }
            .minBy { it.key }
            .value
            .map { end to it.first }
            .toSet()

        val bestPaths = mutableSetOf(end)

        while (paths.isNotEmpty()) {
            val previousPaths = paths
                .flatMap { path ->
                    Direction.entries.mapNotNull { d->
                        val (point, dNext) = path
                        val previousPoint = point + d.opposite().d
                        val routeScore = bestScores[previousPoint]?.at(d)
                        if ( routeScore != null && calcScores(d, routeScore + 1).at(dNext) == bestScores[point]!!.at(dNext)) {
                            previousPoint to d
                        } else {
                            null
                        }
                    }
                }
                .toSet()
                .minus(paths)
            bestPaths.addAll(paths.unzip().first)
            paths = previousPaths
        }

        for (x in grid.indices){
            for (y in grid[x].indices){
                if (x to y in bestPaths){
                    print('O')
                } else {
                    print(grid[x][y])
                }
            }
            println()
        }

        return bestPaths.size.toLong()
    }
}