package uz.tatarcha.organamiz.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import uz.tatarcha.organamiz.R
import uz.tatarcha.organamiz.data.Direction
import uz.tatarcha.organamiz.data.Entry
import uz.tatarcha.organamiz.data.search

@Composable
fun DictionaryScreen(dictionary: Map<Direction, List<Entry>>) {
    var direction by rememberSaveable { mutableStateOf(Direction.UzbekToTatar) }
    var query by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf<Entry?>(null) }
    val entries = remember(direction, query) { search(dictionary.getValue(direction), query) }
    val listState = rememberLazyListState()
    val uzbekFirst = direction == Direction.UzbekToTatar

    Column(Modifier.fillMaxSize().imePadding().padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
        Button(
            onClick = {
                direction = if (uzbekFirst) Direction.TatarToUzbek else Direction.UzbekToTatar
                query = ""
                listState.requestScrollToItem(0)
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(stringResource(if (uzbekFirst) R.string.uz_to_tt else R.string.tt_to_uz))
        }
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                listState.requestScrollToItem(0)
            },
            placeholder = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        )
        if (entries.isEmpty()) {
            Text(
                stringResource(R.string.nothing_found),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp),
            )
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(entries, key = { it.source }) { entry ->
                ElevatedCard(
                    onClick = { selected = entry },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ),
                ) {
                    Text(entry.source, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }

    selected?.let { entry ->
        val source = if (uzbekFirst) R.string.uzbek_value else R.string.tatar_value
        val target = if (uzbekFirst) R.string.tatar_value else R.string.uzbek_value
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(stringResource(source, entry.source)) },
            text = { Text(stringResource(target, entry.translations), style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton(onClick = { selected = null }) { Text(stringResource(R.string.ok)) } },
        )
    }
}
