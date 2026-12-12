package adventOfCode2026

import utils.Grid.Vect
import utils.Grid.div
import utils.Grid.minus
import utils.Grid.plus
import utils.Grid.times
import utils.Grid.unaryMinus
import kotlin.collections.filterNot

class Day07 : Puzzle(7) {

    override fun solve1(): String? {
        val result = search("SHOVEL")

        return result?.toList()?.joinToString(",")
    }

    override fun solve2(): String? {
        val v = Volcano(inputLines())
        val target = "SHOVEL"

        printDebug("connections: ${v.connections[target]}")
        printDebug("connections with coordinates: ${v.connections[target]?.filterKeys { v.coordinates.containsKey(it) }}")

        return null
    }

    class Volcano(input: Array<String>) {
        data class Coordinate(val name: String, val point: Vect)
        data class Connection(val from: String, val to: String, val vect: Vect) {
            fun reverse() = Connection(to, from, -vect)
        }
        data class Midpoint(val mid: String, val sides: Set<String>)
        data class TripleConnection(val from: String, val to: String, val relation: TripleRelation)

        class Transform{
            fun bySides(vect1: Vect, vect2: Vect) = (vect1 + vect2) / 2
            fun bySideAndMid(vect1: Vect, vect2: Vect) = vect2 * 2 - vect1
        }
        data class TripleRelation(
            val pair1: Pair<String, String>,
            val pair2: Pair<String, String>,
            val transform: (Vect, Vect) -> Vect
        )

        val coordinates = mutableMapOf<String, Vect>()
        val connections = mutableMapOf<String, MutableMap<String, Connection>>()
        val tripleConnections = mutableMapOf<String, TripleConnection>()
        val triplesBySideAndMid = mutableMapOf<Pair<String, String>, Triple<String, String, String>>()
        val triplesBySides = mutableMapOf<Pair<String, String>, Triple<String, String, String>>()
        val triples = mutableMapOf<String, MutableSet<Midpoint>>()

        init {
            val (parsedCoordinates, parsedConnections, parsedTriples) = parse(input)
            coordinates.putAll(parsedCoordinates.associate { it.name to it.point })
            parsedConnections.forEach { addConnection(it) }
            parsedTriples.forEach { t ->
                val midpoint = Midpoint(t.second, setOf(t.first, t.third))
                t.toList().forEach { node ->
                    triples.getOrPut(node, { mutableSetOf() }).add(midpoint)
                }
            }

            val allTriples = parsedTriples + parsedTriples.map { Triple(it.third, it.second, it.first) }
            triplesBySideAndMid.putAll(allTriples.associateBy { it.first to it.second })
            triplesBySides.putAll(allTriples.associateBy { it.first to it.third })
            (allTriples.groupBy { it.first to it.second }.mapValues { it.value.map { it.third } }
                    + allTriples.groupBy { it.first to it.third }.mapValues { it.value.map { it.second } })
                .filter { it.value.size > 1 }
                .forEach { (_, group) ->
                    (0 until group.size).forEach { i ->
                        (i+1 until group.size).forEach { j ->
                            addConnection(Connection(group[i], group[j], Pair(0,0)))
                        }
                    }
            }
            for (c in connections.keys) {
                getDirectConnections(c).forEach { addConnection(Connection(c, it.key, it.value)) }
            }
            for (t in parsedTriples) {
                t.toList().map { addConnection(Connection(it, it, Pair(0,0))) }
            }
            parsedCoordinates.onEachIndexed { i, c1 ->
                parsedCoordinates.drop(i).forEach { c2 ->
                    addConnection(Connection(c1.name, c2.name, c2.point - c1.point))
                }
            }
        }

        fun addConnection(connection: Connection) {
            connections.getOrPut(connection.from, { mutableMapOf() }) += connection.to to connection
            connections.getOrPut(connection.to, { mutableMapOf() }) += connection.from to connection.reverse()
        }

        fun getDirectConnections(node: String, knownVectors: MutableMap<String, Vect> = mutableMapOf(node to Pair(0, 0))): MutableMap<String, Vect> {
            val directConnections = connections[node]?.filterNot { knownVectors.containsKey(it.key) } ?: mutableMapOf()
            directConnections.forEach { (target, relativeConnection) ->
                knownVectors[target] = knownVectors[node]!! + relativeConnection.vect
            }
            directConnections.mapNotNull {
                getDirectConnections(it.key, knownVectors)
            }
            return knownVectors
        }

//        fun getTripleConnections(node: String): List<TripleConnection> {
//            val nodeTriples = triples[node] ?: return emptyList()
//            nodeTriples.map { nodeTriple ->
//                if (nodeTriple.mid == node) {
//                    val sides = nodeTriple.sides.toList()
//                    val otherConnections = sides.map { connections[it]!!}
//                    val commonConnections = otherConnections.map { it.keys.toSet() }.reduce { a, b -> a.intersect(b) }
//                    commonConnections.forEach { commonNode ->
//                        val v = connections[commonNode]!![sides.first()]!!.vect + connections[commonNode]!![sides.last()]!!.vect
//                        addConnection(Connection(commonNode, node, v))
//                    }
//                    val commonTriples = sides.map { triples[it]!!.toSet() }.reduce { a, b -> a.intersect(b) }
//
//                }
//            }
//        }

        fun parse(lines: Array<String>): Triple<List<Coordinate>, List<Connection>, List<Triple<String, String, String>>> {
            val coordinates = mutableListOf<Coordinate>()
            val connections = mutableListOf<Connection>()
            val mids = mutableListOf<Triple<String, String, String>>()

            for (line in lines) {
                with (line) {
                    when {
                        matches(coordRE) -> {
                            val (_, loc, x, y) = coordRE.matchEntire(line)!!.groups.map { it!!.value }
                            val p = Pair(x.toInt(), y.toInt())
                            coordinates += Coordinate(loc, p)
                        }
                        matches(vectRE) -> {
                            val (_, loc2, x, y, loc1) = vectRE.matchEntire(line)!!.groups.map { it!!.value }
                            val v = Pair(x.toInt(), y.toInt())
                            connections += Connection(loc1, loc2, v)
                        }
                        matches(midRE) -> {
                            val (_, mid, loc1, loc2) = midRE.matchEntire(line)!!.groups.map { it!!.value }
                            mids += Triple(loc1, mid, loc2)
                        }
                        else -> throw IllegalArgumentException("Unknown line: $line")
                    }
                }
            }
            return Triple(coordinates, connections, mids)
        }

        companion object {
            val coordRE = Regex("""(\w+) is at ([+-]?\d+),([+-]?\d+)""")
            val vectRE = Regex("""(\w+) is ([+-]?\d+),([+-]?\d+) from (\w+)""")
            val midRE = Regex("""(\w+) is between (\w+) and (\w+)""")
        }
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
            printDebug("added coords: ${coords.filterKeys { nextStepPoints.contains(it) }}")
            if (nextStepPoints.isEmpty()) {
                if (debug) {
                    printDebug("coords: ${coords.entries}")
                    printDebug("vectors left ${vectors.filterValues { it.isNotEmpty() }.entries}")
                    printDebug("middles left: ${middles.filterValues { it.isNotEmpty() }.entries}")
                }
                printDebug("!! $target not found\n\n")
                break
            }
        }

        return coords[target]?.also { printDebug("!! $target found at $it\n\n") }
    }

    fun searchBackwards(target: String): Vect? {
        val (coords, vectors, middles) = parse(inputLines())

        fun findConnections(node: String, knownVectors: MutableMap<String, Vect> = mutableMapOf(node to Pair(0, 0))): MutableMap<String, Vect> {
            val connections = vectors[node]?.filterNot { knownVectors.containsKey(it.key) } ?: mutableMapOf()
            connections.forEach { (target, relativeVect) ->
                knownVectors[target] = knownVectors[node]!! + relativeVect
            }
            printDebug("node: $node, connections: $connections, knownVectors: ${knownVectors.filterKeys { connections.containsKey(it) }}")
            connections.mapNotNull {
                findConnections(it.key, knownVectors)
            }
            return knownVectors
        }

        fun getCommonTriples(connections1: Map<String, Vect>, connections2: Map<String, Vect>): Set<Triple<String, String, String>> {
            val triples1 = connections1.map { middles[it.key] ?: mutableSetOf() }.fold(mutableSetOf<Triple<String, String, String>>(), { acc, triples ->
                acc.addAll(triples)
                acc
            })
            val triples2 = connections2.map { middles[it.key] ?: mutableSetOf() }.fold(mutableSetOf<Triple<String, String, String>>(), { acc, triples ->
                acc.addAll(triples)
                acc
            })
            return triples1.intersect(triples2)
        }

        fun findConnectionsThroughTriples(node: String, knownNodes: Set<String> = setOf(node)): MutableMap<String, Vect> {
            val triples = middles[node]
            val connections = mutableMapOf(node to Pair(0, 0))

            fun findConnectionsRecursively(innerNode: String): MutableMap<String, Vect> {
                val innerConnections = findConnections(innerNode)
                innerConnections
                    .filterNot { it.key in knownNodes }
                    .entries
                    .forEach { (con, vec) ->
                        findConnectionsThroughTriples(con, knownNodes + innerConnections.keys)
                            .filterNot { it.key in knownNodes }
                            .forEach { newCon, newVec ->
                                innerConnections[newCon] = vec + newVec
                            }
                    }
                return innerConnections
            }

            triples?.forEach { triple ->
                if (node == triple.second) {
                    // mid
                    printDebug("mid: $node, $triple // seen: $knownNodes")
                    val connections1 = findConnectionsRecursively(triple.first)
                    val connections2 = findConnectionsRecursively(triple.third)
                    val commonTriples = getCommonTriples(connections1, connections2)
                    commonTriples
                        .filterNot { it.second == node }
                        .filter { it.second != triple.first && it.second != triple.third }
                        .map {
                            if (it.first in connections1.keys && it.third in connections2.keys) {
                                connections[it.second] = (connections1[it.first]!! + connections2[it.third]!!) / 2
                            } else if (it.first in connections2.keys && it.third in connections1.keys) {
                                connections[it.second] = (connections2[it.first]!! + connections1[it.third]!!) / 2
                            } else { throw IllegalArgumentException("No connections found") }
                        }

                    printDebug("connections1: $connections1, connections2: $connections2, commonTriples $commonTriples, newConnections $connections")
                } else {
                    // side
                    printDebug("side: $node, $triple // seen: $knownNodes")
                    val (from, to) = if (node == triple.third) { triple.first to triple.third } else { triple.third to triple.first }
                    val connections1 = findConnectionsRecursively(from)
                    val connections2 = findConnectionsRecursively(triple.second)
                    val commonTriples = getCommonTriples(connections1, connections2)
                    commonTriples
                        .filterNot { it.first == node || it.third == node }
                        .filterNot { to == triple.first || to == triple.third }
                        .map {
                            if (it.first in connections1.keys && it.second in connections2.keys) {
                                connections[it.third] = connections2[it.second]!! * 2 - connections1[it.first]!!
                            } else if (it.third in connections1.keys && it.second in connections2.keys) {
                                connections[it.first] = connections2[it.second]!! * 2 - connections1[it.third]!!
                            } else { throw IllegalArgumentException("No connections found") }
                        }
                    printDebug("connections1: $connections1, connections2: $connections2, commonTriples $commonTriples, newConnections $connections")
                }
            }
            return connections
        }

        var connections = mapOf(target to Pair(0, 0))

        repeat(2) {
            val newConnections = mutableMapOf<String, Vect>()

            connections.forEach { (connection, baseVect) ->
                findConnections(connection).forEach { (newConn, v) ->
                    newConnections[newConn] = baseVect + v
                }
            }

            printDebug("direct connections #$it: $newConnections")

            newConnections.forEach { (connection, baseVect) ->
            findConnectionsThroughTriples(connection).forEach { (newConn, v) ->
                newConnections[newConn] = baseVect + v }
            }

            connections = newConnections// - connections
            printDebug("connections #$it: $newConnections")

            newConnections.mapNotNull { con -> coords[con.key]?.let { println("!!! connection: $con to coord $it") } }
        }
        
        return null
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

    val coordRE = Regex("""(\w+) is at ([+-]?\d+),([+-]?\d+)""")
    val vectRE = Regex("""(\w+) is ([+-]?\d+),([+-]?\d+) from (\w+)""")
    val midRE = Regex("""(\w+) is between (\w+) and (\w+)""")
}
