package aoc

import kotlin.math.roundToLong
import kotlin.math.sqrt

object Day08 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = readValues("day08.txt")
        val seed = input[0].split(": ").last()
        val start = input[1].split(": ").last().toInt()
        val length = input[2].split(": ").last().toInt()
        printAndReport {
            part1(
                seed = seed,
                passwordStart = start,
                passwordLength = length
            )
        }
        printAndReport {
            part2(
                seed = seed,
                passwordStart = start + 100000000000000L,
                passwordLength = length
            )
        }
    }

    fun part1(
        seed: String,
        passwordStart: Int,
        passwordLength: Int,
    ): String {
        val startIndex = passwordStart - 1
        val endIndex = startIndex + passwordLength
        val stringBuilder = StringBuilder()
        stringBuilder.append(seed)
        var currentStep = 1
        while (stringBuilder.length <= endIndex) {
            val startIndex = currentStep - 1
            val endIndex = startIndex + currentStep - 1
            for (i in endIndex downTo startIndex) {
                stringBuilder.append(stringBuilder[i])
            }
            currentStep++
        }
        return stringBuilder.substring(startIndex, endIndex)
    }


    fun part2(
        seed: String,
        passwordStart: Long,
        passwordLength: Int,
    ): String {
        val seedLength = seed.length.toLong()
        val password = StringBuilder()
        repeat(passwordLength) { i ->
            var index = passwordStart - 1 + i
            while (index >= seedLength) {
                val appendedIndex = index - seedLength
                val step = getOriginStep(appendedIndex)
                val offsetInStep = appendedIndex - getTotalLength(step - 1)
                index = 2 * step - 2 - offsetInStep
            }
            password.append(seed[index.toInt()])
        }
        return password.toString()
    }

    /**
     * Each step adds 1,2,3,4 to the length, so we can calculate for any n with: n(n+1)/2
     */
    fun getTotalLength(steps: Long): Long {
        return steps * (steps + 1) / 2
    }

    /**
     * Sequence length = n(n+1)/2
     * <=> L = N(N+1)/2
     * <=> N^2+N - 2L = 0
     * <=> N = (-1 + sqrt(1 - 4 * (-2L)) / 2
     * <=> N = (-1 + sqrt(1 + 8 * L) / 2
     */
    fun getOriginStep(appendedIndex: Long): Long {
        var step = ((-1 + sqrt(1.0 + 8.0 * appendedIndex)) / 2).roundToLong()
        while (getTotalLength(step) <= appendedIndex) {
            step++
        }
        return step
    }

}
