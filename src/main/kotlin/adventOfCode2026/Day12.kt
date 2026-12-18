package adventOfCode2026

import utils.Grid.Direction
import utils.Grid.at
import utils.Grid.dimensions
import utils.Grid.fitsDimensions
import utils.Grid.neighbours
import utils.Grid.plus
import utils.Grid.times

class Day12 : Puzzle(12) {
    override fun solve1(): Long? {
        val rooms = parse().associateBy{ it.name }
        val mundanePaths = rooms.mapValues { (_, room) -> getMundanePaths(room) }

        var recursivePaths = mundanePaths
        repeat(8) { i ->
            recursivePaths = rooms.mapValues { (_, room) -> getRecursivePaths(room, recursivePaths) }
            printDebug(i)
            printDebug("$recursivePaths\n")
        }


        val lastIteration = getRecursivePaths(rooms['T']!!, recursivePaths).also { printDebug(it) }
        val minPath = lastIteration
            .filter { it.key.isVertical && it.key.group == 0L }
            .flatMap { it.value.filter { it.key.isVertical && it.key.group != 0L }.map { it.value }.toList() }
            .min() - 1

        return minPath
    }

    override fun solve2(): Long? {
        return null
    }

    data class Room(val name: Char, val recursiveGrid: Array<CharArray>, val mundaneGrid: Array<CharArray>)
    fun parse() =
        input.split("\n\n\n").map { roomInput ->
            val (roomNameString, recursiveLines, mundaneLines) = roomInput.split("\n\n")
            val name = roomNameString.split('"')[1][0]
            Room(
                name,
                recursiveLines.split("\n").map { it.toCharArray() }.toTypedArray(),
                mundaneLines.split("\n").map { it.toCharArray() }.toTypedArray()
            )
        }

    typealias Paths = MutableMap<Node, Map<Node, Long>>
    data class Node(val isVertical: Boolean, val group: Long, val position: Long) {
        override fun toString(): String {
            return "Node(${if (isVertical) "V" else "H"}: $group,$position)"
        }

        fun shift(vect: Pair<Long, Long>): Node {
            return if (isVertical) {
                this.copy(group = group + vect.second, position = position + vect.first)
            } else {
                this.copy(group = group + vect.first, position = position + vect.second)
            }
        }
    }
    fun VNode(col: Long, position: Long) = Node(true, col, position)
    fun HNode(row: Long, position: Long) = Node(false, row, position)
    fun Node(direction: Direction, blockWidth: Long = 1L) = when (direction) {
        Direction.UP -> HNode(0, 0)
        Direction.DOWN -> HNode(blockWidth, 0)
        Direction.LEFT -> VNode(0, 0)
        Direction.RIGHT -> VNode(blockWidth, 0)
    }

    fun getRecursivePaths(room: Room, roomsPaths: Map<Char, Paths>): MutableMap<Node, Map<Node, Long>> {
        val graph = mutableMapOf<Node, MutableMap<Node, Long>>()
        val blockWidth = roomsPaths.values.flatMap { paths -> paths.map { (from, _) -> maxOf(from.group, from.position) } }.max()
        room.recursiveGrid.forEachIndexed { i, row ->
            val rowBase = blockWidth * i
            row.forEachIndexed { j, block ->
                val blockVect = Pair(i,j)
                val connectedNodes = Direction.entries.flatMap { direction ->
                    if ((blockVect + direction.d).fitsDimensions(room.recursiveGrid.dimensions())) {
                        val reverseNode = Node(direction.opposite(), blockWidth)
                        val neighbourSidePositions = roomsPaths[room.recursiveGrid.at(blockVect + direction.d)]!!
                            .keys
                            .filter { it.isVertical == reverseNode.isVertical && it.group == reverseNode.group }
                            .map { it.position }
                        neighbourSidePositions.map { Node(direction, blockWidth).copy(position = it) }
                    } else {
                        listOf(Node(direction, blockWidth).copy(position = -1))
                    }
                }.toSet()
//                printDebug("$i,$j -> :$connectedNodes // ${roomsPaths[block]!!}")

                val colBase = blockWidth * j
                val offset = Pair(rowBase, colBase)
                roomsPaths[block]!!
                    .filterKeys { connectedNodes.contains(it) || connectedNodes.contains(it.copy(position = -1)) }
                    .forEach { (sourceNode, destinations) ->
                        val source = sourceNode.shift(offset)
                        destinations
                            .filterKeys { connectedNodes.contains(it) || connectedNodes.contains(it.copy(position = -1)) }
                            .forEach { (destinationNode, cost) ->
                                val destination = destinationNode.shift(offset)
    //                        printDebug("$sourceNode -> $destinationNode => $offset == $source -> $destination ")
                                graph.getOrPut(source) { mutableMapOf() }[destination] = cost
                                graph.getOrPut(destination) { mutableMapOf() }[source] = cost
                            }
                    }
            }
        }
//        printDebug(graph)

        val paths = mutableMapOf<Node, Map<Node, Long>>()
        val blocks = room.recursiveGrid.size
        graph.keys.filter { it.group == 0L || it.group == (blocks*blockWidth) }
            .forEach { startNode ->
                val known = mutableMapOf(startNode to 0L)
                var nodes = setOf(startNode)
                while (nodes.isNotEmpty()) {
                    val nextConnections = nodes
                        .flatMap { node ->
                            val nodeConnections = graph[node]?.toList() ?: emptyList()
                            nodeConnections.map { (nextNode, cost) -> nextNode to cost + known[node]!! }
                        }
                        .filter { (node, cost) -> cost < known.getOrDefault(node, Long.MAX_VALUE) }

                    nextConnections.forEach { (nextNode, cost) -> known[nextNode] = cost }
                    nodes = nextConnections.map { it.first }.toSet()
                }

                val edgePaths = known
                    .filter { (node, _) -> node.group == 0L || node.group == (blocks*blockWidth) }
                    .filter { (node, _) -> node != startNode }

                if (edgePaths.isNotEmpty()) {
                    paths[startNode] = edgePaths
                }
            }

        return paths
    }

    fun getMundanePaths(room: Room): MutableMap<Node, Map<Node, Long>> {
        val paths = mutableMapOf<Node, MutableMap<Node, Long>>()
        val directions = Direction.entries.toList()
        val middle = room.mundaneGrid.dimensions().toList().map { it/2 }.let { it[0] to it[1] }
        val half = room.mundaneGrid.dimensions().first / 2
        for (i in (0..2)) {
            for (j in (i+1 .. 3)) {
                val start = middle + directions[i].d * half
                val end = middle + directions[j].d * half
                var points = setOf(start)
                val visited = mutableSetOf(start)
                var steps = 1L
                while (points.isNotEmpty()) {
                    steps++
                    val newPoints = points
                        .flatMap { it.neighbours() }
                        .toSet()
                        .filter { !visited.contains(it) }
                        .filter { it.fitsDimensions(room.mundaneGrid.dimensions()) }
                        .filter { room.mundaneGrid.at(it) == '.' }
                        .toSet()

                    if (end in newPoints) {
                        val node1 = Node(directions[i])
                        val node2 = Node(directions[j])
                        paths.getOrPut(node1, { mutableMapOf() })[node2] = steps
                        paths.getOrPut(node2, { mutableMapOf() })[node1] = steps
                        break
                    }
                    points = newPoints
                    visited.addAll(newPoints)
                }
            }
        }
        return paths.mapValues { (_, paths) -> paths }.toMutableMap()
    }
}
