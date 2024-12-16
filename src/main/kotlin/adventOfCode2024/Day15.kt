package adventOfCode2024

import utils.Grid.Direction
import utils.Grid.Direction.*
import utils.Grid.x
import utils.Grid.y
import utils.Grid.plus

class Day15 : Puzzle(15, true) {
    private var grid = emptyArray<CharArray>()
    private val operations = mutableListOf<Char>()
    private var robotPoint = 0 to 0

    private val op = mapOf(
        '>' to RIGHT,
        '<' to LEFT,
        '^' to UP,
        'v' to DOWN,
    )

    override fun beforeEach() {
        val gridLines = mutableListOf<CharArray>()

        inputLines().forEachIndexed { x, line ->
            if (line.firstOrNull() == '#') {
                gridLines.add(line.toCharArray())
                line.indexOf('@').also {
                    if (it > 0 ) robotPoint = x to it
                }
            } else {
                operations.addAll(line.toList())
            }
        }
        grid = gridLines.toTypedArray()
    }

    private fun move(position: Pair<Int, Int>, direction: Direction) {
        val newPosition = position + direction.d

        when (grid[position.x()][position.y()]) {
            '#' -> throw Exception("Unacceptable (#)")
            '.' -> Unit
            'O' -> {
                move(newPosition, direction)
                grid[newPosition.x()][newPosition.y()] = 'O'
            }
            '[' -> {
                if (direction == LEFT || direction == RIGHT) {
                    move(newPosition, direction)
                    grid[newPosition.x()][newPosition.y()] = '['
                } else {
                    move(newPosition, direction)
                    move(newPosition + RIGHT.d, direction)
                    grid[newPosition.x()][newPosition.y()] = '['
                    grid[(newPosition + RIGHT.d).x()][(newPosition + RIGHT.d).y()] = ']'
                    grid[(position + RIGHT.d).x()][(position + RIGHT.d).y()] = '.'
                }
            }
            ']' -> {
                if (direction == LEFT || direction == RIGHT) {
                    move(newPosition, direction)
                    grid[newPosition.x()][newPosition.y()] = ']'
                } else {
                    move(newPosition, direction)
                    move(newPosition + LEFT.d, direction)
                    grid[newPosition.x()][newPosition.y()] = ']'
                    grid[(newPosition + LEFT.d).x()][(newPosition + LEFT.d).y()] = '['
                    grid[(position + LEFT.d).x()][(position + LEFT.d).y()] = '.'
                }
            }
            else -> throw Exception("unknown type ${grid[position.x()][position.y()]}")
        }
    }

    private fun canMove(position: Pair<Int, Int>, direction: Direction): Boolean {
        val newPosition = position + direction.d
        when (grid[position.x()][position.y()]) {
            '#' -> return false
            '.' -> return true
            'O' -> return canMove(newPosition, direction)
            '[' ->
                return if (direction == LEFT || direction == RIGHT) {
                    canMove(newPosition, direction)
                } else {
                    (canMove(newPosition, direction) && canMove(newPosition + RIGHT.d, direction))
                }
            ']' ->
                return if (direction == LEFT || direction == RIGHT) {
                    canMove(newPosition, direction)
                } else {
                    (canMove(newPosition, direction) && canMove(newPosition + LEFT.d, direction))
                }
            else -> throw Exception("unknown type ${grid[position.x()][position.y()]}")
        }
    }

    private fun tryMove(position: Pair<Int, Int>, direction: Direction): Boolean {
        if (canMove(position, direction)) {
            move(position, direction)
            return true
        }
        return false
    }

    private fun doOp(operation: Char) {
        val direction = op[operation]!!
        val nextPoint = robotPoint + direction.d
        if (tryMove(nextPoint, direction)) {
            grid[robotPoint.x()][robotPoint.y()] = '.'
            robotPoint = nextPoint
            grid[robotPoint.x()][robotPoint.y()] = '@'
        }
    }

    private fun getBoxes(): List<Pair<Int, Int>> {
        val boxes = mutableListOf<Pair<Int, Int>>()
        grid.forEachIndexed { x, line ->
            line.forEachIndexed { y, char ->
                if (char == 'O' || char == '[') {boxes.add(x to y)}
            }
        }
        return boxes
    }

    private fun getResult(boxes: List<Pair<Int, Int>>): Long {
        return boxes.map { it.x() * 100L + it.y() }.sum()
    }

    override fun solve1(): Long? {
        operations.forEach { doOp(it) }

        return getResult(getBoxes())
    }

    override fun solve2(): Long? {
        grid = grid.map { line ->
            line.flatMap {
                when (it) {
                    '#' -> listOf('#', '#')
                    'O' -> listOf('[', ']')
                    '.' -> listOf('.', '.')
                    '@' -> listOf('@', '.')
                    else -> throw Exception("unknown type $it")
                }
            }.toCharArray()
        }.toTypedArray()

        robotPoint = robotPoint.x() to robotPoint.y() * 2

        operations.forEach {
            doOp(it)
            println(it)
            grid.forEach {
                it.forEach { print(it) }
                println()
            }
        }

        return getResult(getBoxes())
    }
}