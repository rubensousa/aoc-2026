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
        var instructionSize = 1
        while (instructionSize < barcode.length) {
            var matches = 0
            outer@ for (i in 0 until instructionSize) {
                val visited = mutableSetOf<Char>()
                val firstChar = barcode[i]
                visited.add(firstChar)
                for (j in i + instructionSize until barcode.length step instructionSize) {
                    visited.add(barcode[j])
                }
                val expectedCount = if (visited.contains('?') && visited.size > 1) 2 else 1
                if (visited.size != expectedCount) {
                    break@outer
                }
                matches++
            }
            if (matches == instructionSize) {
                return instructionSize
            }
            instructionSize++
        }
        return barcode.length
    }

}
