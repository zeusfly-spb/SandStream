package com.example.sandstream.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.City
import com.example.sandstream.data.model.ListingPhoto
import com.example.sandstream.data.model.MaterialType
import com.example.sandstream.data.repository.AuthRepository
import com.example.sandstream.data.repository.SandStreamRepository
import com.example.sandstream.data.repository.TokenStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.Locale

/**
 * Backs one form in two modes:
 *  - "create": no route argument, publishes a new listing (POST, multipart with photos);
 *  - "edit/{listingId}": the id arrives through [SavedStateHandle], the form is prefilled
 *    from the server and saved with PATCH plus dedicated photo upload/delete requests.
 */
class CreateListingViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle = SavedStateHandle()
) : AndroidViewModel(application) {
    private val repository = SandStreamRepository()
    private val tokenStorage = TokenStorage(application)
    private val authRepository = AuthRepository(tokenStorage)

    private val editingListingId: String? = savedStateHandle["listingId"]
    val isEditing: Boolean get() = editingListingId != null

    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var price by mutableStateOf("")
    var priceUnit by mutableStateOf(if (editingListingId == null) "за м³" else "")
    var quantity by mutableStateOf("")
    var quantityUnit by mutableStateOf(if (editingListingId == null) "м³" else "")
    var contactName by mutableStateOf("")
    var contactPhone by mutableStateOf("")
    var address by mutableStateOf("")
    var latitude by mutableStateOf<Double?>(null)
        private set
    var longitude by mutableStateOf<Double?>(null)
        private set

    fun setListingLocation(latitude: Double, longitude: Double) {
        this.latitude = latitude
        this.longitude = longitude
    }

    fun clearListingLocation() {
        latitude = null
        longitude = null
    }

    var materialTypes by mutableStateOf<List<MaterialType>>(emptyList())
        private set
    var cities by mutableStateOf<List<City>>(emptyList())
        private set

    // No silent defaults: the user has to choose a material and a city explicitly.
    var selectedMaterialType by mutableStateOf<MaterialType?>(null)
    var selectedCity by mutableStateOf<City?>(null)

    /** Photos already attached to the listing being edited. */
    var existingPhotos by mutableStateOf<List<ListingPhoto>>(emptyList())
        private set
    val visibleExistingPhotos: List<ListingPhoto>
        get() = existingPhotos.filterNot { photo -> removedPhotoIds.contains(photo.id) }
    val removedPhotoIds = mutableStateListOf<String>()

    fun removeExistingPhoto(photo: ListingPhoto) {
        if (!removedPhotoIds.contains(photo.id)) removedPhotoIds.add(photo.id)
    }
    var isLoadingListing by mutableStateOf(editingListingId != null)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set

    var isSubmitting by mutableStateOf(false)
        private set
    var submitSuccess by mutableStateOf(false)

    // The server only returns quantity when it is purely numeric (it is a free-text field there),
    // so a value like "20 tons" arrives as null. Remember what we loaded and send quantity
    // on PATCH only if the user actually changed it, otherwise we would wipe the original text.
    private var initialQuantity = ""

    init {
        loadDropdowns()
        editingListingId?.let(::loadListing)
    }

    fun loadDropdowns() {
        viewModelScope.launch {
            materialTypes = repository.getMaterialTypes()
            cities = repository.getCities()
        }
    }

    private fun loadListing(id: String) {
        viewModelScope.launch {
            isLoadingListing = true
            loadError = null
            val listing = repository.getListingDetail(id)
            if (listing == null) {
                loadError = "Не удалось загрузить объявление. Проверьте подключение."
            } else {
                title = listing.title
                description = listing.description.orEmpty()
                price = listing.price?.let(::plainNumber).orEmpty()
                priceUnit = listing.price_unit.orEmpty()
                quantity = listing.quantity?.let(::plainNumber).orEmpty()
                initialQuantity = quantity
                quantityUnit = listing.quantity_unit.orEmpty()
                contactName = listing.contact_name.orEmpty()
                contactPhone = listing.contact_phone.orEmpty()
                address = listing.address.orEmpty()
                latitude = listing.latitude
                longitude = listing.longitude
                selectedMaterialType = listing.material_type
                selectedCity = listing.city
                existingPhotos = listing.photos.orEmpty().sortedBy { it.position }
                removedPhotoIds.clear()
            }
            isLoadingListing = false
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

                if (editingListingId != null) {
                    val remainingCount = existingPhotos.size - removedPhotoIds.size + photos.size
                    if (remainingCount > MAX_LISTING_PHOTOS) {
                        throw IllegalArgumentException("В объявлении может быть не более 5 фотографий.")
                    }
                    val photoParts = withContext(Dispatchers.IO) {
                        preparePhotoParts(photos, temporaryFiles)
                    }
                    repository.updateListing(token, editingListingId, buildUpdateBody())
                    removedPhotoIds.toList().forEach { photoId ->
                        repository.deleteListingPhoto(token, editingListingId, photoId)
                        existingPhotos = existingPhotos.filterNot { it.id == photoId }
                        removedPhotoIds.remove(photoId)
                    }
                    if (photoParts.isNotEmpty()) {
                        val updatedListing = repository.addListingPhotos(token, editingListingId, photoParts)
                        existingPhotos = updatedListing.photos.orEmpty().sortedBy { it.position }
                    }
                } else {
                    val photoParts = withContext(Dispatchers.IO) {
                        preparePhotoParts(photos, temporaryFiles)
                    }
                    repository.createListing(buildCreateData(), token, photoParts)
                }
                submitSuccess = true
                onResult(true, null)
            } catch (cancelled: CancellationException) {
                throw cancelled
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

    private fun buildCreateData(): Map<String, String> {
        val data = mutableMapOf(
            "title" to title.trim(),
            "description" to description.trim(),
            "price_unit" to priceUnit,
            "quantity_unit" to quantityUnit,
            "contact_name" to contactName.trim(),
            "contact_phone" to contactPhone.trim(),
            "address" to address.trim()
        )
        // Empty field = "not specified", not 0.
        parseDecimal(price, "Цена")?.let { data["price"] = it }
        parseDecimal(quantity, "Количество")?.let { data["quantity"] = it }
        selectedMaterialType?.let { data["material_type_id"] = it.id.toString() }
        selectedCity?.let { data["city_id"] = it.id.toString() }
        latitude?.let { lat -> longitude?.let { lon ->
            data["latitude"] = formatCoordinate(lat)
            data["longitude"] = formatCoordinate(lon)
        } }
        return data
    }

    private fun buildUpdateBody(): Map<String, Any?> {
        val body = mutableMapOf<String, Any?>(
            "title" to title.trim(),
            "description" to description.trim(),
            "price_unit" to priceUnit,
            "quantity_unit" to quantityUnit,
            "contact_name" to contactName.trim(),
            "contact_phone" to contactPhone.trim(),
            "address" to address.trim(),
            // Explicit null clears coordinates when the user removes the selected location.
            "latitude" to latitude?.let(::formatCoordinate),
            "longitude" to longitude?.let(::formatCoordinate),
            // Explicit null clears the price on the server (RetrofitClient serializes nulls).
            "price" to parseDecimal(price, "Цена"),
            "material_type_id" to selectedMaterialType?.id,
            "city_id" to selectedCity?.id
        )
        if (quantity != initialQuantity) {
            body["quantity"] = parseDecimal(quantity, "Количество").orEmpty()
        }
        return body
    }

    /** Empty string -> null. Comma and dot are equivalent. Invalid input -> readable error. */
    private fun parseDecimal(raw: String, fieldName: String): String? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        val value = normalized.toDoubleOrNull()
            ?: throw IllegalArgumentException("$fieldName: введите число, например 1500 или 2,5.")
        if (value < 0) throw IllegalArgumentException("$fieldName не может быть отрицательной.")
        return normalized
    }

    private fun plainNumber(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

    /** Django DecimalField accepts at most six fractional digits for coordinates. */
    private fun formatCoordinate(value: Double): String =
        String.format(Locale.US, "%.6f", value)

    private fun preparePhotoParts(
        uris: List<Uri>,
        temporaryFiles: MutableList<File>
    ): List<MultipartBody.Part> {
        val resolver = getApplication<Application>().contentResolver

        return uris.mapIndexed { index, uri ->
            val mimeType = resolver.getType(uri)?.lowercase()
                ?: throw IllegalArgumentException("Не удалось определить формат фотографии.")

            val extension = when (mimeType) {
                "image/jpeg", "image/jpg" -> "jpg"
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
        const val MAX_LISTING_PHOTOS = 5
        const val MAX_PHOTO_SIZE = 10L * 1024L * 1024L
    }
}
