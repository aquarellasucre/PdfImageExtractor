package com.pdfextractor.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pdfextractor.app.model.SearchResult

@Composable
fun SearchResults(

    results: List<SearchResult>,

    onClick: (SearchResult) -> Unit

) {

    LazyColumn {

        items(results) { result ->

            Card(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .clickable {

                        onClick(result)

                    }
            ) {

                Column(
                    modifier =
                    Modifier.padding(12.dp)
                ) {

                    Text(
                        "Página ${result.pageIndex + 1}"
                    )

                    Spacer(
                        modifier =
                        Modifier.height(4.dp)
                    )

                    Text(
                        result.text
                    )
                }
            }
        }
    }
}
