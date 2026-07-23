package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.data.local.DeviceGalleryExporter
import com.xaesthetic.app.domain.CapturedPhoto

class FakeDeviceGalleryExporter(
    private val failingPhotoIds: Set<String> = emptySet(),
) : DeviceGalleryExporter {
    val exportedPhotoIds = mutableListOf<String>()

    override suspend fun export(photo: CapturedPhoto) {
        if (photo.id in failingPhotoIds) {
            throw IllegalStateException("Không thể lưu ảnh ${photo.id}.")
        }
        exportedPhotoIds += photo.id
    }
}
