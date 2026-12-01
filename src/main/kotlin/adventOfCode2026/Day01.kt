package adventOfCode2026

class Day01 : Puzzle(1, false) {
    override fun solve1(): Long {
        val topIds = inputLines()
            .map { it.toLong() }
            .groupBy { it }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .take(3)
            .map { it.first }

        return topIds.fold(1L){ a, b -> a * b}
    }

    override fun solve2(): Long {
        val bottomIds = inputLines()
            .map { it.toLong() }
            .groupBy { it }
            .mapValues { it.value.size }
            .toList()
            .sortedBy { it.second }
            .take(3)
            .map { it.first }

        return bottomIds.fold(1L){ a, b -> a * b}
    }
}