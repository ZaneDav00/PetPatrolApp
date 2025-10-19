package com.example.petpatrol.ui.item


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.petpatrol.data.PetDatabase
import com.example.petpatrol.data.PetEntry
import com.example.petpatrol.data.PetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID



/**
 * PetPatrol — PetItemViewModel
 * Purpose: Holds a single PetEntry for create/edit screen. Persists via Repository.
 */
class PetItemViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = PetRepository(PetDatabase.get(app))


    // Default instance means "New" mode; becomes DB value when load() is called.
    private val _entry = MutableLiveData(PetEntry())
    val entry: LiveData<PetEntry> get() = _entry

    private fun PetEntry.isMeaningful(): Boolean {
        return title.isNotBlank() ||
                address.isNotBlank() ||
                breed.isNotBlank() ||
                markings.isNotBlank() ||
                photoUri != null ||
                (latitude != null && longitude != null)
    }


    /** Load an existing entry by ID (edit mode). */
    fun load(id: UUID) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.get(id)?.let { _entry.postValue(it) }
        }
    }


    /** In-memory update for small UI changes before save(). */
    fun update(block: (PetEntry) -> PetEntry) {
        _entry.value = _entry.value?.let(block)
    }


    /** Upsert into Room. */
    fun save() {
        viewModelScope.launch(Dispatchers.IO) {
            _entry.value?.let { if (it.isMeaningful()) repo.save(it) }
        }
    }

    fun shouldSaveCurrent(): Boolean = _entry.value?.isMeaningful() == true

    fun deleteById(id: UUID) {
        viewModelScope.launch(Dispatchers.IO) { repo.deleteById(id) }
    }



}
