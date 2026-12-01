package com.pdfextractor.app.repository

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File

class PdfDocumentManager(
    private val pdfFile: File
) {

    private val descriptor =
        ParcelFileDescriptor.open(
            pdfFile,
            ParcelFileDescriptor.MODE_READ_ONLY
        )

    private val renderer =
        PdfRenderer(descriptor)

    fun pageCount(): Int {

        return renderer.pageCount

    }

    fun renderPage(
        pageIndex: Int
    ): Bitmap {

        val page =
            renderer.openPage(pageIndex)

        val bitmap =
            Bitmap.createBitmap(
                page.width * 2,
                page.height * 2,
                Bitmap.Config.ARGB_8888
            )

        page.render(
            bitmap,
            null,
            null,
            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
        )

        page.close()

        return bitmap
    }

    fun close() {

        renderer.close()

        descriptor.close()

    }
}
