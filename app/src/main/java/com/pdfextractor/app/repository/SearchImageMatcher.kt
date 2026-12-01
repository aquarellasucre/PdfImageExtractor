package com.pdfextractor.app.repository

import com.pdfextractor.app.model.ImageOccurrence
import com.pdfextractor.app.model.SearchResult

class SearchImageMatcher(

    private val occurrenceRepository:
        OccurrenceRepository,

    private val resolver:
        NearestImageResolver

) {

    fun findNearestImage(

        result: SearchResult,

        occurrences: List<ImageOccurrence>

    ): ImageOccurrence? {

        val pageImages =

            occurrenceRepository
                .pageOccurrences(
                    occurrences,
                    result.pageIndex
                )

        return resolver.resolve(

            result.rect,

            pageImages

        )
    }
}
