package com.example.notes.ui.notelist

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notes.R
import com.example.notes.model.Note

@Composable
internal fun NoteCard(note: Note, onOpen: () -> Unit, onDelete: () -> Unit) {
    val swipe = rememberSwipeToDismissBoxState()
    val deleteLabel = stringResource(R.string.delete_note)
    // Swiping only requests confirmation. Reset the card even if the dialog is cancelled.
    LaunchedEffect(swipe.currentValue) {
        if (swipe.currentValue == SwipeToDismissBoxValue.StartToEnd) {
            onDelete()
            swipe.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
    SwipeToDismissBox(
        state = swipe,
        enableDismissFromEndToStart = false,
        backgroundContent = {}
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colorResource(R.color.yellow),
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().semantics {
                customActions = listOf(CustomAccessibilityAction(deleteLabel) {
                    onDelete()
                    true
                })
            }
        ) {
            Column(Modifier.clickable(onClick = onOpen).padding(10.dp, 10.dp, 10.dp, 5.dp)) {
                Text(note.title, maxLines = 1, fontSize = 18.sp, lineHeight = 24.sp)
                Spacer(Modifier.height(5.dp))
                Text(
                    note.dec, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = colorResource(R.color.gray), fontSize = 16.sp, lineHeight = 21.sp
                )
                if (note.uri.contains("content")) {
                    Image(
                        painterResource(R.drawable.ic_baseline_attach_file_24),
                        stringResource(R.string.attachment), Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                Text(
                    note.time, Modifier.align(Alignment.End).padding(top = 5.dp, end = 2.dp),
                    color = colorResource(R.color.dark_gray), fontSize = 10.sp,
                    lineHeight = 13.sp, fontStyle = FontStyle.Italic
                )
            }
        }
    }
}
