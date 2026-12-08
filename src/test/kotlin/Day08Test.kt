import aoc.Day08
import com.google.common.truth.Truth.assertThat
import kotlin.test.Test

class Day08Test {

    @Test
    fun `sample test`() {
        assertThat(
            Day08.part1(
                seed = "abcde",
                passwordStart = 60,
                passwordLength = 8
            )
        ).isEqualTo("dceacbed")
    }

    @Test
    fun `sample part2`() {
        assertThat(
            Day08.part2(
                seed = "abcde",
                passwordStart = 60,
                passwordLength = 8
            )
        ).isEqualTo("dceacbed")
    }

    @Test
    fun `sample test2`() {
        assertThat(
            Day08.part1(
                seed = "abc",
                passwordStart = 60,
                passwordLength = 8
            )
        ).isEqualTo("cbcbcaca")
    }

}
