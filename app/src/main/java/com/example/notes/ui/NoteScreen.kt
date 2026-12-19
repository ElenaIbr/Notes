package com.example.notes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.notes.R

@Composable
internal fun NoteScreen(
    state: NoteState,
    onTitle: (String) -> Unit,
    onBody: (String) -> Unit,
    onEdit: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    onView: (String) -> Unit,
) {
    val editable = state.editing && !state.saving
    val titleFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (editable) titleFocus.requestFocus() }
    MaterialTheme {
        Box(
            Modifier.fillMaxSize()
                .background(Color.White)
                .background(colorResource(R.color.lavanda))
                .safeDrawingPadding()
        ) {
            // Reserve the action row outside the scroll viewport so it cannot cover the caret.
            Column(
                Modifier.fillMaxSize().padding(bottom = 96.dp).verticalScroll(rememberScrollState())
            ) {
                Row(
                    Modifier.padding(top = 10.dp, end = 20.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, enabled = !state.saving) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            stringResource(R.string.back_to_list),
                            Modifier.size(24.dp),
                            tint = Color.Unspecified,
                        )
                    }
                    NoteField(
                        state.title,
                        onTitle,
                        R.string.title,
                        editable,
                        Modifier.focusRequester(titleFocus)
                            .border(1.dp, colorResource(R.color.yellow_color), CircleShape)
                            .padding(15.dp),
                        singleLine = true,
                    )
                }
                state.image?.let { uri -> Attachment(uri, editable, onView, onRemove) }
                NoteField(
                    state.body,
                    onBody,
                    R.string.content,
                    editable,
                    Modifier.padding(10.dp).padding(13.dp),
                )
            }
            Row(
                Modifier.align(Alignment.BottomEnd).padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                NoteAction(
                    R.drawable.ic_baseline_share_24,
                    R.string.share_note,
                    R.color.yellow_color,
                    onShare,
                )
                if (state.editing) {
                    NoteAction(
                        R.drawable.ic_baseline_image_24,
                        R.string.attach_image,
                        R.color.gray,
                    ) {
                        if (!state.saving) onPick()
                    }
                    NoteAction(
                        R.drawable.ic_baseline_save_24,
                        R.string.save_note,
                        R.color.yellow_color,
                        onSave,
                    )
                } else {
                    NoteAction(
                        R.drawable.ic_baseline_edit_24,
                        R.string.edit_note,
                        R.color.gray,
                        onEdit,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteField(
    value: String,
    onChange: (String) -> Unit,
    label: Int,
    enabled: Boolean,
    modifier: Modifier,
    singleLine: Boolean = false,
) {
    val hint = stringResource(label)
    val style = TextStyle(color = colorResource(R.color.textColor), fontSize = 18.sp)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = hint },
        enabled = enabled,
        singleLine = singleLine,
        textStyle = style,
        decorationBox = { input ->
            Box {
                if (value.isEmpty()) Text(hint, style = style, color = Color.Gray)
                input()
            }
        },
    )
}

@Composable
private fun Attachment(
    uri: String,
    editable: Boolean,
    onView: (String) -> Unit,
    onRemove: () -> Unit,
) {
    var loaded by remember(uri) { mutableStateOf<Boolean?>(null) }
    Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(220.dp).padding(15.dp)) {
        AsyncImage(
            model = uri,
            contentDescription = stringResource(R.string.attachment),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clickable(enabled = loaded == true) { onView(uri) },
            onSuccess = { loaded = true },
            onError = { loaded = false },
        )
        if (loaded == false) {
            Text(stringResource(R.string.image_unavailable), Modifier.align(Alignment.Center))
        }
        if (editable) {
            IconButton(onClick = onRemove, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(
                    painterResource(R.drawable.ic_baseline_delete_24),
                    stringResource(R.string.remove_image),
                )
            }
        }
    }
}

@Composable
private fun NoteAction(icon: Int, label: Int, color: Int, onClick: () -> Unit) {
    FloatingActionButton(onClick, shape = CircleShape, containerColor = colorResource(color)) {
        Icon(painterResource(icon), stringResource(label), Modifier.size(24.dp), tint = Color.Black)
    }
}

@Preview(widthDp = 412, heightDp = 450)
@Composable
private fun NotePreview() {
    NoteScreen(NoteState("Weekend", "Book train tickets"), {}, {}, {}, {}, {}, {}, {}, {}, {})
}
