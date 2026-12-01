package com.pdfextractor.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pdfextractor.app.model.*

@Composable
fun PdfOverlayCanvas(

    textRect: PdfRect?,

    images: List<ImageOccurrence>,

    selectedImageId: Int?

) {

    Canvas(
        modifier =
        Modifier.fillMaxSize()
    ) {

        textRect?.let {

            drawRect(

                color = Color(0xFFFF9800),

                topLeft =
                Offset(
                    it.left,
                    it.top
                ),

                size =
                Size(
                    it.right - it.left,
                    it.bottom - it.top
                ),

                style =
                Stroke(5f)
            )
        }

        images.forEach {

            val selected =
                it.imageId ==
                        selectedImageId

            drawRect(

                color =
                if(selected)
                    Color.Green
                else
                    Color.Blue,

                topLeft =
                Offset(
                    it.rect.left,
                    it.rect.top
                ),

                size =
                Size(
                    it.rect.right -
                            it.rect.left,

                    it.rect.bottom -
                            it.rect.top
                ),

                style =
                Stroke(
                    if(selected)
                        7f
                    else
                        3f
                )
            )
        }
    }
}
