package com.example.notes.ui.notelist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.notes.R
import com.example.notes.model.Note

@Composable
internal fun NoteListScreen(
    state: NoteListState,
    onSearch: (String) -> Unit,
    onOpen: (Note?) -> Unit,
    onRequestDelete: (Int?) -> Unit,
    onConfirmDelete: () -> Unit,
) {
    val focus = LocalFocusManager.current

    MaterialTheme(colorScheme = lightColorScheme(primary = Color.Black)) {
        Box(
            Modifier.fillMaxSize()
                .background(Color.White)
                .background(colorResource(R.color.lavanda))
        ) {
            Column(
                Modifier.windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        )
                    )
                    .padding(horizontal = 15.dp)
            ) {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier =
                        Modifier.fillMaxSize()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                                )
                            ),
                    contentPadding =
                        PaddingValues(
                            start = 15.dp,
                            end = 15.dp,
                            top = 24.dp,
                            bottom =
                                100.dp +
                                    WindowInsets.safeDrawing
                                        .asPaddingValues()
                                        .calculateBottomPadding(),
                        ),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalItemSpacing = 6.dp,
                ) {
                    item(key = "header", span = StaggeredGridItemSpan.FullLine) {
                        Text(
                            text = "Notes",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 14.dp),
                        )
                    }

                    item(key = "search", span = StaggeredGridItemSpan.FullLine) {
                        Box(Modifier.padding(bottom = 12.dp)) { SearchField(state.query, onSearch) }
                    }

                    items(items = state.notes, key = { requireNotNull(it.id) }) { note ->
                        NoteCard(
                            note,
                            onOpen = {
                                focus.clearFocus()
                                onOpen(note)
                            },
                            onDelete = { onRequestDelete(note.id) },
                        )
                    }
                }
            }
            FloatingActionButton(
                onClick = {
                    focus.clearFocus()
                    onOpen(null)
                },
                modifier =
                    Modifier.align(Alignment.BottomEnd)
                        .safeDrawingPadding()
                        .padding(end = 20.dp, bottom = 32.dp)
                        .size(56.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = colorResource(R.color.yellow_color),
                contentColor = Color.Black,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.add_note),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        if (state.pendingDelete != null) {
            DeleteDialog(onCancel = { onRequestDelete(null) }, onConfirm = onConfirmDelete)
        }
    }
}

@Composable
private fun SearchField(query: String, onSearch: (String) -> Unit) {
    val focus = LocalFocusManager.current
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)

    BasicTextField(
        value = query,
        onValueChange = onSearch,
        singleLine = true,
        textStyle =
            MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .background(Color.White, shape)
                .border(1.dp, Color(0xFFE0E0E0), shape),
        decorationBox = { input ->
            Row(
                modifier =
                    Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_loupe),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(Modifier.width(12.dp))

                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.searchHint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    input()
                }

                Spacer(Modifier.width(12.dp))

                if (query.isNotEmpty()) {
                    IconButton(onClick = { onSearch("") }) {
                        Icon(
                            painter =
                                painterResource(android.R.drawable.ic_menu_close_clear_cancel),
                            contentDescription = "Clear search",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun DeleteDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onCancel) {
        Surface(color = Color.White) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    stringResource(R.string.delete_dialog),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
                Image(painterResource(R.drawable.dog3), null, Modifier.size(80.dp))
                Row {
                    TextButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.cancel), fontSize = 18.sp)
                    }
                    TextButton(onClick = onConfirm, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.yes), fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Preview(widthDp = 412, heightDp = 500)
@Composable
private fun NoteListPreview() {
    val note = Note("Weekend", "Book train tickets", "19/12 10:30", "null", 1)
    val notes = listOf(note, note.copy(id = 2, uri = "content://photo"), note.copy(id = 3))
    NoteListScreen(NoteListState(notes = notes), {}, {}, {}, {})
}
