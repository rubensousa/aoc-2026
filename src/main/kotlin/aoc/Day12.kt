package aoc

object Day12 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day12-small.txt")
        val rooms = parse(input)
        // We can solve at most 5 recursions with the non optimized solution
        repeat(5) { recursions ->
            printAndReport { part1NonOptimized(rooms, recursions = recursions) }
        }
    }

    fun part1(rooms: Map<Char, Room>): Long {
        val room = rooms['T']!!
        val layout = room.resolveLayout(rooms)
        val distance = bfs(layout)
        return distance!!
    }

    /**
     * Solve the example case using a non optimized solution so we can validate the optimized one later
     */
    fun part1NonOptimized(rooms: Map<Char, Room>, recursions: Int): Long {
        return solve(room = rooms['T']!!, rooms, recursions)!!
    }

    fun solve(room: Room, rooms: Map<Char, Room>, recursions: Int): Long? {
        var currentRoom = room
        repeat(recursions) {
            currentRoom = currentRoom.expand(rooms)
        }
        return bfs(currentRoom.resolveLayout(rooms))
    }

    fun bfs(layout: Grid): Long? {
        val queue = ArrayDeque<Path>()
        val visited = mutableSetOf<Point>()
        // Start from valid left points
        for (row in 0 until layout.size) {
            if (layout.isPathAt(y = row, x = 0)) {
                val point = Point(y = row, x = 0)
                queue.add(
                    Path(
                        point = point,
                        length = 0
                    )
                )
                visited.add(point)
            }
        }

        while (queue.isNotEmpty()) {
            val currentPath = queue.removeFirst()
            if (currentPath.point.x == layout.size - 1) {
                return currentPath.length
            }
            layout.getPathNeighbours(currentPath.point).forEach { nextPoint ->
                if (!visited.contains(nextPoint)) {
                    visited.add(nextPoint)
                    queue.add(currentPath.next(nextPoint))
                }
            }

        }
        // Path from left to right not found
        return null
    }

    data class Path(
        val point: Point,
        val length: Long,
    ) {

        fun next(point: Point): Path {
            return Path(
                point = point,
                length = length + 1
            )
        }

    }

    data class Room(
        val id: Char,
        val template: Grid,
        val layout: Grid,
        val originalSize: Int,
    ) {

        fun expand(rooms: Map<Char, Room>): Room {
            return Room(
                id = id,
                template = expandTemplate(rooms),
                layout = layout,
                originalSize = originalSize
            )
        }

        fun resolveLayout(rooms: Map<Char, Room>): Grid {
            val layout = Grid(template.size * originalSize)
            for (row in 0 until template.size) {
                val rowOffset = row * originalSize
                for (col in 0 until template.size) {
                    val colOffset = col * originalSize
                    val room = rooms.getValue(template.get(y = row, x = col))
                    val roomGrid = room.layout
                    for (y in 0 until roomGrid.size) {
                        for (x in 0 until roomGrid.size) {
                            layout.set(y = rowOffset + y, x = colOffset + x, roomGrid.get(y = y, x = x))
                        }
                    }
                }
            }
            return layout
        }

        fun expandTemplate(rooms: Map<Char, Room>): Grid {
            val newGridSize = template.columns * originalSize
            val expandedGrid = Grid(newGridSize)
            for (row in 0 until template.size) {
                val rowOffset = row * originalSize
                for (col in 0 until template.size) {
                    val colOffset = col * originalSize
                    val room = rooms.getValue(template.get(y = row, x = col))
                    val roomGrid = room.template
                    for (y in 0 until roomGrid.size) {
                        for (x in 0 until roomGrid.size) {
                            expandedGrid.set(y = rowOffset + y, x = colOffset + x, roomGrid.get(y = y, x = x))
                        }
                    }
                }
            }
            return expandedGrid
        }

    }

    class Grid(
        private val entries: Array<CharArray>
    ) {

        val rows: Int = entries.size
        val columns: Int = entries[0].size
        val size = entries.size

        constructor(size: Int) : this(Array(size) { CharArray(size) { '.' } })

        fun get(y: Int, x: Int): Char = entries[y][x]

        fun set(y: Int, x: Int, value: Char) {
            entries[y][x] = value
        }

        fun isPathAt(y: Int, x: Int): Boolean {
            return entries[y][x] == '.'
        }

        fun getPathNeighbours(point: Point): List<Point> {
            return Direction.entries.mapNotNull { direction ->
                val nextPoint = point.move(direction)
                nextPoint.takeIf {
                    nextPoint.x in 0..<size && nextPoint.y in 0..<size
                            && isPathAt(y = nextPoint.y, x = nextPoint.x)
                }
            }
        }

        fun print() {
            println(toString())
        }

        override fun toString(): String {
            val stringBuilder = StringBuilder()
            entries.forEach { row ->
                row.forEach { char ->
                    stringBuilder.append(char)
                }
                stringBuilder.appendLine()
            }
            return stringBuilder.toString()
        }

        companion object {

        }

    }

    private fun parse(input: List<String>): Map<Char, Room> {
        val rooms = mutableMapOf<Char, Room>()
        val startIndexes = input.mapIndexedNotNull { index, string ->
            if (string.contains("Room")) {
                index
            } else {
                null
            }
        }
        val roomSectionSize = startIndexes[1] - startIndexes[0]
        input.windowed(size = roomSectionSize - 2, step = roomSectionSize) { lines ->
            val roomId = lines[0].replace("Room ", "").replace("\"", "")
                .replace(":", "")
                .first()
            val template = lines.subList(2, lines.size / 2 + 1)
                .map { it.toCharArray() }
                .toTypedArray()

            val layout = lines.subList(lines.size / 2 + 2, lines.size)
                .map { it.toCharArray() }
                .toTypedArray()
            rooms[roomId] = Room(
                id = roomId,
                template = Grid(template),
                layout = Grid(layout),
                originalSize = template.size
            )
        }
        return rooms
    }


}


data class LongPoint(
    val x: Long,
    val y: Long
) {

    fun move(direction: Direction): LongPoint {
        return LongPoint(x = direction.dx + x, y = direction.dy + y)
    }

}