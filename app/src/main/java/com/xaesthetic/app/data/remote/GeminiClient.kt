package com.xaesthetic.app.data.remote

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.xaesthetic.app.data.local.ApiKeyProvider
import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisResponseDto
import com.xaesthetic.app.data.remote.dto.PreviewProfessionalSettingsDto
import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.TimeUnit

class GeminiClient(
    private val apiKeyManager: ApiKeyProvider
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    fun requestPreviewHint(
        imagePath: String,
        promptText: String
    ): PreviewHintResponseDto {
        val base64Image = encodeImageToBase64(imagePath) ?: throw PreviewHintException("Không thể đọc ảnh preview.")
        val apiKey = apiKeyManager.getApiKey()

        // We use gemini-3.5-flash-lite which supports responseSchema structured output
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=$apiKey"

        val requestBodyJson = """
        {
          "contents": [
            {
              "parts": [
                {
                  "text": ${gson.toJson(promptText)}
                },
                {
                  "inlineData": {
                    "mimeType": "image/jpeg",
                    "data": "$base64Image"
                  }
                }
              ]
            }
          ],
          "generationConfig": {
            "responseMimeType": "application/json",
            "responseSchema": {
              "type": "OBJECT",
              "properties": {
                "message": {
                  "type": "STRING",
                  "description": "Tối đa 2 câu Tiếng Việt, dành cho ánh sáng, góc máy, chủ thể, hậu cảnh hoặc thông số cần thiết. Không nhắc tên hay lặp lại recommendedCompositionGuide vì app hiển thị lưới ở dòng riêng."
                },
                "category": {
                  "type": "STRING",
                  "enum": ["LIGHTING", "COMPOSITION", "EXPOSURE", "FOCUS", "BACKGROUND"]
                },
                "confidence": {
                  "type": "NUMBER"
                },
                "recommendedCompositionGuide": {
                  "type": "STRING",
                  "enum": ["RULE_OF_THIRDS", "DIAGONAL", "TRIANGLE", "L_SHAPE", "RADIAL", "CIRCLE", "CENTERED"],
                  "description": "Lưới bố cục phù hợp nhất với ảnh preview và phong cách chụp đã chọn."
                },
                "professionalSettings": {
                  "type": "OBJECT",
                  "description": "Tùy chọn và chỉ dùng trong PROFESSIONAL. Trả về khi tinh chỉnh nhẹ giúp chất lượng kỹ thuật hoặc phong cách đã chọn; bỏ qua khi không có lợi ích rõ ràng. Chỉ điền field thật sự cần thay đổi.",
                  "properties": {
                    "iso": {
                      "type": "INTEGER",
                      "description": "ISO manual; nếu có thì exposureTimeNs cũng phải có."
                    },
                    "exposureTimeNs": {
                      "type": "INTEGER",
                      "description": "Shutter manual theo nanosecond; nếu có thì iso cũng phải có."
                    },
                    "whiteBalanceMode": {
                      "type": "STRING",
                      "enum": ["AUTO", "INCANDESCENT", "FLUORESCENT", "DAYLIGHT", "CLOUDY"],
                      "description": "Có thể đổi nhẹ khi nguồn sáng ổn định để cải thiện màu da, ánh sáng thật hoặc phong cách; không đổi trong ánh sáng hỗn hợp/không chắc chắn."
                    },
                    "whiteBalanceTemperatureKelvin": {
                      "type": "INTEGER",
                      "description": "Nhiệt độ màu tinh chỉnh nhẹ; không dùng đồng thời với preset WB."
                    },
                    "exposureCompensation": {
                      "type": "NUMBER",
                      "description": "EV đích khi giữ auto exposure; có thể tinh chỉnh nhẹ để bảo vệ highlight hoặc hỗ trợ tonal intent của style. Không dùng cùng ISO/shutter manual."
                    }
                  }
                }
              },
              "required": ["message", "category", "confidence", "recommendedCompositionGuide"]
            }
          }
        }
        """.trimIndent()

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val request = Request.Builder()
            .url(url)
            .post(requestBodyJson.toRequestBody(mediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errorMsg = response.body?.string() ?: ""
                throw PreviewHintException("Gemini API Error (code ${response.code}): $errorMsg")
            }

            val bodyString = response.body?.string() ?: throw PreviewHintException("Không nhận được dữ liệu từ Gemini.")
            return parsePreviewHintResponse(bodyString)
        }
    }

    fun requestPostCaptureAnalysis(
        imagePath: String,
        promptText: String
    ): PostCaptureAnalysisResponseDto {
        val base64Image = encodeImageToBase64(imagePath) ?: throw PreviewHintException("Không thể đọc ảnh để phân tích.")
        val apiKey = apiKeyManager.getApiKey()

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=$apiKey"

        val requestBodyJson = """
        {
          "contents": [
            {
              "parts": [
                {
                  "text": ${gson.toJson(promptText)}
                },
                {
                  "inlineData": {
                    "mimeType": "image/jpeg",
                    "data": "$base64Image"
                  }
                }
              ]
            }
          ],
          "generationConfig": {
            "responseMimeType": "application/json",
            "responseSchema": {
              "type": "OBJECT",
              "properties": {
                "lightingScore": {
                  "type": "NUMBER",
                  "description": "Điểm ánh sáng từ 0.0 đến 1.0 (nhân 10 lên sẽ ra điểm thang 10)"
                },
                "compositionScore": {
                  "type": "NUMBER",
                  "description": "Điểm bố cục từ 0.0 đến 1.0"
                },
                "subjectScore": {
                  "type": "NUMBER",
                  "description": "Điểm chủ thể từ 0.0 đến 1.0"
                },
                "backgroundScore": {
                  "type": "NUMBER",
                  "description": "Điểm hậu cảnh từ 0.0 đến 1.0"
                },
                "shortComment": {
                  "type": "STRING",
                  "description": "Nhận xét rất ngắn gọn, súc tích (1 câu Tiếng Việt), tôn trọng phong cách chụp đã chọn"
                },
                "detailedComment": {
                  "type": "STRING",
                  "description": "Nhận xét chi tiết bằng Tiếng Việt về chất lượng ảnh và mức độ phù hợp với phong cách chụp đã chọn"
                },
                "mainSuggestion": {
                  "type": "STRING",
                  "description": "Một gợi ý hành động cụ thể, phù hợp phong cách đã chọn, để cải thiện lần sau bằng Tiếng Việt"
                },
                "contextLabel": {
                  "type": "STRING",
                  "description": "Phân loại bối cảnh/loại ảnh (ví dụ: Chân dung, Phong cảnh, Đồ vật, Món ăn, Tài liệu... bằng Tiếng Việt và viết hoa chữ cái đầu)"
                }
              },
              "required": ["lightingScore", "compositionScore", "subjectScore", "backgroundScore", "shortComment", "detailedComment", "mainSuggestion", "contextLabel"]
            }
          }
        }
        """.trimIndent()

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val request = Request.Builder()
            .url(url)
            .post(requestBodyJson.toRequestBody(mediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errorMsg = response.body?.string() ?: ""
                throw PreviewHintException("Gemini API Error (code ${response.code}): $errorMsg")
            }

            val bodyString = response.body?.string() ?: throw PreviewHintException("Không nhận được dữ liệu từ Gemini.")
            return parsePostCaptureResponse(bodyString)
        }
    }

    private fun parsePreviewHintResponse(jsonResponse: String): PreviewHintResponseDto {
        val root = gson.fromJson(jsonResponse, JsonObject::class.java)
        val candidates = root.getAsJsonArray("candidates")
        val content = candidates.get(0).asJsonObject.getAsJsonObject("content")
        val parts = content.getAsJsonArray("parts")
        val text = parts.get(0).asJsonObject.get("text").asString

        // The text contains structured JSON according to responseSchema
        val data = gson.fromJson(text, JsonObject::class.java)
        val settings = data.get("professionalSettings")
            ?.takeIf { it.isJsonObject }
            ?.asJsonObject
            ?.let { raw ->
                PreviewProfessionalSettingsDto(
                    iso = raw.get("iso")?.takeUnless { it.isJsonNull }?.asInt,
                    exposureTimeNs = raw.get("exposureTimeNs")?.takeUnless { it.isJsonNull }?.asLong,
                    whiteBalanceMode = raw.get("whiteBalanceMode")
                        ?.takeUnless { it.isJsonNull }?.asString,
                    whiteBalanceTemperatureKelvin = raw.get("whiteBalanceTemperatureKelvin")
                        ?.takeUnless { it.isJsonNull }?.asInt,
                    exposureCompensation = raw.get("exposureCompensation")
                        ?.takeUnless { it.isJsonNull }?.asFloat,
                )
            }

        return PreviewHintResponseDto(
            message = data.get("message").asString,
            category = data.get("category").asString.lowercase(),
            confidence = data.get("confidence").asFloat,
            recommendedCompositionGuide = data.get("recommendedCompositionGuide")
                ?.takeUnless { it.isJsonNull }?.asString,
            professionalSettings = settings,
        )
    }

    private fun parsePostCaptureResponse(jsonResponse: String): PostCaptureAnalysisResponseDto {
        val root = gson.fromJson(jsonResponse, JsonObject::class.java)
        val candidates = root.getAsJsonArray("candidates")
        val content = candidates.get(0).asJsonObject.getAsJsonObject("content")
        val parts = content.getAsJsonArray("parts")
        val text = parts.get(0).asJsonObject.get("text").asString

        val data = gson.fromJson(text, JsonObject::class.java)
        // Standardize any score (0-1, 0-10, or 0-100) to 0.0 - 1.0 range.
        fun normalizeScore(score: Float): Float {
            return when {
                score > 10.0f -> score / 100f
                score > 1.0f -> score / 10f
                else -> score
            }.coerceIn(0.0f, 1.0f)
        }

        return PostCaptureAnalysisResponseDto(
            lightingScore = normalizeScore(data.get("lightingScore").asFloat),
            compositionScore = normalizeScore(data.get("compositionScore").asFloat),
            subjectScore = normalizeScore(data.get("subjectScore").asFloat),
            backgroundScore = normalizeScore(data.get("backgroundScore").asFloat),
            shortComment = data.get("shortComment").asString,
            detailedComment = data.get("detailedComment").asString,
            mainSuggestion = data.get("mainSuggestion").asString,
            provider = "gemini-3.5-flash-lite",
            contextLabel = data.get("contextLabel")?.asString
        )
    }

    private fun encodeImageToBase64(imagePath: String): String? {
        val file = File(imagePath)
        if (!file.exists()) return null

        val bitmap = BitmapFactory.decodeFile(imagePath) ?: return null
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val bytes = outputStream.toByteArray()
        bitmap.recycle()

        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
