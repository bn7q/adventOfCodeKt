package adventOfCode

import java.io.FileNotFoundException

abstract class Puzzle(n: Int) {
    val day = n.toString().padStart(2, '0')
    val input =
        javaClass.classLoader.getResource("inputs/day$day.txt")?.readText()
        ?: throw FileNotFoundException("Input file for puzzle $n not found")

    abstract fun solve1() : Long?
    abstract fun solve2() : Long?

    fun getResults() {
        println("day ${this.day}: ${solve1()}, ${solve2()}")
    }
}