package adventOfCode2026

import utils.Grid.Vect
import utils.Grid.Direction
import utils.Grid.at
import utils.Grid.dimensions
import utils.Grid.findAll
import utils.Grid.fitsDimensions
import utils.Grid.neighbours
import utils.Grid.plus
import java.util.PriorityQueue
import kotlin.math.min

class Day10 : Puzzle(10) {
    override fun solve1(): Long? {
        val grids = input.split("\n\n").map { it.split("\n").map { line -> line.toCharArray() }.toTypedArray() }

        val result = grids.map { grid ->
            val robots = grid.findAll(ROBOT)
            robots.map { robot ->
                val visited = mutableSetOf(robot)
                var places = setOf(robot)
                var steps = 0
                loop@ while (places.isNotEmpty()) {
                    steps++
                    val newSteps = places
                        .flatMap { it.neighbours() }
                        .toSet()
                        .filter { it.fitsDimensions(grid.dimensions()) }
                        .filter { !visited.contains(it) }
                        .mapNotNull { when(grid.at(it)) {
                            PATH -> it
                            SHELTER -> break@loop
                            else -> null
                        } }

                    visited.addAll(newSteps)
                    places = newSteps.toSet()
                }
                steps
            }.sum().toLong()
        }.reduce { a, b -> a * b }

        return result
    }

    override fun solve2(): Long? {
        val grids = input.split("\n\n").map { it.split("\n").map { line -> line.toCharArray() }.toTypedArray() }

        val result = grids.map { grid ->
            val baseCosts = assignCosts(grid)
            fun baseCostOf(move: List<Vect>) = move.map { baseCosts[it]!! }.max()

            val robots = grid.findAll(ROBOT)
            val knownPaths = mutableMapOf(robots to 0)
            val costs = mutableMapOf(robots to 0)
            val moves = PriorityQueue<Pair<Int, List<Vect>>>(compareBy { it.first })
            moves.add( baseCostOf(robots) to robots )
            var steps = 0

            while (moves.isNotEmpty()) {
                val current = moves.poll().second
                if (baseCostOf(current) == 0) {
                    steps = knownPaths[current]!!
                    break
                }

                val newMoves = Direction.entries.map { move -> current.map { it + move.d } }
                    .map { tryMove ->
                        current.zip(tryMove).map { (current, potential) ->
                            if (grid.at(potential) == WALL) {
                                current
                            } else {
                                potential
                            }
                        }
                    }
                    .filter { it != current }

                newMoves.forEach { newMove ->
                    val tentativePathScore = knownPaths[current]!! + 1
                    if (tentativePathScore < knownPaths.getOrDefault(newMove, Int.MAX_VALUE)) {
                        knownPaths[newMove] = tentativePathScore
                        costs[newMove] = baseCostOf(newMove) + tentativePathScore
                        moves.add(costs[newMove]!! to newMove)
                    }
                }
            }
            steps.also { printDebug(it) }
        }.reduce { a, b -> a * b }

        return result.toLong()
    }

    fun assignCosts(grid: Array<CharArray>): Map<Vect, Int> {
        val shelters = grid.findAll(SHELTER)
        val costs = shelters.associateWith { 0 }.toMutableMap()
        shelters.map { shelter ->
            val visited = mutableSetOf(shelter)
            var places = setOf(shelter)
            var steps = 0
            loop@ while (places.isNotEmpty()) {
                steps++
                val newSteps = places
                    .flatMap { it.neighbours() }
                    .toSet()
                    .filter { !visited.contains(it) }
                    .filter { grid.at(it) != WALL }
                costs.putAll(newSteps.associateWith { min(costs.getOrDefault(it, steps), steps) })

                visited.addAll(newSteps)
                places = newSteps.toSet()
            }
            steps
        }
        return costs
    }

    companion object {
        val ROBOT = '@'
        val WALL = '#'
        val PATH = '.'
        val SHELTER = 'S'
    }
}
