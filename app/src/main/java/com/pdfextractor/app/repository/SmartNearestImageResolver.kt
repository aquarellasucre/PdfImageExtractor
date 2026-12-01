package com.pdfextractor.app.repository

import com.pdfextractor.app.model.ImageOccurrence
import com.pdfextractor.app.model.PdfRect
import kotlin.math.abs

class SmartNearestImageResolver {

    fun resolve(

        textRect: PdfRect,

        images: List<ImageOccurrence>

    ): ImageOccurrence? {

        return images.minByOrNull {

            score(
                textRect,
                it.rect
            )
        }
    }

    private fun score(

        textRect: PdfRect,

        imageRect: PdfRect

    ): Float {

        val dx =
            abs(
                imageRect.centerX() -
                        textRect.centerX()
            )

        val dy =
            abs(
                imageRect.centerY() -
                        textRect.centerY()
            )

        val overlap =
            maxOf(
                0f,
                minOf(
                    textRect.bottom,
                    imageRect.bottom
                ) - maxOf(
                    textRect.top,
                    imageRect.top
                )
            )

        return if (overlap > 0f) {

            dx

        } else {

            dx + dy * 3f

        }
    }
}
