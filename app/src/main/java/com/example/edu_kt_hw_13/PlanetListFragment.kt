package com.example.edu_kt_hw_13

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.edu_kt_hw_13.data.Planet
import com.example.edu_kt_hw_13.data.PlanetRepository
import com.example.edu_kt_hw_13.databinding.FragmentPlanetListBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PlanetListFragment : Fragment(R.layout.fragment_planet_list) {

    private var _binding: FragmentPlanetListBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: PlanetRepository
    private lateinit var planetAdapter: PlanetAdapter

    /** диалог удаления по свайпу */
    private var swipeDeleteDialog: AlertDialog? = null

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
        ItemTouchHelper(SwipeToDeleteCallback()).attachToRecyclerView(binding.planetsRecyclerView)
        binding.addPlanetFab.setOnClickListener { openEditor(null) }

        render()
    }

    override fun onDestroyView() {
        swipeDeleteDialog?.dismiss()
        swipeDeleteDialog = null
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

    /**
     * после свайпа карточка улетает, но если отменяем удаление в диалоге,
     * мы её возвращаем, перечитывая инфу из из репозитория
     */
    private fun confirmSwipeDelete(planet: Planet) {
        swipeDeleteDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_planet_title)
            .setMessage(getString(R.string.delete_planet_message, planet.name))
            .setNegativeButton(R.string.action_cancel) { _, _ -> restoreSwipedItem() }
            .setPositiveButton(R.string.action_delete) { _, _ -> deletePlanet(planet) }
            .setOnCancelListener { restoreSwipedItem() }
            .setOnDismissListener { swipeDeleteDialog = null }
            .show()
    }

    private fun restoreSwipedItem() {
        if (_binding != null) render()
    }

    private fun deletePlanet(planet: Planet) {
        repository.save(repository.load().filterNot { it.id == planet.id })
        Toast.makeText(requireContext(), R.string.message_deleted, Toast.LENGTH_SHORT).show()
        render()
    }

    private inner class SwipeToDeleteCallback :
        ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

        override fun onMove(
            recyclerView: RecyclerView,
            viewHolder: RecyclerView.ViewHolder,
            target: RecyclerView.ViewHolder,
        ): Boolean = false

        override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            val position = viewHolder.bindingAdapterPosition
            val planet = planetAdapter.currentList.getOrNull(position) ?: return
            planetAdapter.submitList(planetAdapter.currentList.filterNot { it.id == planet.id })
            confirmSwipeDelete(planet)
        }
    }

    private companion object {
        const val BACK_STACK_EDITOR = "planet_editor"
    }
}
