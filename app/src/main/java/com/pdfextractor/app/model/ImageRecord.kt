package com.pdfextractor.app.model

data class ImageRecord(

    val id: Int,

    val xref: Int,

    val page: Int,

    val filePath: String,

    val width: Int,

    val height: Int,

    val extension: String,

    val hasMask: Boolean

)
