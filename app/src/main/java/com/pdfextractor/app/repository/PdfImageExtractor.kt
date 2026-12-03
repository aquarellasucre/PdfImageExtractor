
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
    ): List<ImageRecord> = withContext(Dispatchers.IO) {

        val results = mutableListOf<ImageRecord>()

        val baseDir =
            context.getExternalFilesDir(null) ?: context.filesDir

        val outputDir = File(baseDir, "pdf_images")

        if (!outputDir.exists()) {
            outputDir.mkdirs()
        } else {
            outputDir.listFiles()?.forEach {
                if (it.isFile) it.delete()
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

                    if (xObject !is PDImageXObject) continue

                    val width = xObject.width
                    val height = xObject.height

                    val area = width.toLong() * height.toLong()

                    if (width < 120 || height < 120) continue
                    if (area < 100000L) continue

                    try {

                        // Detectar máscara de transparencia original
                        val softMask = xObject.softMask
                        val explicitMask = xObject.mask

                        // PDFBox reconstruye la imagen y aplica:
                        // SMask, Matte y máscaras compatibles.
                        val extractedBitmap = xObject.image
                            ?: continue

                        // Garantizar formato ARGB de 32 bits
                        val bitmap =
                            if (extractedBitmap.config != Bitmap.Config.ARGB_8888) {
                                extractedBitmap.copy(
                                    Bitmap.Config.ARGB_8888,
                                    true
                                ) ?: continue
                            } else {
                                extractedBitmap
                            }

                        // Mantener habilitado el canal alfa
                        bitmap.setHasAlpha(true)

                        val file = File(
                            outputDir,
                            "img_$imageIndex.png"
                        )

                        FileOutputStream(file).use { output ->

                            if (!bitmap.compress(
                                    Bitmap.CompressFormat.PNG,
                                    100,
                                    output
                                )
                            ) {
                                throw IllegalStateException(
                                    "Error guardando ${file.name}"
                                )
                            }

                            output.flush()
                        }

                        results.add(
                            ImageRecord(
                                id = imageIndex,
                                page = pageIndex + 1,
                                filePath = file.absolutePath,
                                width = bitmap.width,
                                height = bitmap.height,
                                extension = "png"
                            )
                        )

                        Log.d(
                            "PDFIMG",
                            """
                            Imagen: ${file.name}
                            Dimensiones: ${bitmap.width}x${bitmap.height}
                            Configuración: ${bitmap.config}
                            SMask: ${softMask != null}
                            Máscara: ${explicitMask != null}
                            Alpha habilitado: ${bitmap.hasAlpha()}
                            Tamaño: ${file.length()}
                            """.trimIndent()
                        )

                        imageIndex++

                    } catch (e: Exception) {

                        Log.e(
                            "PDFIMG",
                            "Error extrayendo imagen $name, página ${pageIndex + 1}",
                            e
                        )
                    }
                }
            }

        } finally {
            document.close()
        }

        results
    }
}
