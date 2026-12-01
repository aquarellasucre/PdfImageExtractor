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

class PdfViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        PdfRepository(application)

    private val _uiState =
        MutableStateFlow(
            PdfUiState()
        )

    val uiState: StateFlow<PdfUiState> =
        _uiState.asStateFlow()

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
}
