package com.example.petpatrol.ui


import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.petpatrol.R
import com.example.petpatrol.databinding.FragmentPetListBinding
import com.example.petpatrol.ui.help.HelpActivity


/**
 * PetPatrol — PetListFragment
 * Purpose: Shows the list of pet sightings (title, date, address) with actions
 * to create new entries and open Help. Uses LiveData to auto-refresh.
 */
class PetListFragment : Fragment(R.layout.fragment_pet_list) {


    private var _binding: FragmentPetListBinding? = null
    private val binding get() = _binding!!
    private val petVM: PetViewModel by viewModels()


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPetListBinding.bind(view)


// Adapter navigates to Item UI when a row is tapped
        val adapter = PetListAdapter { entry ->
            findNavController().navigate(
                R.id.petItemFragment,
                Bundle().apply { putString("entryId", entry.id.toString()) }
            )
        }


        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter


// Observe Room-backed data via ViewModel → auto-updates list + empty state
        petVM.allPets.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.emptyText.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }


// FAB adds a brand-new entry (Item UI in create mode)
        binding.fabNew.setOnClickListener {
            findNavController().navigate(R.id.petItemFragment)
        }


// Top app bar menu: New + Help (Help uses WebView per spec)
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_list, menu)
            }


            override fun onMenuItemSelected(item: MenuItem): Boolean {
                return when (item.itemId) {
                    R.id.action_new -> {
                        findNavController().navigate(R.id.petItemFragment)
                        true
                    }

                    R.id.action_help -> {
                        startActivity(Intent(requireContext(), HelpActivity::class.java))
                        true
                    }

                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
