package com.example.edu_kt_hw_13.data

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.edu_kt_hw_13.R

/**
 * картинки планет из набора.
 * солнцев выбор не добавляем, оно фиксровано.
 */
enum class PlanetArt(
    @param:StringRes val titleRes: Int,
    @param:DrawableRes val imageRes: Int,
) {
    SUN(R.string.planet_sun, R.drawable.planet_sun),
    MERCURY(R.string.planet_mercury, R.drawable.planet_mercury),
    VENUS(R.string.planet_venus, R.drawable.planet_venus),
    EARTH(R.string.planet_earth, R.drawable.planet_earth),
    MARS(R.string.planet_mars, R.drawable.planet_mars),
    JUPITER(R.string.planet_jupiter, R.drawable.planet_jupiter),
    SATURN(R.string.planet_saturn, R.drawable.planet_saturn),
    URANUS(R.string.planet_uranus, R.drawable.planet_uranus),
    NEPTUNE(R.string.planet_neptune, R.drawable.planet_neptune),
    PLUTO(R.string.planet_pluto, R.drawable.planet_pluto),
    ;

    fun title(context: Context): String = context.getString(titleRes)

    companion object {
        val selectable: List<PlanetArt> = entries.filterNot { it == SUN }

        fun fromName(name: String?): PlanetArt? = entries.firstOrNull { it.name == name }
    }
}
