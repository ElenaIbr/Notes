package com.example.notes.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.notes.R
import com.example.notes.app.MyApplication
import com.example.notes.utilits.IntentConstants

class NoteActivity : ComponentActivity() {
    private val model by
        viewModels<NoteViewModel> {
            viewModelFactory {
                initializer {
                    NoteViewModel(
                        (application as MyApplication).noteRepository,
                        createSavedStateHandle(),
                    )
                }
            }
        }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) attach(uri)
        }

    private fun attach(uri: Uri) {
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            model.changeImage(uri.toString())
        } catch (_: SecurityException) {
            Toast.makeText(this, R.string.image_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableLightEdgeToEdge()
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            BackHandler(enabled = state.saving) {}
            LaunchedEffect(state.result) {
                val result = state.result ?: return@LaunchedEffect
                val message =
                    when (result) {
                        SaveResult.CREATED -> R.string.note_created
                        SaveResult.UPDATED -> R.string.note_updated
                        SaveResult.FAILED -> R.string.save_failed
                    }
                Toast.makeText(this@NoteActivity, message, Toast.LENGTH_SHORT).show()
                model.resultShown()
                if (result == SaveResult.CREATED) finish()
            }
            NoteScreen(
                state = state,
                onTitle = model::changeTitle,
                onBody = model::changeBody,
                onEdit = model::edit,
                onSave = model::save,
                onBack = { finish() },
                onShare = {
                    startActivity(
                        Intent.createChooser(
                            shareIntent(state.body),
                            getString(R.string.share_note),
                        )
                    )
                },
                onPick = { pickImage.launch(arrayOf("image/*")) },
                onRemove = { model.changeImage(null) },
                onView = { uri ->
                    startActivity(
                        Intent(this, ImageActivity::class.java)
                            .putExtra(IntentConstants.URI_KEY, uri)
                    )
                },
            )
        }
    }
}

internal fun shareIntent(body: String) =
    Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
