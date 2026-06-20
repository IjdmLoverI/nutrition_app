package com.nutrisnap.ui.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.R
import com.nutrisnap.domain.mealItemsFrom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealFormScreen(onDone: () -> Unit, vm: MealFormViewModel = hiltViewModel()) {
    val rows by vm.rows.collectAsState()
    val phase by vm.phase.collectAsState()
    // Read `rows` here (not vm.items()) so the screen recomposes as fields change.
    val canSave = mealItemsFrom(rows.map { it.name to it.grams }).isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.meal_form_title)) },
                navigationIcon = {
                    IconButton(onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(rows) { index, row ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = row.name,
                        onValueChange = { vm.setName(index, it) },
                        label = { Text(stringResource(R.string.product)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = row.grams,
                        onValueChange = { vm.setGrams(index, it) },
                        label = { Text(stringResource(R.string.weight_grams)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(110.dp),
                    )
                    IconButton(onClick = { vm.removeRow(index) }) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.common_cancel))
                    }
                }
            }

            item {
                OutlinedButton(onClick = { vm.addRow() }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.add_row))
                }
            }
            item {
                Button(
                    onClick = { vm.save(onDone) },
                    enabled = canSave && phase != MealFormPhase.Saving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (phase == MealFormPhase.Saving) CircularProgressIndicator(Modifier.padding(2.dp))
                    else Text(stringResource(R.string.common_save))
                }
            }
        }
    }

    (phase as? MealFormPhase.Error)?.let { err ->
        AlertDialog(
            onDismissRequest = { vm.dismissError() },
            title = { Text(stringResource(R.string.meal_form_title)) },
            text = { Text(stringResource(err.messageRes)) },
            confirmButton = { TextButton({ vm.save(onDone) }) { Text(stringResource(R.string.common_retry)) } },
            dismissButton = {
                TextButton({ vm.saveWithoutNutrition(onDone) }) { Text(stringResource(R.string.save_without_nutrition)) }
            },
        )
    }
}
