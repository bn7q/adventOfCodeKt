package adventOfCode2026

import kotlin.collections.mutableMapOf

class Day05 : Puzzle(5) {
    override fun solve1(): Long {
        val ops = input.split(" ").toSet()
        val maxOps = 3
        val visited = mutableMapOf<Long, Int>(0L to maxOps)

        tryPress(0L, ops, maxOps, visited)

        return visited.keys.sum()
    }

    override fun solve2(): Long {
        val ops = input.split(" ").toSet()
        val maxOps = 30
        val visited = mutableMapOf<Long, Int>(0L to maxOps)

        tryPress(0L, ops, maxOps, visited)

        return visited.keys.sum()
    }

    fun tryPress(base:Long, ops: Set<String>, pressesLeft: Int, visited: MutableMap<Long, Int>): Unit {
        for (op in ops) {
            val result = doOp(base, op)
            printDebug("$base $op $result ($pressesLeft)")
            if (result > 9999 || result in visited && pressesLeft <= visited[result]!! ) {
                continue
            }

            visited[result] = pressesLeft
            if (pressesLeft > 1) {
                tryPress(result, ops, pressesLeft-1, visited)
            }
        }
    }

    fun doOp(base: Long, op: String): Long {
        with(op){
            when {
                equals("[bksp]") -> return base/10
                equals("[oct]") -> return base.toString(8).toLong()
                startsWith("[*") -> return base * (op.filter { it.isDigit() }.toLong())
                startsWith("[/") -> return base / (op.filter { it.isDigit() }.toLong())
                contains("->") -> {
                    val (from, to) = op.filter { it.isDigit() }.toCharArray()
                    return base.toString().replace(from, to).toLong()
                }
                else -> {
                    val dig = op.filter { it.isDigit() }
                    return if (base == 0L) { dig.toLong() } else { (base.toString() + dig).toLong() }
                }
            }
        }
    }
}
