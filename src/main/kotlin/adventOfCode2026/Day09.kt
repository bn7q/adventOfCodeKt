package adventOfCode2026

import utils.Grid.toTableString
import utils.Grid.Direction
import utils.Grid.Direction.UP
import utils.Grid.Direction.DOWN
import utils.Grid.Direction.LEFT
import utils.Grid.Direction.RIGHT
import utils.Grid.dimensions
import utils.Grid.Vect
import utils.Grid.at
import utils.Grid.findAll
import utils.Grid.fitsDimensions
import utils.Grid.neighbours
import utils.Grid.plus
import kotlin.collections.fold
import kotlin.collections.joinToString
import kotlin.math.max
import kotlin.math.min

class Day09 : Puzzle(9) {
    class Cell(val tile: Tile, var section: Int, var necessary: Set<Direction>, var available: Set<Direction>) {
        override fun toString(): String {
            return tile.toString()
        }
    }

    class Grid(charGrid: Array<CharArray>, val ignoreSections: Boolean = false) {
        val sections = mutableMapOf<Int, Set<Vect>>()
        val grid: Array<Array<Cell>> = charGrid.mapIndexed { i, row ->
            row.mapIndexed { j, char ->
                val tile = tilesByChar[char]!!
                val id = i*row.size + j
                if (tile != Tile.BLOCK) {
                    sections[id] = setOf(Pair(i, j))
                }
                Cell(tile, id, if (tile != Tile.DMG) { tile.directions } else emptySet(), if (tile == Tile.DMG) { tile.directions } else emptySet() )
            }.toTypedArray()
        }.toTypedArray()
        val dimensions = grid.dimensions()
        val loopSize = dimensions.first * dimensions.second - grid.findAll { it.tile == Tile.BLOCK }.size

        init {
            grid.forEachIndexed { i, row ->
                row.forEachIndexed { j, cell ->
                    val coord = Pair(i, j)
                    cell.necessary.fold(cell.section, {
                        id, direction -> connectSections(id, grid.at(coord + direction.d).section)
                    })
                    updateNeighbours(coord, cell)
                    if (cell.tile == Tile.DMG) {
                        updateAvailability(coord, cell)
                    }
                }
            }
        }

        fun updateNeighbours(coord: Vect, cell: Cell): List<Vect> {
            val updatedNeighbours = mutableListOf<Vect>()
            for (direction in Direction.entries) {
                val neighbourCoord = coord + direction.d
                if (!neighbourCoord.fitsDimensions(dimensions)) continue
                val neighbour = grid.at(neighbourCoord)
                if (neighbour.tile == Tile.DMG) {
                    if (direction in cell.necessary) neighbour.necessary += direction.opposite()
                    updateAvailability(neighbourCoord, neighbour)
                    updatedNeighbours += (neighbourCoord)
                }
            }
            return updatedNeighbours
        }

        fun updateAvailability(coord: Vect, cell: Cell): Set<Direction> {
            val available = cell.available.filter { direction ->
                val neighbour = getCell(coord + direction.d)
                neighbour?.let {
                    it.necessary.contains(direction.opposite()) ||
                            it.available.contains(direction.opposite()) &&
                            (ignoreSections || it.section != cell.section || sections[cell.section]!!.size == loopSize)
                } ?: false
            }.toSet()
            cell.available = available
            return available
        }

        fun connectSections(id1: Int, id2: Int): Int {
            if (id1 == id2) return id1
            val newId = min(id1, id2)
            val toUpdate = max(id1, id2)
            sections[newId] = sections[id1]!! + sections[id2]!!
            sections[toUpdate]!!.forEach { (x,y) -> grid[x][y].section = newId }
            sections.remove(toUpdate)
            return newId
        }

        fun getCell(coord: Vect): Cell? {
            return if (coord.fitsDimensions(dimensions)) { grid.at(coord) } else null
        }

        fun getTile(coord: Vect): Tile? {
            return if (coord.fitsDimensions(dimensions)) { grid.at(coord).tile } else null
        }

        fun setTile(coord: Vect, tile: Tile): List<Vect> {
            val id = tile.directions.fold(grid.at(coord).section, {
                id, direction -> connectSections(id, grid.at(coord + direction.d).section)
            })
            val cell = Cell(tile, id, tile.directions, emptySet())
            grid[coord.first][coord.second] = cell
            return updateNeighbours(coord, cell)
        }

        fun cost() =
            (0 ..< dimensions.first).flatMap { i ->
                (0 ..< dimensions.second).map { j ->
                    getTile(Pair(i, j))!!.cost * (1 + i + j * 1000)
                }
            }.sum()
    }

    override fun solve1(): Long? {
        val grid = Grid(inputCharArrays(), ignoreSections = true)
        var toCheck = grid.grid.findAll { it.tile == Tile.DMG }.toSet()

        while (toCheck.isNotEmpty()) {
            val modified = mutableSetOf<Vect>()
            for (point in toCheck) {
                val cell = grid.getCell(point)
                if (cell?.tile != Tile.DMG) continue
                if (cell.necessary.size == 2 || cell.available.size == 2) {
                    val directions = if (cell.necessary.size == 2) { cell.necessary } else { cell.available }
                    val fittingTile = tilesByDirection[directions.sorted()]!!
                    grid.setTile(point, fittingTile)
                    modified += point
                }
            }
            printDebug(grid.grid.toTableString() + "\n")
            toCheck = modified.flatMap { it.neighbours() }.toSet()
        }

        return grid.cost()
    }

    override fun solve2(): Long? {
        printDebug("------------")
        val grid = Grid(inputCharArrays())
        var toCheck = grid.grid.findAll { it.tile == Tile.DMG }.toSet()
        printDebug(grid.grid.toTableString() + "\n")

        var step = 1
        while (toCheck.isNotEmpty()) {
            val modified = mutableSetOf<Vect>()
            val updated = mutableSetOf<Vect>()
            for (point in toCheck) {
                val cell = grid.getCell(point)
                if (cell?.tile != Tile.DMG) continue
                if (cell.necessary.size == 2 || cell.available.size == 2) {
                    val directions = if (cell.necessary.size == 2) { cell.necessary } else { cell.available }
                    val fittingTile = tilesByDirection[directions.sorted()]!!
                    updated += grid.setTile(point, fittingTile)
                    modified += point
                }
            }
            printDebug(grid.grid.toTableString() + "\n")
            printDebug("Step ${step++}, DMG left: ${grid.grid.findAll { it.tile == Tile.DMG }.size} / ${grid.loopSize}\n")
//            printDebug(grid.grid.joinToString("\n") { it.map { ("  " + it.section.toString()).takeLast(2) }.joinToString("") }  + "\n")
            toCheck = modified.flatMap { it.neighbours() }.toSet() + updated

            if (toCheck.isEmpty()) {
                grid.grid.forEachIndexed { i, row ->
                    listOf(UP, DOWN).forEach { direction ->
                        val dirAvailableCells = row.mapIndexedNotNull { j, cell -> if (cell.available.contains(direction)) {Pair(i,j) to cell} else null }
                        if (dirAvailableCells.size == 1) {
                            val existingDirs = row.filter { it.tile != Tile.DMG }.count { it.necessary.contains(direction) }
                            if (existingDirs % 2 == 0) {
                                if (direction in dirAvailableCells.first().second.available) {
                                    dirAvailableCells.first().second.available -= direction
                                    updated += dirAvailableCells.first().first
                                }
                            } else {
                                if (direction !in dirAvailableCells.first().second.necessary) {
                                    dirAvailableCells.first().second.necessary += direction
                                    updated += dirAvailableCells.first().first
                                }
                            }
                        }
                    }
                }
                (0..<grid.dimensions.second).forEach { j ->
                    listOf(LEFT, RIGHT).forEach { direction ->
                        val dirAvailableCells = (0..<grid.dimensions.first).mapNotNull { i ->
                            val cell = grid.grid[i][j]
                            if (cell.available.contains(direction)) {Pair(i,j) to cell} else null
                        }
                        if (dirAvailableCells.size == 1) {
                            val existingDirs = (0..<grid.dimensions.first).count { i ->
                                val cell = grid.grid[i][j]
                                cell.tile != Tile.DMG && cell.necessary.contains(direction)
                            }
                            if (existingDirs % 2 == 0) {
                                if (direction in dirAvailableCells.first().second.available) {
                                    dirAvailableCells.first().second.available -= direction
                                    updated += dirAvailableCells.first().first
                                }
                            } else {
                                if (direction !in dirAvailableCells.first().second.necessary) {
                                    dirAvailableCells.first().second.necessary += direction
                                    updated += dirAvailableCells.first().first
                                }
                            }
                        }
                    }
                }
                toCheck = updated
            }

            if (toCheck.isEmpty() && step < 100) {
                toCheck = grid.grid.findAll { it.tile == Tile.DMG }.toSet()
                toCheck.forEach { grid.updateAvailability(it, grid.grid.at(it)) }
                printDebug("start again for all DMG")
            }
        }

        return grid.cost()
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