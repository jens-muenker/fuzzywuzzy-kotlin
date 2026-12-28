// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun FuzzyCompareScreen(modifier: Modifier = Modifier) {
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf<Int?>(null) }
    var missing by rememberSaveable { mutableStateOf(false) }

    Column(
        // Scrolls when the keyboard leaves too little room, for example in landscape.
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        OutlinedTextField(
            value = first,
            onValueChange = { first = it },
            label = { Text(stringResource(R.string.text_one)) },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = second,
            onValueChange = { second = it },
            label = { Text(stringResource(R.string.text_two)) },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = {
            when (val r = compare(first, second)) {
                CompareResult.MissingInput -> {
                    missing = true
                    result = null
                }
                is CompareResult.Ratio -> {
                    missing = false
                    result = r.value
                }
            }
        }) {
            Text(stringResource(R.string.check))
        }
        if (missing) {
            Text(stringResource(R.string.missing_input), color = MaterialTheme.colorScheme.error)
        }
        result?.let { Text(stringResource(R.string.ratio_result, it)) }
    }
}

/** Shows the screen in Android Studio without a device. */
@Preview(showBackground = true)
@Composable
private fun FuzzyCompareScreenPreview() {
    MaterialTheme { FuzzyCompareScreen() }
}
