package adventOfCode2024

class Day19 : Puzzle(19) {
    private val towelsSet = inputLines().first()
        .split(",")
        .map { it.trim() }
        .groupBy { it.length }
        .mapValues { it.value.toSet() }
    private val designs = inputLines().drop(2)
    private val towelSizes = towelsSet.keys.sorted()

    private fun checkDesign(design: String): Long {
        val mem = mutableMapOf(-1 to 1L)

        for (i in design.indices) {
            for (s in towelSizes) {
                printDebug("i:$i,s:$s, ${towelsSet[s]}")
                if (s > i + 1) break
                val cardinality = mem[i - s] ?: continue
                val tail = design.substring(i - s + 1, i + 1).also { printDebug(it) }
                if (towelsSet[s]!!.contains(tail)) {
                    mem[i] = (mem[i] ?: 0) + cardinality
                }
            }
            printDebug(mem)
        }
        return mem[design.length - 1] ?: 0
    }

    override fun solve1(): Int? {
        val designsCardinality = designs.map { checkDesign(it) }
        return designsCardinality.count { it > 0 }
    }

    override fun solve2(): Long? {
        val designsCardinality = designs.map { checkDesign(it) }
        return designsCardinality.sum()
    }
}