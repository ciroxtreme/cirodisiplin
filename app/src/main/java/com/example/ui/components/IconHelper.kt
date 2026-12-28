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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.SmokeFree
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MoodBad
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoCamera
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
        "check_circle" to "Ceklis Umum",
        "alarm" to "Alarm",
        "bedtime" to "Bedtime",
        "wb_sunny" to "WbSunny",
        "nightlight" to "Nightlight",
        "coffee" to "Coffee",
        "restaurant" to "Restaurant",
        "fastfood" to "Fastfood",
        "local_pizza" to "LocalPizza",
        "cake" to "Cake",
        "local_bar" to "LocalBar",
        "smoking_rooms" to "SmokingRooms",
        "smoke_free" to "SmokeFree",
        "directions_walk" to "DirectionsWalk",
        "directions_bike" to "DirectionsBike",
        "pool" to "Pool",
        "sports_soccer" to "SportsSoccer",
        "sports_basketball" to "SportsBasketball",
        "sports_tennis" to "SportsTennis",
        "music_note" to "MusicNote",
        "movie" to "Movie",
        "tv" to "Tv",
        "book" to "Book",
        "school" to "School",
        "work" to "Work",
        "home" to "Home",
        "favorite" to "Favorite",
        "thumb_up" to "ThumbUp",
        "thumb_down" to "ThumbDown",
        "sentiment_satisfied" to "SentimentVerySatisfied",
        "sentiment_dissatisfied" to "SentimentVeryDissatisfied",
        "mood" to "Mood",
        "mood_bad" to "MoodBad",
        "face" to "Face",
        "groups" to "Groups",
        "person" to "Person",
        "chat" to "Chat",
        "call" to "Call",
        "phone_android" to "PhoneAndroid",
        "computer" to "Computer",
        "wifi" to "Wifi",
        "wifi_off" to "WifiOff",
        "shopping_cart" to "ShoppingCart",
        "attach_money" to "AttachMoney",
        "savings" to "Savings",
        "trending_up" to "TrendingUp",
        "trending_down" to "TrendingDown",
        "lightbulb" to "Lightbulb",
        "rocket_launch" to "RocketLaunch",
        "flag" to "Flag",
        "location_on" to "LocationOn",
        "directions_car" to "DirectionsCar",
        "flight" to "Flight",
        "pets" to "Pets",
        "eco" to "Eco",
        "spa" to "Spa",
        "health_and_safety" to "HealthAndSafety",
        "medical_services" to "MedicalServices",
        "monitor_heart" to "MonitorHeart",
        "air" to "Air",
        "whatshot" to "Whatshot",
        "ac_unit" to "AcUnit",
        "shower" to "Shower",
        "cleaning_services" to "CleaningServices",
        "bed" to "Bed",
        "chair" to "Chair",
        "accessibility_new" to "AccessibilityNew",
        "hearing" to "Hearing",
        "mic" to "Mic",
        "mic_off" to "MicOff",
        "volume_up" to "VolumeUp",
        "volume_off" to "VolumeOff",
        "gamepad" to "Gamepad",
        "casino" to "Casino",
        "extension" to "Extension",
        "build" to "Build",
        "handyman" to "Handyman",
        "draw" to "Draw",
        "palette" to "Palette",
        "camera_alt" to "CameraAlt",
        "photo_camera" to "PhotoCamera",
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
            "alarm" -> Icons.Default.Alarm
            "bedtime" -> Icons.Default.Bedtime
            "wb_sunny" -> Icons.Default.WbSunny
            "nightlight" -> Icons.Default.Nightlight
            "coffee" -> Icons.Default.Coffee
            "restaurant" -> Icons.Default.Restaurant
            "fastfood" -> Icons.Default.Fastfood
            "local_pizza" -> Icons.Default.LocalPizza
            "cake" -> Icons.Default.Cake
            "local_bar" -> Icons.Default.LocalBar
            "smoking_rooms" -> Icons.Default.SmokingRooms
            "smoke_free" -> Icons.Default.SmokeFree
            "directions_walk" -> Icons.Default.DirectionsWalk
            "directions_bike" -> Icons.Default.DirectionsBike
            "pool" -> Icons.Default.Pool
            "sports_soccer" -> Icons.Default.SportsSoccer
            "sports_basketball" -> Icons.Default.SportsBasketball
            "sports_tennis" -> Icons.Default.SportsTennis
            "music_note" -> Icons.Default.MusicNote
            "movie" -> Icons.Default.Movie
            "tv" -> Icons.Default.Tv
            "book" -> Icons.Default.Book
            "school" -> Icons.Default.School
            "work" -> Icons.Default.Work
            "home" -> Icons.Default.Home
            "thumb_up" -> Icons.Default.ThumbUp
            "thumb_down" -> Icons.Default.ThumbDown
            "sentiment_satisfied" -> Icons.Default.SentimentVerySatisfied
            "sentiment_dissatisfied" -> Icons.Default.SentimentVeryDissatisfied
            "mood" -> Icons.Default.Mood
            "mood_bad" -> Icons.Default.MoodBad
            "face" -> Icons.Default.Face
            "groups" -> Icons.Default.Groups
            "person" -> Icons.Default.Person
            "chat" -> Icons.Default.Chat
            "call" -> Icons.Default.Call
            "phone_android" -> Icons.Default.PhoneAndroid
            "computer" -> Icons.Default.Computer
            "wifi" -> Icons.Default.Wifi
            "wifi_off" -> Icons.Default.WifiOff
            "shopping_cart" -> Icons.Default.ShoppingCart
            "attach_money" -> Icons.Default.AttachMoney
            "savings" -> Icons.Default.Savings
            "trending_up" -> Icons.Default.TrendingUp
            "trending_down" -> Icons.Default.TrendingDown
            "lightbulb" -> Icons.Default.Lightbulb
            "rocket_launch" -> Icons.Default.RocketLaunch
            "location_on" -> Icons.Default.LocationOn
            "directions_car" -> Icons.Default.DirectionsCar
            "flight" -> Icons.Default.Flight
            "pets" -> Icons.Default.Pets
            "eco" -> Icons.Default.Eco
            "health_and_safety" -> Icons.Default.HealthAndSafety
            "medical_services" -> Icons.Default.MedicalServices
            "monitor_heart" -> Icons.Default.MonitorHeart
            "air" -> Icons.Default.Air
            "whatshot" -> Icons.Default.Whatshot
            "ac_unit" -> Icons.Default.AcUnit
            "shower" -> Icons.Default.Shower
            "cleaning_services" -> Icons.Default.CleaningServices
            "bed" -> Icons.Default.Bed
            "chair" -> Icons.Default.Chair
            "accessibility_new" -> Icons.Default.AccessibilityNew
            "hearing" -> Icons.Default.Hearing
            "mic" -> Icons.Default.Mic
            "mic_off" -> Icons.Default.MicOff
            "volume_up" -> Icons.Default.VolumeUp
            "volume_off" -> Icons.Default.VolumeOff
            "gamepad" -> Icons.Default.Gamepad
            "casino" -> Icons.Default.Casino
            "extension" -> Icons.Default.Extension
            "build" -> Icons.Default.Build
            "handyman" -> Icons.Default.Handyman
            "draw" -> Icons.Default.Draw
            "palette" -> Icons.Default.Palette
            "camera_alt" -> Icons.Default.CameraAlt
            "photo_camera" -> Icons.Default.PhotoCamera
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
