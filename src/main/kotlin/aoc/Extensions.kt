package aoc

import java.io.File
import kotlin.system.measureNanoTime
import kotlin.system.measureTimeMillis

fun readValues(path: String): List<String> {
    return File("inputs/$path").readLines()
}

fun readValue(path: String): String {
    return File("inputs/$path").readText()
}

fun Any?.printObject() = println(this)

fun printAndReport(action: () -> Any) {
    var output: Any?
    action()
    val time = measureNanoTime {
        output = action()
    }
    println("$output | Generated in ${time / 1000} us")
}