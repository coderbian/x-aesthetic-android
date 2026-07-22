package com.xaesthetic.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptureStyleTest {
    @Test
    fun fromValue_defaultsToNatural() {
        assertEquals(CaptureStyle.Natural, CaptureStyle.fromValue(null))
        assertEquals(CaptureStyle.Natural, CaptureStyle.fromValue("unknown"))
    }

    @Test
    fun fromValue_supportsDisplayNameAndEnumName() {
        assertEquals(CaptureStyle.BlackAndWhite, CaptureStyle.fromValue("Black & White"))
        assertEquals(CaptureStyle.BlackAndWhite, CaptureStyle.fromValue("BlackAndWhite"))
    }
}
