package com.xaesthetic.app.presentation.camera

enum class AspectRatio(val label: String) {
    OneOne("1:1"),
    ThreeFour("3:4"),
    NineSixteen("9:16"),
    Full("Full"),
}

enum class LensZoom(val label: String, val value: Float) {
    HalfX("0,5", 0.5f),
    OneX("1x", 1f),
    TwoX("2", 2f),
}

enum class CameraMode(val label: String) {
    Auto("AUTO"),
    Professional("PROFESSIONAL"),
}

enum class CompositionGuide(
    val title: String,
    val subtitle: String,
    val isVisible: Boolean = true,
) {
    RuleOfThirds("Rule of Thirds", "Quy tắc 1/3"),
    GoldenSpiral("Golden Spiral", "Đường xoáy tỷ lệ vàng", isVisible = false),
    Diagonal("Diagonal", "Đường chéo"),
    Triangle("Triangle", "Đường kim tự tháp"),
    SCurve("S-Curve", "Đường chữ S", isVisible = false),
    LShape("L-Shape", "Đường chữ L"),
    Radial("Radial", "Đường tỏa"),
    Tunnel("Tunnel", "Đường hầm", isVisible = false),
    GoldenTriangle("Golden Triangle", "Tam giác tỷ lệ vàng", isVisible = false),
    Circle("Circle", "Đường tròn"),
    GoldenRectangle("Golden Rectangle", "Chữ nhật tỷ lệ vàng", isVisible = false),
    Centered("Centered", "Đường chữ thập"),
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
