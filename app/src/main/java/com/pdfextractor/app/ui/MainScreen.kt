package com.pdfextractor.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.pdfextractor.app.viewmodel.PdfViewModel

@Composable
fun MainScreen(
    vm: PdfViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()

    val picker =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                vm.openPdf(it)
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "PDF Image Extractor",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                picker.launch("application/pdf")
            }
        ) {
            Text("Seleccionar PDF")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                vm.extractImages()
            }
        ) {
            Text("Extraer Imágenes")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        uiState.localPdfPath?.let {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "PDF cargado correctamente"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "PDF listo para procesar"
                    )
                }
            }
        }

        SearchBar {
            vm.searchText(it)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp)
        ) {
            SearchResults(
                results = uiState.searchResults,
                onClick = {
                    vm.openSearchResult(it)
                }
            )
        }

        uiState.pageBitmap?.let {
            Spacer(modifier = Modifier.height(20.dp))

            PdfViewer(it)
        }

        uiState.error?.let {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        uiState.exportMessage?.let {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (uiState.totalPages > 0) {
            Spacer(modifier = Modifier.height(12.dp))

            Row {
                Button(
                    onClick = {
                        vm.goToPage(uiState.currentPage - 1)
                    }
                ) {
                    Text("←")
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "${uiState.currentPage + 1} / ${uiState.totalPages}"
                )

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = {
                        vm.goToPage(uiState.currentPage + 1)
                    }
                ) {
                    Text("→")
                }
            }
        }

        if (uiState.images.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Imágenes encontradas: ${uiState.images.size}"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(600.dp)
            ) {
                ImageGallery(
                    images = uiState.images,
                    selectedId = uiState.selectedImageId,
                    onImageSelected = {
                        vm.selectImage(it.id)
                    }
                )
            }

            if (uiState.selectedImageId != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        vm.exportSelectedImage()
                    }
                ) {
                    Text("Guardar Imagen")
                }
            }

            uiState.selectedImage?.let { image ->
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Imagen seleccionada"
                )

                Spacer(modifier = Modifier.height(8.dp))

                AsyncImage(
                    model = image.filePath,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Total imágenes: ${uiState.images.size}"
            )
        }
    }
}
