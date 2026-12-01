package com.pdfextractor.app.model

data class ImageOccurrence(

    val imageId: Int,

    val pageIndex: Int,

    val left: Float,

    val top: Float,

    val right: Float,

    val bottom: Float

)
