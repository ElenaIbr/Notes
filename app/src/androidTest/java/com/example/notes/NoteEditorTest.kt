package com.example.notes

import android.content.Intent
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.example.notes.database.DbHelper
import com.example.notes.repository.SQLiteNoteRepository
import com.example.notes.ui.*
import com.example.notes.utilits.IntentConstants
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class NoteActivityTest {
    @get:Rule val compose = createAndroidComposeRule<NoteActivity>()

    @Test
    fun draftSurvivesRecreationAndTitleIsLimited() {
        compose.onNodeWithContentDescription("Title").performTextInput("123456789012345678901")
        compose.onNodeWithContentDescription("Text").performTextInput("one\ntwo")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("12345678901234567890").assertIsDisplayed()
        compose.onNodeWithText("one\ntwo").assertIsDisplayed()
        compose.onNodeWithContentDescription("Save note").assertIsDisplayed()
    }
}

class NoteEditorTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun savesOnceAndUpdatesSameRowWithReplacementAndRemoval() {
        DbHelper(context, name = null).use { helper ->
            val repository = SQLiteNoteRepository(helper)
            val draft = NoteViewModel(repository, SavedStateHandle())
            compose.runOnIdle {
                draft.changeBody("Body")
                draft.changeImage("content://photos/1")
                draft.save()
                draft.save()
            }
            compose.waitUntil(5000) { draft.state.value.result == SaveResult.CREATED }
            val row = repository.notes().single()
            assertEquals("content://photos/1", row.uri)
            val handle =
                SavedStateHandle(
                    mapOf(
                        IntentConstants.ID_KEY to row.id,
                        IntentConstants.TITLE_KEY to row.title,
                        IntentConstants.DES_KEY to row.dec,
                        IntentConstants.URI_KEY to row.uri,
                    )
                )
            val editor = NoteViewModel(repository, handle)
            assertFalse(editor.state.value.editing)
            compose.runOnIdle {
                editor.edit()
                editor.changeTitle("Updated")
                editor.changeImage("content://photos/2")
                editor.save()
            }
            compose.waitUntil(5000) { editor.state.value.result == SaveResult.UPDATED }
            val updated = repository.notes().single()
            assertEquals(row.id, updated.id)
            assertEquals("Updated", updated.title)
            assertEquals("Body", updated.dec)
            assertEquals("content://photos/2", updated.uri)
            assertFalse(editor.state.value.editing)
            compose.runOnIdle {
                editor.resultShown()
                editor.edit()
                editor.changeImage(null)
                editor.save()
            }
            compose.waitUntil(5000) { editor.state.value.result == SaveResult.UPDATED }
            assertEquals("null", repository.notes().single().uri)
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
                    editor::save,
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
