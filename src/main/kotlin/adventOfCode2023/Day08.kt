package adventOfCode2023

class Day08 : Puzzle(8) {
    override fun solve(): Pair<Long?, Long?> {
        return solve1() to solve2()
    }

    private fun solve1(): Long? {
        val instructions = input.lines().first()
        val map = getMap()

        var n = 0L
        var p = "AAA"
        var ip = 0
        while (p != "ZZZ") {
            n ++
            val (l, r) = map[p]!!
            p = when (instructions[ip]) {
                'L' -> l
                'R' -> r
                else -> throw error("unrecognized instruction $this")
            }
            ip ++
            if (ip == instructions.length) { ip = 0 }
        }

        return n
    }

    private fun solve2(): Long? {
        val instructions = input.lines().first()
        val map = getMap()

        val pa = map.keys.filter { it[2] == 'A' }
        val lengths = pa.map {
            var ip = 0
            var p = it
            var n = 0L
            while (p[2] != 'Z' ) {
                n ++
                val (l, r) = map[p]!!
                p = when (instructions[ip]) {
                    'L' -> l
                    'R' -> r
                    else -> throw error("unrecognized instruction $this")
                }
                ip ++
                if (ip == instructions.length) { ip = 0 }
            }
            n
        }
        println(lengths)

        return lengths.fold(1, this::lcm )
    }

    private fun getMap(): Map<String, Pair<String, String>> =
        input
            .lines()
            .filter { it.length == 16 }
            .map {
                val (_, a, b, c) = regex.find(it)!!.groupValues
                a to (b to c)
            }
            .toMap()

    private fun lcm(a: Long, b: Long): Long {
        val larger = if (a > b) a else b
        val maxLcm = a * b
        var lcm = larger
        while (lcm <= maxLcm) {
            if (lcm % a == 0L && lcm % b == 0L) {
                return lcm
            }
            lcm += larger
        }
        return maxLcm
    }

    companion object {
        val regex = Regex("""(\w{3}) = \((\w{3}), (\w{3})\)""")
    }
}