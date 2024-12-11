package adventOfCode2023

class Day10 : Puzzle(10) {
    override fun solve(): Pair<Long?, Long?> {
        return solve12()
    }

    private fun solve12(): Pair<Long, Long> {
        val field = input.lines()
        val newField = field.map { it.map { '.' }.toCharArray() }
        val (sr, sc) = field
            .mapIndexed { rowIndex, row ->
                rowIndex to row.indexOf('S')
            }
            .first { it.second >= 0 }
        val startDirections = pipeMap[field[sr][sc]]!!
            .getDirections()
            .mapNotNull {
                val p = pipeMap[field[sr + it.d.first][sc + it.d.second]]!!
                if (p.getDirections().contains(it.opposite())) it else null
            }

        val sType = pipeMap.filterValues {
            it == Pipe(
                startDirections.contains(Direction.UP),
                startDirections.contains(Direction.RIGHT),
                startDirections.contains(Direction.DOWN),
                startDirections.contains(Direction.LEFT),
                )
        }.keys.first()

        val startDirection = pipeMap[field[sr][sc]]!!
            .getDirections()
            .firstNotNullOf {
                val p = pipeMap[field[sr + it.d.first][sc + it.d.second]]!!
                if (p.getDirections().contains(it.opposite())) it else null
            }

        var d = startDirection
        var (pr, pc) = sr to sc
        var n = 0L
        var c: Char
        do {
            pr += d.d.first
            pc += d.d.second
            c = field[pr][pc]
            val pipe = pipeMap[c]!!
            val pd = pipe.getDirections(d)
            if (pd.isEmpty()) break
            d = pd.first()
            n ++
            newField[pr][pc] = c
        } while (c != 'S')
        newField[sr][sc] = sType
        val count = n / 2

        var area = 0L
        newField
            .mapIndexed { li, line->
                var a = false
                var isBorder = false
                var borderFromUp: Boolean? = null
                line.forEachIndexed{ i, c ->
                    when (c) {
                        '|' -> {
                            a = !a
                        }
                        '7' -> {
                            if (borderFromUp!!) { a = !a }
                            isBorder = false
                        }
                        'J' -> {
                            if (!borderFromUp!!) { a = !a }
                            isBorder = false
                        }
                        'F' -> {
                            isBorder = true
                            borderFromUp = false
                        }
                        'L' -> {
                            isBorder = true
                            borderFromUp = true
                        }
                        else -> {
                            if (!isBorder && a) { area ++ }
                        }
                    }
                }
            }
        return count to area
    }

    enum class Direction(val d: Pair<Int, Int>) {
        UP(-1 to 0),
        DOWN(1 to 0),
        LEFT(0 to -1),
        RIGHT(0 to 1),
        ;
        fun opposite(): Direction {
            return when (this) {
                UP -> DOWN
                DOWN -> UP
                LEFT -> RIGHT
                RIGHT -> LEFT
            }
        }
    }

    private data class Pipe(
        val top: Boolean,
        val right: Boolean,
        val bottom: Boolean,
        val left: Boolean
    ) {
        fun directions(): List<Direction> {
            return listOfNotNull(
                if (top) Direction.UP else null,
                if (right) Direction.RIGHT else null,
                if (bottom) Direction.DOWN else null,
                if (left) Direction.LEFT else null,
            )
        }

        fun getDirections(entrance: Direction? = null): List<Direction> {
            val directions = directions()
            if (entrance != null && !directions.contains(entrance.opposite())) {
                return emptyList()
            }
            return directions
                .filter { it != entrance?.opposite() }
        }
    }

    companion object {
        private val pipeMap = mapOf(
            '|' to Pipe(true, false, true, false),
            '-' to Pipe(false, true, false, true),
            'L' to Pipe(true, true, false, false),
            'J' to Pipe(true, false, false, true),
            '7' to Pipe(false, false, true, true),
            'F' to Pipe(false, true, true, false),
            '.' to Pipe(false, false, false, false),
            'S' to Pipe(true, true, true, true),
        )
    }
}