package com.jesus.javaappstudy.data.local

import android.R
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.stream.JsonToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.booleanPreferencesKey

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenDataStore (private val context: Context){
    companion object{
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val TEMA_OSCURO_KEY = booleanPreferencesKey("tema_oscuro")
    }
    private val BIENVENIDA_MOSTRADA_KEY = booleanPreferencesKey("bienvenida_mostrada")

    val bienvenidaMostrada: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[BIENVENIDA_MOSTRADA_KEY] ?: false
    }

    suspend fun marcarBienvenidaMostrada() {
        context.dataStore.edit { prefs ->
            prefs[BIENVENIDA_MOSTRADA_KEY] = true
        }
    }

    private val LECCIONES_BIENVENIDA_KEY = booleanPreferencesKey("lecciones_bienvenida_mostrada")

    val leccionesBienvenidaMostrada: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[LECCIONES_BIENVENIDA_KEY] ?: false
    }

    suspend fun marcarLeccionesBienvenidaMostrada() {
        context.dataStore.edit { prefs ->
            prefs[LECCIONES_BIENVENIDA_KEY] = true
        }
    }
    private val GLOSARIO_BIENVENIDA_KEY = booleanPreferencesKey("glosario_bienvenida_mostrada")
    private val TRIVIAS_BIENVENIDA_KEY = booleanPreferencesKey("trivias_bienvenida_mostrada")

    val glosarioBienvenidaMostrada: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[GLOSARIO_BIENVENIDA_KEY] ?: false
    }

    val triviasBienvenidaMostrada: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[TRIVIAS_BIENVENIDA_KEY] ?: false
    }

    suspend fun marcarGlosarioBienvenidaMostrada() {
        context.dataStore.edit { prefs ->
            prefs[GLOSARIO_BIENVENIDA_KEY] = true
        }
    }

    suspend fun marcarTriviasBienvenidaMostrada() {
        context.dataStore.edit { prefs ->
            prefs[TRIVIAS_BIENVENIDA_KEY] = true
        }
    }
    private val ROADMAP_BIENVENIDA_KEY = booleanPreferencesKey("roadmap_java_bienvenida_mostrada")

    val roadmapBienvenidaMostrada: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ROADMAP_BIENVENIDA_KEY] ?: false
    }

    suspend fun marcarRoadmapBienvenidaMostrada() {
        context.dataStore.edit { prefs ->
            prefs[ROADMAP_BIENVENIDA_KEY] = true
        }
    }

    val token: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }
    val temaOscuro: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[TEMA_OSCURO_KEY] ?: false
    }

    suspend fun guardarToken(token: String){
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }
    suspend fun guardarTema(oscuro: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[TEMA_OSCURO_KEY] = oscuro
        }
    }

    suspend fun limpiarToken(){
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
        }
    }
}