package adventOfCode2023

private data class Game(
    val n: Long,
    val draws : List<Map<String, Long>>,
) {
    companion object {
        val gameRE = Regex("""Game (\d+):""")
        fun fromString(line: String): Game {
            println(line)
            val n = gameRE.find(line)?.groupValues?.get(1)?.toLong()
            val draws = line
                .split(":")
                .last()
                .split(";")
                .map { draw ->
                    draw
                        .split(",")
                        .map { it.trim().split(" ") }
                        .associate { it[1] to it[0].toLong() }
                }
            return Game(n!!, draws)
        }
    }
}

class Day02 : Puzzle(2) {
    private fun parseInput(text: String): List<Game> {
        return text
            .split("\n")
            .map { line ->
                Game.fromString(line)
            }
    }

    override fun solve(): Pair<Long?, Long?> {
        return solve1() to solve2()
    }

    fun solve1(): Long {
        val games = parseInput(input)
        return games
            .filter { game ->
                game.draws.all { draw ->
                    draw.all { (colour, count) ->
                        count <= cubes.get(colour)!!
                    }
                }
            }
            .sumOf { it.n }
    }

    fun solve2(): Long {
        val games = parseInput(input)
        return games
            .map { game ->
                game.draws
                    .flatMap { it.entries }
                    .groupBy { it.key }
                    .mapValues { it.value.maxBy { it.value } }
                    .takeIf { it.size == 3 }
                    ?.map { it.value.value }
                    ?.reduce{ a, b -> a * b }
                    ?: 0
            }
            .sumOf { it }
    }

    companion object{
        val cubes = mapOf<String, Long>(
            "red" to 12,
            "green" to 13,
            "blue" to 14
        )
    }
}