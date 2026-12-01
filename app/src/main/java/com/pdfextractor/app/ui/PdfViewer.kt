package com.pdfextractor.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp

@Composable
fun PdfViewer(
    bitmap: android.graphics.Bitmap
) {

    Image(
        bitmap =
        bitmap.asImageBitmap(),

        contentDescription =
        null,

        modifier =
        Modifier
            .fillMaxWidth()
            .height(500.dp)
    )
}
