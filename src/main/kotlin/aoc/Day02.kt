package aoc

object Day02 {

    private val indexes = Color.entries.associateWith { Color.entries.indexOf(it) }

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValue("day02.txt")
        val codes = mapCodes(input)
        println(part1(codes))
        println(part2(codes))
    }

    fun mapCodes(input: String): List<Color> {
        val colors = Color.entries.associateBy { it.code }
        return input.mapNotNull { colors[it] }
    }

    fun part1(program: List<Color>): Long {
        val circularArray = CircularArray(initialColor = Color.Red)
        return program.sumOf { nextColor -> circularArray.move(nextColor) }
    }

    fun part2(program: List<Color>): Long {
        val newProgram = arrange(program)
        val circularArray = CircularArray(initialColor = Color.Red)
        return newProgram.sumOf { nextColor -> circularArray.move(nextColor) }
    }

    private fun arrange(program: List<Color>): List<Color> {
        val occurrences = mutableMapOf<Color, Int>()
        program.forEach { color ->
            occurrences[color] = occurrences.getOrDefault(color, 0) + 1
        }
        var currentColor = Color.Red
        val newProgram = mutableListOf<Color>()
        while (occurrences.isNotEmpty()) {
            val nextColor = findNextColor(currentColor, occurrences)
            newProgram.add(nextColor)
            occurrences[nextColor] = occurrences.getOrDefault(nextColor, 0) - 1
            if (occurrences[nextColor] == 0) {
                occurrences.remove(nextColor)
            }
            currentColor = nextColor
        }
        return newProgram
    }

    private fun findNextColor(
        currentColor: Color,
        occurrences: Map<Color, Int>
    ): Color {
        if (occurrences.containsKey(currentColor)) {
            return currentColor
        }
        val currentIndex = indexes[currentColor]!!
        for (i in currentIndex - 1 downTo 0) {
            if (occurrences.containsKey(Color.entries[i])) {
                return Color.entries[i]
            }
        }
        for (i in Color.entries.size - 1 downTo currentIndex + 1) {
            if (occurrences.containsKey(Color.entries[i])) {
                return Color.entries[i]
            }
        }
        throw IllegalStateException("No next color found")
    }

    class CircularArray(initialColor: Color) {

        private var currentColor = initialColor
        private val indexes = Color.entries.associateWith { Color.entries.indexOf(it) }

        fun move(nextColor: Color): Long {
            if (currentColor == nextColor) {
                return Color.entries.size.toLong()
            }
            val currentIndex = indexes[currentColor]!!
            val nextIndex = indexes[nextColor]!!
            currentColor = nextColor
            return if (nextIndex > currentIndex) {
                nextIndex.toLong() - currentIndex
            } else {
                Color.entries.size.toLong() - currentIndex + nextIndex
            }
        }

    }

    enum class Color(val code: Char) {
        Red('r'),
        Orange('o'),
        Yellow('y'),
        Green('g'),
        Blue('b'),
        Violet('v');
    }

}
