package com.pdfextractor.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SearchBar(
    onSearch: (String) -> Unit
) {

    var value by remember {

        mutableStateOf("")

    }

    Row {

        OutlinedTextField(

            value = value,

            onValueChange = {

                value = it.uppercase()

            },

            modifier =
            Modifier.weight(1f),

            label = {

                Text("Código")

            }
        )

        Spacer(
            modifier =
            Modifier.width(8.dp)
        )

        Button(
            onClick = {

                if (
                    value.isNotBlank()
                ) {
                    onSearch(value)
                }
            }
        ) {

            Text("Buscar")

        }
    }
}
