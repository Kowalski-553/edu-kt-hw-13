package com.example.edu_kt_hw_13

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.example.edu_kt_hw_13.data.Planet
import com.example.edu_kt_hw_13.data.PlanetArt
import com.example.edu_kt_hw_13.data.PlanetDraft
import com.example.edu_kt_hw_13.data.PlanetRepository
import com.example.edu_kt_hw_13.databinding.FragmentPlanetEditBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.UUID

/**
 *отдельное окно добавления планеты
 */
class PlanetEditFragment : Fragment(R.layout.fragment_planet_edit) {

    private var _binding: FragmentPlanetEditBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: PlanetRepository

    private val artOptions = PlanetArt.selectable
    private val inputIntegerFormat = NumberFormat.getIntegerInstance().apply {
        isGroupingUsed = false
    }
    private val inputDecimalFormat = NumberFormat.getNumberInstance().apply {
        maximumFractionDigits = 3
        isGroupingUsed = false
    }

    private var currentPlanet: Planet? = null
    private var selectedArt: PlanetArt? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlanetEditBinding.bind(view)
        repository = PlanetRepository(requireContext())

        val planetId = arguments?.getString(ARG_PLANET_ID)
        currentPlanet = planetId?.let { id ->
            repository.load().firstOrNull { planet -> planet.id == id }
        }
        if (planetId != null && currentPlanet == null) {
            parentFragmentManager.popBackStack()
            return
        }

        setupForm()
        bind(currentPlanet)
    }

    override fun onDestroyView() {
        binding.artMenu.setAdapter(null)
        _binding = null
        super.onDestroyView()
    }

    private fun setupForm() {
        val context = requireContext()
        binding.artMenu.setAdapter(
            ArrayAdapter(
                context,
                R.layout.item_dropdown,
                artOptions.map { art -> art.title(context) },
            )
        )
        binding.artMenu.setOnItemClickListener { _, _, position, _ ->
            selectedArt = artOptions[position]
            binding.artLayout.error = null
            renderPreview()
        }
        binding.nameInput.doAfterTextChanged { binding.nameLayout.error = null }
        binding.diameterInput.doAfterTextChanged { binding.diameterLayout.error = null }
        binding.distanceInput.doAfterTextChanged { binding.distanceLayout.error = null }

        binding.cancelButton.setOnClickListener { closeEditor() }
        binding.saveButton.setOnClickListener { save() }
        binding.deleteButton.setOnClickListener { currentPlanet?.let(::confirmDelete) }
    }

    private fun bind(planet: Planet?) {
        selectedArt = planet?.art
        binding.editTitle.setText(
            if (planet == null) R.string.new_planet_title else R.string.edit_planet_title
        )
        binding.nameInput.setText(planet?.name.orEmpty())
        binding.diameterInput.setText(
            planet?.diameterKm?.let { inputIntegerFormat.format(it) }.orEmpty()
        )
        binding.distanceInput.setText(
            planet?.distanceMillionKm?.let { inputDecimalFormat.format(it) }.orEmpty()
        )
        binding.isPlanetCheck.isChecked = planet?.isPlanet ?: true
        binding.deleteButton.isVisible = planet != null
        binding.nameLayout.error = null
        binding.diameterLayout.error = null
        binding.distanceLayout.error = null
        binding.artLayout.error = null
        binding.artMenu.setText(selectedArt?.title(requireContext()).orEmpty(), false)
        renderPreview()
    }

    private fun renderPreview() {
        binding.editImage.setImageResource(
            selectedArt?.imageRes ?: R.drawable.ic_planet_placeholder
        )
    }

    private fun save() {
        val name = binding.nameInput.text?.toString()?.trim().orEmpty()
        val diameter = binding.diameterInput.text?.toString()?.trim()?.toIntOrNull()
        val distance = binding.distanceInput.text
            ?.toString()
            ?.trim()
            ?.replace(',', '.')
            ?.toDoubleOrNull()

        var isValid = true
        if (name.isEmpty()) {
            binding.nameLayout.error = getString(R.string.error_name_empty)
            isValid = false
        }
        if (diameter == null || diameter <= 0) {
            binding.diameterLayout.error = getString(R.string.error_diameter_invalid)
            isValid = false
        }
        if (distance == null || !distance.isFinite() || distance <= 0.0) {
            binding.distanceLayout.error = getString(R.string.error_distance_invalid)
            isValid = false
        }
        val art = selectedArt
        if (art == null) {
            binding.artLayout.error = getString(R.string.error_image_empty)
            isValid = false
        }
        if (!isValid || diameter == null || distance == null || art == null) return

        val draft = PlanetDraft(
            name = name,
            diameterKm = diameter,
            distanceMillionKm = distance,
            isPlanet = binding.isPlanetCheck.isChecked,
            art = art,
        )
        val savedPlanet = Planet(
            id = currentPlanet?.id ?: UUID.randomUUID().toString(),
            name = draft.name,
            diameterKm = draft.diameterKm,
            distanceMillionKm = draft.distanceMillionKm,
            isPlanet = draft.isPlanet,
            art = draft.art,
        )
        val planets = repository.load().toMutableList()
        val index = planets.indexOfFirst { it.id == savedPlanet.id }
        if (index >= 0) {
            planets[index] = savedPlanet
        } else {
            planets += savedPlanet
        }
        repository.save(planets)
        Toast.makeText(requireContext(), R.string.message_saved, Toast.LENGTH_SHORT).show()
        closeEditor()
    }

    private fun confirmDelete(planet: Planet) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_planet_title)
            .setMessage(getString(R.string.delete_planet_message, planet.name))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> deletePlanet(planet) }
            .show()
    }

    private fun deletePlanet(planet: Planet) {
        repository.save(repository.load().filterNot { it.id == planet.id })
        Toast.makeText(requireContext(), R.string.message_deleted, Toast.LENGTH_SHORT).show()
        closeEditor()
    }

    private fun closeEditor() {
        hideKeyboard()
        parentFragmentManager.popBackStack()
    }

    private fun hideKeyboard() {
        val manager = requireContext()
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    companion object {
        private const val ARG_PLANET_ID = "planet_id"

        fun newInstance(planetId: String? = null): PlanetEditFragment =
            PlanetEditFragment().apply {
                arguments = Bundle().apply {
                    if (planetId != null) putString(ARG_PLANET_ID, planetId)
                }
            }
    }
}
