package com.udl.rafiqstudent

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onParent
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.data.UdlDataset
import com.udl.rafiqstudent.domain.GeminiClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Robolectric Compose UI tests: first-launch mode gate, the 8-server
 * selector dialog (endpoint badge switching), the manual-specialty
 * competence test, and RTL dock tab synchronization.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class AppUiFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var state: AppState

    @Before
    fun setUp() {
        val ctx: Context = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("rafiq_sba_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        GeminiClient.initCache(ctx)
        state = AppState(ctx)
    }

    /** Taps the clickable container that owns a node with [text]. */
    private fun tapNodeWithText(text: String) {
        // Unmerged tree: under Robolectric the merged tree can absorb the
        // clickable Row into a parent in later tests (clickables=0 merged
        // vs 1 unmerged). The unmerged tree always sees the real button.
        val matcher = hasClickAction() and hasAnyDescendant(hasText(text))
        val clickables = composeRule.onAllNodes(matcher, useUnmergedTree = true)
            .fetchSemanticsNodes().size
        if (clickables != 1) {
            val allText = composeRule.onAllNodesWithText(text).fetchSemanticsNodes().size
            throw AssertionError("tapProbe text='$text' clickables=$clickables textNodes=$allText")
        }
        composeRule.onNode(matcher, useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
    }

    /** Passes the first-launch gate in Offline mode and lands on the workspace. */
    private fun enterWorkspaceOffline() {
        composeRule.setContent { RafiqApp(state) }
        composeRule.waitForIdle()
        tapNodeWithText("ابدأ أوفلاين")
    }

    @Test
    fun firstLaunch_modeGateShown_thenOfflineEntersWorkspace() {
        composeRule.setContent { RafiqApp(state) }
        assertFalse(state.hasConfiguredMode)
        composeRule.onNodeWithText("اختر وضع تشغيل التطبيق").assertExists()
        tapNodeWithText("ابدأ أوفلاين")
        assertTrue(state.hasConfiguredMode)
        assertFalse(state.isOnlineMode)
        composeRule.onNodeWithText("اختر وضع تشغيل التطبيق").assertDoesNotExist()
        composeRule.onNodeWithText("الرئيسية").assertExists()
    }

    @Test
    fun providerSelector_changingChipUpdatesEndpointBadge() {
        enterWorkspaceOffline()
        // Open the mode/key sheet from the top-bar cloud button.
        composeRule.onNode(
            hasClickAction() and hasAnyDescendant(hasContentDescription("إعدادات الوضع والمفتاح")),
            useUnmergedTree = true
        ).performClick()
        composeRule.waitForIdle()

        fun tapChip(label: String) {
            val matcher = hasClickAction() and hasAnyDescendant(hasText(label))
            val clickables = composeRule.onAllNodes(matcher, useUnmergedTree = true)
                .fetchSemanticsNodes().size
            if (clickables != 1) {
                throw AssertionError("chipProbe label='$label' clickables=$clickables")
            }
            composeRule.onNode(matcher, useUnmergedTree = true)
                .performScrollTo().performClick()
            composeRule.waitForIdle()
        }

        tapChip("Groq")
        assertEquals("GROQ", state.selectedApiProvider)
        composeRule.onNodeWithText("api.groq.com", substring = true).assertExists()

        tapChip("Cerebras")
        assertEquals("CEREBRAS", state.selectedApiProvider)
        composeRule.onNodeWithText("api.cerebras.ai", substring = true).assertExists()

        tapChip("GitHub")
        assertEquals("GITHUB", state.selectedApiProvider)
        composeRule.onNodeWithText("models.inference.ai.azure.com", substring = true).assertExists()

        tapChip("Gemini")
        assertEquals("GEMINI", state.selectedApiProvider)
        composeRule.onNodeWithText("generativelanguage.googleapis.com", substring = true).assertExists()
    }

    @Test
    fun competenceTest_manualSpecialty_enablesStartWithoutPresetChips() {
        // The competence flow is Online-only (AI-generated questions; in
        // Offline mode the setup branch shows a "requires online" card and
        // no start button at all). Enter the workspace in Online mode with
        // a dummy key instead of going through the first-launch gate.
        assertTrue(state.setOnlineMode("AIzaFakeKeyForUiTest"))
        composeRule.setContent { RafiqApp(state) }
        composeRule.waitForIdle()
        tapNodeWithText("التربصات")
        composeRule.onNodeWithText("التربصات والكفاءات").assertExists()
        tapNodeWithText("ابدأ • Start")
        tapNodeWithText("اختبار الكفاءة")

        fun awaitCond(name: String, cond: () -> Boolean) {
            try {
                composeRule.waitUntil(timeoutMillis = 10_000) { cond() }
            } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
                throw AssertionError("awaitCond[$name] timed out")
            }
        }
        // The pager/tab-switch composition can lag under Robolectric: wait
        // until the competence form (field) is actually composed.
        awaitCond("fieldExists") {
            composeRule.onAllNodesWithTag("specialtyField", useUnmergedTree = true)
                .fetchSemanticsNodes().size == 1
        }
        // Manual free-text specialty field; no preset suggestion chips.
        composeRule.onNodeWithTag("specialtyField", useUnmergedTree = true).assertExists()
        for (track in UdlDataset.trackNames) {
            val legacyChip = track.first.substringBefore("(").trim()
            if (legacyChip.length > 3) {
                composeRule.onAllNodesWithText(legacyChip).assertCountEquals(0)
            }
        }

        fun startBtnHasOnClick(): Boolean {
            val nodes = composeRule.onAllNodesWithTag("startCompetenceBtn", useUnmergedTree = true)
                .fetchSemanticsNodes()
            return nodes.size == 1 && nodes[0].config.contains(SemanticsActions.OnClick)
        }
        // Disabled start button: composed, but no OnClick action while the
        // specialty is blank (poll: composition timing varies under Robolectric).
        // TEMP PROBE: dump button/field/state facts, then fail with them.
        val btnNodes = composeRule.onAllNodesWithTag("startCompetenceBtn", useUnmergedTree = true)
            .fetchSemanticsNodes()
        val btnCfg = btnNodes.firstOrNull()?.config
        val fieldText = try {
            composeRule.onNodeWithTag("specialtyField", useUnmergedTree = true).fetchSemanticsNode()
                .config[SemanticsProperties.EditableText].text
        } catch (e: Exception) { "<err:${e.javaClass.simpleName}>" }
        throw AssertionError(
            "btnProbe2 online=${state.isOnlineMode} dSpec='${state.data.specialty}' field='$fieldText' " +
            "btnCount=${btnNodes.size} onClick=${btnCfg?.contains(SemanticsActions.OnClick)} " +
            "disabled=${btnCfg?.contains(SemanticsProperties.Disabled)}"
        )
        composeRule.onNodeWithTag("specialtyField", useUnmergedTree = true)
            .performTextReplacement("إدارة الموارد البشرية")
        // Typing the specialty enables Start (button gains its OnClick action).
        awaitCond("startEnabled") { startBtnHasOnClick() }
    }

    @Test
    fun rtlDockTabs_activeTabAndOverviewStayInSync() {
        enterWorkspaceOffline()
        assertEquals("ar", state.data.lang) // Arabic default => RTL layout direction

        // Selected semantics lives on the clickable tab Column itself; in the
        // merged tree onParent() overshoots to the dock Row. Poll the unmerged
        // tree until the tab reports Selected=true (pager animates async).
        fun awaitDockSelected(label: String) {
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodes(
                    hasClickAction() and hasAnyDescendant(hasText(label)),
                    useUnmergedTree = true
                ).fetchSemanticsNodes().any {
                    it.config.contains(SemanticsProperties.Selected) &&
                        it.config[SemanticsProperties.Selected]
                }
            }
        }
        fun awaitTextExists(text: String) {
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(text).assertExists()
        }

        tapNodeWithText("الأكاديميا")
        awaitDockSelected("الأكاديميا")
        awaitTextExists("الحقيبة الأكاديمية")

        // Reach dock page 2 via its pagination dot, then navigate in RTL.
        composeRule.onNodeWithTag("dockPage1", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()

        tapNodeWithText("مُعرِض")
        awaitDockSelected("مُعرِض")
        awaitTextExists("مُعرِض — صانع العروض")

        tapNodeWithText("السوق")
        awaitDockSelected("السوق")
        awaitTextExists("السوق والمحفظة الرقمية")
    }
}
