import aoc.Day04
import com.google.common.truth.Truth.assertThat
import kotlin.test.Test

class Day04Test {

    @Test
    fun `sample test`() {
        assertThat(Day04.part1("?rv")).isEqualTo(2)

        assertThat(Day04.part1("r?ro")).isEqualTo(2)

        assertThat(Day04.part1("???rgb")).isEqualTo(3)
        // ovyvoovy
        assertThat(Day04.part1("o??v???y")).isEqualTo(5)
        // bvbg
        assertThat(Day04.part1("??bg?v??")).isEqualTo(4)
        // bbbbbbbb
        assertThat(Day04.part1("??b?????")).isEqualTo(1)

        assertThat(Day04.part1("gg????rg")).isEqualTo(4)

        assertThat(Day04.part1("x??????o")).isEqualTo(2)

    }
}
