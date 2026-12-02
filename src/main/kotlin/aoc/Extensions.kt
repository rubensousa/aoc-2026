package aoc

import java.io.File

fun readValues(path: String): List<String> {
    return File("inputs/$path").readLines()
}

fun readValue(path: String): String {
    return File("inputs/$path").readText()
}