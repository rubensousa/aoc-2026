import aoc.Day02
import com.google.common.truth.Truth.assertThat
import kotlin.test.Test

class Day02Test {

    @Test
    fun `next color`() {
        val circularArray = Day02.CircularArray(Day02.Color.Red)

        assertThat(circularArray.move(Day02.Color.Red)).isEqualTo(6L)
        assertThat(circularArray.move(Day02.Color.Orange)).isEqualTo(1L)
    }

    @Test
    fun `sample test`() {
        assertThat(Day02.part1( Day02.mapCodes("obbvb"))).isEqualTo(16)
        assertThat(Day02.part1(Day02.mapCodes("roygbv"))).isEqualTo(11)
        assertThat(Day02.part1(Day02.mapCodes("vbgyor"))).isEqualTo(30)
        assertThat(Day02.part1(Day02.mapCodes("vvvvvv"))).isEqualTo(35)
    }

    @Test
    fun `sample test part2`() {
        assertThat(Day02.part2( Day02.mapCodes("vrvbvg"))).isEqualTo(33)
        assertThat(Day02.part2( Day02.mapCodes("groovyyoyo"))).isEqualTo(55)
        assertThat(Day02.part2( Day02.mapCodes("roygbvroygbvroygbv"))).isEqualTo(103)
    }
}
