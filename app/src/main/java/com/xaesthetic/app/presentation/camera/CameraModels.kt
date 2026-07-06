package com.xaesthetic.app.presentation.camera

enum class AspectRatio(val label: String) {
    ThreeFour("3:4"),
    OneOne("1:1"),
    Full("Full"),
}

enum class ZoomLevel(val label: String, val value: Float) {
    Half("0.5", 0.5f),
    One("1x", 1f),
    Two("2", 2f),
    Five("5", 5f),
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

enum class TimerMode(val label: String) {
    Off("Off"),
    ThreeSec("3s"),
    TenSec("10s"),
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

data class GuideToggles(
    val showHorizon: Boolean = true,
    val showCompositionGuide: Boolean = true,
    val showAiCoach: Boolean = true,
)
