package com.nutrisnap.ui.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.nutrisnap.R
import com.nutrisnap.domain.Recipe
import com.nutrisnap.domain.youtubeSearchUrl
import com.nutrisnap.ui.components.MacroSummary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipesScreen(vm: RecipesViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { vm.loadFavorites() }

    var selected by remember { mutableStateOf<Recipe?>(null) }
    val current = selected
    if (current != null) {
        val isFavorite = vm.favorites.collectAsState().value.any { it.id == current.id }
        RecipeDetail(
            recipe = current,
            isFavorite = isFavorite,
            onBack = { selected = null },
            onToggleFavorite = {
                if (isFavorite) vm.removeFavorite(current) else vm.saveFavorite(current)
            },
        )
        return
    }

    val ingredients by vm.ingredients.collectAsState()
    val suggestions by vm.suggestions.collectAsState()
    val favorites by vm.favorites.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val isLoadingMore by vm.isLoadingMore.collectAsState()
    val canLoadMore by vm.canLoadMore.collectAsState()
    val errorRes by vm.errorRes.collectAsState()
    var input by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_recipes)) }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(stringResource(R.string.your_ingredients), style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        label = { Text(stringResource(R.string.add_ingredient)) },
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { vm.addIngredient(input); input = "" },
                        enabled = input.isNotBlank(), modifier = Modifier.padding(start = 8.dp)) {
                        Text(stringResource(R.string.common_add))
                    }
                }
                // Added ingredients shown as removable chips ("stickers"); tap to remove.
                if (ingredients.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    ) {
                        ingredients.forEachIndexed { index, item ->
                            InputChip(
                                selected = false,
                                onClick = { vm.removeIngredient(index) },
                                label = { Text(item) },
                                leadingIcon = { Text(ingredientEmoji(item)) },
                                trailingIcon = {
                                    Icon(Icons.Filled.Close, contentDescription = "remove",
                                        modifier = Modifier.size(18.dp))
                                },
                            )
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = { vm.suggest() },
                    enabled = ingredients.isNotEmpty() && !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isLoading) CircularProgressIndicator(Modifier.padding(2.dp))
                    else Text(stringResource(R.string.suggest_recipes))
                }
                errorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }

            if (suggestions.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.suggestions)) }
                items(suggestions, key = { "s_${it.id}" }) { RecipeRow(it) { selected = it } }
                item {
                    Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                        when {
                            isLoadingMore -> CircularProgressIndicator()
                            canLoadMore -> OutlinedButton(onClick = { vm.loadMore() }, modifier = Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.load_more_recipes))
                            }
                            else -> Text(stringResource(R.string.no_more_recipes),
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (favorites.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.favorites)) }
                items(favorites, key = { "f_${it.id}" }) { RecipeRow(it) { selected = it } }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    HorizontalDivider(Modifier.padding(top = 8.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun RecipeRow(recipe: Recipe, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        recipe.imageUrl?.let { url ->
            AsyncImage(
                model = url, contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(recipe.title)
            if (recipe.macros.calories > 0) {
                Text("${recipe.macros.calories} kcal · P ${recipe.macros.protein.toInt()} F ${recipe.macros.fat.toInt()} C ${recipe.macros.carbs.toInt()}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeDetail(recipe: Recipe, isFavorite: Boolean, onBack: () -> Unit, onToggleFavorite: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(recipe.title) },
            navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
        )
    }) { padding ->
        val uriHandler = LocalUriHandler.current
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recipe.imageUrl?.let { url ->
                item {
                    AsyncImage(
                        model = url, contentDescription = stringResource(R.string.recipe_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)),
                    )
                }
            }
            item {
                Button(
                    onClick = { uriHandler.openUri(recipe.videoUrl ?: youtubeSearchUrl(recipe.title)) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.recipe_watch_video)) }
            }
            if (recipe.macros.calories > 0) item { MacroSummary(total = recipe.macros, goals = null) }
            item { SectionHeader(stringResource(R.string.ingredients)) }
            items(recipe.ingredients) { Text("• $it") }
            item { SectionHeader(stringResource(R.string.steps)) }
            itemsIndexed(recipe.steps) { i, step -> Text("${i + 1}. $step") }
            item {
                OutlinedButton(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(stringResource(if (isFavorite) R.string.remove_from_favorites else R.string.save_to_favorites))
                }
            }
        }
    }
}
