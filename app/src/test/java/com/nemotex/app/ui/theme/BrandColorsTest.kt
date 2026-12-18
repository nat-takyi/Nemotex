package com.nemotex.app.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandColorsTest {
    @Test
    fun coralMeetsWcagAaForLargeTextOnNavy() {
        assertTrue(contrastRatio(BrandColors.Coral, BrandColors.Navy) >= 3.0)
    }

    @Test
    fun turquoiseMeetsWcagAaForNormalTextOnNavy() {
        assertTrue(contrastRatio(BrandColors.Turquoise, BrandColors.Navy) >= 4.5)
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val luminance = listOf(relativeLuminance(first), relativeLuminance(second)).sortedDescending()
        return (luminance[0] + 0.05) / (luminance[1] + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun linearize(channel: Float): Double {
            val value = channel.toDouble()
            return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
        }

        return 0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)
    }
}
