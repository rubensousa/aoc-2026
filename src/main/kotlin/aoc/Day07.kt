package aoc

import com.microsoft.z3.Context
import com.microsoft.z3.IntExpr
import com.microsoft.z3.IntNum
import kotlin.math.abs
import kotlin.math.min

object Day07 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day07.txt")
        val inputs = mutableListOf<Input>()
        input.forEach { text ->
            val fields = text.split(" ")
            val id = fields[0]
            if (text.contains("at")) {
                val absolute = fields.last().split(",")
                inputs.add(
                    Input.Absolute(
                        id = id,
                        x = absolute[0].toInt(),
                        y = absolute[1].toInt()
                    )
                )
            } else if (text.contains("between")) {
                val firstId = fields[fields.size - 3]
                val lastId = fields.last()
                inputs.add(
                    Input.Between(
                        id = id,
                        start = firstId,
                        end = lastId
                    )
                )
            } else if (text.contains("from")) {
                val coordinates = fields[2].split(",")
                val target = fields.last()
                inputs.add(
                    Input.Offset(
                        id = id,
                        dx = coordinates[0].toInt(),
                        dy = coordinates[1].toInt(),
                        reference = target
                    )
                )
            }
        }
        printAndReport { part1(inputs) }
        printAndReport { part2(inputs) }

    }

    fun part1(inputs: List<Input>): String {
        val groups = inputs.associateBy { it.id }
        return solve(inputs = groups, input = groups["SHOVEL"]!!).toString()
    }

    fun solve(inputs: Map<String, Input>, input: Input): Point {
        return when (input) {
            is Input.Absolute -> {
                Point(
                    x = input.x,
                    y = input.y
                )
            }

            is Input.Offset -> {
                input.from(solve(inputs, inputs[input.reference]!!))
            }

            is Input.Between -> {
                val start = solve(inputs, inputs[input.start]!!)
                val end = solve(inputs, inputs[input.end]!!)
                input.from(start, end)
            }
        }
    }

    fun part2(inputs: List<Input>): String {
        return solve(
            target = "X",
            inputs = inputs,
        ).toString()
    }

    // Again with the system of equations... just use a library
    fun solve(
        target: String,
        inputs: List<Input>,
    ): Point {
        Context().use { ctx ->
            val xs = mutableMapOf<String, IntExpr>()
            val ys = mutableMapOf<String, IntExpr>()
            fun x(id: String) = xs.getOrPut(id) { ctx.mkIntConst("${id}_x") }
            fun y(id: String) = ys.getOrPut(id) { ctx.mkIntConst("${id}_y") }
            val two = ctx.mkInt(2)

            val solver = ctx.mkSolver()
            inputs.forEach { input ->
                when (input) {
                    // id = (x, y)
                    is Input.Absolute -> {
                        solver.add(ctx.mkEq(x(input.id), ctx.mkInt(input.x)))
                        solver.add(ctx.mkEq(y(input.id), ctx.mkInt(input.y)))
                    }
                    // id = reference + (dx, dy)
                    is Input.Offset -> {
                        solver.add(ctx.mkEq(x(input.id), ctx.mkAdd(x(input.reference), ctx.mkInt(input.dx))))
                        solver.add(ctx.mkEq(y(input.id), ctx.mkAdd(y(input.reference), ctx.mkInt(input.dy))))
                    }
                    // 2 * id = start + end
                    is Input.Between -> {
                        solver.add(ctx.mkEq(ctx.mkMul(two, x(input.id)), ctx.mkAdd(x(input.start), x(input.end))))
                        solver.add(ctx.mkEq(ctx.mkMul(two, y(input.id)), ctx.mkAdd(y(input.start), y(input.end))))
                    }
                }
            }
            solver.check()
            val model = solver.model
            val px = (model.eval(x(target), true) as IntNum).int
            val py = (model.eval(y(target), true) as IntNum).int
            return Point(px, py)
        }
    }

    sealed interface Input {
        val id: String
        
        data class Absolute(
            override val id: String,
            val x: Int,
            val y: Int
        ) : Input

        data class Between(
            override val id: String,
            val start: String,
            val end: String
        ) : Input {

            fun from(start: Point, end: Point): Point {
                val dx = abs(start.x - end.x) / 2
                val dy = abs(start.y - end.y) / 2
                return Point(
                    x = dx + min(start.x, end.x),
                    y = dy + min(start.y, end.y),
                )
            }
        }

        data class Offset(
            override val id: String,
            val dx: Int,
            val dy: Int,
            val reference: String
        ) : Input {

            fun from(anchor: Point): Point {
                return Point(
                    x = anchor.x + dx,
                    y = anchor.y + dy
                )
            }

        }
    }

}
