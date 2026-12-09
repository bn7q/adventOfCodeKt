package adventOfCode2026

import utils.Grid.toTableString
import utils.Grid.Direction
import utils.Grid.Direction.UP
import utils.Grid.Direction.DOWN
import utils.Grid.Direction.LEFT
import utils.Grid.Direction.RIGHT
import utils.Grid.dimensions
import utils.Grid.Vect
import utils.Grid.fitsDimensions
import utils.Grid.neighbours
import utils.Grid.plus

class Day09 : Puzzle(9) {
    class Grid(charGrid: Array<CharArray>) {
        val grid: Array<Array<Tile>> = charGrid.map { row -> row.map { char -> tilesByChar[char]!! }.toTypedArray() }.toTypedArray()
        val dimensions = grid.dimensions()

        fun getTile(coord: Vect): Tile? {
            return if (coord.fitsDimensions(dimensions)) { grid[coord.first][coord.second] } else null
        }

        fun setTile(coord: Vect, tile: Tile): Unit {
            grid[coord.first][coord.second] = tile
        }
    }

    override fun solve1(): Long? {
        val grid = Grid(inputCharArrays())
        printDebug(grid.grid.toTableString() + "\n")
        var toCheck = (0 ..< grid.dimensions.first).flatMap { i ->
            (0 ..< grid.dimensions.second).map { j ->
                Vect(i, j)
            }
        }.toSet()

        while (toCheck.isNotEmpty()) {
            val modified = mutableSetOf<Vect>()
            toCheck.forEach { point ->
                val tile = grid.getTile(point)
                if (tile == Tile.DMG) {
                    val necessaryDirections = mutableListOf<Direction>()
                    val availableDirections = Direction.entries.filter { direction ->
                        val neighbour = grid.getTile(point + direction.d)
                        val available = neighbour?.directions?.contains(direction.opposite()) ?: false
                        if (available && neighbour != Tile.DMG) {
                            necessaryDirections += direction
                        }
                        available
                    }
                    if (necessaryDirections.size == 2 || availableDirections.size == 2) {
                        val directions = if (necessaryDirections.size == 2) { necessaryDirections } else { availableDirections }
                        val fittingTile = tilesByDirection[directions.sorted()]!!
                        grid.setTile(point, fittingTile)
                        modified += point
                    }
                }
            }
            printDebug(grid.grid.toTableString() + "\n")
            toCheck = modified.flatMap { it.neighbours() }.filter { it.fitsDimensions(grid.dimensions) }.toSet()
        }

        val cost = (0 ..< grid.dimensions.first).flatMap { i ->
            (0 ..< grid.dimensions.second).map { j ->
                grid.getTile(Pair(i, j))!!.cost * (1 + i + j * 1000)
            }
        }.sum()

        return cost
    }

    override fun solve2(): Long? {
        return null
    }

    companion object {
        enum class Tile(val char: Char, val directions: Set<Direction>, val cost: Long) {
            BLOCK('#', setOf(), 0L),
            DMG('.', setOf(UP, DOWN, LEFT, RIGHT), 0),
            V('|', setOf(UP, DOWN), 2),
            H('-', setOf(LEFT, RIGHT), 3),
            DR('F', setOf(DOWN, RIGHT), 5),
            DL('7', setOf(DOWN, LEFT), 7),
            UR('L', setOf(UP, RIGHT), 11),
            UL('J', setOf(UP, LEFT), 13);

            override fun toString(): String {
                return char.toString()
            }
        }

        val tilesByChar = Tile.entries.associateBy { it.char }
        val tilesByDirection = Tile.entries.associateBy { it.directions.toList().sorted() }
    }
}