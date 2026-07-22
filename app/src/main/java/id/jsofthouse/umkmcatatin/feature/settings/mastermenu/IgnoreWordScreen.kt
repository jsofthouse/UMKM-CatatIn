package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.jsofthouse.umkmcatatin.domain.model.IgnoreWord
import id.jsofthouse.umkmcatatin.ui.component.TopToast
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

@Composable
fun IgnoreWordScreen(
    modifier: Modifier = Modifier,
    viewModel: IgnoreWordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
        ) {
            item {
                Text(
                    text = "Kata-kata ini dibuang parser sebelum mencocokkan teks WA ke menu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.newWord,
                        onValueChange = viewModel::onNewWordChange,
                        placeholder = { Text("mis. kak, dong") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::addWord) { Text("Tambah") }
                }
            }

            items(uiState.words, key = { it.id }) { word ->
                IgnoreWordRow(
                    word = word,
                    onDelete = { viewModel.deleteWord(word) },
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        TopToast(message = uiState.toast)
    }
}

@Composable
private fun IgnoreWordRow(word: IgnoreWord, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val ext = UmkmTheme.extendedColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = word.word, style = MaterialTheme.typography.bodyMedium)
            if (word.isDefault) {
                Text(
                    text = "Default",
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .background(ext.neutralChipBg, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.neutralChipFg
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Close, contentDescription = "Hapus kata")
        }
    }
}
