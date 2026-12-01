package com.pdfextractor.app.repository

import com.pdfextractor.app.model.SearchResult
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File

class PdfTextSearcher {

    fun search(
        pdfFile: File,
        query: String
    ): List<SearchResult> {

        val results =
            mutableListOf<SearchResult>()

        val document =
            PDDocument.load(pdfFile)

        try {

            val pageCount =
                document.numberOfPages

            val stripper =
                PDFTextStripper()

            for (pageIndex in 0 until pageCount) {

                stripper.startPage =
                    pageIndex + 1

                stripper.endPage =
                    pageIndex + 1

                val text =
                    stripper.getText(document)

                if (
                    text.contains(
                        query,
                        ignoreCase = true
                    )
                ) {

                    results.add(
                        SearchResult(
                            pageIndex = pageIndex,
                            text = text.take(300)
                        )
                    )
                }
            }

        } finally {

            document.close()

        }

        return results
    }
}
