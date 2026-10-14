package com.example.util

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.DoneGreenContainer
import com.example.ui.theme.DrawGray
import com.example.ui.theme.DrawGrayContainer
import com.example.ui.theme.LoseCoral
import com.example.ui.theme.LoseCoralContainer
import com.example.ui.theme.WinGold
import com.example.ui.theme.WinGoldContainer

object MatchOutcomeHelper {

    private const val PREFS_NAME = "game_check_outcomes"
    private const val KEY_CUSTOM_OUTCOMES = "custom_outcomes"

    val defaultOutcomes = listOf("Menang", "Kalah", "Seri", "MVP", "Top 3", "Latihan")

    fun getAvailableOutcomes(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet(KEY_CUSTOM_OUTCOMES, null)
        return if (saved != null) {
            val list = defaultOutcomes.toMutableList()
            for (item in saved) {
                if (!list.contains(item)) list.add(item)
            }
            list
        } else {
            defaultOutcomes
        }
    }

    fun addCustomOutcome(context: Context, newOutcome: String) {
        val trimmed = newOutcome.trim()
        if (trimmed.isEmpty()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_CUSTOM_OUTCOMES, emptySet())?.toMutableSet() ?: mutableSetOf()
        current.add(trimmed)
        prefs.edit().putStringSet(KEY_CUSTOM_OUTCOMES, current).apply()
    }

    fun getOutcomeColors(outcome: String?): Pair<Color, Color> {
        return when (outcome?.uppercase()?.trim()) {
            "WIN", "MENANG" -> Pair(WinGoldContainer, WinGold)
            "LOSE", "KALAH" -> Pair(LoseCoralContainer, LoseCoral)
            "DRAW", "SERI" -> Pair(DrawGrayContainer, DrawGray)
            "MVP" -> Pair(Color(0xFFEDE9FE), Color(0xFF7C3AED))
            "TOP 3", "TOP 1", "JUARA" -> Pair(Color(0xFFFEF3C7), Color(0xFFD97706))
            "LATIHAN", "SPARRING" -> Pair(DoneGreenContainer, DoneGreen)
            null -> Pair(Color(0xFFF1F5F9), Color(0xFF64748B))
            else -> Pair(Color(0xFFE0F2FE), Color(0xFF0284C7))
        }
    }
}
