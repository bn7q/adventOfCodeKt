package adventOfCode2024

import utils.Grid.x
import utils.Grid.y

class Day14 : Puzzle(14, false) {
    private data class Robot(val p: Pair<Long, Long>, val v: Pair<Long, Long>)
    private var robots = emptyList<Robot>()
    val xMax = if (isTestInput) 11L else 101L
    val yMax = if (isTestInput) 7L else 103L
    val xMiddle = if (isTestInput) 5 else 50
    val yMiddle = if (isTestInput) 3 else 51

    override fun beforeEach() {
        val re = Regex("""p=(?<px>\d+),(?<py>\d+) v=(?<vx>-?\d+),(?<vy>-?\d+)""")
        robots = re.findAll(input).map{
            Robot(
                it.groups["px"]!!.value.toLong() to it.groups["py"]!!.value.toLong(),
                it.groups["vx"]!!.value.toLong() to it.groups["vy"]!!.value.toLong()
            )
        }.toList()
    }

    private fun Robot.move(times: Long): Robot {
        val newX = (p.x() + v.x() * times).mod(xMax)
        val newY = (p.y() + v.y() * times).mod(yMax)
        return Robot((newX to newY), v)
    }

    private fun getGrid(robots: List<Robot>): Array<IntArray> {
        val positions = robots.map { it.p }.groupingBy { it }.eachCount()
        val grid = Array(yMax.toInt()) { IntArray(xMax.toInt()) { 0 } }
        positions.forEach { grid[it.key.y().toInt()][it.key.x().toInt()] = it.value }
        return grid
    }

    private fun printGrid(robots: List<Robot>) {
        val positions = robots.map { it.p }.groupingBy { it }.eachCount()
        getGrid(robots)
            .forEach {
                it.forEach {
                    print(if (it == 0) "." else "$it")
                }
                println()
            }
    }

    override fun solve1(): Long? {
//        println(robots)
//        printGrid(robots)
        return robots
            .map { it.move(100) }
//            .also { printGrid(it) }
            .map {
                val (x, y) = it.p
                if (x < xMiddle && y < yMiddle) {
                    1
                } else if (x < xMiddle && y > yMiddle) {
                    2
                } else if (x > xMiddle && y < yMiddle) {
                    3
                } else if (x > xMiddle && y > yMiddle) {
                    4
                } else {
                    0
                }
            }
            .groupingBy { it }
            .eachCount()
//            .also { println(it) }
            .filterKeys { it > 0 }
            .values
            .reduce { a, b -> a * b }
            .toLong()
    }

    override fun solve2(): Long? {
        (1..10000L).map { i ->
            val r = robots.map { it.move(i) }
            val m = getGrid(r)
                .map { it.sum() }
                .max()
            i to m
        }
            .sortedByDescending { it.second }
            .take(100)
            .forEachIndexed { idx, (i, m) ->
                println( "top$idx: $i sec, $m in line" )
                printGrid(robots.map { it.move(i) })
            }
        return null
    }
}