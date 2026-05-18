package com.example.nammashasane.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammashasane.data.database.ShasaneDatabase
import com.example.nammashasane.data.entity.Shasane
import com.example.nammashasane.data.repository.ShasaneRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ShasaneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShasaneRepository
    val allShasanes: Flow<List<Shasane>>

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        val dao = ShasaneDatabase.getDatabase(application).shasaneDao()
        repository = ShasaneRepository(dao)
        allShasanes = repository.allShasanes
    }

    val filteredShasanes: StateFlow<List<Shasane>> = combine(allShasanes, _searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun addShasane(
        title: String,
        description: String,
        imagePath: String?,
        translation: String,
        history: String
    ) {
        viewModelScope.launch {
            val newShasane = Shasane(
                title = title,
                description = description,
                imagePath = imagePath,
                translation = translation,
                history = history
            )
            repository.insert(newShasane)
        }
    }

    // --- NEW: Update function for Editing Inscriptions ---
    fun updateShasane(
        id: Int,
        title: String,
        description: String,
        imagePath: String?,
        translation: String,
        history: String
    ) {
        viewModelScope.launch {
            val updatedShasane = Shasane(
                id = id, // CRITICAL: This ensures Room updates the existing record instead of creating a new one
                title = title,
                description = description,
                imagePath = imagePath,
                translation = translation,
                history = history
            )
            repository.update(updatedShasane)
        }
    }

    suspend fun getShasaneById(id: Int): Shasane? {
        return repository.getShasaneById(id)
    }

    fun deleteShasane(shasane: Shasane) {
        viewModelScope.launch {
            repository.delete(shasane)
        }
    }
}