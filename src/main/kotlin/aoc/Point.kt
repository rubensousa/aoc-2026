package aoc

import kotlin.math.abs

data class Point(
    val x: Int,
    val y: Int
) {

    override fun toString(): String {
        return "$x,$y"
    }

    fun move(dx: Int, dy: Int): Point {
        return Point(x = dx + x, y = dy + y)
    }

    fun move(direction: Direction): Point {
        return Point(x = direction.dx + x, y = direction.dy + y)
    }

    fun manhattanDistance(other: Point): Int {
        return abs(x - other.x) + abs(y - other.y)
    }

}

enum class Direction(val dx: Int, val dy: Int) {
    UP(dx = 0, dy = -1),
    DOWN(dx = 0, dy = 1),
    LEFT(dx = -1, dy = 0),
    RIGHT(dx = 1, dy = 0);

    fun opposite(): Direction {
        return when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }
    }
}