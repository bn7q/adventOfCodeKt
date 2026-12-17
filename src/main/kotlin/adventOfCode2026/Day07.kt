package adventOfCode2026

import utils.Grid.Vect
import utils.Grid.div
import utils.Grid.minus
import utils.Grid.plus
import utils.Grid.times
import utils.Grid.unaryMinus
import kotlin.collections.filterNot
import kotlin.collections.set
import org.ejml.simple.SimpleMatrix
import kotlin.math.roundToLong

class Day07 : Puzzle(7) {

    override fun solve1(): String? {
        val result = search("SHOVEL")

        return result?.toList()?.joinToString(",")
    }

    override fun solve2(): String? {
        val target = "X"
        val equations = parseToEquations(inputLines())

        val pointsIdx = equations.flatMap { it.first.keys }.toSet().mapIndexed { index, place -> place to index }.toMap()
        val relations = SimpleMatrix(equations.size, pointsIdx.size)
        val componentX = SimpleMatrix(equations.size, 1)
        val componentY = SimpleMatrix(equations.size, 1)
        equations.forEachIndexed { i, (coefs, rhs) ->
            coefs.forEach { (point, coef) -> relations[i, pointsIdx[point]!!] = coef.toDouble() }
            componentX[i, 0] = rhs.first.toDouble()
            componentY[i, 0] = rhs.second.toDouble()
        }

        val targetCol = pointsIdx[target]!!
        val targetX = relations.pseudoInverse().mult(componentX)[targetCol, 0].roundToLong()
        val targetY = relations.pseudoInverse().mult(componentY)[targetCol, 0].roundToLong()

        return Pair(targetX, targetY).toList().joinToString(",")
    }

    fun search(target: String): Vect? {
        val (coords, vectors, middles) = parse(inputLines())
        printDebug("coords: ${coords.entries}")
        printDebug("vectors: ${vectors.entries}")
        printDebug("middles: ${middles.entries}")

        var stepPoints = coords.keys.toSet()
        while (target !in stepPoints) {
            val nextStepPoints = mutableSetOf<String>()
            stepPoints.forEach { point ->
                vectors[point]
                    ?.filterNot { coords.containsKey(it.key) }
                    ?.filterNot { nextStepPoints.contains(it.key) }
                    ?.forEach { (destination, vector) ->
                        coords[destination] = coords[point]!! + vector
                        nextStepPoints.add(destination)
                    }

                middles[point]?.forEach { (point1, middle, point2) ->
                    if (middle !in coords && point1 in coords && point2 in coords) {
                        coords[middle] = (coords[point1]!! + coords[point2]!!) / 2
                        nextStepPoints.add(middle)
                    } else if (point2 !in coords && middle in coords && point1 in coords) {
                        coords[point2] = coords[point1]!! + (coords[middle]!! - coords[point1]!!) * 2
                        nextStepPoints.add(point2)
                    } else if (point1 !in coords && middle in coords && point2 in coords) {
                        coords[point1] = coords[point2]!! + (coords[middle]!! - coords[point2]!!) * 2
                        nextStepPoints.add(point1)
                    }
                }
            }
            stepPoints = nextStepPoints
            printDebug("added coords: ${coords.filterKeys { nextStepPoints.contains(it) }}")
            if (nextStepPoints.isEmpty()) {
                printDebug("!! $target not found\n\n")
                break
            }
        }

        return coords[target]?.also { printDebug("!! $target found at $it\n\n") }
    }

    fun parse(lines: Array<String>): Triple<MutableMap<String, Vect>, MutableMap<String, MutableMap<String, Vect>>, MutableMap<String, MutableSet<Triple<String, String, String>>>> {
        val coords = mutableMapOf<String, Vect>()
        val vectors = mutableMapOf<String, MutableMap<String, Vect>>()
        val mids = mutableMapOf<String, MutableSet<Triple<String, String, String>>>()

        for (line in lines) {
            with (line) {
                when {
                    matches(coordRE) -> {
                        val (_, loc, x, y) = coordRE.matchEntire(line)!!.groups.map { it!!.value }
                        val p = Pair(x.toInt(), y.toInt())
                        coords[loc] = p
                    }
                    matches(vectRE) -> {
                        val (_, loc2, x, y, loc1) = vectRE.matchEntire(line)!!.groups.map { it!!.value }
                        val v = Pair(x.toInt(), y.toInt())
                        vectors.getOrPut(loc1, { mutableMapOf() } ).also { it[loc2] = v }
                        vectors.getOrPut(loc2, { mutableMapOf() } ).also { it[loc1] = -v }
                    }
                    matches(midRE) -> {
                        val (_, mid, loc1, loc2) = midRE.matchEntire(line)!!.groups.map { it!!.value }
                        mids.getOrPut(loc1, { mutableSetOf() } ).also { it.add(Triple(loc1, mid, loc2)) }
                        mids.getOrPut(loc2, { mutableSetOf() } ).also { it.add(Triple(loc1, mid, loc2)) }
                        mids.getOrPut(mid, { mutableSetOf() } ).also { it.add(Triple(loc1, mid, loc2)) }
                    }
                    else -> throw IllegalArgumentException("Unknown line: $line")
                }
            }
        }
        return Triple(coords, vectors, mids)
    }

    fun parseToEquations(lines: Array<String>): List<Pair<Map<String, Int>, Vect>> {
        val equations = mutableListOf<Pair<Map<String, Int>, Vect>>()
        for (line in lines) {
            with (line) {
                when {
                    matches(coordRE) -> {
                        val (_, loc, x, y) = coordRE.matchEntire(line)!!.groups.map { it!!.value }
                        val p = Pair(x.toInt(), y.toInt())
                        equations.add(mapOf(loc to 1) to p)
                    }
                    matches(vectRE) -> {
                        val (_, loc2, x, y, loc1) = vectRE.matchEntire(line)!!.groups.map { it!!.value }
                        val v = Pair(x.toInt(), y.toInt())
                        equations.add(mapOf(loc1 to -1, loc2 to 1) to v)
                    }
                    matches(midRE) -> {
                        val (_, mid, loc1, loc2) = midRE.matchEntire(line)!!.groups.map { it!!.value }
                        equations.add(mapOf(loc1 to 1, loc2 to 1, mid to -2) to Pair(0,0))
                    }
                    else -> throw IllegalArgumentException("Unknown line: $line")
                }
            }
        }
        return equations
    }

    val coordRE = Regex("""(\w+) is at ([+-]?\d+),([+-]?\d+)""")
    val vectRE = Regex("""(\w+) is ([+-]?\d+),([+-]?\d+) from (\w+)""")
    val midRE = Regex("""(\w+) is between (\w+) and (\w+)""")
}
