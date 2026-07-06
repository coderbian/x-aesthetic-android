package com.xaesthetic.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ProCameraSettingsTest {
    @Test
    fun clampedTo_keepsSupportedFocusMode() {
        val capabilities = CameraCapabilities(
            continuousFocusSupported = true,
            multiFocusSupported = true,
        )

        val clamped = ProCameraSettings(focusMode = ProFocusMode.Multi)
            .clampedTo(capabilities)

        assertEquals(ProFocusMode.Multi, clamped.focusMode)
    }

    @Test
    fun clampedTo_fallsBackToPreferredFocusModeWhenRequestedIsUnsupported() {
        val capabilities = CameraCapabilities(
            continuousFocusSupported = false,
            multiFocusSupported = false,
            manualFocusSupported = true,
        )

        val clamped = ProCameraSettings(focusMode = ProFocusMode.Continuous)
            .clampedTo(capabilities)

        assertEquals(ProFocusMode.Manual, clamped.focusMode)
    }

    @Test
    fun clampedTo_doesNotForceContinuousWhenNoFocusModesSupported() {
        val capabilities = CameraCapabilities(
            continuousFocusSupported = false,
            multiFocusSupported = false,
            manualFocusSupported = false,
        )

        val clamped = ProCameraSettings(focusMode = ProFocusMode.Multi)
            .clampedTo(capabilities)

        assertEquals(ProFocusMode.Multi, clamped.focusMode)
    }

    @Test
    fun preferredProFocusMode_returnsFirstSupportedMode() {
        val capabilities = CameraCapabilities(
            continuousFocusSupported = false,
            multiFocusSupported = true,
            manualFocusSupported = true,
        )

        assertEquals(ProFocusMode.Multi, capabilities.preferredProFocusMode())
    }

    @Test
    fun preferredProFocusMode_returnsNullWhenNoneSupported() {
        val capabilities = CameraCapabilities(
            continuousFocusSupported = false,
            multiFocusSupported = false,
            manualFocusSupported = false,
        )

        assertEquals(null, capabilities.preferredProFocusMode())
    }
}
