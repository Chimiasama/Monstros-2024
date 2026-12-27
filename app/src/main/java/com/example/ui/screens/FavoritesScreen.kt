package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Monster
import com.example.ui.components.BestiarySearchBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonsterCard

@Composable
fun FavoritesScreen(
    favorites: List<Monster>,
    query: String,
    compactCards: Boolean,
    onQueryChange: (String) -> Unit,
    onMonsterClick: (String) -> Unit,
    onToggleFavorite: (Monster) -> Unit,
    onGoToBestiary: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.TopCenter)
                .testTag("favorites_list")
        ) {
            item(key = "header") {
                Column {
                    Text(
                        text = "Favoritos da Sessão",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Deixe à mão os monstros do seu próximo encontro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "search") {
                BestiarySearchBar(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = "Buscar nos favoritos…"
                )
            }

            if (favorites.isEmpty()) {
                item(key = "empty") {
                    EmptyStatePanel(
                        title = stringResource(R.string.empty_favorites_title),
                        hint = stringResource(R.string.empty_favorites_hint),
                        actionLabel = "Explorar bestiário",
                        onAction = onGoToBestiary
                    )
                }
            } else {
                items(favorites, key = { it.id }) { monster ->
                    MonsterCard(
                        monster = monster,
                        compact = compactCards,
                        onClick = { onMonsterClick(monster.id) },
                        onToggleFavorite = { onToggleFavorite(monster) }
                    )
                }
            }
        }
    }
}
