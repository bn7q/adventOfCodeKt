package utils

import utils.plane.neighbours

object plane {
    enum class Direction(val d: Pair<Int, Int>) {
        UP(-1 to 0),
        DOWN(1 to 0),
        LEFT(0 to -1),
        RIGHT(0 to 1),
        ;
        fun opposite(): Direction {
            return when (this) {
                UP -> DOWN
                DOWN -> UP
                LEFT -> RIGHT
                RIGHT -> LEFT
            }
        }
    }

    fun Pair<Int, Int>.fitsDimensions(dimensions: Pair<Int, Int>): Boolean {
        val (x,y) = this
        val (xMax,yMax) = dimensions
        return x in 0..<xMax && y in 0 ..<yMax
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