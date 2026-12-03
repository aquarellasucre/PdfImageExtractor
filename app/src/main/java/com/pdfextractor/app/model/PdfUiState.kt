package com.pdfextractor.app.model

import android.graphics.Bitmap
import android.net.Uri

data class PdfUiState(

    val selectedPdfUri: Uri? = null,
    val localPdfPath: String? = null,

    val isLoading: Boolean = false,
    val error: String? = null,

    val totalPages: Int = 0,
    val currentPage: Int = 0,
    val pageBitmap: Bitmap? = null,

    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),

    val images: List<ImageRecord> = emptyList(),

    val selectedImageId: Int? = null,

    val selectedImage: ImageRecord? = null,

    val exportedImagePath: String? = null,
    val exportMessage: String? = null,

    val selectedSearchResult: SearchResult? = null
)
