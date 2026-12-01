import utils.RunOptions

private const val USAGE = "Usage: [year] [day] [--test] [--debug]   (defaults: latest year, latest day)"

private fun puzzleClass(year: Int, day: Int): Class<*>? =
    runCatching { Class.forName("adventOfCode$year.Day${day.toString().padStart(2, '0')}") }.getOrNull()

private fun latestYear(): Int? = (2015..2100).lastOrNull { year -> (1..25).any { puzzleClass(year, it) != null } }

private fun latestDay(year: Int): Int? = (25 downTo 1).firstOrNull { puzzleClass(year, it) != null }

fun main(vararg args: String) {
    val (flags, positional) = args.partition { it.startsWith("--") }
    flags.forEach {
        when (it) {
            "--test" -> RunOptions.test = true
            "--debug" -> RunOptions.debug = true
            "--help" -> return println(USAGE)
            else -> return System.err.println("Unknown option $it\n$USAGE")
        }
    }
    val numbers = positional.map { it.toIntOrNull() ?: return System.err.println("Not a number: $it\n$USAGE") }

    val year = numbers.getOrNull(0) ?: latestYear() ?: return System.err.println("No puzzles found")
    val day = numbers.getOrNull(1) ?: latestDay(year) ?: return System.err.println("No puzzles found for $year")
    val cls = puzzleClass(year, day) ?: return System.err.println("No puzzle for year $year day $day")

    val puzzle = cls.getDeclaredConstructor().newInstance()
    cls.getMethod("getResults").invoke(puzzle)
}
