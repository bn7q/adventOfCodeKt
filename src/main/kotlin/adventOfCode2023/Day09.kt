package adventOfCode2023

class Day09 : Puzzle(9) {
    override fun solve(): Pair<Long?, Long?> {
        return solve1() to solve2()
    }

    private fun solve1(): Long? {
        return input
            .lines()
            .map { line->
                line
                    .split(" ")
                    .map { it.toLong() }
                    .predict()
            }
            .sum()
    }

    private fun solve2(): Long? {
        return input
            .lines()
            .map { line->
                line
                    .split(" ")
                    .map { it.toLong() }
                    .predictBackwards()
            }
            .sum()
    }

    private fun List<Long>.predict(): Long {
        return if (this.all { it == 0L }) {
            0L
        } else {
            val change = this.zipWithNext().map { (a, b) -> b - a }.predict()
            this.last() + change
        }
    }

    private fun List<Long>.predictBackwards(): Long {
        return if (this.all { it == 0L }) {
            0L
        } else {
            val change = this.zipWithNext().map { (a, b) -> b - a }.predictBackwards()
            this.first() - change
        }
    }
}