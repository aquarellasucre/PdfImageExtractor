package com.pdfextractor.app.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.pdfextractor.app.model.ImageRecord
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.graphics.PDXObject
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class PdfImageExtractor(
    private val context: Context
) {

    suspend fun extractImages(pdfFile: File): List<ImageRecord> = withContext(Dispatchers.IO) {
        val results = mutableListOf<ImageRecord>()

        val baseDir = context.getExternalFilesDir(null) ?: context.filesDir
        val outputDir = File(baseDir, "pdf_images")
        if (!outputDir.exists()) outputDir.mkdirs() else outputDir.listFiles()?.forEach { it.delete() }

        val document = PDDocument.load(pdfFile)
        try {
            var imageIndex = 1

            for (pageIndex in 0 until document.numberOfPages) {
                val page = document.getPage(pageIndex)
                val resources = page.resources

                for (name in resources.xObjectNames) {
                    val xObject: PDXObject = resources.getXObject(name)

                    if (xObject is PDImageXObject) {
                        val suffix = xObject.suffix ?: "png"

                        val area = xObject.width.toLong() * xObject.height.toLong()
                        if (xObject.width < 120 || xObject.height < 120) continue
                        if (area < 100000L) continue

                        // 1) Extraer bitmap desde PDImageXObject
                        val bitmap = pdImageToBitmap(xObject) ?: continue

                        // 2) Remover fondo (fondo claro) + borde suave
                        val alphaBitmap = removeLightBackgroundWithFeather(bitmap)

                        // 3) Exportar SIEMPRE como PNG para preservar transparencia
                        val outFile = File(outputDir, "img_$imageIndex.png")
                        alphaBitmapToPng(alphaBitmap, outFile)

                        results.add(
                            ImageRecord(
                                id = imageIndex,
                                page = pageIndex + 1,
                                filePath = outFile.absolutePath,
                                width = alphaBitmap.width,
                                height = alphaBitmap.height,
                                extension = "png"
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

private fun pdImageToBitmap(xObject: PDImageXObject): Bitmap? {
    return try {
        val image: BufferedImage = xObject.image  // <-- no write2OutputStream
        val baos = ByteArrayOutputStream()

        // El formato real puede variar; PNG suele preservar mejor
        ImageIO.write(image, "png", baos)

        val bytes = baos.toByteArray()
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

    /**
     * Remueve fondo asumiendo fondo claro (blanco/crema).
     * - decide un color de fondo a partir de esquinas
     * - crea alpha con un umbral sobre distancia de color/luminancia
     * - feather (suavizado) en borde para evitar halos
     */
    private fun removeLightBackgroundWithFeather(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val out = src.copy(Bitmap.Config.ARGB_8888, true)

        // Tomar referencia de fondo desde esquinas
        val c1 = src.getPixel(5, 5)
        val c2 = src.getPixel(w - 6, 5)
        val c3 = src.getPixel(5, h - 6)
        val c4 = src.getPixel(w - 6, h - 6)
        val bg = averageColor(c1, c2, c3, c4)

        val bgLum = luminance(bg)
        // Ajusta estos parámetros según tus PDFs:
        val lightThreshold = 0.85f   // qué tan “claro” consideras fondo
        val featherRange = 0.08f     // rango donde el alpha se desvanece

        // Recorremos píxeles y decidimos alpha
        for (y in 0 until h) {
            for (x in 0 until w) {
                val p = src.getPixel(x, y)
                val lum = luminance(p)

                // “Distancia” simple a claridad del fondo
                // Si el píxel es muy claro -> alpha 0
                // Si es más oscuro -> alpha 255
                val clarity = (lum - bgLum) // cerca de 0 = similar al fondo
                // Convertimos claridad a score para alpha
                // Queremos: fondo => alpha 0, objeto => alpha 255
                val score = (lum - (bgLum * lightThreshold)) / featherRange

                val alpha = score.coerceIn(0f, 1f) * 255f

                val newAlpha = alpha.toInt()
                out.setPixel(x, y, (p and 0x00FFFFFF) or (newAlpha shl 24))
            }
        }

        // Feather extra: un blur muy suave sobre la máscara puede mejorar bordes,
        // pero como no tenemos la máscara separada aquí, lo dejamos así por simplicidad.
        return out
    }

    private fun averageColor(vararg colors: Int): Int {
        var r = 0
        var g = 0
        var b = 0
        for (c in colors) {
            r += (c shr 16) and 0xFF
            g += (c shr 8) and 0xFF
            b += c and 0xFF
        }
        val n = colors.size
        return (r / n shl 16) or (g / n shl 8) or (b / n)
    }

    private fun luminance(color: Int): Float {
        val r = ((color shr 16) and 0xFF) / 255f
        val g = ((color shr 8) and 0xFF) / 255f
        val b = (color and 0xFF) / 255f
        // luminancia perceptual
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }

    private fun alphaBitmapToPng(bitmap: Bitmap, outFile: File) {
        FileOutputStream(outFile).use { fos ->
            // PNG con alpha
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
    }
}
