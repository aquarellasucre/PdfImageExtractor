package com.pdfextractor.app.model

data class SearchResult(
    val pageIndex: Int,
    val text: String,
    // Bounding rectangle is optional until positional text extraction is implemented.
    val rect: PdfRect = PdfRect(0f, 0f, 0f, 0f)
)
