package adventOfCode2024

import utils.Grid.dimensions
import utils.Grid.fitsDimensions
import utils.Grid.y

class Day12 : Puzzle(12) {
    data class Region(
        val id: Int,
        val name: Char,
        val surface: Long,
        val perimeter: Long,
        val squares: Set<Pair<Int, Int>>,
    )

    private var board: Array<IntArray> = arrayOf()
    private val regions: MutableMap<Int, Region> = mutableMapOf()
    
    private fun init(grid: Array<CharArray>) {
        board = grid.mapIndexed { x, line ->
            line.mapIndexed { y, char -> x * grid.dimensions().y() + y }.toIntArray()
        }.toTypedArray()

        regions.putAll(
            grid.mapIndexed { x, line ->
                line.mapIndexed { y, char ->
                    Region( board[x][y],  char, 1, 4, setOf(Pair(x, y)))
                }
            }
                .flatten()
                .associateBy { it.id }
        )

    }

    private fun Region.merge(other: Region) {
        other.squares.forEach{(x, y) ->
            board[x][y] = this.id
        }

        regions[this.id] = Region(
            this.id,
            this.name,
            this.surface + other.surface,
            this.perimeter + other.perimeter - 2,
            this.squares.plus(other.squares)
        )

        regions.remove(other.id)
    }

    private fun tryMerge(a:Int, b:Int) {
        val regionA = regions[a]!!

        if (a == b) {
            regions[a] = regionA.copy(perimeter = regionA.perimeter - 2)
        } else {
            val regionB = regions[b]!!

            if (regionA.name == regionB.name) {
                regionA.merge(regionB)
            }
        }
    }

    override fun solve1(): Long? {
        val grid = inputCharArrays()
        val dimensions = grid.dimensions()
        init(grid)

        for (i in 0..<dimensions.first) {
            for (j in 0..<(dimensions.second-1)) {
                tryMerge(board[i][j], board[i][j+1])
            }
        }

        for (i in 0..<(dimensions.first-1)) {
            for (j in 0..<(dimensions.second)) {
                tryMerge(board[i][j], board[i+1][j])
            }
        }

//        println(regions)
//        board.forEach { println(it.map { it.toString() }) }

        return regions.map { it.value.surface * it.value.perimeter }.sum()
    }

    override fun solve2(): Long? {
        val discounts = mutableMapOf<Int, Long>()
        val dimensions = board.dimensions()

        for (i in 0..<(dimensions.first)) {
            var previous: Int? = null
            var previousBorderMinus: Boolean = false
            var previousBorderPlus: Boolean = false

            for (j in 0..<(dimensions.second)) {
                val current = board[i][j]

                val borderMinus = (!(i-1 to j).fitsDimensions(dimensions)) || board[i-1][j] != current
                val borderPlus = (!(i+1 to j).fitsDimensions(dimensions)) || board[i+1][j] != current

                if (current == previous) {
                    if (borderMinus && previousBorderMinus) {
                        discounts[current] = (discounts[current] ?: 0) + 1
                    }
                    if (borderPlus && previousBorderPlus) {
                        discounts[current] = (discounts[current] ?: 0) + 1
                    }
                }

                previousBorderMinus = borderMinus
                previousBorderPlus = borderPlus
                previous = current
            }
        }


        for (j in 0..<(dimensions.second)) {
            var previous: Int? = null
            var previousBorderMinus: Boolean = false
            var previousBorderPlus: Boolean = false

            for (i in 0..<(dimensions.first)) {
                val current = board[i][j]

                val borderMinus = !(i to j-1).fitsDimensions(dimensions) || board[i][j-1] != current
                val borderPlus = !(i to j+1).fitsDimensions(dimensions) || board[i][j+1] != current

                if (current == previous) {
                    if (borderMinus && previousBorderMinus) {
                        discounts[current] = (discounts[current] ?: 0) + 1
                    }
                    if (borderPlus && previousBorderPlus) {
                        discounts[current] = (discounts[current] ?: 0) + 1
                    }
                }

                previousBorderMinus = borderMinus
                previousBorderPlus = borderPlus
                previous = current
            }
        }
//        regions.forEach { println(" ${it.key}: ${it.value.surface} * (${it.value.perimeter} - ${(discounts[it.key]?:0L)}) ")}

        return regions.map { it.value.surface * (it.value.perimeter - (discounts[it.key]?:0L)) }.sum()
    }
}