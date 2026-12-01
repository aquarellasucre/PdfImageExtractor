package com.pdfextractor.app.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ZipExporter {

    suspend fun createZip(

        files: List<File>,

        destination: File

    ): File {

        return withContext(Dispatchers.IO) {

            ZipOutputStream(
                FileOutputStream(destination)
            ).use { zip ->

                files.forEach { file ->

                    zip.putNextEntry(
                        ZipEntry(file.name)
                    )

                    FileInputStream(file).use {

                        it.copyTo(zip)

                    }

                    zip.closeEntry()

                }
            }

            destination
        }
    }
}
