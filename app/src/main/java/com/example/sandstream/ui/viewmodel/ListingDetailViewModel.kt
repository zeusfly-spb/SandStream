package com.example.sandstream.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.Listing
import com.example.sandstream.data.repository.SandStreamRepository
import kotlinx.coroutines.launch

/**
 * Created by Navigation for the "detail/{listingId}" destination:
 * the route argument arrives through [SavedStateHandle], so the instance
 * survives configuration changes and is cleared together with its back stack entry.
 */
class ListingDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val listingId: String = savedStateHandle["listingId"] ?: ""
    private val repository = SandStreamRepository()

    var listing by mutableStateOf<Listing?>(null)
        private set
    var isLoading by mutableStateOf(true)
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