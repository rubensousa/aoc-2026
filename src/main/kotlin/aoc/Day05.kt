package aoc

object Day05 {

    @JvmStatic
    fun main(args: Array<String>) {
        val input = parseCommands(readValue("day05.txt"))
        printAndReport { part1(input) }
        printAndReport { part2(input) }
    }

    fun part1(buttons: List<MicrowaveButton>): Int {
        val stack = ArrayDeque<Traversal>()
        val visited = mutableSetOf<Int>()
        stack.add(Traversal(presses = 0, value = 0))
        while (stack.isNotEmpty()) {
            val current = stack.removeFirst()
            if (current.presses == 3) {
                visited.add(current.value)
                continue
            }
            buttons.forEach { button ->
                val nextValue = press(current.value, button)
                stack.add(Traversal(presses = current.presses + 1, value = nextValue))
            }
        }
        return visited.sum()
    }

    fun part2(buttons: List<MicrowaveButton>): Int {
        val stack = ArrayDeque<Int>()
        val visited = mutableSetOf<Int>()
        stack.add(0)
        while (stack.isNotEmpty()) {
            val current = stack.removeFirst()
            if (visited.contains(current)) {
                continue
            }
            visited.add(current)
            buttons.forEach { button ->
                val nextValue = press(current, button)
                if (nextValue.toString().length <= 4) {
                    stack.add(nextValue)
                }
            }
        }
        return visited.sum()
    }

    private fun press(currentValue: Int, button: MicrowaveButton): Int {
        return when (button) {
            is MicrowaveButton.Append -> currentValue * 10 + button.value
            is MicrowaveButton.Multiply -> currentValue * button.value
            is MicrowaveButton.Divide -> currentValue / button.value
            is MicrowaveButton.Replace -> currentValue.toString()
                .replace(button.source.toString(), button.target.toString()).toInt()

            MicrowaveButton.Octal -> Integer.toOctalString(currentValue).toInt()
            MicrowaveButton.RemoveLastDigit -> currentValue / 10
        }
    }

    data class Traversal(
        val presses: Int,
        val value: Int
    )

    // [oct] [bksp] [6] [*9] [1->9] [/3] [*7] [0->9] [3]
    fun parseCommands(line: String): List<MicrowaveButton> {
        val buttons = Regex("""\[([^]]+)]""")
            .findAll(line).map { it.groupValues[1].trim() }.toList()
        return buttons.map { button ->
            when {
                button == "oct" -> MicrowaveButton.Octal
                button == "bksp" -> MicrowaveButton.RemoveLastDigit
                button.startsWith("*") -> {
                    MicrowaveButton.Multiply(button.substring(1).toInt())
                }
                button.startsWith("/") -> {
                    MicrowaveButton.Divide(button.substring(1).toInt())
                }
                button.contains("->") -> {
                    val (source, target) = button.split("->").map { it.toInt() }
                    MicrowaveButton.Replace(source, target)
                }
                else -> MicrowaveButton.Append(button.toInt())
            }
        }
    }

    sealed interface MicrowaveButton {
        data class Append(val value: Int) : MicrowaveButton
        data class Multiply(val value: Int) : MicrowaveButton
        data class Divide(val value: Int) : MicrowaveButton
        data class Replace(val source: Int, val target: Int) : MicrowaveButton
        data object Octal : MicrowaveButton
        data object RemoveLastDigit : MicrowaveButton
    }

}
