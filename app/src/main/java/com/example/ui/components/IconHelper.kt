package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirlineSeatReclineNormal
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object IconHelper {

    val availableGameIcons = listOf(
        "sports_esports" to "Gamepad",
        "shield" to "Shield",
        "bolt" to "Petir",
        "emoji_events" to "Trofi",
        "local_fire_department" to "Api",
        "military_tech" to "Medali",
        "headphones" to "Headset",
        "star" to "Bintang"
    )

    val availableRuleIcons = listOf(
        "timer" to "Waktu / Jeda",
        "water_drop" to "Air Minum",
        "fitness_center" to "Peregangan Otot",
        "self_improvement" to "Ketenangan / No Tilt",
        "airline_seat_recline_normal" to "Postur Duduk",
        "visibility" to "Istirahat Mata",
        "psychology" to "Evaluasi Mindset",
        "battery_charging_full" to "Cek Baterai/Suhu",
        "directions_run" to "Jalan Ringan",
        "check_circle" to "Ceklis Umum"
    )

    val presetColors = listOf(
        "#D96B43" to "Terracotta",
        "#709775" to "Sage",
        "#E08D46" to "Warm Amber",
        "#3D5A80" to "Steel Blue",
        "#457B9D" to "Ocean",
        "#8E7DBE" to "Lavender",
        "#9B5DE5" to "Soft Purple",
        "#48A97A" to "Mint",
        "#E76F51" to "Coral",
        "#F4A261" to "Peach"
    )

    fun getIconVector(name: String): ImageVector {
        return when (name.lowercase()) {
            "sports_esports", "gamepad" -> Icons.Default.SportsEsports
            "shield" -> Icons.Default.Shield
            "bolt" -> Icons.Default.Bolt
            "emoji_events", "trophy" -> Icons.Default.EmojiEvents
            "local_fire_department", "fire" -> Icons.Default.LocalFireDepartment
            "military_tech", "medal" -> Icons.Default.MilitaryTech
            "headphones", "headset" -> Icons.Default.Headphones
            "star" -> Icons.Default.Star
            "timer" -> Icons.Default.Timer
            "water_drop", "water" -> Icons.Default.WaterDrop
            "local_drink" -> Icons.Default.LocalDrink
            "fitness_center", "stretch" -> Icons.Default.FitnessCenter
            "self_improvement", "meditate" -> Icons.Default.SelfImprovement
            "airline_seat_recline_normal", "posture" -> Icons.Default.AirlineSeatReclineNormal
            "visibility", "eyes" -> Icons.Default.Visibility
            "psychology", "mind" -> Icons.Default.Psychology
            "battery_charging_full", "battery" -> Icons.Default.BatteryChargingFull
            "directions_run", "walk" -> Icons.Default.DirectionsRun
            "favorite" -> Icons.Default.Favorite
            "menu_book" -> Icons.Default.MenuBook
            "notifications_active" -> Icons.Default.NotificationsActive
            "diamond" -> Icons.Default.Star
            "stars" -> Icons.Default.Star
            "flag" -> Icons.Default.CheckCircle
            "workspace_premium" -> Icons.Default.MilitaryTech
            "verified" -> Icons.Default.CheckCircle
            "spa" -> Icons.Default.SelfImprovement
            // Tier Japanese Samurai Icons
            "tier_ashigaru", "ashigaru" -> TierIcons.Ashigaru
            "tier_ronin", "ronin" -> TierIcons.Ronin
            "tier_samurai", "samurai" -> TierIcons.Samurai
            "tier_hatamoto", "hatamoto" -> TierIcons.Hatamoto
            "tier_daimyo", "daimyo" -> TierIcons.Daimyo
            "tier_taisho", "taisho" -> TierIcons.Taisho
            "tier_shogun", "shogun" -> TierIcons.Shogun
            "tier_tenno", "tenno" -> TierIcons.Tenno
            // Achievement Japanese Samurai Icons
            "kenshin_100", "kenshin" -> AchievementIcons.Kenshin100
            "meiyo_90", "meiyo" -> AchievementIcons.Meiyo90
            "giri_80", "giri" -> AchievementIcons.Giri80
            "ichigeki_3", "ichigeki" -> AchievementIcons.Ichigeki3
            "fudoshin_5", "fudoshin" -> AchievementIcons.Fudoshin5
            "musashi_10", "musashi" -> AchievementIcons.Musashi10
            "kensei_15", "kensei" -> AchievementIcons.Kensei15
            "hatsujin_1", "hatsujin" -> AchievementIcons.Hatsujin1
            "hyakusen_25", "hyakusen" -> AchievementIcons.Hyakusen25
            "sengun_50", "sengun" -> AchievementIcons.Sengun50
            "hatamoto_honor" -> AchievementIcons.HatamotoHonor
            else -> Icons.Default.CheckCircle
        }
    }

    fun parseColor(hex: String, defaultColor: Color = Color(0xFFD96B43)): Color {
        return try {
            val formatted = if (hex.startsWith("#")) hex else "#$hex"
            Color(android.graphics.Color.parseColor(formatted))
        } catch (_: Exception) {
            defaultColor
        }
    }
}
