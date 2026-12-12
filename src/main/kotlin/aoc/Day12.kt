package aoc

object Day12 {

    @JvmStatic
    fun main(args: Array<String>) {
        val rooms = parse(readValues("day12-small.txt"))
        printAndReport { part1(rooms) }
    }

    /**
     * Rooms can connect between themselves from a given direction.
     * Example:
     * 9 -> T
     * T -> 9
     *
     * T
     * v
     * 9
     *
     * If we save the shortest paths from every room and every direction,
     * we don't need to compute their full layouts every time
     */
    fun part1(rooms: Map<Char, Room>): Long {
        val recursions = 8
        val levels = mutableListOf(findShortestDoorDistances(rooms))
        repeat(recursions) {
            levels += expand(rooms, levels.last())
        }
        val room = rooms['T']!!
        val template = room.template
        val possibleDoors = List(template.size) { row ->
            Door(point = Point(x = 0, y = row), direction = Direction.LEFT)
        }
        return findShortestDoorDistance(
            template = template,
            level = levels[recursions],
            sources = possibleDoors
        ) { door ->
            door.point.x == template.size - 1 && door.direction == Direction.RIGHT
        }!!
    }

    fun findShortestDoorDistances(rooms: Map<Char, Room>): ShortestDoorDistances {
        val distances = ShortestDoorDistances()
        val directions = Direction.entries
        rooms.values.forEach { room ->
            val grid = room.layout
            val doorDistances = DoorDistances()
            for (i in directions.indices) {
                val fromDirection = directions[i]
                val fromDoor = grid.getDoor(fromDirection)
                for (j in i + 1 until directions.size) {
                    val toDirection = directions[j]
                    val toDoor = grid.getDoor(toDirection)
                    grid.getShortestDistance(from = fromDoor.point, to = toDoor.point)?.let { distance ->
                        doorDistances.link(
                            from = fromDirection,
                            to = toDirection,
                            value = distance.toLong()
                        )
                    }
                }
            }
            distances.add(room.id, doorDistances)
        }
        return distances
    }

    fun expand(rooms: Map<Char, Room>, previous: ShortestDoorDistances): ShortestDoorDistances {
        val distances = ShortestDoorDistances()
        rooms.values.forEach { room ->
            distances.add(room.id, findTemplateDoorDistances(room.template, previous))
        }
        return distances
    }

    fun findTemplateDoorDistances(template: Grid, previous: ShortestDoorDistances): DoorDistances {
        val doorDistances = DoorDistances()
        val directions = Direction.entries
        for (i in directions.indices) {
            val fromDirection = directions[i]
            val fromDoor = template.getDoor(fromDirection)
            for (j in i + 1 until directions.size) {
                val toDirection = directions[j]
                val toDoor = template.getDoor(toDirection)
                findShortestDoorDistance(
                    template = template,
                    level = previous,
                    sources = listOf(fromDoor),
                    isTarget = { target -> target == toDoor }
                )?.let { distance ->
                    doorDistances.link(
                        from = fromDirection,
                        to = toDirection,
                        value = distance
                    )
                }
            }
        }
        return doorDistances
    }

    fun findShortestDoorDistance(
        template: Grid,
        level: ShortestDoorDistances,
        sources: List<Door>,
        isTarget: (Door) -> Boolean,
    ): Long? {
        val distances = mutableMapOf<Door, Long>()
        val queue = ArrayDeque<Door>()
        val visited = mutableSetOf<Door>()
        sources.forEach { door ->
            distances[door] = 0
            queue.add(door)
            visited.add(door)
        }
        while (queue.isNotEmpty()) {
            val door = queue.removeFirst()
            val distance = distances[door]!!
            getDoorMoves(template, level, door).forEach { move ->
                val candidate = distance + move.cost
                val current = distances[move.door]
                if (current == null || candidate < current) {
                    distances[move.door] = candidate
                    if (!visited.contains(move.door)) {
                        visited.add(move.door)
                        queue.add(move.door)
                    }
                }
            }
        }
        return distances.filterKeys(isTarget).values.minOrNull()
    }

    fun getDoorMoves(
        template: Grid,
        level: ShortestDoorDistances,
        door: Door
    ): List<DoorMove> {
        return buildList {
            val doorDistances = level.get(template.get(y = door.point.y, x = door.point.x))
            Direction.entries.mapNotNull { direction ->
                doorDistances.get(from = door.direction, to = direction)?.let { distance ->
                    add(DoorMove(door = Door(point = door.point, direction = direction), cost = distance))
                }
            }
            val nextPoint = door.point.move(door.direction)
            if (template.contains(nextPoint)) {
                add(DoorMove(door = Door(point = nextPoint, direction = door.direction.opposite()), cost = 1))
            }
        }
    }

    class DoorDistances {

        private val entries = mutableMapOf<Direction, MutableMap<Direction, Long>>()

        fun link(from: Direction, to: Direction, value: Long) {
            val fromMap = entries.getOrPut(from) { mutableMapOf() }
            fromMap[to] = value
            val toMap = entries.getOrPut(to) { mutableMapOf() }
            toMap[from] = value
        }

        fun get(from: Direction, to: Direction): Long? {
            return entries[from]?.get(to)
        }

    }

    class ShortestDoorDistances {

        private val entries = mutableMapOf<Char, DoorDistances>()

        fun add(roomId: Char, doorDistances: DoorDistances) {
            entries[roomId] = doorDistances
        }

        fun get(roomId: Char): DoorDistances {
            return entries[roomId] ?: DoorDistances()
        }

    }

    /**
     * Solve the example case using a non optimized solution so we can validate the optimized one later
     */
    fun part1NonOptimized(rooms: Map<Char, Room>, recursions: Int): Int {
        var currentRoom = rooms['T']!!
        repeat(recursions) {
            currentRoom = currentRoom.expand(rooms)
        }
        val resolvedGrid = currentRoom.resolveLayout(rooms)
        return bfs(resolvedGrid)!!
    }

    fun bfs(layout: Grid): Int? {
        val queue = ArrayDeque<Path>()
        val visited = mutableSetOf<Point>()
        // Start from valid left points
        for (row in 0 until layout.size) {
            if (layout.isPathAt(y = row, x = 0)) {
                val point = Point(y = row, x = 0)
                queue.add(Path(point = point, length = 0))
                visited.add(point)
            }
        }

        while (queue.isNotEmpty()) {
            val currentPath = queue.removeFirst()
            if (currentPath.point.x == layout.size - 1) {
                return currentPath.length
            }
            layout.getPathNeighbors(currentPath.point).forEach { nextPoint ->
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
        val length: Int,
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

        val columns: Int = entries[0].size
        val size = entries.size

        constructor(size: Int) : this(Array(size) { CharArray(size) { '#' } })

        fun get(y: Int, x: Int): Char = entries[y][x]

        fun set(y: Int, x: Int, value: Char) {
            entries[y][x] = value
        }

        fun contains(point: Point): Boolean {
            return point.x in 0..<size && point.y in 0..<size
        }

        fun isPathAt(y: Int, x: Int): Boolean {
            return entries[y][x] == '.'
        }

        fun getShortestDistance(from: Point, to: Point): Int? {
            val queue = ArrayDeque<Path>()
            val visited = mutableSetOf<Point>()
            visited.add(from)
            queue.add(
                Path(
                    point = from,
                    length = 0
                )
            )
            while (queue.isNotEmpty()) {
                val currentPath = queue.removeFirst()
                if (currentPath.point == to) {
                    return currentPath.length
                }
                getPathNeighbors(currentPath.point).forEach { nextPoint ->
                    if (!visited.contains(nextPoint)) {
                        visited.add(nextPoint)
                        queue.add(currentPath.next(nextPoint))
                    }
                }
            }
            return null
        }

        fun getDoor(direction: Direction): Door {
            val middle = size / 2
            val last = size - 1
            val point = when (direction) {
                Direction.UP -> Point(x = middle, y = 0)
                Direction.DOWN -> Point(x = middle, y = last)
                Direction.LEFT -> Point(x = 0, y = middle)
                Direction.RIGHT -> Point(x = last, y = middle)
            }
            return Door(point = point, direction = direction)
        }

        fun getPathNeighbors(point: Point): List<Point> {
            return Direction.entries.mapNotNull { direction ->
                val nextPoint = point.move(direction)
                nextPoint.takeIf {
                    contains(nextPoint) && isPathAt(y = nextPoint.y, x = nextPoint.x)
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

    data class Door(
        val point: Point,
        val direction: Direction,
    )

    data class DoorMove(
        val door: Door,
        val cost: Long,
    )

    data class LongPoint(
        val x: Long,
        val y: Long
    ) {

        fun move(direction: Direction): LongPoint {
            return LongPoint(x = direction.dx + x, y = direction.dy + y)
        }

    }
}
