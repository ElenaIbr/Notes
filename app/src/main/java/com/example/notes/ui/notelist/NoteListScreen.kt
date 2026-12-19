package com.example.notes.ui.notelist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.TextStyle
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
    onConfirmDelete: () -> Unit
) {
    val focus = LocalFocusManager.current
    MaterialTheme(colorScheme = lightColorScheme(primary = Color.Black)) {
        Box(Modifier.fillMaxSize().background(Color.White).background(colorResource(R.color.lavanda))) {
            Column(Modifier.padding(horizontal = 15.dp)) {
                Spacer(Modifier.height(15.dp))
                SearchField(state.query, onSearch)
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    contentPadding = PaddingValues(top = 18.dp, bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalItemSpacing = 6.dp
                ) {
                    items(state.notes, key = { requireNotNull(it.id) }) { note ->
                        NoteCard(
                            note,
                            onOpen = { focus.clearFocus(); onOpen(note) },
                            onDelete = { onRequestDelete(note.id) }
                        )
                    }
                }
            }
            FloatingActionButton(
                onClick = { focus.clearFocus(); onOpen(null) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 32.dp),
                shape = CircleShape,
                containerColor = colorResource(R.color.yellow_color)
            ) {
                Icon(painterResource(R.drawable.ic_add), stringResource(R.string.add_note), Modifier.size(24.dp), tint = Color.Black)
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
    BasicTextField(
        value = query,
        onValueChange = onSearch,
        singleLine = true,
        textStyle = TextStyle(fontSize = 18.sp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        modifier = Modifier.fillMaxWidth().background(Color.White, CircleShape)
            .border(1.dp, Color(0xFFE0E0E0), CircleShape).heightIn(min = 30.dp),
        decorationBox = { input ->
            Row(Modifier.padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_loupe), null, Modifier.size(15.dp))
                Spacer(Modifier.width(10.dp))
                Box {
                    if (query.isEmpty()) {
                        Text(stringResource(R.string.searchHint), color = Color.DarkGray, fontSize = 18.sp)
                    }
                    input()
                }
            }
        }
    )
}

@Composable
private fun DeleteDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onCancel) {
        Surface(color = Color.White) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(stringResource(R.string.delete_dialog), fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
