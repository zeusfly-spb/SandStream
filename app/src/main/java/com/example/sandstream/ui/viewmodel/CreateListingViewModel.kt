package com.example.sandstream.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.City
import com.example.sandstream.data.model.MaterialType
import com.example.sandstream.data.repository.SandStreamRepository
import kotlinx.coroutines.launch

class CreateListingViewModel : ViewModel() {
    private val repository = SandStreamRepository()

    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var price by mutableStateOf("")
    var priceUnit by mutableStateOf("за м³")
    var quantity by mutableStateOf("")
    var quantityUnit by mutableStateOf("м³")
    var contactName by mutableStateOf("")
    var contactPhone by mutableStateOf("")
    var address by mutableStateOf("")

    var materialTypes by mutableStateOf<List<MaterialType>>(emptyList())
        private set
    var cities by mutableStateOf<List<City>>(emptyList())
        private set

    var selectedMaterialType by mutableStateOf<MaterialType?>(null)
    var selectedCity by mutableStateOf<City?>(null)

    var isSubmitting by mutableStateOf(false)
        private set
    var submitSuccess by mutableStateOf(false)

    init {
        loadDropdowns()
    }

    fun loadDropdowns() {
        viewModelScope.launch {
            materialTypes = repository.getMaterialTypes()
            cities = repository.getCities()
            if (materialTypes.isNotEmpty() && selectedMaterialType == null) {
                selectedMaterialType = materialTypes.first()
            }
            if (cities.isNotEmpty() && selectedCity == null) {
                selectedCity = cities.first()
            }
        }
    }

    fun submitListing(telegramId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            val data = mutableMapOf<String, Any>(
                "title" to title,
                "description" to description,
                "price" to (price.toDoubleOrNull() ?: 0.0),
                "price_unit" to priceUnit,
                "quantity" to (quantity.toDoubleOrNull() ?: 0.0),
                "quantity_unit" to quantityUnit,
                "contact_name" to contactName,
                "contact_phone" to contactPhone,
                "address" to address,
                "status" to "active"
            )
            selectedMaterialType?.let { data["material_type_id"] = it.id }
            selectedCity?.let { data["city_id"] = it.id }
            data["seller_telegram_id"] = telegramId

            val result = repository.createListing(data)
            isSubmitting = false
            submitSuccess = result != null
            onResult(submitSuccess)
        }
    }
}
