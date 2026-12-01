package com.pdfextractor.app.repository

import com.pdfextractor.app.model.ImageOccurrence

class OccurrenceRepository {

    fun pageOccurrences(

        occurrences: List<ImageOccurrence>,

        pageIndex: Int

    ): List<ImageOccurrence> {

        return occurrences.filter {

            it.pageIndex == pageIndex

        }
    }
}
