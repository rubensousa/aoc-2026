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
        val unknown = '?'
        for (instructionSize in 1..barcode.length) {
            val instruction = CharArray(instructionSize) { unknown }
            var isValid = true
            inner@ for (i in barcode.indices) {
                val char = barcode[i]
                if (char == '?') {
                    continue
                }
                val instructionIndex = i % instructionSize
                if (instruction[instructionIndex] == unknown) {
                    instruction[instructionIndex] = char
                } else if (instruction[instructionIndex] != char) {
                    isValid = false
                    break@inner
                }
            }
            if (isValid) {
                return instructionSize
            }
        }
        return barcode.length
    }

}
