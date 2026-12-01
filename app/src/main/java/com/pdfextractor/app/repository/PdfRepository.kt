package com.pdfextractor.app.repository

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PdfRepository(
    private val context: Context
) {

    suspend fun copyPdfToCache(
        uri: Uri
    ): Result<File> {

        return withContext(Dispatchers.IO) {

            try {

                val destinationFile =
                    File(
                        context.cacheDir,
                        "current_document.pdf"
                    )

                context.contentResolver
                    .openInputStream(uri)
                    ?.use { input ->

                        destinationFile
                            .outputStream()
                            .use { output ->

                                input.copyTo(output)
                            }
                    }

                Result.success(destinationFile)

            } catch (e: Exception) {

                Result.failure(e)

            }
        }
    }
}
