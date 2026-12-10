package com.example.sandstream.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.City
import com.example.sandstream.data.model.Listing
import com.example.sandstream.data.model.MaterialType
import com.example.sandstream.data.repository.SandStreamRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel : ViewModel() {
    private val repository = SandStreamRepository()

    var listings by mutableStateOf<List<Listing>>(emptyList())
        private set
    var materialTypes by mutableStateOf<List<MaterialType>>(emptyList())
        private set
    var cities by mutableStateOf<List<City>>(emptyList())
        private set

    var searchQuery by mutableStateOf("")
    var selectedMaterialType by mutableStateOf<MaterialType?>(null)
    var selectedCity by mutableStateOf<City?>(null)

    var isLoading by mutableStateOf(false)
        private set

    private var listingsJob: Job? = null

    init {
        loadFiltersAndListings()
    }

    fun loadFiltersAndListings() {
        // Справочники и объявления грузятся параллельно и не блокируют друг друга.
        viewModelScope.launch {
            materialTypes = repository.getMaterialTypes()
            cities = repository.getCities()
        }
        fetchListings()
    }

    fun fetchListings() {
        // Новый запрос отменяет предыдущий: устаревший ответ не затрёт свежий.
        listingsJob?.cancel()
        listingsJob = viewModelScope.launch {
            isLoading = true
            // При отмене выполнение прервётся на suspend-вызове, и isLoading
            // останется за новым запросом.
            val result = repository.getListings(
                materialTypeId = selectedMaterialType?.id,
                cityId = selectedCity?.id,
                search = searchQuery.takeIf { it.isNotBlank() }
            )
            listings = result
            isLoading = false
        }
    }
}
