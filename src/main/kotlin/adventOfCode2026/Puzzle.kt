package adventOfCode2026

import java.io.FileNotFoundException
import kotlin.time.TimedValue
import kotlin.time.measureTimedValue

abstract class Puzzle(
    n: Int,
    testInput: Boolean = false,
    debugMode: Boolean = false,
) {
    val isTestInput = testInput || utils.RunOptions.test
    val debug = debugMode || utils.RunOptions.debug
    val day = n.toString().padStart(2, '0')
    val input =
        if (!isTestInput) {
            javaClass.classLoader.getResource("inputs/2026/Day$day.txt")?.readText()
                ?: throw FileNotFoundException("Input file for puzzle $n not found")
        } else {
            javaClass.classLoader.getResource("inputs/2026/Day${day}Test.txt")?.readText()
                ?: throw FileNotFoundException("Input file 'testInput.txt' not found")
        }

    fun printDebug(p: Any?) = if (isTestInput || debug) println(p) else Unit

    fun inputLines(predicate: (String) -> Boolean = { true }) = input.split('\n').filter(predicate).toTypedArray()

    fun inputCharArrays(predicate: (String) -> Boolean = { true }) = inputLines(predicate).map { line -> line.toCharArray() }.toTypedArray()

    fun inputIntArrays(predicate: (String) -> Boolean = { true }) =
        inputLines(predicate).map { line -> line.toCharArray().map { it.toString().toInt() }.toTypedArray() }.toTypedArray()

    abstract fun solve1(): Any?

    abstract fun solve2(): Any?

    open fun beforeEach() {}

    fun solve(): Pair<TimedValue<Any?>, TimedValue<Any?>> =
        measureTimedValue {
            beforeEach()
            solve1()
        } to
            measureTimedValue {
                beforeEach()
                solve2()
            }

    fun getResults() {
        println("day ${this.day}:")
        solve().toList().forEachIndexed { i, tv ->
            println("${i + 1}: ${tv.value} (${tv.duration})")
        }
    }
}
