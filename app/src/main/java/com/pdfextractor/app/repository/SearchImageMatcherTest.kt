package com.pdfextractor.app.repository

import com.pdfextractor.app.model.*
import org.junit.Assert.*
import org.junit.Test

class SearchImageMatcherTest {

    private val matcher =
        SearchImageMatcher(

            OccurrenceRepository(),

            NearestImageResolver()
        )

    @Test
    fun returnsNearestImageInCorrectPage() {

        val result =

            SearchResult(

                pageIndex = 2,

                text = "5416022B",

                rect = PdfRect(
                    100f,
                    100f,
                    200f,
                    130f
                )
            )

        val imagePage1 =
            ImageOccurrence(
                1,
                1,
                PdfRect(
                    210f,
                    100f,
                    300f,
                    150f
                )
            )

        val imagePage2 =
            ImageOccurrence(
                2,
                2,
                PdfRect(
                    220f,
                    100f,
                    320f,
                    150f
                )
            )

        val nearest =

            matcher.findNearestImage(

                result,

                listOf(
                    imagePage1,
                    imagePage2
                )
            )

        assertNotNull(nearest)

        assertEquals(
            2,
            nearest!!.imageId
        )
    }
}
