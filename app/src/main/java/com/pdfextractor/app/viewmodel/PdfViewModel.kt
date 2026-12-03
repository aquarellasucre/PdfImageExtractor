package com.pdfextractor.app.viewmodel

import android.app.Application
import android.net.Uri
import android.os.Environment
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
                val savedPath = withContext(Dispatchers.IO) {
                    val source = File(selected.filePath)
                    require(source.exists()) { "El archivo de imagen no existe" }

                    val appContext = getApplication<Application>()
                    val baseDir = appContext.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                        ?: appContext.filesDir
                    val targetDir = File(baseDir, "exported_images").apply {
                        if (!exists()) mkdirs()
                    }
                    val dest = File(targetDir, source.name)

                    source.inputStream().use { input ->
                        dest.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    dest.absolutePath
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    exportedImagePath = savedPath,
                    exportMessage = "Imagen guardada en: $savedPath",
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
