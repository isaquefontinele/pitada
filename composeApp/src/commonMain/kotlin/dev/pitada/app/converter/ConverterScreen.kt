package dev.pitada.app.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.pitada.app.Strings
import dev.pitada.shared.ingredients.Ingredient
import dev.pitada.shared.ingredients.IngredientCatalog
import dev.pitada.shared.units.MeasureUnit
import dev.pitada.shared.units.Quantity
import dev.pitada.shared.units.VolumeUnit
import dev.pitada.shared.units.equivalents
import dev.pitada.shared.units.formatAmount
import dev.pitada.shared.units.nameIn
import dev.pitada.shared.units.parseAmount

/** Units in the order the picker shows them: Brazilian measures first, temperature last. */
private val pickerUnits: List<MeasureUnit> = MeasureUnit.all.sortedBy { unit ->
    when (unit) {
        is VolumeUnit -> 0
        else -> unit.dimension.ordinal + 1
    }
}

@Composable
fun ConverterScreen(catalog: IngredientCatalog, strings: Strings, modifier: Modifier = Modifier) {
    val language = strings.language
    var ingredientId by rememberSaveable { mutableStateOf(catalog.ingredients.firstOrNull()?.id) }
    var amountText by rememberSaveable { mutableStateOf("1") }
    var unitId by rememberSaveable { mutableStateOf(VolumeUnit.XICARA.id) }

    val ingredient = ingredientId?.let(catalog::byId)
    val unit = MeasureUnit.fromId(unitId) ?: VolumeUnit.XICARA
    val amount = parseAmount(amountText)
    val results = remember(amount, unit, ingredient) {
        amount?.let { equivalents(it, unit, ingredient) }.orEmpty()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(strings.converterTitle, style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Picker(
                label = strings.ingredient,
                selected = ingredient?.nameIn(language) ?: strings.noIngredient,
                options = listOf<Ingredient?>(null) + catalog.ingredients,
                optionLabel = { it?.nameIn(language) ?: strings.noIngredient },
                onSelect = { ingredientId = it?.id },
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.amount) },
                    singleLine = true,
                    isError = amount == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                Picker(
                    label = strings.unit,
                    selected = unit.nameIn(language).singular,
                    options = pickerUnits,
                    optionLabel = { it.nameIn(language).singular },
                    onSelect = { unitId = it.id },
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
        item {
            val density = ingredient?.gramsPerMl
            val note = when {
                amount == null -> strings.invalidAmount
                density == null -> strings.noDensityHint
                else -> strings.densityNote(
                    formatAmount(density, language),
                    ingredient.densitySources.joinToString { it.name },
                )
            }
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        results.groupBy { it.unit.dimension }.forEach { (dimension, quantities) ->
            item(key = dimension.name) {
                Text(
                    strings.dimension(dimension),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(quantities, key = { it.unit.id }) { quantity ->
                EquivalentRow(quantity, strings)
            }
        }
    }
}

@Composable
private fun EquivalentRow(quantity: Quantity, strings: Strings) {
    val name = quantity.unit.nameIn(strings.language)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(name.forAmount(quantity.amount), style = MaterialTheme.typography.bodyLarge)
            Text(
                "${formatAmount(quantity.amount, strings.language)} ${name.symbol}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        HorizontalDivider()
    }
}

@Composable
private fun <T> Picker(
    label: String,
    selected: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selected, modifier = Modifier.weight(1f), maxLines = 1)
                Text("▾")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(optionLabel(option)) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}
