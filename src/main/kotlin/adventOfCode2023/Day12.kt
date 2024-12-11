package adventOfCode2023

class Day12 : Puzzle(12, true) {
    override fun solve(): Pair<Long?, Long?> {
        return solve1() to solve2()
    }

    private fun solve1(): Long? {
        return input.lines().sumOf { line ->
            val (springs, groupsText) = line.split(' ')
            val groups = groupsText.split(',').map { it.toInt() }
            println("${countArrangements(springs, groups)}   $line")
            countArrangements(springs, groups)
        }//.forEach{ println(it)}
    }

    private fun solve2(): Long? {
        return null
    }

    private fun countArrangements (springs: String, groups: List<Int>): Long {
        print(springs)
        println(groups)
        if (groups.isEmpty()) {
            println("return 1")
            return 1L
        }

        val space = springs.length - groups.sum() - groups.size + 1
        println(space)
        if (space < 0) {
            return 0L
        }

        return (0.. space)
            .sumOf { groupStart ->
                val groupL = groups.first()
                val nextSpacePlace = groupStart + groupL

                val isWorkingGroup = (groupStart..< nextSpacePlace).none { springs[it] == '.' }
                val hasSpaceAfter = (nextSpacePlace == springs.length || springs.getOrNull(nextSpacePlace) != '#')
                val hasSpaceBefore = (groupStart == 0 || springs.getOrNull(groupStart - 1) != '#')
                println("$groupStart -> $isWorkingGroup, $hasSpaceAfter (${nextSpacePlace} == ${springs.length} | ${nextSpacePlace} -> ${springs.getOrNull(nextSpacePlace)}), $hasSpaceBefore || ${springs.drop(nextSpacePlace + 1)}, ${groups.drop(1)}")
                if (isWorkingGroup && hasSpaceAfter && hasSpaceBefore) {
                    countArrangements(springs.drop(nextSpacePlace + 1), groups.drop(1))
                } else {
                    0L
                }
            }
    }
}