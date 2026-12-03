package aoc

object Day03 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day03.txt")
        val grid = buildGrid(input)
        println(part1(grid))
        println(part2(grid))
    }

    fun buildGrid(input: List<String>): Grid {
        val matrix = input.map { line ->
            line.map { char ->
                when (char) {
                    '.' -> GridPoint.EMPTY
                    '#' -> GridPoint.TREE
                    else -> throw IllegalArgumentException("Invalid character: $char")
                }
            }
        }
        return Grid(matrix)
    }

    fun part1(grid: Grid): Int {
        var total = 0
        for (r in 0 until grid.rows) {
            for (c in 0 until grid.columns) {
                if (grid.isTree(r, c)) {
                    var currentDistance = 1
                    while (r + currentDistance < grid.rows && c + currentDistance < grid.columns) {
                        val isTreeTopRight = grid.isTree(r, c + currentDistance)
                        val isTreeBottomLeft = grid.isTree(r + currentDistance, c)
                        val isTreeBottomRight = grid.isTree(r + currentDistance, c + currentDistance)
                        if (isTreeTopRight && isTreeBottomLeft && isTreeBottomRight) {
                            total++
                        }
                        currentDistance++
                    }
                }
            }
        }
        return total
    }

    /**
     * ..#....
     * ....#..
     * .#....#
     * ...#...
     * #....#.
     * ..#....
     * ....#..
     */
    fun part2(grid: Grid): Int {
        var total = 0
        for (r in 0 until grid.rows) {
            for (c in 0 until grid.columns) {
                if (grid.isTree(r, c)) {
                    for (r2 in r until grid.rows) {
                        for (c2 in c + 1 until grid.columns) {
                            if (grid.isTree(r2, c2)) {
                                val colDiff = c2 - c
                                val bottomLeftY = r + colDiff
                                val bottomLeftX = c - (r2 - r)
                                val bottomRightX = bottomLeftX + colDiff
                                val bottomRightY = r2 + colDiff
                                if (grid.isTree(bottomLeftY, bottomLeftX)
                                    && grid.isTree(bottomRightY, bottomRightX)
                                ) {
                                    total++
                                }
                            }
                        }
                    }
                }
            }
        }
        return total
    }


    class Grid(
        private val matrix: List<List<GridPoint>>
    ) {

        val rows = matrix.size
        val columns = matrix.firstOrNull()?.size ?: 0

        fun isTree(row: Int, column: Int): Boolean {
            if (row !in 0 until rows || column !in 0 until columns) {
                return false
            }
            return matrix[row][column] == GridPoint.TREE
        }

    }

    enum class GridPoint {
        EMPTY,
        TREE,
    }

}
