package com.pdfextractor.app.model

data class PdfRect(

    val left: Float,

    val top: Float,

    val right: Float,

    val bottom: Float

) {

    fun centerX(): Float =
        (left + right) / 2f

    fun centerY(): Float =
        (top + bottom) / 2f

}
