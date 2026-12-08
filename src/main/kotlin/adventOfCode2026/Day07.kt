package adventOfCode2026

import utils.Grid.div
import utils.Grid.minus
import utils.Grid.plus
import utils.Grid.times
import utils.Grid.unaryMinus

class Day07 : Puzzle(7) {

    override fun solve1(): String? {
        val result = search("SHOVEL")

        return result?.toList()?.joinToString(",")
    }

    override fun solve2(): String? {
        val result = search("X")

        return result?.toList()?.joinToString(",")
    }

    val coordRE = Regex("""(\w+) is at ([+-]?\d+),([+-]?\d+)""")
    val vectRE = Regex("""(\w+) is ([+-]?\d+),([+-]?\d+) from (\w+)""")
    val midRE = Regex("""(\w+) is between (\w+) and (\w+)""")

    fun parse(lines: Array<String>): Triple<MutableMap<String, Pair<Int, Int>>, MutableMap<String, MutableMap<String, Pair<Int, Int>>>, MutableMap<String, MutableSet<Triple<String, String, String>>>> {
        val coords = mutableMapOf<String, Pair<Int, Int>>()
        val vectors = mutableMapOf<String, MutableMap<String, Pair<Int, Int>>>()
        val mids = mutableMapOf<String, MutableSet<Triple<String, String, String>>>()

        for (line in lines) {
            with (line) {
                when {
                    matches(coordRE) -> {
                        val (_, loc, x, y) = coordRE.matchEntire(line)!!.groups.map { it!!.value }
                        val p = Pair(x.toInt(), y.toInt())
                        printDebug("coord: ($loc: $p)")
                        coords[loc] = p
                    }
                    matches(vectRE) -> {
                        val (_, loc2, x, y, loc1) = vectRE.matchEntire(line)!!.groups.map { it!!.value }
                        val v = Pair(x.toInt(), y.toInt())
                        printDebug("vect: ($loc1 -> $loc2 = $v)")
                        vectors.getOrPut(loc1, { mutableMapOf() } ).also { it[loc2] = v }
                        vectors.getOrPut(loc2, { mutableMapOf() } ).also { it[loc1] = -v }
                    }
                    matches(midRE) -> {
                        val (_, mid, loc1, loc2) = midRE.matchEntire(line)!!.groups.map { it!!.value }
                        printDebug("mid: ($mid -> $loc1, $loc2)")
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

    fun search(target: String): Pair<Int, Int>? {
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
                        if (debug) {
                            vectors[point]?.remove(destination)
                            vectors[destination]?.remove(point)
                        }
                    }

                middles[point]?.forEach { (point1, middle, point2) ->
                    if (middle !in coords && point1 in coords && point2 in coords) {
                        coords[middle] = (coords[point1]!! + coords[point2]!!) / 2
                        nextStepPoints.add(middle)
                        if (debug) {
                            middles[point1]?.remove(Triple(point1, middle, point2))
                            middles[middle]?.remove(Triple(point1, middle, point2))
                            middles[point2]?.remove(Triple(point1, middle, point2))
                        }
                    } else if (point2 !in coords && middle in coords && point1 in coords) {
                        coords[point2] = coords[point1]!! + (coords[middle]!! - coords[point1]!!) * 2
                        nextStepPoints.add(point2)
                        if (debug) {
                            middles[point1]?.remove(Triple(point1, middle, point2))
                            middles[middle]?.remove(Triple(point1, middle, point2))
                            middles[point2]?.remove(Triple(point1, middle, point2))
                        }
                    } else if (point1 !in coords && middle in coords && point2 in coords) {
                        coords[point1] = coords[point2]!! + (coords[middle]!! - coords[point2]!!) * 2
                        nextStepPoints.add(point1)
                        if (debug) {
                            middles[point1]?.remove(Triple(point1, middle, point2))
                            middles[middle]?.remove(Triple(point1, middle, point2))
                            middles[point2]?.remove(Triple(point1, middle, point2))
                        }
                    }
                }
            }
            stepPoints = nextStepPoints
            println("added coords: ${coords.filterKeys { nextStepPoints.contains(it) }}")
            if (nextStepPoints.isEmpty()) {
                if (debug) {
                    printDebug("coords: ${coords.entries}")
                    printDebug("vectors left ${vectors.filterValues { it.isNotEmpty() }.entries}")
                    printDebug("middles left: ${middles.filterValues { it.isNotEmpty() }.entries}")
                }
                break
            }
        }

        return coords[target]?.also { printDebug("!! $target found at $it\n\n") }
    }
}
