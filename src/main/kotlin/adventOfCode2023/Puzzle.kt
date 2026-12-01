package adventOfCode2023

import java.io.FileNotFoundException

abstract class Puzzle(n: Int, testInput: Boolean = false) {
    val isTestInput = testInput || utils.RunOptions.test
    val day = n.toString().padStart(2, '0')
    val input =
        if (!isTestInput) {
            javaClass.classLoader.getResource("inputs/2023/day$day.txt")?.readText()
                ?: throw FileNotFoundException("Input file for puzzle $n not found")
        } else {
            javaClass.classLoader.getResource("inputs/testInput.txt")?.readText()
                ?: throw FileNotFoundException("Input file 'testInput.txt' not found")
        }

    abstract fun solve() : Pair<Long?, Long?>

    fun getResults() {
        println("day ${this.day}: ${solve()}")
    }
}