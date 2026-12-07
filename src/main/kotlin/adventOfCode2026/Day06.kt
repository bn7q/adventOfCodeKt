package adventOfCode2026

import utils.Grid.div
import utils.Grid.minus
import utils.Grid.plus
import utils.Grid.times
import kotlin.math.sqrt

class Day06 : Puzzle(6) {
    override fun solve1(): Int {
        val connections = getConnections(inputLines())
        val halfLength = (sqrt(connections.count().toDouble()).toInt()+1)/2
        printDebug("Half length: $halfLength")
        var pointer = connections.filter { it.value.size == 2 }.keys.first()
        printDebug("Corner: $pointer")

        var previousSteps = setOf<Int>()
        repeat(halfLength-1) {
            val stepConnections = (connections[pointer]!! - previousSteps)
            printDebug("Steps: $stepConnections")
            pointer = stepConnections.map { connections[it]!! }.reduce { a, b -> a.intersect(b) }.minus(pointer).first()
            previousSteps = stepConnections
        }

        return pointer
    }

    override fun solve2(): String {
        val connections = getConnections(inputLines())

        val corner = connections.filter { it.value.size == 2 }.keys.first()
        val tempCoordinates = mutableMapOf(corner to Pair(0, 0))
        printDebug("Corner: $corner")

        var diag = mutableListOf(corner)
        while (tempCoordinates.size < connections.count()) {
            val nexDiag = mutableListOf<Int>()
            val newTopBorder = connections[diag.first()]!!
                .filterNot { it in tempCoordinates }
                .filter { connections[it]!!.size < 4 }
                .firstOrNull()

            val newLeftBorder = connections[diag.last()]!!
                .filterNot { it in tempCoordinates }
                .filter { connections[it]!!.size < 4 }
                .minus(newTopBorder)
                .firstOrNull()

            diag.windowed(2).forEach { points ->
                val newPoint = points
                    .map { connections[it]!! }
                    .reduce { a, b -> a.intersect(b) }
                    .filterNot { it in tempCoordinates }
                    .first()

                val nextCoord = points
                    .map { tempCoordinates[it]!! }
                    .reduce { a, b -> Pair(maxOf(a.first, b.first), maxOf(b.second, b.second)) }

                tempCoordinates[newPoint] = nextCoord
                nexDiag.addLast(newPoint)
                printDebug("points: ${points} -> $newPoint = $nextCoord")
            }
            newTopBorder?.takeIf { it != nexDiag.firstOrNull() }?.let {
                tempCoordinates[it] = tempCoordinates[diag.first()]!! + Pair(1, 0)
                nexDiag.addFirst(it)
                printDebug("points: ${diag.first()} -> $it = ${tempCoordinates[it]}")
            }
            newLeftBorder?.takeIf { it != nexDiag.lastOrNull() }?.let {
                tempCoordinates[it] = tempCoordinates[diag.last()]!! + Pair(0, 1)
                nexDiag.addLast(it)
                printDebug("points: ${diag.last()} -> $it = ${tempCoordinates[it]}")
            }

            diag = nexDiag
            printDebug("Diag: $diag")
        }

//        val realCoordinates = mapOf(1 to Pair(11,20), 2 to Pair(10,22), 3 to Pair(12,20))
        val realCoordinates = mapOf(1 to Pair(47,30), 2 to Pair(29,59), 3 to Pair(56,35))

        printDebug("1-3 temp: ${tempCoordinates[1]!! - tempCoordinates[3]!!}") // (9, 5)
        printDebug("2-1 temp: ${tempCoordinates[2]!! - tempCoordinates[1]!!}") // (18, -29)

        val dy = ((realCoordinates[1]!! - realCoordinates[3]!!)*2 - (realCoordinates[2]!! - realCoordinates[1]!!)) / 39
        val dx = ((realCoordinates[1]!! - realCoordinates[3]!!) - dy*5) / 9
        printDebug("dx = $dx, dy = $dy")

        printDebug(tempCoordinates[2026]!!)
        val tempVect = (tempCoordinates[2026]!! - tempCoordinates[1]!!)
        val realVect = dx * tempVect.first + dy * tempVect.second
        val coord = realCoordinates[1]!! + realVect

        return coord.toList().joinToString(",")
    }

    fun getConnections(lines: Array<String>): Map<Int, Set<Int>> {
        val connections = mutableMapOf<Int, Set<Int>>()
        lines.forEach { line ->
            val (fromString, toStringList) = line.split('-')
            val from = fromString.toInt()
            val toList = toStringList.split(',').map(String::toInt)
            toList.forEach { to ->
                connections[to] = connections.getOrDefault(to, emptySet()).plus(from)
                connections[from] = connections.getOrDefault(from, emptySet()).plus(to)
            }
        }
        return connections
    }
}
