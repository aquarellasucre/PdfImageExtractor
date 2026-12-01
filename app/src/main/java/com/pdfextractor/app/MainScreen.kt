package com.pdfextractor.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen() {

    var selectedPdf by remember {

        mutableStateOf<Uri?>(null)

    }

    val picker =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            selectedPdf = uri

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
            modifier = Modifier.height(24.dp)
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
            modifier = Modifier.height(16.dp)
        )

        selectedPdf?.let {

            Text(
                text = it.toString()
            )

        }
    }
}
