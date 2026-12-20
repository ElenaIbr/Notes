package com.example.notes

import android.content.Intent
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.example.notes.app.MyApplication
import com.example.notes.app.NoteSaveQueue
import com.example.notes.database.DbHelper
import com.example.notes.model.Note
import com.example.notes.repository.SQLiteNoteRepository
import com.example.notes.ui.*
import com.example.notes.ui.notelist.MainActivity
import com.example.notes.utilits.IntentConstants
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

private fun NoteSaveQueue.drain() = runBlocking(Dispatchers.Main) { awaitPending() }

class NoteActivityTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val app = ApplicationProvider.getApplicationContext<MyApplication>()
    private val title = UUID.randomUUID().toString().take(20)

    @org.junit.After
    fun removeFixture() {
        app.noteSaves.drain()
        app.noteRepository
            .notes(title)
            .filter { it.title == title }
            .forEach { app.noteRepository.delete(requireNotNull(it.id)) }
    }

    @Test
    fun systemBackFromNewDraftRefreshesListAfterInsert() {
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNodeWithContentDescription("Add note").performClick()
            compose.waitUntil(5000) {
                compose.onAllNodesWithContentDescription("Title").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithContentDescription("Title").performTextInput(title)
            Espresso.closeSoftKeyboard()
            Espresso.pressBack()
            compose.waitUntil(5000) {
                compose
                    .onAllNodesWithContentDescription("Add note")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            compose.onNodeWithText(title).assertIsDisplayed()
            assertEquals(1, app.noteRepository.notes(title).size)
        }
    }

    @Test
    fun backgroundRecreationAndBackKeepOneNote() {
        ActivityScenario.launch(NoteActivity::class.java).use { scenario ->
            compose.onNodeWithContentDescription("Save note").assertDoesNotExist()
            compose.onNodeWithContentDescription("Title").performTextInput(title + "x")
            compose.onNodeWithContentDescription("Text").performTextInput("one\ntwo")
            scenario.moveToState(Lifecycle.State.CREATED)
            app.noteSaves.drain()
            val first = app.noteRepository.notes(title).single()
            assertEquals(title, first.title)
            assertEquals("one\ntwo", first.dec)
            scenario.moveToState(Lifecycle.State.RESUMED)
            scenario.recreate()
            compose.onNodeWithText(title).assertIsDisplayed()
            compose.onNodeWithContentDescription("Text").performTextReplacement("after resume")
            compose.onNodeWithContentDescription("Back to notes").performClick()
            compose.waitUntil(5000) { scenario.state == Lifecycle.State.DESTROYED }
            app.noteSaves.drain()
            val last = app.noteRepository.notes(title).single()
            assertEquals(first.id, last.id)
            assertEquals("after resume", last.dec)
        }
    }

    @Test
    fun openingViewerSavesPendingEditWithImage() {
        val uri = "android.resource://${app.packageName}/drawable/dog3"
        val id = app.noteRepository.save(Note(title, "before", "today", uri))
        val intent =
            Intent(app, NoteActivity::class.java).apply {
                putExtra(IntentConstants.ID_KEY, id)
                putExtra(IntentConstants.TITLE_KEY, title)
                putExtra(IntentConstants.DES_KEY, "before")
                putExtra(IntentConstants.URI_KEY, uri)
            }
        ActivityScenario.launch<NoteActivity>(intent).use { scenario ->
            compose.onNodeWithContentDescription("Edit note").performClick()
            compose.onNodeWithContentDescription("Text").performTextReplacement("before viewer")
            compose.waitUntil(5000) {
                compose
                    .onAllNodes(hasContentDescription("Image attached") and isEnabled())
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            compose.onNodeWithContentDescription("Image attached").performClick()
            compose.waitUntil(5000) { scenario.state == Lifecycle.State.CREATED }
            app.noteSaves.drain()
            val saved = app.noteRepository.notes(title).single()
            assertEquals(id, saved.id)
            assertEquals("before viewer", saved.dec)
            assertEquals(uri, saved.uri)
            Espresso.pressBack()
            compose.onNodeWithContentDescription("Remove image").assertIsDisplayed()
        }
    }
}

class NoteEditorTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun emptyDraftAndRepeatedPausesDoNotInsertDuplicates() {
        DbHelper(context, name = null).use { helper ->
            val repository = SQLiteNoteRepository(helper)
            val handle = SavedStateHandle()
            val draft = NoteViewModel(repository, handle)
            val queue = NoteSaveQueue()
            fun pause() = draft.savePending(queue) { fail("Unexpected save failure") }
            compose.runOnIdle {
                pause()
                draft.changeTitle("  ")
                pause()
            }
            queue.drain()
            assertTrue(repository.notes().isEmpty())
            compose.runOnIdle {
                draft.changeImage("content://photos/1")
                pause()
                pause()
                draft.changeImage("content://photos/2")
                pause()
            }
            queue.drain()
            val row = repository.notes().single()
            assertEquals(row.id, handle.get<Int>(IntentConstants.ID_KEY))
            assertEquals("content://photos/2", row.uri)
            compose.runOnIdle {
                draft.changeBody("Body")
                draft.changeImage(null)
                pause()
            }
            queue.drain()
            assertEquals(
                row.copy(dec = "Body", uri = "null", time = repository.notes().single().time),
                repository.notes().single(),
            )
        }
    }

    @Test
    fun previewOpensAndUnavailableAttachmentCanBeRemoved() {
        DbHelper(context, name = null).use { helper ->
            val uri = "android.resource://${context.packageName}/${R.drawable.dog3}"
            val editor =
                NoteViewModel(
                    SQLiteNoteRepository(helper),
                    SavedStateHandle(
                        mapOf(IntentConstants.ID_KEY to 4, IntentConstants.URI_KEY to uri)
                    ),
                )
            var opened: String? = null
            compose.setContent {
                NoteScreen(
                    editor.state.collectAsState().value,
                    editor::changeTitle,
                    editor::changeBody,
                    editor::edit,
                    {},
                    {},
                    {},
                    { editor.changeImage(null) },
                    { opened = it },
                )
            }
            compose.waitUntil(5000) {
                compose
                    .onAllNodes(hasContentDescription("Image attached") and isEnabled())
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            compose.onNodeWithContentDescription("Image attached").performClick()
            assertEquals(uri, opened)
            compose.onNodeWithContentDescription("Edit note").performClick()
            compose.runOnIdle { editor.changeImage("content://missing.provider/1") }
            compose.waitUntil(5000) {
                compose.onAllNodesWithText("Image unavailable").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithContentDescription("Remove image").performClick()
            compose.onNodeWithContentDescription("Image attached").assertDoesNotExist()
        }
    }

    @Test
    fun sharesOnlyBody() {
        val intent = shareIntent("Body")
        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("text/plain", intent.type)
        assertEquals("Body", intent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals(setOf(Intent.EXTRA_TEXT), intent.extras!!.keySet())
    }
}
