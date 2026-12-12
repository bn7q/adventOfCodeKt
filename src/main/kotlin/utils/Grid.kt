package utils

import utils.Grid.Direction.DOWN
import utils.Grid.Direction.LEFT
import utils.Grid.Direction.RIGHT
import utils.Grid.Direction.UP

object Grid {
    typealias Vect = Pair<Int, Int>

    enum class Direction(
        val d: Pair<Int, Int>,
    ) {
        UP(-1 to 0),
        DOWN(1 to 0),
        LEFT(0 to -1),
        RIGHT(0 to 1),
        ;

        fun opposite(): Direction =
            when (this) {
                UP -> DOWN
                DOWN -> UP
                LEFT -> RIGHT
                RIGHT -> LEFT
            }

        fun rotate(clockwise: Boolean = true): Direction {
            if (clockwise) {
                return when (this) {
                    UP -> RIGHT
                    DOWN -> LEFT
                    LEFT -> UP
                    RIGHT -> DOWN
                }
            } else {
                return when (this) {
                    UP -> LEFT
                    DOWN -> RIGHT
                    LEFT -> DOWN
                    RIGHT -> UP
                }
            }
        }
    }

    operator fun Pair<Int, Int>.plus(other: Pair<Int, Int>): Pair<Int, Int> = Pair(this.first + other.first, this.second + other.second)

    operator fun Pair<Int, Int>.minus(other: Pair<Int, Int>): Pair<Int, Int> = Pair(this.first - other.first, this.second - other.second)

    operator fun Pair<Int, Int>.unaryMinus(): Pair<Int, Int> = Pair(-this.first, -this.second)

    operator fun Pair<Int, Int>.times(a: Int)  = Pair(this.first * a, this.second * a)

    operator fun Pair<Int, Int>.div(a: Int)  = Pair(this.first / a, this.second / a)

    fun Pair<Int, Int>.rotate(clockwise: Boolean = true): Pair<Int, Int> {
        if (clockwise) {
            return Pair(this.y(), -this.x())
        } else {
            return Pair(-this.y(), this.x())
        }
    }

    fun <T> Array<Array<T>>.dimensions(): Pair<Int, Int> = this.size to this[0].size

    fun Array<CharArray>.dimensions(): Pair<Int, Int> = this.size to this[0].size

    fun Array<IntArray>.dimensions(): Pair<Int, Int> = this.size to this[0].size

    fun Array<CharArray>.findChar(c: Char): Pair<Int, Int>? {
        for (x in this.indices) {
            for (y in this[0].indices) {
                if (this[x][y] == c) return x to y
            }
        }
        return null
    }

    fun Array<CharArray>.findAll(c: Char): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        for (x in this.indices) {
            for (y in this[0].indices) {
                if (this[x][y] == c) result.addLast(x to y)
            }
        }
        return result
    }

    fun <T> Array<Array<T>>.find(predicate: (T) -> Boolean): Pair<Int, Int>? {
        val result = mutableListOf<Pair<Int, Int>>()
        for (x in this.indices) {
            for (y in this[0].indices) {
                if (predicate(this[x][y])) return x to y
            }
        }
        return null
    }

    fun <T> Array<Array<T>>.findAll(predicate: (T) -> Boolean): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        for (x in this.indices) {
            for (y in this[0].indices) {
                if (predicate(this[x][y])) result.addLast(x to y)
            }
        }
        return result
    }

    fun Array<CharArray>.at(p: Pair<Int, Int>) = this[p.first][p.second]

    fun <T> Array<Array<T>>.at(p: Vect) = this[p.first][p.second]

    fun Array<CharArray>.toTableString(): String = this.joinToString("\n") { it.joinToString("") }

    fun <T> Array<Array<T>>.toTableString(): String = this.joinToString("\n") { it.joinToString("") }

    fun <N : Number> Pair<N, N>.x() = this.first

    fun <N : Number> Pair<N, N>.y() = this.second

    fun Pair<Int, Int>.fitsDimensions(dimensions: Pair<Int, Int>): Boolean {
        val (x, y) = this
        val (xMax, yMax) = dimensions
        return x in 0..<xMax && y in 0..<yMax
    }

    fun Pair<Int, Int>.neighbours(withDiag: Boolean = false): List<Pair<Int, Int>> {
        val (x,y) = this
        val direct = listOf(
            Pair(x-1, y),
            Pair(x+1, y),
            Pair(x, y-1),
            Pair(x, y+1),
        )

        return if (withDiag) {
            direct + listOf(
                Pair(x-1, y-1),
                Pair(x-1, y+1),
                Pair(x+1, y-1),
                Pair(x+1, y+1),
            )
        } else {
            direct
        }
    }
}
