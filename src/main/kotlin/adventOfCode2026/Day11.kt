package adventOfCode2026

import java.math.BigInteger

class Day11 : Puzzle(11) {
    override fun solve1(): BigInteger {
        val instructions = inputLines().map(::Instruction)
        val result = instructions.fold(BigInteger("2026")) { acc, instruction -> instruction.function(acc).also { printDebug(it) } }
        return result
    }

    override fun solve2(): BigInteger {
        val reverseInstructions = inputLines().map(::Instruction)
        printDebug("----------")
        val result = reverseInstructions
            .foldRight(listOf(Pair(BigInteger("2026"), BigInteger("2026")))) { instruction, acc ->
                val segments = acc.map { it.sort() }.sortedBy { it.first }
                    .fold(listOf<Pair<BigInteger, BigInteger>>(), { acc, seg ->
                        if (acc.isNotEmpty() && acc.last().second.inc() >= seg.first) {
                            acc.dropLast(1) + Pair(acc.last().first, maxOf(acc.last().second, seg.second))
                        } else {
                            acc + seg
                        }
                    })
                    .flatMap { seg ->
                        instruction.breakPointEdges?.fold(listOf(seg)) { acc, edges ->
                            if (acc.last().first <= edges.first && acc.last().second >= edges.second) {
                                acc.dropLast(1) + listOf(Pair(acc.last().first, edges.first), Pair(edges.second, acc.last().second))
                            } else {
                                acc
                            }
                        } ?: listOf(seg)
                    }
                printDebug("segments: $segments // breakPointEdges: ${instruction.breakPointEdges}")

                segments.flatMap { instruction.reverseFunction(it.first).zip(instruction.reverseFunction(it.second)) }
                    .also { printDebug("${instruction.string}\n${it}  ${it.map{(it.second - it.first).abs().inc()}.sumOf{it}}") }
            }
        return result.map{(it.second - it.first).abs().inc()}.sumOf{it}
    }

    fun Pair<BigInteger, BigInteger>.sort() = if (this.first < this.second) this else Pair(this.second, this.first)

    class Instruction(val string: String) {
        private val groups = re.matchEntire(string)!!.groups
        val add = groups["add"]?.value?.toBigInteger()
        val sub = groups["sub"]?.value?.toBigInteger()
        val comp = groups["comp"]?.value?.toBigInteger()
        val compType = groups["compType"]?.value

        val function = let {
            val predicate = comp?.let { comp ->
                when {
                    groups["compType"]?.value == "<" ->  { x: BigInteger -> x < comp}
                    groups["compType"]?.value == ">" ->  { x: BigInteger -> x > comp}
                    else -> throw Error("Invalid parsed condition $string")
                }
            }
            val operation = when {
                add != null -> {x: BigInteger -> x + add}
                sub != null -> {x: BigInteger -> sub - x}
                else -> throw Error("Invalid parsed operation $string")
            }

            if (predicate != null) {
                { x:BigInteger -> if (predicate(x)) operation(x) else x }
            } else {
                { x:BigInteger -> operation(x) }
            }
        }

        private val reverseOperation: (BigInteger) -> BigInteger = when {
            add != null -> {x: BigInteger -> x - add}
            sub != null -> {x: BigInteger -> sub - x}
            else -> throw Error("Invalid parsed operation $string")
        }
        val reverseFunction: (BigInteger) -> List<BigInteger> = when {
            compType == null -> { x: BigInteger -> listOf(reverseOperation(x)) }
            else -> { x: BigInteger ->
                val roots = mutableListOf<BigInteger>()
                if (compType == "<"){
                    if(sub != null) {
                        if (x > sub - comp!!) roots.add(reverseOperation(x))
                    } else {
                        if (x < add!! + comp!!) roots.add(reverseOperation(x))
                    }
                    if (x >= comp) roots.add(x)
                } else {
                    if(sub != null) {
                        if (x < sub - comp!!) roots.add(reverseOperation(x))
                    } else {
                        if (x > add!! + comp!!) roots.add(reverseOperation(x))
                    }
                    if (x <= comp) roots.add(x)
                }
                roots
            }
        }

        val breakPointEdges = if (comp != null) {
            when (compType) {
                ">" -> listOfNotNull(
                    Pair(comp, comp.inc()),
                    add?.let { Pair(comp+add, comp.inc()+add) },
                    sub?.let { Pair(sub-comp.inc(), sub-comp) },
                )
                "<" -> listOfNotNull(
                    Pair(comp.dec(), comp),
                    add?.let { Pair(comp.dec()+add, comp+add) },
                    sub?.let { Pair(sub-comp, sub-comp.dec()) },
                )
                else -> throw Error("Invalid parsed compType $compType")
            }.toSet().toList().sortedBy { it.first }
        } else {
            null
        }

        companion object {
            val re = Regex("""acc = ((acc \+ (?<add>-?\d+))|((?<sub>-?\d+) - acc))( if acc (?<compType>[<>]) (?<comp>-?\d+))?""")
        }
    }
}
