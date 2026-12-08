package com.example.edu_kt_hw_13.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

class PlanetRepository(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun load(): List<Planet> {
        val raw = preferences.getString(KEY_PLANETS, null) ?: return emptyList()
        return runCatching { parse(raw) }.getOrDefault(emptyList())
    }

    fun save(planets: List<Planet>) {
        val array = JSONArray()
        planets.forEach { planet ->
            array.put(
                JSONObject()
                    .put(KEY_ID, planet.id)
                    .put(KEY_NAME, planet.name)
                    .put(KEY_DIAMETER, planet.diameterKm)
                    .put(KEY_DISTANCE, planet.distanceMillionKm)
                    .put(KEY_IS_PLANET, planet.isPlanet)
                    .put(KEY_ART, planet.art.name)
            )
        }
        preferences.edit { putString(KEY_PLANETS, array.toString()) }
    }

    private fun parse(raw: String): List<Planet> {
        val array = JSONArray(raw)
        val planets = mutableListOf<Planet>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val art = PlanetArt.fromName(item.optString(KEY_ART)) ?: continue
            val id = item.optString(KEY_ID)
            val name = item.optString(KEY_NAME)
            val distance = item.optDouble(KEY_DISTANCE)
            if (id.isEmpty() || name.isEmpty() || !distance.isFinite() || distance <= 0.0) continue

            planets += Planet(
                id = id,
                name = name,
                diameterKm = item.optInt(KEY_DIAMETER),
                distanceMillionKm = distance,
                isPlanet = item.optBoolean(KEY_IS_PLANET, true),
                art = art,
            )
        }
        return planets
    }

    private companion object {
        const val PREFERENCES_NAME = "planets"
        const val KEY_PLANETS = "planets"
        const val KEY_ID = "id"
        const val KEY_NAME = "name"
        const val KEY_DIAMETER = "diameter"
        const val KEY_DISTANCE = "distance"
        const val KEY_IS_PLANET = "is_planet"
        const val KEY_ART = "art"
    }
}
