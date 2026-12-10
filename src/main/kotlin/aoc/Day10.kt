package aoc

import kotlin.takeIf

object Day10 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day10.txt")
        val linesSeenSoFar = mutableListOf<String>()
        val grids = mutableListOf<Grid>()
        input.forEachIndexed { index, line ->
            if (line.isEmpty() || index == input.size - 1) {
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
        printAndReport { part1(grids) }
       // printAndReport { part2(grids) }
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
            val queue = ArrayDeque<PartOneTraversal>()
            val visited = mutableSetOf<Point>()
            queue.add(
                PartOneTraversal(
                    point = robot,
                    length = 0
                )
            )
            while (queue.isNotEmpty()) {
                val (point, length) = queue.removeLast()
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
                        queue.add(
                            PartOneTraversal(
                                point = neighbor,
                                length = length + 1
                            )
                        )
                    }
                }
            }
        }
        return distances
    }

    data class PartOneTraversal(
        val point: Point,
        val length: Int,
    )

    class Grid(
        private val cells: Array<CharArray>
    ) {

        val rows = cells.size
        val columns = cells[0].size

        private val robots = findAll(ROBOT)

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

        fun isShelterAt(point: Point): Boolean {
            return this[point] == SHELTER
        }

        fun isTraversable(point: Point): Boolean {
            val value = this[point]
            return value == SHELTER || value == PATH
        }

        fun getRobots(): List<Point> {
            return robots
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
            println("||||||||||||||||||||")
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
            println("||||||||||||||||||||")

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
