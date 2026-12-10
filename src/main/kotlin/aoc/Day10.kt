package aoc

import java.util.PriorityQueue
import kotlin.takeIf

object Day10 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day10.txt")
        val linesSeenSoFar = mutableListOf<String>()
        val grids = mutableListOf<Grid>()
        input.forEachIndexed { index, line ->
            if (line.isEmpty() || index == input.size - 1) {
                if (line.isNotEmpty()) {
                    linesSeenSoFar.add(line)
                }
                val grid = Grid(
                    Array(linesSeenSoFar.size) { row ->
                        CharArray(linesSeenSoFar[row].length) { column ->
                            linesSeenSoFar[row][column]
                        }
                    }
                )
                grids.add(grid)
                linesSeenSoFar.clear()
            } else {
                linesSeenSoFar.add(line)
            }
        }
        // 32170844160
        printAndReport { part1(grids) }
        // 730422000
        printAndReport { part2(grids) }
    }

    fun part1(grids: List<Grid>): Long {
        var output = 1L
        grids.forEach { grid ->
            output *= solve(grid).sum()
        }
        return output
    }

    fun solve(grid: Grid): List<Int> {
        val distances = mutableListOf<Int>()
        grid.getRobots().forEach { robot ->
            val queue = ArrayDeque<PathTraversal>()
            val visited = mutableSetOf<Point>()
            queue.add(PathTraversal(point = robot, length = 0))
            while (queue.isNotEmpty()) {
                val (point, length) = queue.removeFirst()
                if (grid.isShelterAt(point)) {
                    distances.add(length)
                    break
                }
                if (visited.contains(point)) {
                    continue
                }
                visited.add(point)
                grid.getNextMoves(point).forEach { neighbor ->
                    if (!visited.contains(neighbor)) {
                        queue.add(PathTraversal(point = neighbor, length = length + 1))
                    }
                }
            }
        }
        return distances
    }

    fun part2(grids: List<Grid>): Long {
        var output = 1L
        grids.forEach { grid ->
            val solution = solve2(grid)
            output *= solution
        }
        return output
    }

    fun solve2(grid: Grid): Int {
        val distanceMap = calculateDistances(grid)
        val instructionVisits = mutableMapOf<List<Point>, Int>()
        // Give priority to the traversals with less instructions
        val queue = PriorityQueue<PartTwoTraversal>()
        val start = PartTwoTraversal(
            robots = grid.getRobots(),
            instructions = 0,
            remainingInstructions = distanceMap.getMaxDistanceToShelter(grid.getRobots()),
        )
        instructionVisits[start.robots] = 0
        queue.add(start)

        while (queue.isNotEmpty()) {
            val (robotPositions, instructions) = queue.poll()

            // Skip if we already reached this combination with fewer instructions
            if (instructions > instructionVisits.getValue(robotPositions)) {
                continue
            }

            if (robotPositions.all { point -> grid.isShelterAt(point) }) {
                return instructions
            }

            // Move all robots at once, in a given direction and continue from there
            Grid.DIRECTIONS.forEach { direction ->
                val nextRobotPositions = grid.broadcast(robotPositions, direction)
                if (nextRobotPositions != robotPositions) {
                    val nextInstructions = instructions + 1
                    if (nextInstructions < (instructionVisits[nextRobotPositions] ?: Int.MAX_VALUE)) {
                        instructionVisits[nextRobotPositions] = nextInstructions
                        queue.add(
                            PartTwoTraversal(
                                robots = nextRobotPositions,
                                instructions = nextInstructions,
                                remainingInstructions = distanceMap.getMaxDistanceToShelter(nextRobotPositions),
                            )
                        )
                    }
                }
            }
        }
        throw IllegalStateException("Solution not found")
    }

    fun calculateDistances(grid: Grid): DistanceMap {
        val distances = mutableMapOf<Point, Int>()
        grid.getShelters().forEach { shelter ->
            val queue = ArrayDeque<PathTraversal>()
            distances[shelter] = 0
            val visited = mutableSetOf<Point>()
            queue.add(PathTraversal(point = shelter, length = 0))
            while (queue.isNotEmpty()) {
                val currentTraversal = queue.removeFirst()
                val currentPoint = currentTraversal.point
                val currentLength = currentTraversal.length
                if (visited.contains(currentPoint)) {
                    continue
                }
                visited.add(currentPoint)
                grid.getNextMoves(currentPoint).forEach { neighbor ->
                    if (!visited.contains(neighbor)) {
                        val nextTraversal = PathTraversal(
                            point = neighbor,
                            length = currentLength + 1,
                        )
                        distances[neighbor] = nextTraversal.length
                        queue.add(nextTraversal)
                    }
                }
            }
        }
        return DistanceMap(distancesToShelter = distances)

    }

    data class DistanceMap(
        val distancesToShelter: Map<Point, Int>
    ) {

        fun getDistanceToShelter(point: Point): Int {
            return distancesToShelter[point]!!
        }

        fun getMaxDistanceToShelter(robots: List<Point>): Int {
            return robots.maxOf { robot -> getDistanceToShelter(robot) }
        }
    }

    data class PathTraversal(
        val point: Point,
        val length: Int,
    )

    data class PartTwoTraversal(
        val robots: List<Point>,
        val instructions: Int,
        val remainingInstructions: Int,
    ) : Comparable<PartTwoTraversal> {

        fun getTotalInstructions(): Int {
            return instructions + remainingInstructions
        }

        override fun compareTo(other: PartTwoTraversal): Int {
            return getTotalInstructions().compareTo(other.getTotalInstructions())
        }
    }

    class Grid(
        private val cells: Array<CharArray>
    ) {

        val rows = cells.size
        val columns = cells[0].size

        private val robots = findAll(ROBOT)
        private val shelters = findAll(SHELTER)

        operator fun get(point: Point): Char = cells[point.y][point.x]

        fun getNextMoves(point: Point): List<Point> {
            return DIRECTIONS.mapNotNull { direction ->
                getNextMove(point, direction)
            }
        }

        fun getNextMove(point: Point, direction: Direction): Point? {
            val next = point.move(direction)
            val inside = next.x in 0..<columns && next.y in 0..<rows
            return next.takeIf { inside && isTraversable(it) }
        }

        fun broadcast(robotPositions: List<Point>, direction: Direction): List<Point> {
            return robotPositions.map { position ->
                getNextMove(position, direction) ?: position
            }
        }

        fun isShelterAt(point: Point): Boolean {
            return this[point] == SHELTER
        }

        fun isTraversable(point: Point): Boolean {
            val value = this[point]
            return value == SHELTER || value == PATH || value == ROBOT
        }

        fun getRobots(): List<Point> {
            return robots
        }

        fun getShelters(): List<Point> {
            return shelters
        }

        fun findAll(target: Char): List<Point> {
            val points = mutableListOf<Point>()
            for (row in 0 until rows) {
                for (col in 0 until columns) {
                    if (cells[row][col] == target) {
                        points.add(Point(x = col, y = row))
                    }
                }
            }
            return points
        }

        fun printWithPositions(robotPositions: List<Point>) {
            println()
            for (row in 0 until rows) {
                for (col in 0 until columns) {
                    val point = Point(x = col, y = row)
                    if (robotPositions.contains(point)) {
                        print(ROBOT)
                    } else if (robots.contains(point)) {
                        print(PATH)
                    } else {
                        print(this[point])
                    }
                }
                println()
            }
        }

        companion object {
            const val PATH = '.'
            const val CRYSTAL = '#'
            const val ROBOT = '@'
            const val SHELTER = 'S'
            val DIRECTIONS = listOf(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)
        }

    }

}
