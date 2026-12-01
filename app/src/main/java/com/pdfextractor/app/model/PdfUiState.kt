package com.pdfextractor.app.model

import android.net.Uri

data class PdfUiState(

    val selectedPdfUri: Uri? = null,

    val localPdfPath: String? = null,

    val isLoading: Boolean = false,

    val error: String? = null,

    val totalPages: Int = 0

)
