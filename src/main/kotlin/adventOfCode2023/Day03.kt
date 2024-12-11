package adventOfCode2023

private data class Number(
    val n: Long,
    val line: Int,
    val range: IntRange,
){
    fun getPerimeter(): List<Pair<Int, Int>> {
        val left = range.first - 1
        val right = range.last + 1
        return (left..right).flatMap {
            listOf(line - 1 to it, line + 1 to it)
        } + listOf(line to left, line to right)
    }
}

class Day03 : Puzzle(3) {
    private fun getNumbers(): List<Number> {
        return input
            .split("\n")
            .withIndex()
            .flatMap { line ->
                numberRE.findAll(line.value).map {
                    Number(it.value.toLong(), line.index, it.range)
                }
            }
    }

    private fun getSymbols(): Set<Pair<Int, Int>> {
        return input
            .split("\n")
            .withIndex()
            .flatMap { line ->
                symbolRE.findAll(line.value).map {
                    line.index to it.range.first
                }
            }
            .toSet()
    }

    private fun getGears(): Set<Pair<Int, Int>> {
        return input
            .split("\n")
            .withIndex()
            .flatMap { line ->
                Regex("""\*""").findAll(line.value).map {
                    line.index to it.range.first
                }
            }
            .toSet()
    }

    override fun solve(): Pair<Long?, Long?> {
        val numbers = getNumbers()
        val symbols = getSymbols()
        return solve1(numbers, symbols) to solve2(numbers)
    }

    private fun solve1(numbers: List<Number>, symbols: Set<Pair<Int, Int>>): Long {
        return numbers
            .filter { number ->
                number.getPerimeter().any{ symbols.contains(it) }
            }
            .sumOf { it.n }
    }

    private fun solve2(numbers: List<Number>): Long? {
        val gears = getGears()
        val gearNumbers = mutableMapOf<Pair<Int,Int>, List<Long>>()
        numbers.forEach{number ->
            number.getPerimeter()
                .filter { gears.contains(it) }
                .forEach{ gearNumbers[it] = gearNumbers.getOrDefault(it, listOf()) + listOf(number.n) }
        }

        return gearNumbers
            .filter { it.value.size == 2 }
            .map { it.value[0] * it.value[1] }
            .sumOf { it }
    }

    companion object {
        val numberRE = """\d+""".toRegex()
        val symbolRE = """[^.\w]""".toRegex()
    }
}