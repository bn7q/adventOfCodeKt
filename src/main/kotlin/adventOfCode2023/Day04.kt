package adventOfCode2023

private data class Card (
    val id: Int,
    val winning: List<Int>,
    val numbers: List<Int>,
) {
    fun getWinningNumbers(): Set<Int> {
        return winning.toSet().intersect(numbers.toSet())
    }
}

class Day04 : Puzzle(4) {
    override fun solve(): Pair<Long?, Long?> {
        val cards = getCards()
        return solve1(cards) to solve2(cards)
    }

    private fun getCards(): List<Card> =
        input.split("\n").map { line ->
            val (idText, allNumbers) = line.split(":")
            val (winningText, numbersText) = allNumbers.split(" | ")
            Card(
                idText.split(" ").last().toInt(),
                winningText.split(" ").mapNotNull { it.toIntOrNull() },
                numbersText.split(" ").mapNotNull { it.toIntOrNull() }
            )
        }

    private fun solve1(cards: List<Card>): Long {
        return cards
            .map { it.getWinningNumbers().size }
            .filter { it > 0 }
            .map { 1L.shl(it - 1) }
            .sumOf { it }
    }

    private fun solve2(cards: List<Card>): Long {
        val cardsMap = mutableMapOf<Int, Long>()
        cards
            .sortedByDescending { it.id }
            .forEach{ card ->
                val points = card.getWinningNumbers().size
                val additionalWins = (card.id + 1..card.id + points)
                    .map { cardsMap[it] ?: 0 }
                    .sumOf { it }
                cardsMap[card.id] = 1 + additionalWins
            }
        return cardsMap.values.sumOf { it }
    }
}