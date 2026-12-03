
package com.pdfextractor.app.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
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

            val results = mutableListOf<ImageRecord>()

            val baseDir =
                context.getExternalFilesDir(null) ?: context.filesDir

            val outputDir = File(baseDir, "pdf_images")

            if (!outputDir.exists()) {
                outputDir.mkdirs()
            } else {
                outputDir.listFiles()?.forEach {
                    it.delete()
                }
            }

            val document = PDDocument.load(pdfFile)

            try {

                var imageIndex = 1

                for (pageIndex in 0 until document.numberOfPages) {

                    val page = document.getPage(pageIndex)

                    val resources = page.resources

                    for (name in resources.xObjectNames) {

                        val xObject: PDXObject =
                            resources.getXObject(name)

                        if (xObject is PDImageXObject) {

                            val originalWidth = xObject.width
                            val originalHeight = xObject.height

                            val area =
                                originalWidth.toLong() * originalHeight.toLong()

                            Log.d(
                                "PDFIMG",
                                "Pagina=${pageIndex + 1} " +
                                    "xObject=$name " +
                                    "${originalWidth}x${originalHeight} " +
                                    "area=$area " +
                                    "SMask=${xObject.getSoftMask() != null}"
                            )

                            // Filtros originales
                            if (
                                originalWidth < 120 ||
                                originalHeight < 120
                            ) {
                                continue
                            }

                            if (area < 100000L) {
                                continue
                            }

                            // Obtener imagen procesada por PDFBox.
                            // getImage() aplica automáticamente:
                            // - Soft Mask (SMask)
                            // - Máscaras explícitas
                            // - Transparencias
                            // - Corrección Matte cuando corresponde

                            val bitmap: Bitmap =
                                xObject.getImage()

                            try {

                                val finalWidth = bitmap.width
                                val finalHeight = bitmap.height

                                // PNG conserva el canal alfa y las
                                // transparencias de las sombras suaves.
                                val file = File(
                                    outputDir,
                                    "img_$imageIndex.png"
                                )

                                FileOutputStream(file).use { output ->

                                    val saved = bitmap.compress(
                                        Bitmap.CompressFormat.PNG,
                                        100,
                                        output
                                    )

                                    if (!saved) {
                                        throw IllegalStateException(
                                            "No se pudo guardar la imagen $imageIndex"
                                        )
                                    }

                                    output.flush()
                                }

                                results.add(
                                    ImageRecord(
                                        id = imageIndex,
                                        page = pageIndex + 1,
                                        filePath = file.absolutePath,
                                        width = finalWidth,
                                        height = finalHeight,
                                        extension = "png"
                                    )
                                )

                                Log.d(
                                    "PDFIMG",
                                    "Imagen guardada: ${file.name} " +
                                        "${finalWidth}x${finalHeight} " +
                                        "alpha=${bitmap.hasAlpha()} " +
                                        "bytes=${file.length()}"
                                )

                                imageIndex++

                            } finally {
                                // No reciclar bitmap:
                                // PDFBox puede mantenerlo en caché.
                            }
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
