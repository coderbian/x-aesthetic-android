package com.xaesthetic.app.presentation.camera

data class CameraUiState(
    val hasPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val isCameraReady: Boolean = false,
    val error: CameraError? = null,
    val isSettingsPanelExpanded: Boolean = true,
    val isAdvancedSettingsVisible: Boolean = false,
    val isCompositionPickerVisible: Boolean = false,
    val aspectRatio: AspectRatio = AspectRatio.ThreeFour,
    val zoomLevel: ZoomLevel = ZoomLevel.One,
    val cameraMode: CameraMode = CameraMode.Amateur,
    val compositionGuide: CompositionGuide = CompositionGuide.RuleOfThirds,
    val guideToggles: GuideToggles = GuideToggles(),
    val flashMode: FlashMode = FlashMode.Off,
    val hdrMode: HdrMode = HdrMode.Auto,
    val timerMode: TimerMode = TimerMode.Off,
    val themeMode: ThemeMode = ThemeMode.Dark,
    val resolutionMode: ResolutionMode = ResolutionMode.Mp12,
    val saveLocationEnabled: Boolean = true,
)
