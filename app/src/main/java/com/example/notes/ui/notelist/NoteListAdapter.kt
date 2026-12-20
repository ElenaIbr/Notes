package com.example.notes.ui.notelist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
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
    SwipeToDismissBox(state = swipe, enableDismissFromEndToStart = false, backgroundContent = {}) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colorResource(R.color.yellow),
            border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.1f)),
            modifier =
                Modifier.fillMaxWidth().semantics {
                    customActions =
                        listOf(
                            CustomAccessibilityAction(deleteLabel) {
                                onDelete()
                                true
                            }
                        )
                },
        ) {
            Column(Modifier.clickable(onClick = onOpen).padding(10.dp, 10.dp, 10.dp, 5.dp)) {
                Text(
                    note.title.ifEmpty { stringResource(R.string.empty_title) },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    note.dec.ifEmpty { stringResource(R.string.empty_description) },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    color = colorResource(R.color.gray),
                )
                if (note.uri.startsWith("content://")) {
                    AttachmentThumbnail(note.uri)
                }
                Text(
                    note.time,
                    Modifier.align(Alignment.End).padding(top = 5.dp, end = 2.dp),
                    color = colorResource(R.color.dark_gray),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontStyle = FontStyle.Italic,
                )
            }
        }
    }
}

@Composable
private fun AttachmentThumbnail(uri: String) {
    val context = LocalContext.current
    val request =
        remember(context, uri) {
            ImageRequest.Builder(context)
                .data(uri)
                // Bound both decoded dimensions even for panoramas. Crop only when drawing.
                .size(640, 384)
                .scale(Scale.FIT)
                .build()
        }
    var unavailable by remember(uri) { mutableStateOf(false) }
    Spacer(Modifier.height(6.dp))
    if (unavailable) {
        Text(
            stringResource(R.string.image_unavailable),
            color = colorResource(R.color.dark_gray),
            style = MaterialTheme.typography.bodySmall,
        )
    } else {
        AsyncImage(
            model = request,
            contentDescription = stringResource(R.string.attachment),
            modifier = Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Crop,
            onError = { unavailable = true },
        )
    }
}
