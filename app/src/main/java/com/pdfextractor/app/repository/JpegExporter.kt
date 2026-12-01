package com.pdfextractor.app.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class JpegExporter {

    suspend fun convertToJpeg(
        sourceFile: File
    ): File {

        return withContext(Dispatchers.IO) {

            val bitmap =
                BitmapFactory.decodeFile(
                    sourceFile.absolutePath
                )

            val destination =
                File(
                    sourceFile.parent,
                    sourceFile.nameWithoutExtension + ".jpg"
                )

            FileOutputStream(destination).use {

                bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    92,
                    it
                )
            }

            destination
        }
    }
}
