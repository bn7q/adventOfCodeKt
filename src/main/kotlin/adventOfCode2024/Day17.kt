package adventOfCode2024

class Day17 : Puzzle(17) {
    private var A = 0L
    private var B = 0L
    private var C = 0L
    private var ip = 0

    private val instructions by lazy {
        Regex("""Program: ([\d,]+)""")
            .find(input)!!
            .groups[1]!!
            .value
            .split(',')
            .map(String::toInt)
            .toIntArray()
    }

    private var instruction = 0
    private var operand = 0
    private val output = mutableListOf<Int>()

    init {
        A = Regex("""Register A: (\d+)""").find(input)!!.groups[1]!!.value.toLong()
        B = Regex("""Register B: (\d+)""").find(input)!!.groups[1]!!.value.toLong()
        C = Regex("""Register C: (\d+)""").find(input)!!.groups[1]!!.value.toLong()
    }

    private fun feed(): Boolean {
        try {
            instruction = instructions[ip]
            operand = instructions[ip + 1]
            return true
        } catch (e: ArrayIndexOutOfBoundsException) {
            return false
        }
    }

    private fun process() {
        when (instruction) {
            0 -> adv()
            1 -> bxl()
            2 -> bst()
            3 -> jnz()
            4 -> bxc()
            5 -> out()
            6 -> bdv()
            7 -> cdv()
        }
        printDebug("i:$instruction, op:$operand, # A:$A, B:$B, C:$C # ip:$ip")
    }

    private fun combo(n: Int): Long =
        when (n) {
            (n and 3) -> {
                n.toLong()
            }
            4 -> A
            5 -> B
            6 -> C
            7 -> throw Exception("There should be no 7")
            else -> throw Exception("Not a 3 bit operand")
        }

    private fun xdv() = A shr combo(operand).toInt()

    private fun adv() { A = xdv() }
    private fun bdv() { B = xdv() }
    private fun cdv() { C = xdv() }
    private fun bxl() { B = B xor operand.toLong() }
    private fun bxc() { B = B xor C }
    private fun bst() { B = combo(operand) and 7 }
    private fun jnz() { if (A != 0L) ip = operand }
    private fun out() { output.add((combo(operand) and 7).toInt()) }

    override fun solve1(): Long? {
        while (feed()) {
            ip += 2
            process()
        }
        println(output.joinToString(","))
        return output.joinToString("").toLongOrNull()
    }

    private fun reset(a: Long) {
        A = a
        B = 0
        C = 0
        ip = 0
        output.clear()
    }

    override fun solve2(): Long? {
        /*
            0 b = a and 7       -- 3 last bits
            1 b = b xor 5       --
            2 c = a >> 5 (32)   --
            3 b = b xor 6       --
            4 a = a >> 3 (8)    -- !!! a >> 3 !!!
            5 b = b xor c       -- = b xor c // b = a[-2:] xor 011 // c = a[-7:-5]
            6 out: b and 7
            7 jnz 0
         */

        var alist = listOf(0L)
        for (i in instructions.indices){
            val searched = instructions.reversed()[i]
            printDebug("i: $i -> $searched")
            val nextList = alist.flatMap { prev ->
                (0..<(1L shl 3)).mapNotNull { n ->
                    val aNew = (prev shl 3) or n
                    reset(aNew)
                    printDebug("$A ($n)")
                    while (feed()) {
                        ip += 2
                        process()
                    }
                    printDebug(output.joinToString(","))
                    if (output.size == i + 1 && output.first() == searched) {
                        aNew
                    } else {
                        null
                    }
                }
            }
            alist = nextList
        }

        printDebug(alist)

        return alist.min()
    }
}