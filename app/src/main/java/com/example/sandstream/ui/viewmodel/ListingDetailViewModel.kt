package com.example.sandstream.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.Listing
import com.example.sandstream.data.repository.SandStreamRepository
import kotlinx.coroutines.launch

class ListingDetailViewModel(private val listingId: String = "") : ViewModel() {
    private val repository = SandStreamRepository()

    var listing by mutableStateOf<Listing?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            isLoading = true
            listing = repository.getListingDetail(listingId)
            isLoading = false
        }
    }
}
