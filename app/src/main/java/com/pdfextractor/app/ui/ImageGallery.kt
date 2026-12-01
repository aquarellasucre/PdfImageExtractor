package com.pdfextractor.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pdfextractor.app.model.ImageRecord

@Composable
fun ImageGallery(

    images: List<ImageRecord>,

    selectedId: Int?,

    onImageSelected: (ImageRecord) -> Unit

) {

    LazyVerticalGrid(
        columns =
        GridCells.Adaptive(
            minSize = 150.dp
        )
    ) {

        items(images) { image ->

Card(
    onClick = {

        onImageSelected(image)

    },
    modifier =
        Modifier.padding(6.dp)
) {

                Column {

                    AsyncImage(
                        model =
                        image.filePath,
                        contentDescription =
                        null,
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )

                    Text(
                        text =
                        "${image.width} x ${image.height}"
                    )

                    Text(
                        text =
                        "Página ${image.page}"
                    )
                }
            }
        }
    }
}
