package adventOfCode2024

import utils.Grid.x
import utils.Grid.y

class Day13 : Puzzle(13) {
    data class Machine (
        val A: Pair<Long, Long>,
        val B: Pair<Long, Long>,
        val prize: Pair<Long, Long>
    )

    data class Solution (
        val A: Long,
        val B: Long,
        val cost: Long = A * 3 + B * 1,
    )

    private var machines = emptyList<Machine>()

    override fun beforeEach() {
        val re = Regex("""Button A: X\+(?<ax>\d+), Y\+(?<ay>\d+)\n""" +
                """Button B: X\+(?<bx>\d+), Y\+(?<by>\d+)\n""" +
                """Prize: X=(?<px>\d+), Y=(?<py>\d+)""")
        machines = re.findAll(input).map{
            Machine(
                it.groups["ax"]!!.value.toLong() to it.groups["ay"]!!.value.toLong(),
                it.groups["bx"]!!.value.toLong() to it.groups["by"]!!.value.toLong(),
                it.groups["px"]!!.value.toLong() to it.groups["py"]!!.value.toLong(),
            )
        }.toList()
    }

    fun findSolution(machine: Machine): Solution? {
        val ax = machine.A.x()
        val ay = machine.A.y()
        val bx = machine.B.x()
        val by = machine.B.y()
        val prizex = machine.prize.x()
        val prizey = machine.prize.y()

        if ((prizex*by - prizey*bx) % (ax*by - ay*bx) == 0L) {
            val a = (prizex*by - prizey*bx) / (ax*by - ay*bx)
            if ((prizey - a*ay) % by == 0L) {
                val b = (prizey - a*ay) / by
                return Solution(a, b)
            }
        }

        return null
    }

    override fun solve1(): Long? {
        val solutions = machines.mapNotNull {
            findSolution(it)
        }

        return solutions.map { it.cost }.sum()
    }

    override fun solve2(): Long? {
        machines = machines.map { it.copy(prize = it.prize.x() + 10000000000000 to it.prize.y() + 10000000000000) }

        val solutions = machines.mapNotNull {
            findSolution(it)
        }

        return solutions.map { it.cost }.sum()
    }
}