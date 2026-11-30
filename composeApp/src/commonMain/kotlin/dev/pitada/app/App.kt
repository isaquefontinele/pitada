package dev.pitada.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.pitada.app.converter.ConverterScreen
import dev.pitada.shared.ingredients.IngredientCatalog
import org.koin.compose.koinInject

@Composable
fun App() {
    val strings = remember { Strings(currentLanguage()) }
    MaterialTheme {
        Scaffold { padding ->
            ConverterScreen(
                catalog = koinInject<IngredientCatalog>(),
                strings = strings,
                modifier = Modifier.padding(padding),
            )
        }
    }
}
