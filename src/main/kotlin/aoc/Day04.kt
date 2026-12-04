package aoc

object Day04 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day04.txt")
        printAndReport { part1(input) }
        printAndReport { part2(input) }
    }

    fun part1(barcodes: List<String>): Int {
        return barcodes.sumOf { barcode -> part1(barcode) }
    }

    fun part2(barcodes: List<String>): Int {
        val barcode = StringBuilder()
        barcodes.forEach { line -> barcode.append(line) }
        return part1(barcode.toString())
    }

    fun part1(barcode: String): Int {
        for (size in 1..barcode.length) {
            var matches = 0
            outer@ for (i in 0 until size) {
                val visited = mutableSetOf<Char>()
                val firstChar = barcode[i]
                visited.add(firstChar)
                for (j in i + size until barcode.length step size) {
                    visited.add(barcode[j])
                }
                val expectedCount = if (visited.contains('?') && visited.size > 1) 2 else 1
                if (visited.size != expectedCount) {
                    break@outer
                }
                matches++
            }
            if (matches == size) {
                return size
            }
        }
        return barcode.length
    }

}
