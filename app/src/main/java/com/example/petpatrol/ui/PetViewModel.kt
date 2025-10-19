package com.example.petpatrol.ui


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.petpatrol.data.PetDatabase
import com.example.petpatrol.data.PetEntry
import com.example.petpatrol.data.PetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID


/**
 * PetPatrol — PetViewModel
 * Purpose: Exposes pet sighting data to UI using a Repository backed by Room.
 * Notes:
 * - allPets is LiveData for auto-updating the list screen.
 * - delete() runs on IO dispatcher to avoid blocking the main thread.
 */
class PetViewModel(app: Application) : AndroidViewModel(app) {


    private val repo = PetRepository(PetDatabase.get(app))


    // Live view of all entries for the List UI
    val allPets = repo.entries().asLiveData()


    /** Delete a single entry (edit screen's Delete button). */
    fun delete(entry: PetEntry) {
        viewModelScope.launch(Dispatchers.IO) {
        }
        fun deleteById(id: UUID) {
            viewModelScope.launch(Dispatchers.IO) { repo.deleteById(id) }
        }
    }
}
