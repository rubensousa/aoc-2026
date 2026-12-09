package aoc

object Day09 {

    /**
     * # is an obstruction; no traces can pass through this tile.
     * . is a damaged trace. A trace clearly was supposed to be here, but you can't tell what shape it needs to be.
     * | is a vertical trace. It connects to the tiles above and below it.
     * - is a horizontal trace. It connects to its left and right.
     * The last four types of tiles are all corner-shaped traces:
     * F connects to the tile below it and the tile to the right.
     * 7 connects to the tile below it and the tile to the left.
     * L connects to the tile above it and the tile to the right.
     * J connects to the tile above it and the tile to the left.
     *
     */
    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day09.txt")
        val rows = input.size
        val columns = input[0].length
        val entries = Array(rows) { row ->
            CharArray(columns) { column ->
                input[row][column]
            }
        }
        // 7963537566
        printAndReport { part1(Grid(entries)) }
        // 8696103807
        printAndReport { part2(Grid(entries)) }
    }

    fun part1(grid: Grid): Long {
        grid.fill()
        return grid.getTotalTimeToPrint()
    }

    fun part2(grid: Grid): Long {
        val solved = solve(grid)!!
        return solved.getTotalTimeToPrint()
    }

    fun solve(grid: Grid): Grid? {
        // Fill as much as possible before continuing, same as part 1
        grid.fill()

        // We can have a loop that doesn't traverse the entire grid, so exit if this happens
        if (grid.hasUnfinishedLoop()) {
            return null
        }

        // Check if we found our solution
        if (grid.damagedTraces == 0) {
            return grid
        }

        // Search for the next unknown trace with the least amount of possibilities
        var nextPoint: Point? = null
        var nextCandidates: List<Char> = emptyList()
        for (row in 0 until grid.rows) {
            for (column in 0 until grid.columns) {
                val point = Point(x = column, y = row)
                if (!grid.isDamaged(point)) continue
                val candidates = grid.getCandidates(point)
                // Dead cell: no trace fits here, so this branch is invalid
                if (candidates.isEmpty()) return null
                if (nextPoint == null || candidates.size < nextCandidates.size) {
                    nextPoint = point
                    nextCandidates = candidates
                }
            }
        }

        // Solve recursively, only re-deducing around the guessed cell
        val point = nextPoint!!
        for (candidate in nextCandidates) {
            val copy = grid.copy()
            copy.set(point, candidate)
            copy.fillNear(point)
            solve(copy)?.let { return it }
        }
        return null
    }

    class Grid(private val cells: Array<CharArray>) {

        val rows = cells.size
        val columns = cells[0].size

        var damagedTraces = count(DAMAGED)
            private set

        private val traceCells = rows * columns - count(OBSTRUCTION)

        fun copy() = Grid(Array(rows) { cells[it].copyOf() })

        operator fun get(point: Point): Char = cells[point.y][point.x]

        fun isDamaged(point: Point) = this[point] == DAMAGED

        fun isTrace(point: Point) = this[point] in VALID_TRACES

        fun set(point: Point, trace: Char) {
            cells[point.y][point.x] = trace
            damagedTraces--
        }

        fun fill() {
            val damaged = mutableListOf<Point>()
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    if (cells[row][column] == DAMAGED) {
                        damaged.add(Point(x = column, y = row))
                    }
                }
            }
            fill(damaged)
        }

        fun fillNear(point: Point) {
            fill(getDamagedNeighbors(point))
        }

        private fun fill(initial: List<Point>) {
            val queue = ArrayDeque(initial)
            while (queue.isNotEmpty()) {
                val point = queue.removeFirst()
                if (!isDamaged(point)) continue
                val trace = getCandidates(point).singleOrNull() ?: continue
                set(point, trace)
                queue.addAll(getDamagedNeighbors(point))
            }
        }

        private fun getDamagedNeighbors(point: Point): List<Point> {
            return DIRECTIONS.mapNotNull { direction ->
                getNeighbour(point, direction)?.takeIf { isDamaged(it) }
            }
        }

        fun getCandidates(point: Point): List<Char> {
            val required = mutableSetOf<Direction>()
            val forbidden = mutableSetOf<Direction>()
            for (direction in DIRECTIONS) {
                val neighbour = getNeighbour(point, direction)
                when {
                    // border or obstruction
                    neighbour == null -> forbidden += direction
                    isDamaged(neighbour) -> {}
                    // Neighbor points back to this point
                    direction.opposite() in getDirections(neighbour) -> required += direction
                    // Neighbor points away
                    else -> forbidden += direction
                }
            }
            return VALID_TRACES
                .filterValues { directions -> directions.containsAll(required) && directions.none { it in forbidden } }
                .keys
                .toList()
        }

        fun hasUnfinishedLoop(): Boolean {
            val seen = Array(rows) { BooleanArray(columns) }
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val start = Point(x = column, y = row)
                    if (!isTrace(start) || seen[row][column]) continue
                    var previous: Point? = null
                    var current = start
                    var length = 0
                    while (true) {
                        seen[current.y][current.x] = true
                        length++
                        val next = getDirections(current)
                            .mapNotNull { getNeighbour(current, it) }
                            .firstOrNull { it != previous }
                            ?: break
                        if (next == start) return length < traceCells
                        if (!isTrace(next)) break
                        previous = current
                        current = next
                    }
                }
            }
            return false
        }

        fun getTotalTimeToPrint(): Long {
            var total = 0L
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val baseTime = TIME_TO_PRINT[cells[row][column]] ?: 0
                    total += baseTime.toLong() * (1 + row + 1000L * column)
                }
            }
            return total
        }

        fun count(char: Char): Int {
            return cells.sumOf { row -> row.count { value -> value == char } }
        }

        private fun getDirections(point: Point): Set<Direction> {
            return VALID_TRACES[this[point]].orEmpty()
        }

        private fun getNeighbour(point: Point, direction: Direction): Point? {
            val next = point.move(direction)
            val inside = next.x in 0..<columns && next.y in 0..<rows
            return next.takeIf { inside && this[it] != OBSTRUCTION }
        }

        companion object {
            const val DAMAGED = '.'
            const val OBSTRUCTION = '#'

            val DIRECTIONS = listOf(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)
            val VALID_TRACES = mapOf(
                '|' to setOf(Direction.UP, Direction.DOWN),
                '-' to setOf(Direction.LEFT, Direction.RIGHT),
                'F' to setOf(Direction.DOWN, Direction.RIGHT),
                '7' to setOf(Direction.DOWN, Direction.LEFT),
                'L' to setOf(Direction.UP, Direction.RIGHT),
                'J' to setOf(Direction.UP, Direction.LEFT),
            )
            val TIME_TO_PRINT = mapOf(
                '|' to 2,
                '-' to 3,
                'F' to 5,
                '7' to 7,
                'L' to 11,
                'J' to 13
            )
        }
    }

}
