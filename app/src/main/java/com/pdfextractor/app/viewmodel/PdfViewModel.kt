package com.pdfextractor.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pdfextractor.app.model.PdfUiState
import com.pdfextractor.app.repository.PdfRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.pdfextractor.app.repository.PdfDocumentManager
import java.io.File
import com.pdfextractor.app.model.SearchResult
import com.pdfextractor.app.repository.PdfTextSearcher
import com.pdfextractor.app.model.ImageRecord
import com.pdfextractor.app.repository.PdfImageExtractor

class PdfViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        PdfRepository(application)

    private val _uiState =
        MutableStateFlow(
            PdfUiState()
        )
    private var pdfManager:
        PdfDocumentManager? = null

    private val searcher =
    PdfTextSearcher()

    private val imageExtractor by lazy {

    PdfImageExtractor(
        getApplication()
    )
}
        private val occurrenceRepository =
    OccurrenceRepository()

private val nearestResolver =
    NearestImageResolver()

private val matcher =
    SearchImageMatcher(
        occurrenceRepository,
        nearestResolver
    )
    val uiState: StateFlow<PdfUiState> =
        _uiState.asStateFlow()

    val occurrences:
    List<ImageOccurrence>

    private fun loadDocument(
    path: String
) {

    try {

        pdfManager?.close()

        pdfManager =
            PdfDocumentManager(
                File(path)
            )

        val pages =
            pdfManager!!.pageCount()

        val firstPage =
            pdfManager!!.renderPage(0)

        _uiState.value =
            _uiState.value.copy(
                totalPages = pages,
                currentPage = 0,
                pageBitmap = firstPage
            )

    } catch (e: Exception) {

        _uiState.value =
            _uiState.value.copy(
                error = e.message
            )
    }
}

    fun openPdf(
        uri: Uri
    ) {

        viewModelScope.launch {

            _uiState.value =
                _uiState.value.copy(
                    isLoading = true,
                    error = null
                )

            repository
                .copyPdfToCache(uri)
                .onSuccess { file ->

                    _uiState.value =
                        _uiState.value.copy(
                            selectedPdfUri = uri,
                            localPdfPath = file.absolutePath,
                            isLoading = false
                        )
                        loadDocument(
                            file.absolutePath
                        )
                }
                .onFailure {

                    _uiState.value =
                        _uiState.value.copy(
                            isLoading = false,
                            error = it.message
                        )
                }
        }
    }

    fun goToPage(
    index: Int
) {

    val manager =
        pdfManager ?: return

    if(
        index < 0 ||
        index >= manager.pageCount()
    ){
        return
    }

    val bitmap =
        manager.renderPage(index)

    _uiState.value =
        _uiState.value.copy(
            currentPage = index,
            pageBitmap = bitmap
        )
}
    fun searchText(
    query: String
) {

    val path =
        _uiState.value.localPdfPath
            ?: return

    viewModelScope.launch {

        try {

            val results =
                searcher.search(
                    File(path),
                    query
                )

            _uiState.value =
                _uiState.value.copy(
                    searchQuery = query,
                    searchResults = results
                )

        } catch (e: Exception) {

            _uiState.value =
                _uiState.value.copy(
                    error = e.message
                )
        }
    }
}
    fun openSearchResult(
    result: SearchResult
) {

    goToPage(
        result.pageIndex
    )
}
    fun extractImages() {

    val path =
        _uiState.value.localPdfPath
            ?: return

    viewModelScope.launch {

        try {

            _uiState.value =
                _uiState.value.copy(
                    isLoading = true
                )

            val images =
                imageExtractor.extractImages(
                    File(path)
                )

            _uiState.value =
                _uiState.value.copy(
                    images = images,
                    isLoading = false
                )

        } catch (e: Exception) {

            _uiState.value =
                _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
        }
    }
}
    fun selectImage(
    imageId: Int
) {

    _uiState.value =
        _uiState.value.copy(
            selectedImageId = imageId
        )
}
    fun selectSearchResult(

    result: SearchResult

) {

    val nearest =

        matcher.findNearestImage(

            result,

            _uiState.value.occurrences
        )

    _uiState.value =
        _uiState.value.copy(

            selectedSearchResult =
                result,

            selectedImageId =
                nearest?.imageId
        )

    goToPage(
        result.pageIndex
    )
}
}
