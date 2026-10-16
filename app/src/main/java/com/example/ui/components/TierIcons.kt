package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.example.data.model.RankTier

/**
 * Japanese Warrior Rank Tier Vector Icons (Inline Vector Graphics).
 * Masing-masing ikon didesain spesifik sesuai nama dan filosofi tier samurai:
 * 1. ASHIGARU: Prajurit tombak (Jumonji Yari & Jingasa Hat)
 * 2. RONIN: Pendekar tanpa tuan (Kasa Straw Hat & Katana Pengelana)
 * 3. SAMURAI: Ksatria Bushido (Crossed Dual Katanas & Diamond Mon)
 * 4. HATAMOTO: Pengawal elit kehormatan (Sashimono Banner & Armored Shield)
 * 5. DAIMYO: Tuan feodal berkuasa (Gunbai Commander War Fan)
 * 6. TAISHO: Jenderal perang legendaris (Kabuto Helmet & Crescent Kuwagata Horns)
 * 7. SHOGUN: Panglima tertinggi perang (Supreme Commander Dragon Kabuto & Menpo Mask)
 * 8. TENNO: Kaisar agung kekaisaran (Imperial Chrysanthemum & Radiant Heavenly Sun)
 */
object TierIcons {

    private fun createTierVector(
        name: String,
        builder: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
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

    // 1. Ashigaru: Tombak Yari & Jingasa Hat
    val Ashigaru: ImageVector by lazy {
        createTierVector("TierAshigaru") {
            // Su-Yari Spearhead & Shaft
            moveTo(12f, 1.5f)
            lineTo(14.5f, 6.5f)
            lineTo(13.2f, 7.5f)
            lineTo(13f, 22.5f)
            lineTo(11f, 22.5f)
            lineTo(10.8f, 7.5f)
            lineTo(9.5f, 6.5f)
            close()

            // Cross hooks (Jumonji Yari)
            moveTo(11f, 8.5f)
            lineTo(6f, 8.5f)
            lineTo(5.5f, 5.5f)
            lineTo(4f, 5.5f)
            lineTo(4.5f, 10.5f)
            lineTo(11f, 10.5f)
            close()

            moveTo(13f, 8.5f)
            lineTo(18f, 8.5f)
            lineTo(18.5f, 5.5f)
            lineTo(20f, 5.5f)
            lineTo(19.5f, 10.5f)
            lineTo(13f, 10.5f)
            close()

            // Jingasa base rim
            moveTo(12f, 12f)
            lineTo(21f, 17f)
            lineTo(20f, 18.5f)
            lineTo(12f, 14.5f)
            lineTo(4f, 18.5f)
            lineTo(3f, 17f)
            close()
        }
    }

    // 2. Ronin: Topi Kasa & Katana Pengelana
    val Ronin: ImageVector by lazy {
        createTierVector("TierRonin") {
            // Amigasa hat dome
            moveTo(12f, 4f)
            curveTo(9f, 4f, 6f, 6f, 2f, 11f)
            lineTo(3.2f, 12.5f)
            curveTo(7f, 8.5f, 10f, 6.5f, 12f, 6.5f)
            curveTo(14f, 6.5f, 17f, 8.5f, 20.8f, 12.5f)
            lineTo(22f, 11f)
            curveTo(18f, 6f, 15f, 4f, 12f, 4f)
            close()

            // Hat crown weave
            moveTo(10f, 7f)
            lineTo(14f, 7f)
            lineTo(13.5f, 9.5f)
            lineTo(10.5f, 9.5f)
            close()

            // Curved Katana Blade
            moveTo(3f, 21.5f)
            lineTo(3.8f, 20f)
            curveTo(8f, 18.5f, 13f, 15f, 16.5f, 11f)
            lineTo(17.5f, 12f)
            curveTo(14f, 16.5f, 8.5f, 20.5f, 3f, 21.5f)
            close()

            // Tsuba guard
            moveTo(16f, 10f)
            lineTo(19f, 13f)
            lineTo(18f, 14f)
            lineTo(15f, 11f)
            close()

            // Tsuka hilt
            moveTo(18f, 11.5f)
            lineTo(21.5f, 8f)
            lineTo(22.8f, 9.3f)
            lineTo(19.3f, 12.8f)
            close()
        }
    }

    // 3. Samurai: Dual Crossed Katanas & Bushido Crest
    val Samurai: ImageVector by lazy {
        createTierVector("TierSamurai") {
            // Sword 1 (top-left to bottom-right)
            moveTo(4f, 3f)
            lineTo(5.5f, 3.2f)
            curveTo(9f, 8f, 13f, 13f, 16.5f, 16.5f)
            lineTo(15.2f, 17.8f)
            curveTo(12f, 14f, 7.5f, 8.5f, 4f, 3f)
            close()

            moveTo(15.5f, 15.5f)
            lineTo(18.5f, 15f)
            lineTo(18f, 18f)
            lineTo(15f, 18.5f)
            close()

            moveTo(17.5f, 17.5f)
            lineTo(21f, 21f)
            lineTo(22f, 20f)
            lineTo(18.5f, 16.5f)
            close()

            // Sword 2 (top-right to bottom-left)
            moveTo(20f, 3f)
            lineTo(18.5f, 3.2f)
            curveTo(15f, 8f, 11f, 13f, 7.5f, 16.5f)
            lineTo(8.8f, 17.8f)
            curveTo(12f, 14f, 16.5f, 8.5f, 20f, 3f)
            close()

            moveTo(8.5f, 15.5f)
            lineTo(5.5f, 15f)
            lineTo(6f, 18f)
            lineTo(9f, 18.5f)
            close()

            moveTo(6.5f, 17.5f)
            lineTo(3f, 21f)
            lineTo(2f, 20f)
            lineTo(5.5f, 16.5f)
            close()

            // Central Bushido Diamond Crest
            moveTo(12f, 4.5f)
            lineTo(14.5f, 7.5f)
            lineTo(12f, 10.5f)
            lineTo(9.5f, 7.5f)
            close()
        }
    }

    // 4. Hatamoto: Sashimono Battle Banner & Armored Shield
    val Hatamoto: ImageVector by lazy {
        createTierVector("TierHatamoto") {
            // Flag pole & Finial
            moveTo(4.5f, 1.5f)
            lineTo(6f, 1.5f)
            lineTo(6f, 22.5f)
            lineTo(4.5f, 22.5f)
            close()

            moveTo(5.25f, 0.8f)
            lineTo(6.5f, 2.5f)
            lineTo(4f, 2.5f)
            close()

            // Banner Fabric
            moveTo(6f, 2.5f)
            lineTo(18.5f, 2.5f)
            lineTo(18.5f, 13.5f)
            lineTo(14f, 11.5f)
            lineTo(6f, 13.5f)
            close()

            // Stripes on banner
            moveTo(8f, 5f)
            lineTo(16.5f, 5f)
            lineTo(16.5f, 6.5f)
            lineTo(8f, 6.5f)
            close()

            moveTo(8f, 8f)
            lineTo(16.5f, 8f)
            lineTo(16.5f, 9.5f)
            lineTo(8f, 9.5f)
            close()

            // Guardian Elite Shield
            moveTo(9f, 13.5f)
            lineTo(19.5f, 13.5f)
            lineTo(19.5f, 18f)
            curveTo(19.5f, 21.5f, 14.5f, 23f, 14.25f, 23f)
            curveTo(14f, 23f, 9f, 21.5f, 9f, 18f)
            close()
        }
    }

    // 5. Daimyo: Gunbai War Fan
    val Daimyo: ImageVector by lazy {
        createTierVector("TierDaimyo") {
            // Dual-lobed solid fan body & handle
            moveTo(12f, 2f)
            curveTo(15f, 2f, 18.5f, 3.5f, 18.5f, 6.5f)
            curveTo(18.5f, 8.5f, 17f, 9.8f, 15.5f, 10.5f)
            curveTo(18.5f, 11.5f, 19.5f, 13.5f, 19.5f, 15.5f)
            curveTo(19.5f, 17.5f, 17f, 18.5f, 13.5f, 18.5f)
            lineTo(13.5f, 22.5f)
            lineTo(10.5f, 22.5f)
            lineTo(10.5f, 18.5f)
            curveTo(7f, 18.5f, 4.5f, 17.5f, 4.5f, 15.5f)
            curveTo(4.5f, 13.5f, 5.5f, 11.5f, 8.5f, 10.5f)
            curveTo(7f, 9.8f, 5.5f, 8.5f, 5.5f, 6.5f)
            curveTo(5.5f, 3.5f, 9f, 2f, 12f, 2f)
            close()

            // Center Mon disc
            moveTo(12f, 8.5f)
            curveTo(10.6f, 8.5f, 9.5f, 9.6f, 9.5f, 11f)
            curveTo(9.5f, 12.4f, 10.6f, 13.5f, 12f, 13.5f)
            curveTo(13.4f, 13.5f, 14.5f, 12.4f, 14.5f, 11f)
            curveTo(14.5f, 9.6f, 13.4f, 8.5f, 12f, 8.5f)
            close()
        }
    }

    // 6. Taisho: Kabuto Helmet & Crescent Kuwagata Horns
    val Taisho: ImageVector by lazy {
        createTierVector("TierTaisho") {
            // Right crescent Kuwagata horn
            moveTo(12f, 8f)
            curveTo(15f, 5f, 19f, 2.5f, 22f, 1.5f)
            curveTo(20f, 4.5f, 17f, 8f, 13.5f, 10f)
            lineTo(12f, 8f)
            close()

            // Left crescent Kuwagata horn
            moveTo(12f, 8f)
            curveTo(9f, 5f, 5f, 2.5f, 2f, 1.5f)
            curveTo(4f, 4.5f, 7f, 8f, 10.5f, 10f)
            lineTo(12f, 8f)
            close()

            // Center sun crest
            moveTo(12f, 7.5f)
            lineTo(13.8f, 9.5f)
            lineTo(12f, 11.5f)
            lineTo(10.2f, 9.5f)
            close()

            // Helmet dome (Hachi)
            moveTo(7f, 11f)
            curveTo(7f, 7.5f, 17f, 7.5f, 17f, 11f)
            close()

            // Visor & Shikoro neck plates
            moveTo(5f, 12f)
            lineTo(19f, 12f)
            lineTo(20f, 14.5f)
            lineTo(4f, 14.5f)
            close()

            moveTo(4.5f, 15.5f)
            lineTo(19.5f, 15.5f)
            lineTo(18.5f, 18f)
            lineTo(5.5f, 18f)
            close()

            moveTo(6.5f, 19f)
            lineTo(17.5f, 19f)
            lineTo(16.5f, 21.5f)
            lineTo(7.5f, 21.5f)
            close()
        }
    }

    // 7. Shogun: Supreme Commander Kabuto & Menpo Mask
    val Shogun: ImageVector by lazy {
        createTierVector("TierShogun") {
            // Center Spire
            moveTo(12f, 0.5f)
            lineTo(13.5f, 4f)
            lineTo(10.5f, 4f)
            close()

            // Wings
            moveTo(13f, 4.5f)
            curveTo(17f, 1.5f, 21f, 1.5f, 23f, 2.5f)
            curveTo(21f, 5f, 18f, 7f, 14.5f, 7.5f)
            close()

            moveTo(11f, 4.5f)
            curveTo(7f, 1.5f, 3f, 1.5f, 1f, 2.5f)
            curveTo(3f, 5f, 6f, 7f, 9.5f, 7.5f)
            close()

            // Helmet Dome
            moveTo(7.5f, 8f)
            curveTo(7.5f, 5.5f, 16.5f, 5.5f, 16.5f, 8f)
            lineTo(19f, 11f)
            lineTo(5f, 11f)
            close()

            // Menpo upper armor
            moveTo(5f, 12f)
            lineTo(19f, 12f)
            lineTo(18f, 14.5f)
            lineTo(12f, 13.8f)
            lineTo(6f, 14.5f)
            close()

            // Fierce Menpo jaw
            moveTo(7f, 15.5f)
            lineTo(17f, 15.5f)
            lineTo(15.5f, 18f)
            lineTo(8.5f, 18f)
            close()

            // Nodowa throat armor
            moveTo(6f, 19f)
            lineTo(18f, 19f)
            lineTo(16f, 22.5f)
            lineTo(8f, 22.5f)
            close()
        }
    }

    // 8. Tenno: Imperial Chrysanthemum & Radiant Heavenly Sun
    val Tenno: ImageVector by lazy {
        createTierVector("TierTenno") {
            // Central Imperial Sun Orb
            moveTo(12f, 9.5f)
            curveTo(10.6f, 9.5f, 9.5f, 10.6f, 9.5f, 12f)
            curveTo(9.5f, 13.4f, 10.6f, 14.5f, 12f, 14.5f)
            curveTo(13.4f, 14.5f, 14.5f, 13.4f, 14.5f, 12f)
            curveTo(14.5f, 10.6f, 13.4f, 9.5f, 12f, 9.5f)
            close()

            // 8 Celestial Radiating Sun Spikes
            moveTo(12f, 1f)
            lineTo(13.2f, 6.5f)
            lineTo(10.8f, 6.5f)
            close()

            moveTo(12f, 23f)
            lineTo(10.8f, 17.5f)
            lineTo(13.2f, 17.5f)
            close()

            moveTo(23f, 12f)
            lineTo(17.5f, 13.2f)
            lineTo(17.5f, 10.8f)
            close()

            moveTo(1f, 12f)
            lineTo(6.5f, 10.8f)
            lineTo(6.5f, 13.2f)
            close()

            // Diagonals
            moveTo(19.8f, 4.2f)
            lineTo(16.5f, 8.5f)
            lineTo(15f, 7f)
            close()

            moveTo(4.2f, 4.2f)
            lineTo(7f, 8.5f)
            lineTo(8.5f, 7f)
            close()

            moveTo(19.8f, 19.8f)
            lineTo(15f, 17f)
            lineTo(16.5f, 15.5f)
            close()

            moveTo(4.2f, 19.8f)
            lineTo(8.5f, 17f)
            lineTo(7f, 15.5f)
            close()

            // Chrysanthemum Petal Nodes
            moveTo(12f, 6.5f)
            curveTo(13.2f, 6.5f, 14f, 7.5f, 14f, 8.8f)
            lineTo(10f, 8.8f)
            curveTo(10f, 7.5f, 10.8f, 6.5f, 12f, 6.5f)
            close()

            moveTo(12f, 17.5f)
            curveTo(10.8f, 17.5f, 10f, 16.5f, 10f, 15.2f)
            lineTo(14f, 15.2f)
            curveTo(14f, 16.5f, 13.2f, 17.5f, 12f, 17.5f)
            close()

            moveTo(17.5f, 12f)
            curveTo(17.5f, 13.2f, 16.5f, 14f, 15.2f, 14f)
            lineTo(15.2f, 10f)
            curveTo(16.5f, 10f, 17.5f, 10.8f, 17.5f, 12f)
            close()

            moveTo(6.5f, 12f)
            curveTo(6.5f, 10.8f, 7.5f, 10f, 8.8f, 10f)
            lineTo(8.8f, 14f)
            curveTo(7.5f, 14f, 6.5f, 13.2f, 6.5f, 12f)
            close()
        }
    }

    /**
     * Mengambil ImageVector spesifik untuk suatu RankTier.
     */
    fun getTierIcon(tier: RankTier): ImageVector {
        return when (tier) {
            RankTier.ASHIGARU -> Ashigaru
            RankTier.RONIN -> Ronin
            RankTier.SAMURAI -> Samurai
            RankTier.HATAMOTO -> Hatamoto
            RankTier.DAIMYO -> Daimyo
            RankTier.TAISHO -> Taisho
            RankTier.SHOGUN -> Shogun
            RankTier.TENNO -> Tenno
        }
    }
}
