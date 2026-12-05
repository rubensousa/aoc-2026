import aoc.Day05
import com.google.common.truth.Truth.assertThat
import kotlin.test.Test

class Day05Test {

    @Test
    fun `sample test`() {
        val buttons = getTestButtons()
        assertThat(Day05.part1(buttons)).isEqualTo(4268)
        assertThat(Day05.part2(buttons)).isEqualTo(35332647)
    }

    // [9] [*9] [/2] [1->9] [oct] [bksp]
    private fun getTestButtons(): List<Day05.MicrowaveButton> {
        return listOf(
            Day05.MicrowaveButton.Append(9),
            Day05.MicrowaveButton.Multiply(9),
            Day05.MicrowaveButton.Divide(2),
            Day05.MicrowaveButton.Replace(1, 9),
            Day05.MicrowaveButton.Octal,
            Day05.MicrowaveButton.RemoveLastDigit
        )
    }
}
