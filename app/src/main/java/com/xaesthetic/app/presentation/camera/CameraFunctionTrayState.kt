package com.xaesthetic.app.presentation.camera

/**
 * State for legacy v1 function-tray panels kept for future Phase 3.5 wiring.
 * Not used by the current quick-bar CameraScreen.
 */
data class CameraFunctionTrayState(
    val aspectRatio: AspectRatio = AspectRatio.ThreeFour,
    val compositionGuide: CompositionGuide = CompositionGuide.RuleOfThirds,
    val guideToggles: GuideToggles = GuideToggles(),
    val flashMode: FlashMode = FlashMode.Off,
    val hdrMode: HdrMode = HdrMode.Auto,
    val timerMode: TimerMode = TimerMode.Off,
    val themeMode: ThemeMode = ThemeMode.Dark,
    val resolutionMode: ResolutionMode = ResolutionMode.Mp12,
    val saveLocationEnabled: Boolean = true,
)

sealed interface CameraFunctionTrayEvent {
    data object AdvancedSettingsOpened : CameraFunctionTrayEvent
    data object AdvancedSettingsClosed : CameraFunctionTrayEvent
    data object CompositionPickerOpened : CameraFunctionTrayEvent
    data object CompositionPickerClosed : CameraFunctionTrayEvent

    data class AspectRatioSelected(val aspectRatio: AspectRatio) : CameraFunctionTrayEvent
    data class CompositionSelected(val guide: CompositionGuide) : CameraFunctionTrayEvent
    data class HorizonGuideToggled(val enabled: Boolean) : CameraFunctionTrayEvent
    data class CompositionGuideToggled(val enabled: Boolean) : CameraFunctionTrayEvent
    data class AiCoachGuideToggled(val enabled: Boolean) : CameraFunctionTrayEvent
    data class LocationToggled(val enabled: Boolean) : CameraFunctionTrayEvent
}
