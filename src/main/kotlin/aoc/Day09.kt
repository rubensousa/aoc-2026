package aoc

import kotlin.collections.indices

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
            Array(columns) { column ->
                input[row][column]
            }
        }
        // 7963537566
        printAndReport { part1(Grid(entries)) }
        // 8696103807
        printAndReport { part2(Grid(entries)) }
    }

    fun part1(grid: Grid): Long {
        fill(grid)
        return grid.getTotalTimeToPrint()
    }

    fun part2(grid: Grid): Long {
        val solved = solve(grid)!!
        return solved.getTotalTimeToPrint()
    }

    fun solve(grid: Grid): Grid? {
        // Fill as much as possible before continuing, same as part 1
        fill(grid)

        // Check if we found our solution
        if (grid.damagedTraces == 0) {
            return grid
        }

        // Check if the grid is still valid and exit early if not
        if (grid.hasDeadCell() || grid.hasBrokenKnownTrace() || grid.hasPrematureLoop()) {
            return null
        }

        // Search for the next unknown trace with the least amount of possibilities
        var nextPoint: Point? = null
        var nextCandidates: List<Char> = emptyList()
        for (row in 0 until grid.rows) {
            for (column in 0 until grid.columns) {
                val point = Point(x = column, y = row)
                if (!grid.isUnknownTrace(point)) continue
                val candidates = grid.getAllValidCandidates(point)
                if (nextPoint == null || candidates.size < nextCandidates.size) {
                    nextPoint = point
                    nextCandidates = candidates
                }
            }
        }

        // Solve recursively
        for (candidate in nextCandidates) {
            val copy = grid.copy().apply { set(candidate, nextPoint!!) }
            solve(copy)?.let { return it }
        }
        return null
    }


    fun fill(grid: Grid) {
        var lastDamagedTraces = 0
        while (lastDamagedTraces != grid.damagedTraces) {
            lastDamagedTraces = grid.damagedTraces
            for (row in 0 until grid.rows) {
                for (column in 0 until grid.columns) {
                    grid.recover(Point(x = column, y = row))
                }
            }
        }
    }

    class Grid(
        private val entries: Array<Array<Char>>
    ) {

        val rows = entries.size
        val columns = entries[0].size
        var damagedTraces = count('.')
        private val obstructions = count('#')
        private val traces = listOf('|', '-', 'F', '7', 'L', 'J')
        private val allDirections = listOf(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)

        fun copy(): Grid {
            val newArray = Array(rows) { row -> Array(columns) { column -> entries[row][column] } }
            return Grid(newArray)
        }

        fun hasDeadCell(): Boolean {
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val point = Point(x = column, y = row)
                    if (isUnknownTrace(point) && getAllValidCandidates(point).isEmpty()) {
                        return true
                    }
                }
            }
            return false
        }

        fun hasBrokenKnownTrace(): Boolean {
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val point = Point(x = column, y = row)
                    if (!isKnownTrace(point)) continue
                    for (direction in getDirections(getTraceAt(point))) {
                        val newPoint = getPointAtDirection(point, direction) ?: return true
                        if (isKnownTrace(newPoint)
                            && !getDirections(getTraceAt(newPoint)).contains(direction.opposite())
                        ) {
                            return true
                        }
                    }
                }
            }
            return false
        }

        fun hasPrematureLoop(): Boolean {
            val total = getVisitablePoints()
            val seen = Array(rows) { BooleanArray(columns) }
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val start = Point(x = column, y = row)
                    if (!isKnownTrace(start) || seen[row][column]) continue
                    var previous: Point? = null
                    var current = start
                    var length = 0
                    while (true) {
                        seen[current.y][current.x] = true
                        length++
                        val next = getDirections(getTraceAt(current))
                            .mapNotNull { getPointAtDirection(current, it) }
                            .firstOrNull { it != previous }
                            ?: break
                        if (next == start) {
                            if (length < total) return true
                            break
                        }
                        if (!isKnownTrace(next)) break
                        previous = current
                        current = next
                    }
                }
            }
            return false
        }

        fun getVisitablePoints(): Int {
            return rows * columns - obstructions
        }

        fun set(char: Char, point: Point) {
            entries[point.y][point.x] = char
            damagedTraces--
        }

        private fun count(char: Char): Int {
            var total = 0
            for (row in entries.indices) {
                for (column in entries[row].indices) {
                    if (entries[row][column] == char) {
                        total++
                    }
                }
            }
            return total
        }

        fun getTraceAt(point: Point): Char {
            return entries[point.y][point.x]
        }

        fun isKnownTrace(point: Point): Boolean {
            val trace = getTraceAt(point)
            return trace != '.' && trace != '#'
        }

        fun isUnknownTrace(point: Point): Boolean {
            return getTraceAt(point) == '.'
        }

        fun recover(point: Point) {
            if (!isUnknownTrace(point)) return
            val candidates = getAllValidCandidates(point)
            if (candidates.size == 1) {
                set(candidates.first(), point)
            }
        }

        fun getAllValidCandidates(point: Point): List<Char> {
            val required = mutableSetOf<Direction>()
            val forbidden = mutableSetOf<Direction>()

            allDirections.forEach { direction ->
                val neighbour = getPointAtDirection(point, direction)
                when {
                    // Border or obstruction
                    neighbour == null -> forbidden.add(direction)
                    isUnknownTrace(neighbour) -> {
                        // No-op
                    }
                    // Known neighbor pointing back at us
                    getDirections(getTraceAt(neighbour)).contains(direction.opposite()) -> {
                        required.add(direction)
                    }
                    // Known neighbor facing elsewhere
                    else -> forbidden.add(direction)
                }
            }

            return traces.filter { trace ->
                val directions = getDirections(trace)
                directions.containsAll(required) && directions.none { it in forbidden }
            }

        }

        fun getPointAtDirection(point: Point, direction: Direction): Point? {
            val nextPoint = point.move(direction)
            return if (nextPoint.x in 0..<columns && nextPoint.y in 0..<rows && entries[nextPoint.y][nextPoint.x] != '#') {
                nextPoint
            } else {
                null
            }
        }

        fun getDirections(char: Char): List<Direction> {
            return when (char) {
                '|' -> listOf(Direction.UP, Direction.DOWN)
                '-' -> listOf(Direction.LEFT, Direction.RIGHT)
                'F' -> listOf(Direction.DOWN, Direction.RIGHT)
                '7' -> listOf(Direction.DOWN, Direction.LEFT)
                'L' -> listOf(Direction.UP, Direction.RIGHT)
                'J' -> listOf(Direction.UP, Direction.LEFT)
                else -> emptyList()
            }
        }

        fun getTotalTimeToPrint(): Long {
            var total = 0L
            for (row in entries.indices) {
                for (column in entries[row].indices) {
                    val positionFactor = (1 + row + column * 1000)
                    total += getPrintingTimeUs(entries[row][column]) * positionFactor
                }
            }
            return total
        }

        fun getPrintingTimeUs(char: Char): Int {
            return when (char) {
                '|' -> 2
                '-' -> 3
                'F' -> 5
                '7' -> 7
                'L' -> 11
                'J' -> 13
                else -> 0
            }
        }

        fun print() {
            for (row in entries.indices) {
                for (column in entries[row].indices) {
                    print(entries[row][column])
                }
                println()
            }
        }

    }

}