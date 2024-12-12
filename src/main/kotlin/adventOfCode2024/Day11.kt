package adventOfCode2024

class Day11 : Puzzle(11) {
    private val mem: MutableMap<String, Pair<List<String>, Array<Long>>> = mutableMapOf()

    private fun findNext(stone: String): List<String> {
        val stoneInt = stone.toLong()
        if (stoneInt == 0L) {
            return listOf("1")
        } else if (stone.length % 2 == 0) {
            return listOf(stone.substring(0, stone.length / 2), stone.substring(stone.length / 2))
                .map { it.trimStart('0').ifBlank { "0" } }
        } else {
            return listOf((stoneInt * 2024).toString())
        }
    }

    private fun getNums(stone: String, iterations: Int): Array<Long> {
        val (next, stoneMem) = mem.getOrDefault(stone, (findNext(stone) to arrayOf(1L)))
        val memLength = stoneMem.size
        if (iterations < memLength) {
            return stoneMem.sliceArray(0..iterations)
        } else {
            val nums = arrayOf(1L).plus(next
                .map{ getNums(it, iterations - 1) }
                .reduce { a, b -> a.zip(b).map { pair -> pair.first + pair.second }.toTypedArray() })
            mem[stone] = next to nums
            return nums
        }
    }

    override fun solve1(): Long? {
        var arr = input.split(" ")
        repeat(25) {
            arr = arr.flatMap { stone ->
                findNext(stone)
            }
        }
        return arr.size.toLong()
    }

    override fun solve2(): Long? {
        val arr = input.split(" ")
        return arr
            .map { getNums(it, 75) }
            .fold(0L) { n, lst -> n + lst.last() }
    }
}