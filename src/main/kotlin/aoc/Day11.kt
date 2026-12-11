package aoc

object Day11 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = parseInstructions(readValues("day11.txt"))
        printAndReport { part1(input, itemId = 2026) }
    }

    fun part1(instructions: List<Instruction>, itemId: Long): Long {
        var acc = itemId
        for (instruction in instructions) {
            val conditional = instruction.conditional
            if (conditional != null && !conditional.matches(acc)) {
                continue
            }
            acc = when (instruction) {
                is Instruction.AddToAccumulator -> acc + instruction.value
                is Instruction.SubtractAccumulatorFrom -> instruction.value - acc
            }
        }
        return acc
    }

    sealed interface Conditional {

        fun matches(acc: Long): Boolean

        data class IfLessThan(val value: Long) : Conditional {
            override fun matches(acc: Long): Boolean {
                return acc < value
            }

        }

        data class IfGreaterThan(val value: Long) : Conditional {
            override fun matches(acc: Long): Boolean {
                return acc > value
            }
        }

    }

    sealed interface Instruction {
        val conditional: Conditional?

        data class AddToAccumulator(val value: Long, override val conditional: Conditional?) : Instruction
        data class SubtractAccumulatorFrom(val value: Long, override val conditional: Conditional?) : Instruction
    }

    fun parseInstructions(lines: List<String>): List<Instruction> {
        return lines.map { line ->
            val split = line.split(" ")
            val conditional: Conditional? = if (split.size == 9) {
                if (split[7] == ">") {
                    Conditional.IfGreaterThan(split[8].toLong())
                } else {
                    Conditional.IfLessThan(split[8].toLong())
                }
            } else {
                null
            }
            if (split[2] != "acc") {
                Instruction.SubtractAccumulatorFrom(split[2].toLong(), conditional)
            } else {
                Instruction.AddToAccumulator(split[4].toLong(), conditional)
            }
        }
    }
}
