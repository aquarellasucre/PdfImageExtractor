package com.pdfextractor.app.repository

import android.content.Context
import android.graphics.BitmapFactory
import com.pdfextractor.app.model.ImageRecord
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.graphics.PDXObject
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PdfImageExtractor(
    private val context: Context
) {

    suspend fun extractImages(
        pdfFile: File
    ): List<ImageRecord> {

        return withContext(Dispatchers.IO) {

            val results =
                mutableListOf<ImageRecord>()

            val baseDir =
                context.getExternalFilesDir(null) ?: context.getExternalFilesDir(null)

            val outputDir =
                File(
                    baseDir,
                    "pdf_images"
                )

            if (!outputDir.exists()) {
                outputDir.mkdirs()
            } else {
                outputDir.listFiles()?.forEach {
                    it.delete()
                }
            }

            val document =
                PDDocument.load(pdfFile)

            try {

                var imageIndex = 1

                for (
                    pageIndex in 0 until document.numberOfPages
                ) {

                    val page =
                        document.getPage(pageIndex)

                    val resources =
                        page.resources

                    for (name in resources.xObjectNames) {

                        val xObject: PDXObject =
                            resources.getXObject(name)

                        if (
                            xObject is PDImageXObject
                        ) {

                            if (
                                xObject.width < 120 ||
                                xObject.height < 120
                            ) {
                                continue
                            }

                            val area =
                                xObject.width.toLong() * xObject.height.toLong()

                            if (area < 100000L) {
                                continue
                            }

                            val suffix =
                                xObject.suffix ?: "png"

                            val file =
                                File(
                                    outputDir,
                                    "img_$imageIndex.$suffix"
                                )

                            xObject.stream.createInputStream().use { input ->
                                FileOutputStream(file).use { output ->
                                    input.copyTo(output)
                                }
                            }

                            val bounds =
                                BitmapFactory.Options().apply {
                                    inJustDecodeBounds = true
                                }
                            BitmapFactory.decodeFile(file.absolutePath, bounds)

                            val finalWidth =
                                if (bounds.outWidth > 0) bounds.outWidth else xObject.width
                            val finalHeight =
                                if (bounds.outHeight > 0) bounds.outHeight else xObject.height

                            results.add(
                                ImageRecord(
                                    id = imageIndex,
                                    page = pageIndex + 1,
                                    filePath =
                                    file.absolutePath,
                                    width =
                                    finalWidth,
                                    height =
                                    finalHeight,
                                    extension = suffix
                                )
                            )

                            imageIndex++
                        }
                    }
                }

            } finally {

                document.close()

            }

            results
        }
    }
}
