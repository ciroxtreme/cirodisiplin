package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Japanese Samurai & Bushido Achievement Vector Icons (Inline Vector Graphics).
 * Didesain spesifik dan otentik bernuansa ksatria Jepang untuk menggantikan icon generic:
 *
 * 1. kenshin_100: Kenshin no Kokoro (献身の心) - Cermin Suci Yata no Kagami & Bunga Teratai Kemurnian
 * 2. meiyo_90: Meiyo (名誉) - Segel Bunga Krisan Kekaisaran (Kiku-mon) & Pita Kehormatan
 * 3. giri_80: Giri no Michi (義理の道) - Perisai Baja Samurai (Tate) & Silang Shinai Bambu
 * 4. ichigeki_3: Ichi-Geki (一撃) - Tebasan Kilat Pedang Zantetsuken & Percikan Energi
 * 5. fudoshin_5: Fudoshin (不動心) - Pedang Suci Kurikara & Kobaran Api Fudo Myo-o
 * 6. musashi_10: Musashi (武蔵) - Gaya Dua Pedang Niten Ichi-ryu (Katana & Wakizashi)
 * 7. kensei_15: Kensei (剣聖) - Pedang Suci Dewa Ksatria & Bintang Kejayaan 8 Sudut
 * 8. hatsujin_1: Hatsujin (初陣) - Genderang Perang Taiko & Sepasang Pemukul Bachi
 * 9. hyakusen_25: Hyakusen Renma (百戦錬磨) - Helm Tempur Kabuto & Tanduk Kuwagata Legendaris
 * 10. sengun_50: Sengun Banba (千軍万馬) - Kipas Komando Perang Gunbai & Matahari Panglima
 * 11. hatamoto_honor: Hatamoto no Hokori (旗本の誇り) - Panji Punggung Sashimono Elit & Lambang Mon
 */
object AchievementIcons {

    private fun createAchievementVector(
        name: String,
        builder: PathBuilder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White)
        ) {
            builder()
        }.build()
    }

    // 1. Kenshin no Kokoro (献身の心): Cermin Suci Yata & Bunga Teratai Kemurnian
    val Kenshin100: ImageVector by lazy {
        createAchievementVector("AchKenshin100") {
            // Lingkaran luar cermin berornamen (Octagonal Sacred Mirror)
            moveTo(12f, 2f)
            lineTo(15.5f, 3.5f)
            lineTo(19f, 2f)
            lineTo(18.5f, 6f)
            lineTo(22f, 8.5f)
            lineTo(20f, 12f)
            lineTo(22f, 15.5f)
            lineTo(18.5f, 18f)
            lineTo(19f, 22f)
            lineTo(15.5f, 20.5f)
            lineTo(12f, 22f)
            lineTo(8.5f, 20.5f)
            lineTo(5f, 22f)
            lineTo(5.5f, 18f)
            lineTo(2f, 15.5f)
            lineTo(4f, 12f)
            lineTo(2f, 8.5f)
            lineTo(5.5f, 6f)
            lineTo(5f, 2f)
            lineTo(8.5f, 3.5f)
            close()

            // Cincin tengah cermin
            moveTo(12f, 5.5f)
            curveTo(8.4f, 5.5f, 5.5f, 8.4f, 5.5f, 12f)
            curveTo(5.5f, 15.6f, 8.4f, 18.5f, 12f, 18.5f)
            curveTo(15.6f, 18.5f, 18.5f, 15.6f, 18.5f, 12f)
            curveTo(18.5f, 8.4f, 15.6f, 5.5f, 12f, 5.5f)
            close()

            // Inti Teratai Kemurnian (Central Lotus Core)
            moveTo(12f, 8f)
            lineTo(13.8f, 11.5f)
            lineTo(16.5f, 12f)
            lineTo(14.2f, 14f)
            lineTo(15f, 16.5f)
            lineTo(12f, 15f)
            lineTo(9f, 16.5f)
            lineTo(9.8f, 14f)
            lineTo(7.5f, 12f)
            lineTo(10.2f, 11.5f)
            close()
        }
    }

    // 2. Meiyo (名誉): Segel Lambang Krisan (Kiku-mon) & Kehormatan
    val Meiyo90: ImageVector by lazy {
        createAchievementVector("AchMeiyo90") {
            // Inti lingkaran dalam bunga krisan
            moveTo(12f, 9f)
            curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
            curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
            curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
            curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
            close()

            // Kelopak Utara
            moveTo(11f, 3f)
            lineTo(13f, 3f)
            lineTo(13f, 8.5f)
            lineTo(11f, 8.5f)
            close()

            // Kelopak Selatan
            moveTo(11f, 15.5f)
            lineTo(13f, 15.5f)
            lineTo(13f, 21f)
            lineTo(11f, 21f)
            close()

            // Kelopak Timur
            moveTo(15.5f, 11f)
            lineTo(21f, 11f)
            lineTo(21f, 13f)
            lineTo(15.5f, 13f)
            close()

            // Kelopak Barat
            moveTo(3f, 11f)
            lineTo(8.5f, 11f)
            lineTo(8.5f, 13f)
            lineTo(3f, 13f)
            close()

            // Kelopak Diagonal Timur Laut
            moveTo(15.2f, 7.3f)
            lineTo(19.1f, 4.9f)
            lineTo(17.7f, 3.5f)
            lineTo(13.8f, 7.4f)
            close()

            // Kelopak Diagonal Barat Laut
            moveTo(8.8f, 7.3f)
            lineTo(10.2f, 7.4f)
            lineTo(6.3f, 3.5f)
            lineTo(4.9f, 4.9f)
            close()

            // Kelopak Diagonal Tenggara
            moveTo(13.8f, 16.6f)
            lineTo(17.7f, 20.5f)
            lineTo(19.1f, 19.1f)
            lineTo(15.2f, 16.7f)
            close()

            // Kelopak Diagonal Barat Daya
            moveTo(10.2f, 16.6f)
            lineTo(8.8f, 16.7f)
            lineTo(4.9f, 19.1f)
            lineTo(6.3f, 20.5f)
            close()
        }
    }

    // 3. Giri no Michi (義理の道): Perisai Baja (Tate) & Silang Shinai
    val Giri80: ImageVector by lazy {
        createAchievementVector("AchGiri80") {
            // Silang Shinai 1 (Kiri Atas ke Kanan Bawah)
            moveTo(4f, 3f)
            lineTo(6f, 3f)
            lineTo(21f, 18f)
            lineTo(19f, 20f)
            close()

            // Silang Shinai 2 (Kanan Atas ke Kiri Bawah)
            moveTo(18f, 3f)
            lineTo(20f, 3f)
            lineTo(5f, 18f)
            lineTo(3f, 20f)
            close()

            // Plat Perisai Utama (Japanese Armored Pavise Shield)
            moveTo(7f, 6f)
            lineTo(17f, 6f)
            curveTo(17f, 12f, 16f, 18f, 12f, 22f)
            curveTo(8f, 18f, 7f, 12f, 7f, 6f)
            close()

            // Lambang Mon Belah Ketupat di Tengah Perisai
            moveTo(12f, 9f)
            lineTo(14.5f, 12f)
            lineTo(12f, 15f)
            lineTo(9.5f, 12f)
            close()
        }
    }

    // 4. Ichi-Geki (一撃): Kilatan Tebasan Zantetsuken & Percikan Pedang
    val Ichigeki3: ImageVector by lazy {
        createAchievementVector("AchIchigeki3") {
            // Lingkaran Target Terbelah (Sisi Atas Kanan)
            moveTo(12f, 3f)
            curveTo(16.97f, 3f, 21f, 7.03f, 21f, 12f)
            lineTo(15f, 8f)
            lineTo(12f, 3f)
            close()

            // Lingkaran Target Terbelah (Sisi Bawah Kiri)
            moveTo(12f, 21f)
            curveTo(7.03f, 21f, 3f, 16.97f, 3f, 12f)
            lineTo(9f, 16f)
            lineTo(12f, 21f)
            close()

            // Kilatan Bilah Zantetsuken (Diagonal Slash Blade)
            moveTo(2f, 4f)
            lineTo(22f, 20f)
            lineTo(19.5f, 21.5f)
            lineTo(2f, 6.5f)
            close()

            // Percikan Kilat 1 (Atas)
            moveTo(15f, 3.5f)
            lineTo(16.5f, 6.5f)
            lineTo(18.5f, 4f)
            close()

            // Percikan Kilat 2 (Bawah)
            moveTo(7.5f, 17.5f)
            lineTo(5.5f, 20f)
            lineTo(9f, 20.5f)
            close()
        }
    }

    // 5. Fudoshin (不動心): Pedang Api Suci Kurikara & Semangat Tak Tergoyahkan
    val Fudoshin5: ImageVector by lazy {
        createAchievementVector("AchFudoshin5") {
            // Kobaran Api Luar Kiri
            moveTo(12f, 1.5f)
            curveTo(9f, 4.5f, 6f, 7.5f, 6f, 12f)
            curveTo(6f, 16f, 8.5f, 19.5f, 12f, 21f)
            curveTo(10f, 18f, 9.5f, 14.5f, 11f, 11f)
            close()

            // Kobaran Api Luar Kanan
            moveTo(12f, 1.5f)
            curveTo(15f, 4.5f, 18f, 7.5f, 18f, 12f)
            curveTo(18f, 16f, 15.5f, 19.5f, 12f, 21f)
            curveTo(14f, 18f, 14.5f, 14.5f, 13f, 11f)
            close()

            // Bilah Pedang Kurikara Lurus (Vajra Ken)
            moveTo(12f, 4.5f)
            lineTo(13.2f, 7f)
            lineTo(12.7f, 18f)
            lineTo(11.3f, 18f)
            lineTo(10.8f, 7f)
            close()

            // Pelindung Tsuba Salib Pedang
            moveTo(9.5f, 18f)
            lineTo(14.5f, 18f)
            lineTo(14.5f, 19.5f)
            lineTo(9.5f, 19.5f)
            close()

            // Gagang Gagah (Tsuka)
            moveTo(11.2f, 19.5f)
            lineTo(12.8f, 19.5f)
            lineTo(12.8f, 23f)
            lineTo(11.2f, 23f)
            close()
        }
    }

    // 6. Musashi (武蔵): Dua Pedang Niten Ichi-ryu (Katana & Wakizashi)
    val Musashi10: ImageVector by lazy {
        createAchievementVector("AchMusashi10") {
            // Pedang Panjang Katana (Kiri Atas ke Kanan Bawah)
            moveTo(3f, 2f)
            lineTo(4.5f, 2.3f)
            curveTo(8f, 7f, 13f, 12f, 18f, 17f)
            lineTo(16.5f, 18.5f)
            curveTo(11.5f, 13.5f, 6.5f, 8.5f, 3f, 2f)
            close()
            // Tsuba Katana
            moveTo(16f, 16f)
            lineTo(19f, 15.5f)
            lineTo(18.5f, 18.5f)
            lineTo(15.5f, 19f)
            close()
            // Gagang Katana
            moveTo(18f, 18f)
            lineTo(22f, 22f)
            lineTo(20.8f, 23.2f)
            lineTo(16.8f, 19.2f)
            close()

            // Pedang Pendek Wakizashi (Kanan Atas ke Kiri Bawah)
            moveTo(21f, 5f)
            lineTo(19.8f, 5.2f)
            curveTo(16f, 9.5f, 12f, 13.5f, 8.5f, 16.5f)
            lineTo(9.7f, 17.7f)
            curveTo(13f, 14.5f, 17f, 10.5f, 21f, 5f)
            close()
            // Tsuba Wakizashi
            moveTo(9.5f, 15.5f)
            lineTo(7f, 15.5f)
            lineTo(7.5f, 18f)
            lineTo(10f, 18f)
            close()
            // Gagang Wakizashi
            moveTo(8f, 17.5f)
            lineTo(4.5f, 21f)
            lineTo(3.5f, 20f)
            lineTo(7f, 16.5f)
            close()
        }
    }

    // 7. Kensei (剣聖): Santo Pedang Agung & Bintang Kejayaan
    val Kensei15: ImageVector by lazy {
        createAchievementVector("AchKensei15") {
            // Bintang Kejayaan 8 Sudut (Celestial Star)
            moveTo(12f, 1f)
            lineTo(13.8f, 4.5f)
            lineTo(17.5f, 3.5f)
            lineTo(16.5f, 7.2f)
            lineTo(20f, 9f)
            lineTo(16.5f, 10.8f)
            lineTo(17.5f, 14.5f)
            lineTo(13.8f, 13.5f)
            lineTo(12f, 17f)
            lineTo(10.2f, 13.5f)
            lineTo(6.5f, 14.5f)
            lineTo(7.5f, 10.8f)
            lineTo(4f, 9f)
            lineTo(7.5f, 7.2f)
            lineTo(6.5f, 3.5f)
            lineTo(10.2f, 4.5f)
            close()

            // Bilah Pedang Suci Menjulang dari Bawah
            moveTo(12f, 3.5f)
            lineTo(13f, 6f)
            lineTo(12.7f, 19f)
            lineTo(11.3f, 19f)
            lineTo(11f, 6f)
            close()

            // Tsuba Gagang Emas
            moveTo(9.5f, 19f)
            lineTo(14.5f, 19f)
            lineTo(14.5f, 20.5f)
            lineTo(9.5f, 20.5f)
            close()

            // Gagang dan Permata Bawah
            moveTo(11.2f, 20.5f)
            lineTo(12.8f, 20.5f)
            lineTo(12.8f, 23.5f)
            lineTo(11.2f, 23.5f)
            close()
        }
    }

    // 8. Hatsujin (初陣): Genderang Perang Taiko & Stik Pemukul Bachi
    val Hatsujin1: ImageVector by lazy {
        createAchievementVector("AchHatsujin1") {
            // Bingkai Bodi Genderang Taiko
            moveTo(6f, 6f)
            curveTo(6f, 4f, 8.5f, 2.5f, 12f, 2.5f)
            curveTo(15.5f, 2.5f, 18f, 4f, 18f, 6f)
            lineTo(19f, 14f)
            curveTo(19f, 17f, 16f, 19.5f, 12f, 19.5f)
            curveTo(8f, 19.5f, 5f, 17f, 5f, 14f)
            close()

            // Permukaan Kulit Taiko Atas
            moveTo(12f, 4f)
            curveTo(9.5f, 4f, 7.5f, 5f, 7.5f, 6.2f)
            curveTo(7.5f, 7.4f, 9.5f, 8.4f, 12f, 8.4f)
            curveTo(14.5f, 8.4f, 16.5f, 7.4f, 16.5f, 6.2f)
            curveTo(16.5f, 5f, 14.5f, 4f, 12f, 4f)
            close()

            // Pemukul Bachi 1 (Kiri)
            moveTo(3f, 18f)
            lineTo(9f, 13f)
            lineTo(9.8f, 14f)
            lineTo(3.8f, 19f)
            close()

            // Pemukul Bachi 2 (Kanan)
            moveTo(21f, 18f)
            lineTo(15f, 13f)
            lineTo(14.2f, 14f)
            lineTo(20.2f, 19f)
            close()

            // Kaki Penyangga Bawah
            moveTo(8f, 19.5f)
            lineTo(6.5f, 23f)
            lineTo(8.5f, 23f)
            lineTo(9.5f, 20f)
            close()

            moveTo(16f, 19.5f)
            lineTo(17.5f, 23f)
            lineTo(15.5f, 23f)
            lineTo(14.5f, 20f)
            close()
        }
    }

    // 9. Hyakusen Renma (百戦錬磨): Helm Perang Kabuto & Tanduk Kuwagata
    val Hyakusen25: ImageVector by lazy {
        createAchievementVector("AchHyakusen25") {
            // Tanduk Kuwagata Emas Kiri (Crescent Horn)
            moveTo(12f, 7f)
            curveTo(9f, 4.5f, 5.5f, 3f, 3f, 1.5f)
            curveTo(4.5f, 5f, 7.5f, 7.5f, 10.5f, 8.5f)
            close()

            // Tanduk Kuwagata Emas Kanan (Crescent Horn)
            moveTo(12f, 7f)
            curveTo(15f, 4.5f, 18.5f, 3f, 21f, 1.5f)
            curveTo(19.5f, 5f, 16.5f, 7.5f, 13.5f, 8.5f)
            close()

            // Kubah Utama Helm Kabuto (Dome)
            moveTo(12f, 6.5f)
            curveTo(7.5f, 6.5f, 5.5f, 10f, 5.5f, 13f)
            lineTo(18.5f, 13f)
            curveTo(18.5f, 10f, 16.5f, 6.5f, 12f, 6.5f)
            close()

            // Pelat Alis & Pelindung Depan (Mabisashi Visor)
            moveTo(4.5f, 13f)
            lineTo(19.5f, 13f)
            lineTo(18.5f, 15f)
            lineTo(5.5f, 15f)
            close()

            // Pelindung Leher Bertingkat (Shikoro Armor Plates)
            moveTo(4f, 15.5f)
            lineTo(20f, 15.5f)
            lineTo(19.2f, 18f)
            lineTo(4.8f, 18f)
            close()

            moveTo(3f, 18.5f)
            lineTo(21f, 18.5f)
            lineTo(20f, 21.5f)
            lineTo(4f, 21.5f)
            close()
        }
    }

    // 10. Sengun Banba (千軍万馬): Kipas Komando Perang Panglima (Gunbai)
    val Sengun50: ImageVector by lazy {
        createAchievementVector("AchSengun50") {
            // Daun Kipas Gunbai Atas (Upper Gourd Fan)
            moveTo(12f, 2f)
            curveTo(8f, 2f, 5.5f, 4f, 5.5f, 7.5f)
            curveTo(5.5f, 10f, 7f, 11f, 8.5f, 11.5f)
            curveTo(7f, 12f, 5.5f, 13.5f, 5.5f, 15.5f)
            curveTo(5.5f, 18.5f, 8.5f, 20f, 12f, 20f)
            curveTo(15.5f, 20f, 18.5f, 18.5f, 18.5f, 15.5f)
            curveTo(18.5f, 13.5f, 17f, 12f, 15.5f, 11.5f)
            curveTo(17f, 11f, 18.5f, 10f, 18.5f, 7.5f)
            curveTo(18.5f, 4f, 16f, 2f, 12f, 2f)
            close()

            // Lingkaran Matahari Yin-Yang / Hinomaru di Tengah
            moveTo(12f, 8.5f)
            curveTo(10.34f, 8.5f, 9f, 9.84f, 9f, 11.5f)
            curveTo(9f, 13.16f, 10.34f, 14.5f, 12f, 14.5f)
            curveTo(13.66f, 14.5f, 15f, 13.16f, 15f, 11.5f)
            curveTo(15f, 9.84f, 13.66f, 8.5f, 12f, 8.5f)
            close()

            // Gagang Besi Pegangan Bawah
            moveTo(11.2f, 20f)
            lineTo(12.8f, 20f)
            lineTo(12.8f, 23.5f)
            lineTo(11.2f, 23.5f)
            close()
        }
    }

    // 11. Hatamoto no Hokori (旗本の誇り): Panji Punggung Sashimono & Lambang Mon
    val HatamotoHonor: ImageVector by lazy {
        createAchievementVector("AchHatamotoHonor") {
            // Tiang Panji Sashimono (Vertical Pole)
            moveTo(4.5f, 1.5f)
            lineTo(6.2f, 1.5f)
            lineTo(6.2f, 22.5f)
            lineTo(4.5f, 22.5f)
            close()

            // Tombak Ujung Tiang (Yari Finial)
            moveTo(5.35f, 0.5f)
            lineTo(6.8f, 2.5f)
            lineTo(3.9f, 2.5f)
            close()

            // Kain Bendera Panji Persegi (Banner Fabric)
            moveTo(6.2f, 2.5f)
            lineTo(19.5f, 2.5f)
            lineTo(19.5f, 17f)
            lineTo(6.2f, 17f)
            close()

            // Lambang Mon Samurai di Atas Panji (Mitsudomoe / Diamond Crest)
            moveTo(12.85f, 6f)
            lineTo(15.85f, 9.5f)
            lineTo(12.85f, 13f)
            lineTo(9.85f, 9.5f)
            close()

            // Rumbai Penghubung Tiang & Tali Penegang (Brackets)
            moveTo(6.2f, 18.5f)
            lineTo(11f, 18.5f)
            lineTo(10.5f, 20f)
            lineTo(6.2f, 20f)
            close()
        }
    }

    /**
     * Resolusi icon vector achievement berdasarkan ID atau fallback iconName.
     */
    fun getAchievementVector(achievementId: String, fallbackIconName: String = ""): ImageVector {
        return when (achievementId.lowercase()) {
            "kenshin_100" -> Kenshin100
            "meiyo_90" -> Meiyo90
            "giri_80" -> Giri80
            "ichigeki_3" -> Ichigeki3
            "fudoshin_5" -> Fudoshin5
            "musashi_10" -> Musashi10
            "kensei_15" -> Kensei15
            "hatsujin_1" -> Hatsujin1
            "hyakusen_25" -> Hyakusen25
            "sengun_50" -> Sengun50
            "hatamoto_honor" -> HatamotoHonor
            else -> IconHelper.getIconVector(fallbackIconName)
        }
    }
}
