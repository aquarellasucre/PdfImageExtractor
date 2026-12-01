package com.pdfextractor.app.model

data class ImageOccurrence(

    val imageId: Int,

    val pageIndex: Int,

    val rect: PdfRect

)
