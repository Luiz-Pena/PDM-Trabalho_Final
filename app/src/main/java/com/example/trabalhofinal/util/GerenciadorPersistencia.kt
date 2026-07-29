package com.example.trabalhofinal.util

import android.content.Context
import com.example.trabalhofinal.data.model.PlanoSemanal
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object GerenciadorPersistencia {
    private const val PREFS_NAME = "dieta_prefs"
    private const val KEY_PLANO = "plano_semanal"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun salvarPlano(context: Context, plano: PlanoSemanal) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = json.encodeToString(plano)
        prefs.edit().putString(KEY_PLANO, jsonString).apply()
    }

    fun carregarPlano(context: Context): PlanoSemanal? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = prefs.getString(KEY_PLANO, null) ?: return null
        return try {
            json.decodeFromString<PlanoSemanal>(jsonString)
        } catch (e: Exception) {
            null
        }
    }

    fun limparPlano(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_PLANO).apply()
    }
}
