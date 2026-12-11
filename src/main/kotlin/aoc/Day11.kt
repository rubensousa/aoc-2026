package aoc

object Day11 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = parseInstructions(readValues("day11.txt"))
        // 8523187
        printAndReport { part1(input, itemId = 2026) }
        // 213349098628744
        printAndReport { part2(input, itemId = 2026) }
    }

    fun part1(instructions: List<Instruction>, itemId: Long): Long {
        var acc = itemId
        for (instruction in instructions) {
            val conditional = instruction.conditional
            if (conditional != null && !conditional.matches(acc)) {
                continue
            }
            acc = acc(instruction, acc)
        }
        return acc
    }

    fun part2(instructions: List<Instruction>, itemId: Long): Long {
        val limit = 1000000000000000000L
        var segments = listOf(Segment(-limit, limit, count = 1))
        reduce(instructions).forEach { instruction ->
            segments = step(segments, instruction)
        }
        return segments
            .filter { segment -> segment.contains(itemId) }
            .sumOf { segment -> segment.count }
    }

    private fun acc(instruction: Instruction, acc: Long): Long {
        return when (instruction) {
            is Instruction.AddToAccumulator -> acc + instruction.value
            is Instruction.SubtractAccumulatorFrom -> instruction.value - acc
        }
    }

    data class Segment(
        val from: Long,
        val to: Long,
        val count: Long
    ) {

        fun contains(value: Long): Boolean {
            return value in from..to
        }

        fun isAttachableTo(next: Segment): Boolean {
            return to + 1 == next.from && count == next.count
        }
    }


    private fun step(
        segments: List<Segment>,
        instruction: Instruction
    ): List<Segment> {
        val next = mutableListOf<Segment>()
        segments.forEach { segment ->
            when (val conditional = instruction.conditional) {
                null -> {
                    next.add(apply(instruction, segment))
                }

                is Conditional.IfLessThan -> {
                    // executed
                    segment.clamp(segment.from, conditional.value - 1)?.let { next.add(apply(instruction, it)) }
                    // skipped
                    segment.clamp(conditional.value, segment.to)?.let { next.add(it) }
                }

                is Conditional.IfGreaterThan -> {
                    // executed
                    segment.clamp(conditional.value + 1, segment.to)?.let { next.add(apply(instruction, it)) }
                    // skipped
                    segment.clamp(segment.from, conditional.value)?.let { next.add(it) }
                }
            }

        }
        return merge(next)
    }

    private fun Segment.clamp(from: Long, to: Long): Segment? {
        val start = maxOf(this.from, from)
        val end = minOf(this.to, to)
        return if (start <= end) {
            Segment(start, end, count)
        } else {
            null
        }
    }

    private fun apply(instruction: Instruction, segment: Segment): Segment {
        return when (instruction) {
            is Instruction.AddToAccumulator -> {
                Segment(
                    from = segment.from + instruction.value,
                    to = segment.to + instruction.value,
                    count = segment.count
                )
            }

            is Instruction.SubtractAccumulatorFrom -> {
                Segment(
                    from = instruction.value - segment.to,
                    to = instruction.value - segment.from,
                    count = segment.count
                )
            }
        }
    }

    private fun merge(segments: List<Segment>): List<Segment> {
        // Find every point where a segment starts, or where one has just ended.
        val borders = segments
            .flatMap { listOf(it.from, it.to + 1) }
            .distinct()
            .sorted()

        val combined = borders.zipWithNext { end, start ->
            val count = segments
                .filter { segment -> segment.contains(end) }
                .sumOf { segment -> segment.count }
            Segment(from = end, to = start - 1, count = count)
        }.filter { it.count > 0 }

        return join(combined)
    }

    /**
     * Segments that share a border and count are just one segment
     */
    private fun join(segments: List<Segment>): List<Segment> {
        val joined = mutableListOf<Segment>()
        segments.forEach { segment ->
            val previous = joined.lastOrNull()
            if (previous != null && previous.isAttachableTo(segment)) {
                joined[joined.lastIndex] = previous.copy(to = segment.to)
            } else {
                joined.add(segment)
            }
        }
        return joined
    }

    /**
     * The conditionals in the input are what makes every calculation different from a given input
     * So we can simplify chains of instructions without conditionals into a single new instruction
     *
     * Doesn't solve the input because the tree is too large, just saving here for reference
     */
    fun part2Slow(instructions: List<Instruction>, itemId: Long): Long {
        val reducedInstructions = reduce(instructions)
        return count(itemId, index = reducedInstructions.size - 1, reducedInstructions)
    }

    fun count(acc: Long, index: Int, instructions: List<Instruction>): Long {
        if (index < 0) {
            return 1L
        }

        val instruction = instructions[index]
        val conditional = instruction.conditional
        val previousIndex = index - 1

        if (conditional == null) {
            return count(inverseAcc(instruction, acc), previousIndex, instructions)
        }

        var total = 0L

        // Case 1: the instruction ran, because it matched the conditional
        val inverseAcc = inverseAcc(instruction, acc)
        if (conditional.matches(inverseAcc)) {
            total += count(inverseAcc, previousIndex, instructions)
        }

        // Case 2: the instruction was skipped, so the value didn't change
        if (!conditional.matches(acc)) {
            total += count(acc, previousIndex, instructions)
        }

        return total
    }

    private fun reduce(instructions: List<Instruction>): List<Instruction> {
        val output = mutableListOf<Instruction>()
        val currentIndex = instructions.indexOfFirst { it.conditional == null }
        // Add all instructions with conditionals
        for (i in 0 until currentIndex) {
            output.add(instructions[i])
        }
        var prev: Instruction? = instructions[currentIndex]
        for (i in currentIndex + 1 until instructions.size) {
            val next = instructions[i]
            // Conditional instructions need to stay
            if (next.conditional != null) {
                prev?.let { output.add(it) }
                prev = null
                output.add(next)
                continue
            }
            if (prev == null) {
                prev = next
            } else if (prev is Instruction.AddToAccumulator && next is Instruction.AddToAccumulator) {
                prev = Instruction.AddToAccumulator(prev.value + next.value)
            } else if (prev is Instruction.SubtractAccumulatorFrom && next is Instruction.AddToAccumulator) {
                prev = Instruction.SubtractAccumulatorFrom(next.value + prev.value)
            } else if (prev is Instruction.AddToAccumulator && next is Instruction.SubtractAccumulatorFrom) {
                prev = Instruction.SubtractAccumulatorFrom(next.value - prev.value)
            } else if (prev is Instruction.SubtractAccumulatorFrom && next is Instruction.SubtractAccumulatorFrom) {
                prev = Instruction.AddToAccumulator(next.value - prev.value)
            }
            if (i == instructions.size - 1) {
                output.add(prev)
            }
        }
        return output
    }

    private fun inverseAcc(lastInstruction: Instruction, acc: Long): Long {
        return when (lastInstruction) {
            // acc = v - acc
            is Instruction.SubtractAccumulatorFrom -> lastInstruction.value - acc
            // acc = acc + v
            is Instruction.AddToAccumulator -> acc - lastInstruction.value
        }
    }

    sealed interface Conditional {

        val value: Long

        fun matches(acc: Long): Boolean

        data class IfLessThan(override val value: Long) : Conditional {
            override fun matches(acc: Long): Boolean {
                return acc < value
            }

        }

        data class IfGreaterThan(override val value: Long) : Conditional {
            override fun matches(acc: Long): Boolean {
                return acc > value
            }
        }

    }

    sealed interface Instruction {
        val conditional: Conditional?

        data class AddToAccumulator(
            val value: Long,
            override val conditional: Conditional? = null
        ) : Instruction

        data class SubtractAccumulatorFrom(
            val value: Long,
            override val conditional: Conditional? = null
        ) : Instruction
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
