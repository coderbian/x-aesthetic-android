package com.xaesthetic.app.presentation.camera

enum class AspectRatio(val label: String) {
    OneOne("1:1"),
    ThreeFour("3:4"),
    NineSixteen("9:16"),
    Full("Full"),
}

enum class LensZoom(val label: String, val value: Float) {
    OneX("1x", 1f),
    Two("2", 2f),
    Three("3", 3f),
}

enum class CameraMode(val label: String) {
    Auto("AUTO"),
    Professional("PROFESSIONAL"),
}

enum class CompositionGuide(
    val title: String,
    val subtitle: String,
) {
    RuleOfThirds("Rule of Thirds", "Lưới chia 3x3"),
    GoldenRatio("Golden Ratio", "Tỷ lệ vàng"),
    GoldenTriangle("Golden Triangle", "Tam giác vàng"),
    LShape("L Shape", "Bố cục chữ L"),
    Diagonal("Diagonal", "Đường chéo"),
    Centered("Centered", "Bố cục trung tâm"),
    LeadingLines("Leading Lines", "Đường dẫn hướng"),
}

enum class FlashMode(val label: String) {
    Off("Off"),
    On("On"),
    Auto("Auto"),
}

enum class HdrMode(val label: String) {
    Off("Off"),
    Auto("Auto"),
    On("On"),
}

enum class TimerMode(val label: String, val seconds: Int) {
    Off("Off", 0),
    ThreeSec("3s", 3),
    FiveSec("5s", 5),
    TenSec("10s", 10),
}

enum class ThemeMode(val label: String) {
    Dark("Dark"),
    Light("Light"),
    System("System"),
}

enum class ResolutionMode(val label: String) {
    Mp12("12MP"),
    Mp48("48MP"),
}

enum class CameraOverlay {
    RatioPicker,
    GridSelector,
    TimerPicker,
    CameraSettings,
}

data class GuideToggles(
    val showHorizon: Boolean = true,
    val showCompositionGuide: Boolean = true,
    val showAiCoach: Boolean = true,
)

data class FocusPoint(
    val x: Float,
    val y: Float,
)

enum class ProControlType(val compactLabel: String) {
    Iso("ISO"),
    ShutterSpeed("SPEED"),
    ExposureValue("EV"),
    Focus("AF"),
    WhiteBalance("WB"),
}
