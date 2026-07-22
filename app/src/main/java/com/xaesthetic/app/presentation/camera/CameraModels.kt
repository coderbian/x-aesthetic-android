package com.xaesthetic.app.presentation.camera

enum class AspectRatio(val label: String) {
    OneOne("1:1"),
    ThreeFour("3:4"),
    NineSixteen("9:16"),
    Full("Full"),
}

data class LensZoom(
    val label: String,
    val value: Float,
    val cameraId: String? = null,
    val isOptical: Boolean = false,
    val usePhysicalCameraId: Boolean = false,
    val usesLogicalZoom: Boolean = false,
) {
    companion object {
        val OneX = LensZoom(label = "1", value = 1f)
        val TwoX = LensZoom(label = "2", value = 2f)
        val ThreeX = LensZoom(label = "3", value = 3f)

        val defaultOptions = listOf(OneX, TwoX, ThreeX)
    }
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
    StyleSelector,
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
