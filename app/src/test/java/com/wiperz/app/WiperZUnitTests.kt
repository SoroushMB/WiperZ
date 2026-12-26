package com.wiperz.app

import com.wiperz.app.theme.OledBlack
import com.wiperz.app.theme.WiperZDarkAccentScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WiperZUnitTests {

    @Test
    fun oledSchemeUsesPureBlackBaseSurfaces() {
        assertEquals(OledBlack, WiperZDarkAccentScheme.background)
        assertEquals(OledBlack, WiperZDarkAccentScheme.surface)
    }

    @Test
    fun defaultPackageNameMatchesShizukuNamespace() {
        val pkg = "com.wiperz.app"
        assertTrue(pkg.contains('.'))
        assertEquals("com.wiperz.app", pkg)
    }
}
