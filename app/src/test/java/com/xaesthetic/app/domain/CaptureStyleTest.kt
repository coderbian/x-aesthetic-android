package com.xaesthetic.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptureStyleTest {
    @Test
    fun fromValue_defaultsToNone() {
        assertEquals(CaptureStyle.None, CaptureStyle.fromValue(null))
        assertEquals(CaptureStyle.None, CaptureStyle.fromValue("unknown"))
    }

    @Test
    fun fromValue_supportsDisplayNameAndEnumName() {
        assertEquals(CaptureStyle.BlackAndWhite, CaptureStyle.fromValue("Black & White"))
        assertEquals(CaptureStyle.BlackAndWhite, CaptureStyle.fromValue("BlackAndWhite"))
    }
}
