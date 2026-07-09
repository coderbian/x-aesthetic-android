package com.xaesthetic.app.presentation.gallery

import java.util.Locale

object CategoryTranslator {
    fun translateCategory(label: String?): String {
        if (label == null) return ""
        return when (label.trim().lowercase(Locale.ROOT)) {
            "portrait", "chân dung" -> "Chân dung"
            "landscape", "phong cảnh" -> "Phong cảnh"
            "document", "tài liệu" -> "Tài liệu"
            "food", "món ăn" -> "Món ăn"
            "object", "đồ vật" -> "Đồ vật"
            else -> label.trim().replaceFirstChar { 
                if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() 
            }
        }
    }
}
