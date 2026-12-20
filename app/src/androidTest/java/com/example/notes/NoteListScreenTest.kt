package com.example.notes

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.notes.database.DbHelper
import com.example.notes.model.Note
import com.example.notes.repository.SQLiteNoteRepository
import com.example.notes.ui.notelist.NoteListScreen
import com.example.notes.ui.notelist.NoteListViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NoteListScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun searchOpenCancelAndConfirmDeletion() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        DbHelper(context, name = null).use { helper ->
            val repository = SQLiteNoteRepository(helper)
            repository.save(Note("Travel", "Train", "today", "content://photos/1"))
            repository.save(Note("Work", "Travel", "today", "null"))
            val model = NoteListViewModel(repository)
            val opened = mutableListOf<Note?>()
            compose.setContent {
                NoteListScreen(
                    model.state.collectAsState().value,
                    model::search,
                    { opened.add(it) },
                    model::requestDelete,
                    model::confirmDelete,
                )
            }
            compose.runOnIdle { model.search("") }
            compose.waitUntil(5000) { model.state.value.notes.size == 2 }
            compose.onNodeWithContentDescription("Add note").performClick()
            compose.onNode(hasSetTextAction()).performTextInput("rav")
            compose.waitUntil(5000) { model.state.value.notes.size == 1 }
            compose.onNodeWithText("Work").assertDoesNotExist()
            // The test URI has no provider. A failed thumbnail must leave the card usable.
            compose.waitUntil(5000) {
                compose.onAllNodesWithText("Image unavailable").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText("Image unavailable").assertIsDisplayed()
            val card = compose.onNodeWithText("Travel")
            card.performClick()
            assertEquals(listOf(null, repository.notes("Travel").single()), opened)
            card.performTouchInput { swipeRight() }
            compose.onNodeWithText("Cancel").performClick()
            card.assertIsDisplayed()
            assertEquals(2, repository.notes().size)
            card.performTouchInput { swipeRight() }
            compose.onNodeWithText("Yes").performClick()
            compose.waitUntil(5000) { model.state.value.notes.isEmpty() }
            assertEquals("Work", repository.notes().single().title)
        }
    }
}
