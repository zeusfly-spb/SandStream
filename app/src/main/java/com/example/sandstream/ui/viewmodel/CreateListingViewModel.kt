package com.example.sandstream.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.City
import com.example.sandstream.data.model.MaterialType
import com.example.sandstream.data.repository.AuthRepository
import com.example.sandstream.data.repository.SandStreamRepository
import com.example.sandstream.data.repository.TokenStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class CreateListingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SandStreamRepository()
    private val tokenStorage = TokenStorage(application)
    private val authRepository = AuthRepository(tokenStorage)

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

    fun submitListing(photos: List<Uri>, onResult: (Boolean, String?) -> Unit) {
        if (isSubmitting) return

        viewModelScope.launch {
            isSubmitting = true
            val temporaryFiles = mutableListOf<File>()
            try {
                val token = tokenStorage.getToken()
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Необходимо войти в аккаунт.")

                val photoParts = withContext(Dispatchers.IO) {
                    preparePhotoParts(photos, temporaryFiles)
                }

                val data = mutableMapOf(
                    "title" to title.trim(),
                    "description" to description.trim(),
                    "price" to (price.toDoubleOrNull() ?: 0.0).toString(),
                    "price_unit" to priceUnit,
                    "quantity" to (quantity.toDoubleOrNull() ?: 0.0).toString(),
                    "quantity_unit" to quantityUnit,
                    "contact_name" to contactName.trim(),
                    "contact_phone" to contactPhone.trim(),
                    "address" to address.trim()
                )
                selectedMaterialType?.let { data["material_type_id"] = it.id.toString() }
                selectedCity?.let { data["city_id"] = it.id.toString() }

                repository.createListing(data, token, photoParts)
                submitSuccess = true
                onResult(true, null)
            } catch (error: Exception) {
                submitSuccess = false
                onResult(false, authRepository.getErrorMessage(error))
            } finally {
                withContext(Dispatchers.IO) {
                    temporaryFiles.forEach { it.delete() }
                }
                isSubmitting = false
            }
        }
    }

    private fun preparePhotoParts(
        uris: List<Uri>,
        temporaryFiles: MutableList<File>
    ): List<MultipartBody.Part> {
        val resolver = getApplication<Application>().contentResolver

        return uris.mapIndexed { index, uri ->
            val mimeType = resolver.getType(uri)?.lowercase()
                ?: throw IllegalArgumentException("Не удалось определить формат фотографии.")

            val extension = when (mimeType) {
                "image/jpeg", "image/jpg" -> {
                    "jpg"
                }
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> throw IllegalArgumentException(
                    "Поддерживаются только JPEG, PNG и WebP."
                )
            }
            val normalizedMimeType = if (mimeType == "image/jpg") "image/jpeg" else mimeType
            val file = File.createTempFile("listing-photo-${index}-", ".${extension}", getApplication<Application>().cacheDir)
            temporaryFiles += file

            resolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IllegalArgumentException("Не удалось прочитать выбранную фотографию.")

            if (file.length() > MAX_PHOTO_SIZE) {
                throw IllegalArgumentException("Размер одной фотографии не должен превышать 10 МБ.")
            }

            val requestBody = file.asRequestBody(normalizedMimeType.toMediaType())
            MultipartBody.Part.createFormData("photos", file.name, requestBody)
        }
    }

    private companion object {
        const val MAX_PHOTO_SIZE = 10L * 1024L * 1024L
    }
}
