package com.pdfextractor.app.repository

import com.pdfextractor.app.model.ImageOccurrence
import com.pdfextractor.app.model.PdfRect
import kotlin.math.abs

class NearestImageResolver {

    fun resolve(

        textRect: PdfRect,

        images: List<ImageOccurrence>

    ): ImageOccurrence? {

        if (images.isEmpty()) {
            return null
        }

        var bestMatch: ImageOccurrence? = null

        var minScore = Float.MAX_VALUE

        val textCenterX =
            textRect.centerX()

        val textCenterY =
            textRect.centerY()

        images.forEach { image ->

            val imageRect =
                image.rect

            val imageCenterX =
                imageRect.centerX()

            val imageCenterY =
                imageRect.centerY()

            val dx =
                abs(
                    imageCenterX -
                    textCenterX
                )

            val dy =
                abs(
                    imageCenterY -
                    textCenterY
                )

            val verticalOverlap =
                calculateVerticalOverlap(
                    textRect,
                    imageRect
                )

                val nearestImage =
    resolver.resolve(

        textRect,

        imageOccurrences

    )

            val score =
                if (verticalOverlap > 0f) {

                    dx

                } else {

                    dx + (dy * 2.5f)

                }

            if (score < minScore) {

                minScore = score

                bestMatch = image
            }
        }

        return bestMatch
    }

    private fun calculateVerticalOverlap(

        a: PdfRect,

        b: PdfRect

    ): Float {

        return maxOf(
            0f,
            minOf(a.bottom, b.bottom) -
                    maxOf(a.top, b.top)
        )
    }
}
