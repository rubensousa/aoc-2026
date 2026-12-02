package aoc

object Day01 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day01.txt")
        val numbers = input.map { it.toInt() }
        println(part1(numbers))
        println(part2(numbers))
    }

    private fun part1(numbers: List<Int>): Long {
        val occurrences = mutableMapOf<Int, Int>()
        numbers.forEach { number ->
            occurrences[number] = occurrences.getOrDefault(number, 0) + 1
        }

        val top = occurrences.entries.sortedByDescending { it.value }
            .take(3)

        return top[0].key.toLong() * top[1].key.toLong() * top[2].key.toLong()
    }

    private fun part2(numbers: List<Int>): Long {
        val occurrences = mutableMapOf<Int, Int>()
        numbers.forEach { number ->
            occurrences[number] = occurrences.getOrDefault(number, 0) + 1
        }
        val top = occurrences.entries.sortedBy { it.value }.take(3)
        return top[0].key.toLong() * top[1].key.toLong() * top[2].key.toLong()
    }


}
