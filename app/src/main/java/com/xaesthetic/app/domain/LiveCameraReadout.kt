package com.xaesthetic.app.domain

data class LiveCameraReadout(
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val exposureCompensation: Float? = null,
    val whiteBalanceKelvin: Int? = null,
) {
    companion object {
        val Empty = LiveCameraReadout()
    }
}
