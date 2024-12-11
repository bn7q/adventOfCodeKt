package adventOfCode2023

class Day07 : Puzzle(7) {
    override fun solve(): Pair<Long?, Long?> {
        return solve1() to solve2()
    }

    private fun solve1(): Long? {
        return input
            .lines()
            .map { it.split(" ") }
            .map { it.first() to it.last() }
            .map { (hand, bid) ->
                val hr = hand
                    .toList()
                    .groupingBy { it }
                    .eachCount()
                    .values
                    .sortedDescending()
                    .run {
                        val (d1, d2) = this + listOf(0)
                        d1 to d2
                    }
                val height = hand.toList().map { heigth1[it] }
                Triple(hr, height, bid)
            }
            .sortedWith( compareBy(
                { it.first.first },
                { it.first.second },
                { it.second[0] },
                { it.second[1] },
                { it.second[2] },
                { it.second[3] },
                { it.second[4] },
            ) )
            .mapIndexed { index, triple ->
                (index+1) * triple.third.toLong()
            }
            .sumOf { it }
    }

    private fun solve2(): Long? {
        return input
            .lines()
            .map { it.split(" ") }
            .map { it.first() to it.last() }
            .map { (hand, bid) ->
                val count = hand
                    .toList()
                    .groupingBy { it }
                    .eachCount()

                val hr = count
                    .filterKeys { it != 'J' }
                    .values
                    .sortedDescending()
                    .run {
                        val (d1, d2) = this + listOf(0, 0)
                        d1 + count.getOrDefault('J', 0) to d2
                    }
                val height = hand.toList().map { heigth2[it] }
                Triple(hr, height, bid)
            }
            .sortedWith( compareBy(
                { it.first.first },
                { it.first.second },
                { it.second[0] },
                { it.second[1] },
                { it.second[2] },
                { it.second[3] },
                { it.second[4] },
            ) )
            .mapIndexed { index, triple ->
                (index+1) * triple.third.toLong()
            }
            .sumOf { it }
    }

    companion object {
        val heigth1 = "AKQJT98765432"
            .reversed()
            .toList()
            .mapIndexed{ i, c ->
                c to i
            }
            .toMap()

        val heigth2 = "AKQT98765432J"
            .reversed()
            .toList()
            .mapIndexed{ i, c ->
                c to i
            }
            .toMap()
    }
}