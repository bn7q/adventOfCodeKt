package adventOfCode2026

import utils.Grid.at
import utils.Grid.dimensions
import utils.Grid.fitsDimensions
import utils.Grid.plus
import utils.Grid.rotate
import kotlin.math.min

class Day03 : Puzzle(3) {
    val TREE = '#'

    override fun solve1(): Long {
        var squares = 0L
        val grid = inputCharArrays()
        val (X, Y) = grid.dimensions()

        grid.forEachIndexed { x, line ->
            line.forEachIndexed { y, space ->
                if (space == TREE) {
                    (1..<min(Y - y, X - x)).forEach { delta ->
                        if (line[y + delta] == TREE &&
                            grid[x + delta][y] == TREE &&
                            grid[x + delta][y + delta] == TREE
                        ) {
                            squares++
                        }
                    }
                }
            }
        }

        return squares
    }

    override fun solve2(): Long {
        var squares = 0L
        val grid = inputCharArrays()
        val (X, Y) = grid.dimensions()

        grid.forEachIndexed { x, line ->
            line.forEachIndexed { y, space ->
                if (space == TREE) {
                    val corner = Pair(x, y)
                    (1..<min(Y - y, X - x)).forEach { dy ->
                        (0..listOf(X - x, y).min())
                            .takeWhile { dx -> (corner + Pair(dx, dy) + Pair(dx, dy).rotate()).fitsDimensions(grid.dimensions()) }
                            .forEach { dx ->
                                val delta = Pair(dx, dy)
                                printDebug("$corner -> $delta -> ${delta.rotate()}")
                                if (grid.at(corner + delta) == TREE &&
                                    grid.at(corner + delta.rotate()) == TREE &&
                                    grid.at(corner + delta + delta.rotate()) == TREE
                                ) {
                                    squares++
                                    printDebug(
                                        "square: $corner, ${corner + delta}, ${corner + delta.rotate()}, ${corner + delta + delta.rotate()}",
                                    )
                                }
                            }
                    }
                }
            }
        }

        return squares
    }
}
