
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

                        Log.d(
                            "PDFIMG",
                            "Pagina=${pageIndex + 1} " +
                                "xObject=$name " +
                                "${width}x${height} " +
                                "area=$area"
                        )

                        // Mantener filtros originales
                        if (width < 120 || height < 120) {
                            continue
                        }

                        if (area < 100000L) {
                            continue
                        }

                        try {

                            // Detectar máscaras originales
                            val softMask = xObject.softMask
                            val explicitMask = xObject.mask

                            // Reconstruir imagen mediante PDFBox
                            val extractedBitmap = xObject.image
                                ?: continue

                            // Garantizar ARGB_8888
                            val bitmap =
                                if (extractedBitmap.config != Bitmap.Config.ARGB_8888) {
                                    extractedBitmap.copy(
                                        Bitmap.Config.ARGB_8888,
                                        true
                                    ) ?: continue
                                } else {
                                    extractedBitmap
                                }

                            // Conservar transparencia y sombras suaves
                            bitmap.setHasAlpha(true)

                            // Guardar reconstrucción en PNG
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
                                        "No se pudo guardar ${file.name}"
                                    )
                                }

                                output.flush()
                            }

                            // Obtener dimensiones reales
                            val finalWidth = bitmap.width
                            val finalHeight = bitmap.height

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
                                """
                                Imagen: ${file.name}
                                Pagina: ${pageIndex + 1}
                                Dimensiones: ${finalWidth}x${finalHeight}
                                Configuración: ${bitmap.config}
                                SMask: ${softMask != null}
                                Máscara: ${explicitMask != null}
                                Alpha: ${bitmap.hasAlpha()}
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
}
