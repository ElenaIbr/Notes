package com.example.notes.ui.notelist

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.notes.R
import com.example.notes.app.MyApplication
import com.example.notes.model.Note
import com.example.notes.ui.NoteActivity
import com.example.notes.ui.enableLightEdgeToEdge
import com.example.notes.utilits.IntentConstants
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val model by
        viewModels<NoteListViewModel> {
            viewModelFactory {
                initializer { NoteListViewModel((application as MyApplication).noteRepository) }
            }
        }

    private val editor =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            lifecycleScope.launch {
                (application as MyApplication).noteSaves.awaitPending()
                model.search("")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableLightEdgeToEdge()
        model.search(model.state.value.query)
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            if (state.deleted) {
                LaunchedEffect(Unit) {
                    Toast.makeText(this@MainActivity, R.string.delete, Toast.LENGTH_SHORT).show()
                    model.messageShown()
                }
            }
            NoteListScreen(
                state,
                model::search,
                ::openEditor,
                model::requestDelete,
                model::confirmDelete,
            )
        }
    }

    private fun openEditor(note: Note?) {
        val intent = Intent(this, NoteActivity::class.java)
        if (note != null) {
            intent.putExtra(IntentConstants.TITLE_KEY, note.title)
            intent.putExtra(IntentConstants.DES_KEY, note.dec)
            intent.putExtra(IntentConstants.ID_KEY, requireNotNull(note.id))
            intent.putExtra(IntentConstants.URI_KEY, note.uri)
        }
        editor.launch(intent)
    }
}
