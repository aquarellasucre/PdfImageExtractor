package com.pdfextractor.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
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
            .padding(20.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = "PDF Image Extractor",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Button(
            onClick = {

                picker.launch(
                    "application/pdf"
                )

            }
        ) {

            Text("Seleccionar PDF")

        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        if (uiState.isLoading) {

            CircularProgressIndicator()

        }

        uiState.localPdfPath?.let {

            Card {

                Column(
                    modifier =
                    Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "PDF cargado correctamente"
                    )

                    Spacer(
                        modifier =
                        Modifier.height(8.dp)
                    )

                    Text(
                        text = it
                    )
                }
            }
        }

        uiState.error?.let {

            Spacer(
                modifier =
                Modifier.height(12.dp)
            )

            Text(
                text = it,
                color =
                MaterialTheme.colorScheme.error
            )
        }
    }
}
