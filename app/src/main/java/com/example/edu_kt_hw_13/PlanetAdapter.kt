package com.example.edu_kt_hw_13

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.edu_kt_hw_13.data.Planet
import com.example.edu_kt_hw_13.databinding.ItemPlanetBinding
import java.text.NumberFormat

class PlanetAdapter(
    private val listener: Listener,
) : ListAdapter<Planet, RecyclerView.ViewHolder>(PlanetDiffCallback) {

    interface Listener {
        fun onPlanetClick(planet: Planet)
    }

    private val integerFormat = NumberFormat.getIntegerInstance()
    private val displayDecimalFormat = NumberFormat.getNumberInstance().apply {
        maximumFractionDigits = 1
    }

    /**
     * id планет, у которых раскрыта инфа Подробнее
     */
    private val expandedPlanetIds = mutableSetOf<String>()

    override fun getItemViewType(position: Int): Int =
        if (getItem(position).isPlanet) TYPE_PLANET else TYPE_NOT_PLANET

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_PLANET, TYPE_NOT_PLANET ->
                PlanetViewHolder(ItemPlanetBinding.inflate(inflater, parent, false))
            else -> error("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        (holder as PlanetViewHolder).bind(getItem(position))
    }

    private inner class PlanetViewHolder(
        private val binding: ItemPlanetBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(planet: Planet) {
            val context = binding.root.context
            binding.planetName.text = planet.name
            binding.planetDiameter.text = context.getString(
                R.string.diameter_format,
                integerFormat.format(planet.diameterKm),
            )
            binding.planetDistance.text = context.getString(
                R.string.distance_format,
                displayDecimalFormat.format(planet.distanceMillionKm),
            )
            binding.planetType.text = context.getString(
                if (planet.isPlanet) R.string.planet_is_planet else R.string.planet_is_not_planet
            )
            val backgroundRes =
                if (planet.isPlanet) R.color.space_surface else R.color.space_non_planet_surface
            val textColorRes =
                if (planet.isPlanet) R.color.space_text_primary else R.color.space_non_planet_text
            val secondaryTextColorRes =
                if (planet.isPlanet) R.color.space_text_secondary else R.color.space_non_planet_text
            val accentTextColorRes =
                if (planet.isPlanet) R.color.space_secondary else R.color.space_non_planet_text

            binding.root.setCardBackgroundColor(ContextCompat.getColor(context, backgroundRes))
            binding.planetName.setTextColor(ContextCompat.getColor(context, textColorRes))
            binding.planetType.setTextColor(ContextCompat.getColor(context, textColorRes))
            binding.planetDiameter.setTextColor(ContextCompat.getColor(context, secondaryTextColorRes))
            binding.planetDistance.setTextColor(ContextCompat.getColor(context, secondaryTextColorRes))
            binding.planetImage.setImageResource(planet.art.imageRes)

            val accentColor = ContextCompat.getColor(context, accentTextColorRes)
            binding.detailsToggle.setTextColor(accentColor)
            ImageViewCompat.setImageTintList(
                binding.detailsChevron,
                ColorStateList.valueOf(accentColor),
            )
            renderDetails(expanded = expandedPlanetIds.contains(planet.id))

            val detailsClickListener = View.OnClickListener { toggleDetails(planet) }
            binding.planetName.setOnClickListener(detailsClickListener)
            binding.detailsToggleRow.setOnClickListener(detailsClickListener)
            binding.root.setOnClickListener { listener.onPlanetClick(planet) }
        }

        private fun toggleDetails(planet: Planet) {
            val expanded = !expandedPlanetIds.contains(planet.id)
            if (expanded) {
                expandedPlanetIds.add(planet.id)
            } else {
                expandedPlanetIds.remove(planet.id)
            }
            renderDetails(expanded)
        }

        private fun renderDetails(expanded: Boolean) {
            binding.detailsGroup.isVisible = expanded
            binding.detailsToggle.setText(
                if (expanded) R.string.details_collapse else R.string.details_expand
            )
            binding.detailsChevron.rotation = if (expanded) 180f else 0f
        }
    }

    private companion object {
        const val TYPE_PLANET = 0
        const val TYPE_NOT_PLANET = 1
    }
}

private object PlanetDiffCallback : DiffUtil.ItemCallback<Planet>() {
    override fun areItemsTheSame(oldItem: Planet, newItem: Planet): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Planet, newItem: Planet): Boolean =
        oldItem == newItem
}
