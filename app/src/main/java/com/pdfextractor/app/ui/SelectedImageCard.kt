package com.pdfextractor.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pdfextractor.app.model.ImageRecord

@Composable
fun SelectedImageCard(
    image: ImageRecord
) {

    Card {

        Column(
            modifier =
            Modifier.padding(12.dp)
        ) {

            AsyncImage(
                model = image.filePath,
                contentDescription = null
            )

            Spacer(
                modifier =
                Modifier.height(8.dp)
            )

            Text(
                "Página ${image.page}"
            )

            Text(
                "${image.width} x ${image.height}"
            )
        }
    }
}
