package com.example.edu_kt_hw_13

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.edu_kt_hw_13.data.Planet
import com.example.edu_kt_hw_13.data.PlanetRepository
import com.example.edu_kt_hw_13.databinding.FragmentPlanetListBinding

class PlanetListFragment : Fragment(R.layout.fragment_planet_list) {

    private var _binding: FragmentPlanetListBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: PlanetRepository
    private lateinit var planetAdapter: PlanetAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlanetListBinding.bind(view)
        repository = PlanetRepository(requireContext())

        planetAdapter = PlanetAdapter(object : PlanetAdapter.Listener {
            override fun onPlanetClick(planet: Planet) = openEditor(planet.id)
        })

        with(binding.planetsRecyclerView) {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = planetAdapter
            itemAnimator = null
        }
        binding.addPlanetFab.setOnClickListener { openEditor(null) }

        render()
    }

    override fun onDestroyView() {
        binding.planetsRecyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun render() {
        val planets = repository.load().sortedBy { it.distanceMillionKm }
        binding.planetsRecyclerView.isVisible = planets.isNotEmpty()
        binding.emptyState.root.isVisible = planets.isEmpty()
        planetAdapter.submitList(planets)
    }

    private fun openEditor(planetId: String?) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, PlanetEditFragment.newInstance(planetId))
            .addToBackStack(BACK_STACK_EDITOR)
            .commit()
    }

    private companion object {
        const val BACK_STACK_EDITOR = "planet_editor"
    }
}
