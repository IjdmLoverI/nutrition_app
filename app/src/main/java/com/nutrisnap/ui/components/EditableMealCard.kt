package com.nutrisnap.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nutrisnap.R
import com.nutrisnap.domain.Macros

/**
 * Editable result card — the user corrects anything the AI got wrong before
 * saving. Local state, so edits don't touch the diary until Save.
 */
@Composable
fun EditableMealCard(
    name: String,
    macros: Macros,
    onSave: (String, Macros) -> Unit,
    onCancel: () -> Unit,
) {
    var dishName by remember { mutableStateOf(name) }
    var calories by remember { mutableStateOf(macros.calories.toString()) }
    var protein by remember { mutableStateOf(macros.protein.toInt().toString()) }
    var fat by remember { mutableStateOf(macros.fat.toInt().toString()) }
    var carbs by remember { mutableStateOf(macros.carbs.toInt().toString()) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(dishName, { dishName = it },
            label = { Text(stringResource(R.string.name)) }, modifier = Modifier.fillMaxWidth())
        numberField(stringResource(R.string.diary_calories), calories) { calories = it }
        numberField(stringResource(R.string.protein), protein) { protein = it }
        numberField(stringResource(R.string.fat), fat) { fat = it }
        numberField(stringResource(R.string.carbs), carbs) { carbs = it }

        Button(
            onClick = {
                onSave(
                    dishName,
                    Macros(
                        calories = calories.toIntOrNull() ?: 0,
                        protein = protein.toDoubleOrNull() ?: 0.0,
                        fat = fat.toDoubleOrNull() ?: 0.0,
                        carbs = carbs.toDoubleOrNull() ?: 0.0,
                    ),
                )
            },
            enabled = dishName.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.common_save)) }

        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.common_cancel))
        }
    }
}

@Composable
private fun numberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit)) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}
