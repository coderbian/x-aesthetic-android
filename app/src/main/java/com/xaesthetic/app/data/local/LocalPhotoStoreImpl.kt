package com.xaesthetic.app.data.local

import android.content.Context
import com.xaesthetic.app.core.analysis.RuleFeedback
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.temporal.ChronoUnit

class LocalPhotoStoreImpl(private val context: Context) : LocalPhotoStore {
    private val file = File(context.filesDir, "photos.json")

    override suspend fun save(photo: CapturedPhoto): CapturedPhoto = withContext(Dispatchers.IO) {
        val photos = loadFromFile().toMutableList()
        val index = photos.indexOfFirst { it.id == photo.id }
        if (index >= 0) {
            photos[index] = photo
        } else {
            photos.add(0, photo)
        }
        saveToFile(photos)
        photo
    }

    override suspend fun getAll(): List<CapturedPhoto> = withContext(Dispatchers.IO) {
        loadFromFile()
    }

    override suspend fun delete(id: String): Unit = withContext(Dispatchers.IO) {
        val photos = loadFromFile().toMutableList()
        photos.removeAll { it.id == id }
        saveToFile(photos)
    }

    private fun loadFromFile(): List<CapturedPhoto> {
        if (!file.exists()) {
            val seeded = generateMockPhotos()
            saveToFile(seeded)
            return seeded
        }

        return try {
            val content = file.readText()
            val array = JSONArray(content)
            val list = mutableListOf<CapturedPhoto>()
            for (i in 0 until array.length()) {
                list.add(array.getJSONObject(i).toCapturedPhoto())
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            // Reset to mock data if json parsing fails
            val seeded = generateMockPhotos()
            saveToFile(seeded)
            seeded
        }
    }

    private fun saveToFile(photos: List<CapturedPhoto>) {
        try {
            val array = JSONArray()
            photos.forEach { array.put(it.toJson()) }
            file.writeText(array.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun generateMockPhotos(): List<CapturedPhoto> {
        val now = Instant.now()
        val yesterday = now.minus(1, ChronoUnit.DAYS)
        val monthAgo = now.minus(30, ChronoUnit.DAYS)

        return listOf(
            // Hôm nay (Today) - 4 photos
            createMockPhoto(
                id = "mock_today_1",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuC4Zt8OCbWhykTUQ3NGfcgyAFkdBXV363C-AswFFiiqtPFVKj9zmMeaS5UMSvzGn--63tZzMculCY0JpGc5BGnTnUWA4v2r6_GN6SpVggzShumqf17qTPMnPqCQFOtEHS1f6fZ0uSJCMTeUdogWsPj1rxAbLq4q4g26bxjqemOlvbmxzLMMh4U8Li2SeJOyUVzuWkj0d0KFiKp2VM7brbrZMi6glHxc2GLj_6qwLbK6M_GPsg7K5bOCsA",
                score = 84,
                createdAt = now,
                category = "Landscape",
                isFavorite = false,
                summary = "Phong cảnh đồi cỏ xanh ngút ngàn dưới bầu trời dịu mát."
            ),
            createMockPhoto(
                id = "mock_today_2",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuD72vEOHh-hcfD-l6r9CO335rPpGqpqnj4e9mGCGJuo3QGLZ0wJ1p8SMlDaO9Iwy_qK8j86P5M6IM4l9ZU07vQvzupfiNRJfuYbe_0zeh0liCer2QnxkJS0V99ZDMNi5Q09DQqCuFVYL9DpvyU2sw6BG2Sm5dPnOSj3ajlAU9e_J54BvEKro5BkFYUN_ErgBAgYICmyUNGqf9Yvi0Du1Jo1SDAn3ACy_CAtQXHOjQXjXRP1kLRccNLsnA",
                score = 72,
                createdAt = now.minusSeconds(600),
                category = "Landscape",
                isFavorite = false,
                summary = "Chi tiết kiến trúc với những đường nét góc cạnh và bóng chiếc lá xanh."
            ),
            createMockPhoto(
                id = "mock_today_3",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuAjI9b07WLZm-t80SSweGuSh7sAdxqliFNE_U61iNW7w8In_FQHVtEzlKtTQ6wPU7mODZyIk3TNbKtm6Vkpev-5OewuSF0daL64e1zXKmZ6ciwAIC7txnYpnu7p9GzHhwdfN8AKenFzXL9AnvZWLUEQsoTb7TU0G1qOOREyQqHTtbLLzUzvjhpBXVo1LPbS9BkULi2EBvf5wDSsYODOBtSx4f_2O9Xa2YWknAnJjkORdS56NTfZ_UW4TA",
                score = 91,
                createdAt = now.minusSeconds(1800),
                category = "Landscape",
                isFavorite = false,
                summary = "Bóng nắng buổi sáng chiếu qua khung cửa sổ lên bức tường trắng tối giản."
            ),
            createMockPhoto(
                id = "mock_today_4",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuC7Z2XsrS2vyGioB2cSqQFqoo9nSfm0oYvWUNPk5eXuTYIVU-EbL_weyPBmEbmpyF6V8xxtCnSeAMDwjBiUSvkE42seoifrGoMKNUc-Q5CeKuB8PqnqSS-LfFWfZsYoVfXTe39IaeshYDhgvGE4aLAKZJyBhL8V_0-N1xovmwVuFOAH2H7eCmeF-YIAbg43trmN8xi59HGeClP3dbAmUNb-sUfHkar7Bm7B91fAVmTsbMVP777qAAbPyg",
                score = 68,
                createdAt = now.minusSeconds(3600),
                category = "Document",
                isFavorite = false,
                summary = "Góc làm việc tối giản với chậu cây xanh nhỏ trên bàn gỗ và máy tính bảng."
            ),

            // Hôm qua (Yesterday) - 3 photos
            createMockPhoto(
                id = "mock_yesterday_1",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuBTB132sn8_N8ae-5-Puez_TqrP1YMfp4V2a63edb9oVBaJ8yfacto3xy-B67pD7-Ki3_tfpWoITYXAT7Ie5Tsrpgt5awElfSnNyXoArVRfTYKIwPyxcI-vTCG-CuqZycizIliSXG7qcVID1MFTJwSmubJen1f_vgPYQbsYC16XePWJk0jwr-nGFmUjeVidocu-engj_5YNMrOusnOLgU6eeZ3FM0cpbdB0weVKSV9iakKLj0Tx5NSDog",
                score = 80,
                createdAt = yesterday,
                category = "Landscape",
                isFavorite = true,
                summary = "Ảnh chụp cận cảnh các đường gân lá cây chi tiết nghệ thuật."
            ),
            createMockPhoto(
                id = "mock_yesterday_2",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuApAFaHF4bTfXFBfJ7edxawAS2TJ4X4wSgWSbKLWQcSae_sr2tomAmmZTeFkFBpy2AVLqRRUGcpBMYziNYNiD7XkxxsJO7tAtqVMdr6CpJi-z4UoXhbrRUtExTu_27Ae8dleKdbC-V_sQrHfto3Lu8ZaWJUk2ft4LCabdeSQUFwtc1l5lMa6t__QmF-bsrKo0uWBAE2i_i5D_Q9R1BXGo5DWAKURc5lw9qiV8f9GA1kbQVm9ktBjrDeRA",
                score = 75,
                createdAt = yesterday.minusSeconds(7200),
                category = "Portrait",
                isFavorite = false,
                summary = "Chân dung tối giản với nền là công trình kiến trúc rộng lớn hiện đại."
            ),
            createMockPhoto(
                id = "mock_yesterday_3",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuA07gTSqVGhNNUO3GS1cwu2PPeP8HQft1n9v_a0c1pO2Wi_Q1sYxhIIPwh7MtanVYMEW-RRxL3cn7jM18HxGVHjSOJgLrZSsajh0DEcuXu3ae97eiiCBP3vNeY02r-krhR1tLLV8BesXWE4-wUzH1IkEUc1w9lTpdhQFUh6iIEF2BFFzCNv9rHkBmMyWqEhtc_oVCMtlOeWbaFYoGeNFELYAAqVrmRAAPGkwHXxiHt7kBTvlw7MXWPcVw",
                score = 88,
                createdAt = yesterday.minusSeconds(14400),
                category = "Landscape",
                isFavorite = true,
                summary = "Ly nước lọc đặt trên mặt bàn trắng tinh tế dưới ánh sáng lấp lánh."
            ),

            // Tháng 10 (Month 10) - 6 photos
            createMockPhoto(
                id = "mock_month_1",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuDyi6Nrmh0tcQDbj8gBasTIesq-i_InnN0DM_MBNjAmOpWNgUq5LpfX-IP9y6U5m5KUoM1GxYERLjchBmRff7PBzUf60GMZNshkJYROsijkr6jCBHPgMD-TmFCI50UsiMAK6wS6KC0ZjxDOf0hzbwLMPbl1jgCCcapTRCyVfM3VmFv-ZtFdnrJ9Odx9aS-n7tux765RgWIFJneZrpjztFpRXNR27oqc8pqO_4tE9RRdHb6LwczGiyCEbg",
                score = 90,
                createdAt = monthAgo,
                category = "Landscape",
                isFavorite = false,
                summary = "Phong cảnh đường phố Tokyo yên bình dưới ánh nắng chiều nhẹ nhàng."
            ),
            createMockPhoto(
                id = "mock_month_2",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuB5Ex1J91vg530KgbYFge3Wxk5XnxSNabrdLgFCpDD5mhZXczZNIjMHxuYe7pRAnftov1fjzhzM3tbvO95u5TJjvego9CQcaLjnEepWCSRdeoYBY96ZQupLLjnl8liig8rJV5h3udA3L5IvNUKOdjipHJKZqNv8nAbELte3ni7kvmNyCtek2OjgCY2Qou58piLVOTRJgCVHhPWKW72Md8iQY9LljurUNz9t92MA7-gkzWHev0Rt-BHqkA",
                score = 71,
                createdAt = monthAgo.minusSeconds(10000),
                category = "Document",
                isFavorite = false,
                summary = "Văn phòng phẩm tối giản với một xấp tài liệu và cây viết máy tinh xảo."
            ),
            createMockPhoto(
                id = "mock_month_3",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuAOEVywcTtDiJq8iC7tNLPv5WZj7JYu5cqywq1zLqZWUX-iwIy9QV9hifQUZBRMlUT0zD6hTISoha5djvvDavSzbkcfzvR3TIVFYpSET4157xXhzsqUItnt9-ZR5CMWTtn3JPQ8p58E7RbVjmcqn2TiwTl9pSREt_YTnYjH4BNVlH8W7KgSURxpDp7iqA-uOomdiIkgEFVIjbfn8gAQOowmowqazjgU19CR4xZIEbymN3CiQcTlfjRkrQ",
                score = 82,
                createdAt = monthAgo.minusSeconds(20000),
                category = "Landscape",
                isFavorite = false,
                summary = "Một chiếc bát gốm sứ đặt trên kệ gỗ trang nhã và mộc mạc."
            ),
            createMockPhoto(
                id = "mock_month_4",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuC_V_uglY_cdC3rvKCb26n4HEh5BeqpZ21n8MqIj1w8teKbgT_Kpdi8MvMCShZTtutVrWg6zgSurGcOwSPmgAVYhW4yNqYKIma9ZnjK4AzXysiV6crCGlxxDbc2cqBGDRBWwPTaYQjOJK35JlMcHwDBch5vG29bmURHY1v1Uc8En9lCEakNp0fJRUFeqeopn1t6y1Mtv5WqS-KPzEx5HElZ4fhMV9Mfd4AtVnx2m1jHiMIVrXX6_uY7Rg",
                score = 85,
                createdAt = monthAgo.minusSeconds(30000),
                category = "Landscape",
                isFavorite = false,
                summary = "Hồ nước yên ả vào buổi sáng sương mù phản chiếu bầu trời xám nhẹ dịu dàng."
            ),
            createMockPhoto(
                id = "mock_month_5",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuCuS16nOU-BqOa5zFajKsIpOMheMx5D7cnG_5iHTcbNj1ijAqX1dEv9MGEBprQ5EtBc07VlkK7KfLqsyTYcZw3gAgVPZ7_89v4mtSmvjePVCYnkd01D0Aah1-kazY6jpohKU_5-AGEyPNy09_IN_3iCi6VKveOdhrUlbkfMqWhLY6btEtmCxrquP_fdje7-6YQK3fBsq60RVvSSjZw3dlO6-kbguiDyfCMgv6tp_qznCSYYJqPZaAp0_A",
                score = 79,
                createdAt = monthAgo.minusSeconds(40000),
                category = "Document",
                isFavorite = false,
                summary = "Sổ tay mở sẵn trên bàn gỗ và viết kim loại gác ngang thư thái."
            ),
            createMockPhoto(
                id = "mock_month_6",
                url = "https://lh3.googleusercontent.com/aida-public/AB6AXuBGLbD6z4mZeGqXvVdS3awpPLND3sK7qpGPBdMYuXpEij--nz68DkaQeqjKKCj3_k6cUdGNBA39glohc4XgAhbY37j7UszV_3fS-2qPmdk3YL5tUylARbtMxlmbE08TT0KZ9TyhqYic2uSc7fyyF32FRroEHH8j2qWrbYhUKkZmW_ZdxBHe5kEs_wT3bI7u4nMlq0XdZKuZES649PkH5jPQE3QnomMPhDE8tWBMr3NmW_N1ZBTOgn8A9w",
                score = 83,
                createdAt = monthAgo.minusSeconds(50000),
                category = "Landscape",
                isFavorite = false,
                summary = "Kiến trúc cầu thang tối giản bằng đá trắng kết hợp chậu cây cảnh thanh lịch."
            )
        )
    }

    private fun createMockPhoto(
        id: String,
        url: String,
        score: Int,
        createdAt: Instant,
        category: String,
        isFavorite: Boolean,
        summary: String
    ): CapturedPhoto {
        return CapturedPhoto(
            id = id,
            filePath = url,
            createdAt = createdAt,
            isFavorite = isFavorite,
            metadata = CaptureMetadata(
                capturedAt = createdAt,
                captureMode = "AUTO",
                aspectRatio = "3:4",
                contextLabel = category
            ),
            evaluation = PhotoEvaluation(
                overallScore = score,
                summary = summary,
                feedback = listOf(
                    RuleFeedback(
                        source = "CompositionRule",
                        title = "Quy tắc Một phần ba",
                        message = "Bố cục bức ảnh tuân thủ rất tốt quy tắc một phần ba, tạo sự cân bằng và lôi cuốn thị giác.",
                        scoreImpact = 0.5f,
                        tags = listOf("Composition")
                    ),
                    RuleFeedback(
                        source = "LightingRule",
                        title = "Ánh sáng dịu nhẹ",
                        message = "Ánh sáng phân bổ đồng đều giúp tôn vinh các chi tiết mà không tạo ra các vùng quá chói hay quá tối.",
                        scoreImpact = 0.3f,
                        tags = listOf("Lighting")
                    )
                ),
                metrics = mapOf(
                    "composition" to 0.85f,
                    "lighting" to 0.82f,
                    "subject" to 0.78f,
                    "background" to 0.88f
                ),
                analyzer = "mock_diagnostic"
            )
        )
    }

    private fun CapturedPhoto.toJson(): JSONObject {
        val json = JSONObject()
        json.put("id", id)
        json.put("filePath", filePath)
        json.put("createdAt", createdAt.toString())
        json.put("isFavorite", isFavorite)
        json.put("metadata", metadata.toJson())
        json.put("evaluation", evaluation?.toJson())
        return json
    }

    private fun CaptureMetadata.toJson(): JSONObject {
        val json = JSONObject()
        json.put("capturedAt", capturedAt.toString())
        json.put("captureMode", captureMode)
        json.put("aspectRatio", aspectRatio)
        json.put("compositionGuide", compositionGuide)
        json.put("timerSeconds", timerSeconds)
        json.put("iso", iso)
        json.put("exposureTimeNs", exposureTimeNs)
        json.put("whiteBalanceMode", whiteBalanceMode)
        json.put("whiteBalanceTemperatureKelvin", whiteBalanceTemperatureKelvin)
        json.put("exposureCompensation", exposureCompensation?.toDouble())
        json.put("focusMode", focusMode)
        json.put("focusDistance", focusDistance?.toDouble())
        json.put("horizonAngleDegrees", horizonAngleDegrees?.toDouble())
        json.put("contextLabel", contextLabel)
        return json
    }

    private fun PhotoEvaluation.toJson(): JSONObject {
        val json = JSONObject()
        json.put("overallScore", overallScore)
        json.put("summary", summary)

        val feedbackArray = JSONArray()
        feedback.forEach { feedbackArray.put(it.toJson()) }
        json.put("feedback", feedbackArray)

        val metricsJson = JSONObject()
        metrics.forEach { (k, v) -> metricsJson.put(k, v.toDouble()) }
        json.put("metrics", metricsJson)

        json.put("analyzer", analyzer)
        return json
    }

    private fun RuleFeedback.toJson(): JSONObject {
        val json = JSONObject()
        json.put("source", source)
        json.put("title", title)
        json.put("message", message)
        json.put("scoreImpact", scoreImpact?.toDouble())
        val tagsArray = JSONArray()
        tags.forEach { tagsArray.put(it) }
        json.put("tags", tagsArray)
        return json
    }

    private fun JSONObject.toCapturedPhoto(): CapturedPhoto {
        return CapturedPhoto(
            id = getString("id"),
            filePath = getString("filePath"),
            createdAt = Instant.parse(getString("createdAt")),
            isFavorite = optBoolean("isFavorite", false),
            metadata = getJSONObject("metadata").toCaptureMetadata(),
            evaluation = optJSONObject("evaluation")?.toPhotoEvaluation()
        )
    }

    private fun JSONObject.toCaptureMetadata(): CaptureMetadata {
        return CaptureMetadata(
            capturedAt = optString("capturedAt").let { if (it.isEmpty()) Instant.now() else Instant.parse(it) },
            captureMode = optNullableString("captureMode"),
            aspectRatio = optNullableString("aspectRatio"),
            compositionGuide = optNullableString("compositionGuide"),
            timerSeconds = optNullableInt("timerSeconds"),
            iso = optNullableInt("iso"),
            exposureTimeNs = optNullableLong("exposureTimeNs"),
            whiteBalanceMode = optNullableString("whiteBalanceMode"),
            whiteBalanceTemperatureKelvin = optNullableInt("whiteBalanceTemperatureKelvin"),
            exposureCompensation = optNullableDouble("exposureCompensation")?.toFloat(),
            focusMode = optNullableString("focusMode"),
            focusDistance = optNullableDouble("focusDistance")?.toFloat(),
            horizonAngleDegrees = optNullableDouble("horizonAngleDegrees")?.toFloat(),
            contextLabel = optNullableString("contextLabel")
        )
    }

    private fun JSONObject.toPhotoEvaluation(): PhotoEvaluation {
        val feedbackArray = optJSONArray("feedback")
        val feedbackList = mutableListOf<RuleFeedback>()
        if (feedbackArray != null) {
            for (i in 0 until feedbackArray.length()) {
                feedbackList.add(feedbackArray.getJSONObject(i).toRuleFeedback())
            }
        }

        val metricsJson = optJSONObject("metrics")
        val metricsMap = mutableMapOf<String, Float>()
        if (metricsJson != null) {
            val keys = metricsJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                metricsMap[key] = metricsJson.getDouble(key).toFloat()
            }
        }

        return PhotoEvaluation(
            overallScore = optNullableInt("overallScore"),
            summary = optString("summary", ""),
            feedback = feedbackList,
            metrics = metricsMap,
            analyzer = optString("analyzer", "pending")
        )
    }

    private fun JSONObject.toRuleFeedback(): RuleFeedback {
        val tagsArray = optJSONArray("tags")
        val tagsList = mutableListOf<String>()
        if (tagsArray != null) {
            for (i in 0 until tagsArray.length()) {
                tagsList.add(tagsArray.getString(i))
            }
        }
        return RuleFeedback(
            source = optString("source", ""),
            title = optString("title", ""),
            message = optString("message", ""),
            scoreImpact = optNullableDouble("scoreImpact")?.toFloat(),
            tags = tagsList
        )
    }

    private fun JSONObject.optNullableString(key: String): String? = if (isNull(key)) null else optString(key)
    private fun JSONObject.optNullableInt(key: String): Int? = if (isNull(key)) null else optInt(key)
    private fun JSONObject.optNullableLong(key: String): Long? = if (isNull(key)) null else optLong(key)
    private fun JSONObject.optNullableDouble(key: String): Double? = if (isNull(key)) null else optDouble(key)
}
