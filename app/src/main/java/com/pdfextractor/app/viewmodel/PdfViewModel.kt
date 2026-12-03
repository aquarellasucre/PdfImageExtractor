package com.pdfextractor.app.viewmodel

import android.app.Application
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pdfextractor.app.model.PdfUiState
import com.pdfextractor.app.model.SearchResult
import com.pdfextractor.app.repository.PdfDocumentManager
import com.pdfextractor.app.repository.PdfImageExtractor
import com.pdfextractor.app.repository.PdfRepository
import com.pdfextractor.app.repository.PdfTextSearcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PdfViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PdfRepository(application)
    private val searcher = PdfTextSearcher()
    private val imageExtractor by lazy { PdfImageExtractor(getApplication()) }

    private val _uiState = MutableStateFlow(PdfUiState())
    val uiState: StateFlow<PdfUiState> = _uiState.asStateFlow()

    private var pdfManager: PdfDocumentManager? = null

    private fun loadDocument(path: String) {
        try {
            pdfManager?.close()
            val manager = PdfDocumentManager(File(path))
            pdfManager = manager
            val pages = manager.pageCount()
            val firstPage = if (pages > 0) manager.renderPage(0) else null
            _uiState.value = _uiState.value.copy(
                totalPages = pages,
                currentPage = 0,
                pageBitmap = firstPage,
                error = null
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(error = e.message ?: "No se pudo abrir el PDF")
        }
    }

    fun openPdf(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                exportedImagePath = null,
                exportMessage = null
            )
            repository.copyPdfToCache(uri)
                .onSuccess { file ->
                    _uiState.value = _uiState.value.copy(
                        selectedPdfUri = uri,
                        localPdfPath = file.absolutePath,
                        isLoading = false,
                        searchQuery = "",
                        searchResults = emptyList(),
                        images = emptyList(),
                        selectedImageId = null,
                        selectedImage = null,
                        exportedImagePath = null,
                        exportMessage = null,
                        selectedSearchResult = null
                    )
                    loadDocument(file.absolutePath)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "No se pudo copiar el PDF"
                    )
                }
        }
    }

    fun goToPage(index: Int) {
        val manager = pdfManager ?: return
        if (index !in 0 until manager.pageCount()) return
        try {
            _uiState.value = _uiState.value.copy(
                currentPage = index,
                pageBitmap = manager.renderPage(index)
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(error = e.message)
        }
    }

    fun searchText(query: String) {
        val path = _uiState.value.localPdfPath ?: return
        viewModelScope.launch {
            try {
                val results = if (query.isBlank()) emptyList() else searcher.search(File(path), query)
                _uiState.value = _uiState.value.copy(searchQuery = query, searchResults = results)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun openSearchResult(result: SearchResult) {
        _uiState.value = _uiState.value.copy(selectedSearchResult = result)
        goToPage(result.pageIndex)
    }

    fun extractImages() {
        val path = _uiState.value.localPdfPath ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                exportedImagePath = null,
                exportMessage = null
            )
            try {
                val images = imageExtractor.extractImages(File(path))
                _uiState.value = _uiState.value.copy(
                    images = images,
                    selectedImageId = null,
                    selectedImage = null,
                    exportedImagePath = null,
                    exportMessage = null,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Error al extraer imágenes"
                )
            }
        }
    }

    fun selectImage(
        imageId: Int
    ) {
        val image =
            _uiState.value.images
                .find {
                    it.id == imageId
                }

        _uiState.value =
            _uiState.value.copy(
                selectedImageId = imageId,
                selectedImage = image,
                exportedImagePath = null,
                exportMessage = null
            )
    }

    private fun detectImageFormat(file: File): Pair<String, String> {
        val header = ByteArray(12)
        val read = file.inputStream().use { it.read(header) }
        if (read >= 3 && header[0] == 0xFF.toByte() && header[1] == 0xD8.toByte() && header[2] == 0xFF.toByte()) {
            return "jpg" to "image/jpeg"
        }
        if (read >= 8 &&
            header[0] == 0x89.toByte() && header[1] == 0x50.toByte() &&
            header[2] == 0x4E.toByte() && header[3] == 0x47.toByte()
        ) {
            return "png" to "image/png"
        }
        if (read >= 12 &&
            header[0] == 'R'.code.toByte() && header[1] == 'I'.code.toByte() &&
            header[2] == 'F'.code.toByte() && header[3] == 'F'.code.toByte() &&
            header[8] == 'W'.code.toByte() && header[9] == 'E'.code.toByte() &&
            header[10] == 'B'.code.toByte() && header[11] == 'P'.code.toByte()
        ) {
            return "webp" to "image/webp"
        }
        return when (file.extension.lowercase()) {
            "jpg", "jpeg" -> "jpg" to "image/jpeg"
            "webp" -> "webp" to "image/webp"
            else -> "png" to "image/png"
        }
    }

    fun exportSelectedImage() {
        val state = _uiState.value
        val selected = state.selectedImage
            ?: state.selectedImageId?.let { id -> state.images.find { it.id == id } }
            ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                exportMessage = null
            )
            try {
                val savedLocation = withContext(Dispatchers.IO) {
                    val source = File(selected.filePath)
                    require(source.exists()) { "El archivo de imagen no existe" }

                    val (ext, mimeType) = detectImageFormat(source)
                    val baseName = source.nameWithoutExtension.ifBlank { "imagen_${selected.id}" }
                    val fileName = "$baseName.$ext"

                    val resolver = getApplication<Application>().contentResolver
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            put(
                                MediaStore.Images.Media.RELATIVE_PATH,
                                "${Environment.DIRECTORY_PICTURES}/PDFExtractor"
                            )
                            put(MediaStore.Images.Media.IS_PENDING, 1)
                        }
                    }

                    val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    val itemUri = resolver.insert(collection, values)
                        ?: error("No se pudo registrar la imagen en Galería")

                    try {
                        resolver.openOutputStream(itemUri)?.use { output ->
                            source.inputStream().use { input ->
                                input.copyTo(output)
                            }
                        } ?: error("No se pudo abrir el archivo de destino")

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            values.clear()
                            values.put(MediaStore.Images.Media.IS_PENDING, 0)
                            resolver.update(itemUri, values, null, null)
                        }
                    } catch (e: Exception) {
                        resolver.delete(itemUri, null, null)
                        throw e
                    }

                    "${Environment.DIRECTORY_PICTURES}/PDFExtractor/$fileName"
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    exportedImagePath = savedLocation,
                    exportMessage = "Guardado en Galería: $savedLocation",
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "No se pudo exportar la imagen"
                )
            }
        }
    }

    fun selectSearchResult(result: SearchResult) {
        // Search results currently identify the matching page. Positional image matching
        // will be enabled once image occurrences are collected with page coordinates.
        _uiState.value = _uiState.value.copy(selectedSearchResult = result)
        goToPage(result.pageIndex)
    }

    override fun onCleared() {
        pdfManager?.close()
        pdfManager = null
        super.onCleared()
    }
}
