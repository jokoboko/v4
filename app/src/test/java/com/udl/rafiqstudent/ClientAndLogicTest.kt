package com.udl.rafiqstudent

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.udl.rafiqstudent.data.AppData
import com.udl.rafiqstudent.data.LmdModule
import com.udl.rafiqstudent.data.Slide
import com.udl.rafiqstudent.domain.GeminiClient
import com.udl.rafiqstudent.domain.InventorEngine
import com.udl.rafiqstudent.domain.LmdEngine
import com.udl.rafiqstudent.domain.TextTools
import com.udl.rafiqstudent.ui.screens.Dest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * JVM/Robolectric tests: 8-server routing + key sanitization, prompt-hash
 * cache behavior, local offline engines, and dock lens/page math.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ClientAndLogicTest {

    private lateinit var ctx: Context

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("rafiq_sba_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        GeminiClient.initCache(ctx)
    }

    // ── Key sanitization ────────────────────────────────────────────────

    @Test
    fun sanitizeKey_stripsAllWhitespace() {
        assertEquals("AIzaSyABC123", GeminiClient.sanitizeKey("  AIzaSyABC123\n"))
        assertEquals("gsk_livekey", GeminiClient.sanitizeKey(" gsk_live\tkey "))
        assertEquals("", GeminiClient.sanitizeKey("  \n "))
    }

    // ── Prefix routing ──────────────────────────────────────────────────

    @Test
    fun prefixKeys_resolveToExpectedProviders() {
        val cases = listOf(
            "AIzaSyFakeKey" to "GEMINI",
            "csk-fakeCerebrasKey" to "CEREBRAS",
            "gsk_fakeGroqKey" to "GROQ",
            "nvapi-fakeNvidiaKey" to "NVIDIA",
            "ghp_fakeGithubKey" to "GITHUB",
            "github_pat_fakeToken" to "GITHUB",
            "sk-or-v1-fakeOpenRouterKey" to "OPENROUTER"
        )
        for ((key, expectedId) in cases) {
            val p = GeminiClient.resolveProvider(key, "GEMINI")
            assertEquals("key=$key", expectedId, p.id)
            assertTrue(p.endpoint.startsWith("https://"))
            assertTrue(p.primaryModel.isNotBlank())
            assertTrue(p.fallbackModel.isNotBlank())
            assertTrue(p.getKeyUrl.startsWith("https://"))
        }
        // Leading/trailing whitespace + newlines must not break detection.
        assertEquals("GROQ", GeminiClient.resolveProvider("  gsk_paddedKey\n", "GEMINI").id)
        assertEquals("CEREBRAS", GeminiClient.resolveProvider("\ncsk-paddedKey ", "GEMINI").id)
    }

    @Test
    fun providerEndpoints_matchSpec() {
        assertEquals(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent",
            GeminiClient.providerById("GEMINI").endpoint
        )
        assertEquals("gemini-3.8-flash", GeminiClient.providerById("GEMINI").primaryModel)
        assertEquals("gemini-3.5-flash-lite", GeminiClient.providerById("GEMINI").fallbackModel)
        assertEquals("https://aistudio.google.com/apikey", GeminiClient.providerById("GEMINI").getKeyUrl)

        assertEquals("https://api.cerebras.ai/v1/chat/completions", GeminiClient.providerById("CEREBRAS").endpoint)
        assertEquals("qwen-3-32b", GeminiClient.providerById("CEREBRAS").primaryModel)
        assertEquals("llama-3.3-70b", GeminiClient.providerById("CEREBRAS").fallbackModel)
        assertEquals("https://cloud.cerebras.ai", GeminiClient.providerById("CEREBRAS").getKeyUrl)

        assertEquals("https://api.groq.com/openai/v1/chat/completions", GeminiClient.providerById("GROQ").endpoint)
        assertEquals("llama-3.3-70b-versatile", GeminiClient.providerById("GROQ").primaryModel)
        assertEquals("llama-3.1-8b-instant", GeminiClient.providerById("GROQ").fallbackModel)
        assertEquals("https://console.groq.com/keys", GeminiClient.providerById("GROQ").getKeyUrl)

        assertEquals("https://integrate.api.nvidia.com/v1/chat/completions", GeminiClient.providerById("NVIDIA").endpoint)
        assertEquals("meta/llama-3.3-70b-instruct", GeminiClient.providerById("NVIDIA").primaryModel)
        assertEquals("nvidia/nemotron-3-ultra-550b-a55b", GeminiClient.providerById("NVIDIA").fallbackModel)
        assertEquals("https://build.nvidia.com", GeminiClient.providerById("NVIDIA").getKeyUrl)

        assertEquals("https://models.inference.ai.azure.com/chat/completions", GeminiClient.providerById("GITHUB").endpoint)
        assertEquals("gpt-4o-mini", GeminiClient.providerById("GITHUB").primaryModel)
        assertEquals("Meta-Llama-3.3-70B-Instruct", GeminiClient.providerById("GITHUB").fallbackModel)
        assertEquals("https://github.com/settings/tokens", GeminiClient.providerById("GITHUB").getKeyUrl)

        assertEquals("https://openrouter.ai/api/v1/chat/completions", GeminiClient.providerById("OPENROUTER").endpoint)
        assertEquals("openrouter/free", GeminiClient.providerById("OPENROUTER").primaryModel)
        assertEquals("google/gemma-4-31b-it:free", GeminiClient.providerById("OPENROUTER").fallbackModel)
        assertEquals("https://openrouter.ai/keys", GeminiClient.providerById("OPENROUTER").getKeyUrl)

        assertEquals("https://api.sambanova.ai/v1/chat/completions", GeminiClient.providerById("SAMBANOVA").endpoint)
        assertEquals("Meta-Llama-3.3-70B-Instruct", GeminiClient.providerById("SAMBANOVA").primaryModel)
        assertEquals("DeepSeek-V3.1", GeminiClient.providerById("SAMBANOVA").fallbackModel)
        assertEquals("https://cloud.sambanova.ai", GeminiClient.providerById("SAMBANOVA").getKeyUrl)

        assertEquals("https://api.z.ai/api/paas/v4/chat/completions", GeminiClient.providerById("ZAI").endpoint)
        assertEquals("glm-4.7-flash", GeminiClient.providerById("ZAI").primaryModel)
        assertEquals("glm-4.5-flash", GeminiClient.providerById("ZAI").fallbackModel)
        assertEquals("https://z.ai", GeminiClient.providerById("ZAI").getKeyUrl)
    }

    @Test
    fun selectorFallback_routesPrefixlessKeys() {
        assertEquals("SAMBANOVA", GeminiClient.resolveProvider("someRandomKeyNoPrefix", "SAMBANOVA").id)
        assertEquals("ZAI", GeminiClient.resolveProvider("anotherPlainKey", "ZAI").id)
        assertEquals("GROQ", GeminiClient.resolveProvider("", "GROQ").id)
        assertEquals("NVIDIA", GeminiClient.resolveProvider("   \n ", "NVIDIA").id)
        // A recognized prefix always wins over the selector choice.
        assertEquals("GROQ", GeminiClient.resolveProvider("gsk_whatever", "CEREBRAS").id)
        assertEquals("GEMINI", GeminiClient.resolveProvider("AIzaWhatever", "ZAI").id)
    }

    @Test
    fun providerTable_isComplete() {
        assertEquals(8, GeminiClient.PROVIDERS.size)
        assertEquals(
            setOf("GEMINI", "CEREBRAS", "GROQ", "NVIDIA", "GITHUB", "OPENROUTER", "SAMBANOVA", "ZAI"),
            GeminiClient.PROVIDERS.map { it.id }.toSet()
        )
        for (p in GeminiClient.PROVIDERS) {
            assertTrue(p.id + " primary", p.primaryModel.isNotBlank())
            assertTrue(p.id + " fallback differs", p.primaryModel != p.fallbackModel)
        }
        assertEquals(8, GeminiClient.PROVIDERS.map { it.getKeyUrl }.toSet().size)
    }

    // ── Cache ───────────────────────────────────────────────────────────

    @Test
    fun cacheHit_returnsSeededResponseWithoutNetwork() = runBlocking {
        val key = "AIzaSyCacheProbeKey"
        val prompt = "cache-probe-prompt-unique-1"
        val cacheKey = GeminiClient.cacheKeyFor("GEMINI", GeminiClient.sanitizeKey(key), prompt)
        GeminiClient.cachePut(cacheKey, "CACHED-RESPONSE")
        val outcome = GeminiClient.generateOutcome(key, prompt)
        assertEquals("CACHED-RESPONSE", outcome.text)
        assertNull(outcome.error)
        // A different prompt must miss (verified without any network call).
        val otherKey = GeminiClient.cacheKeyFor("GEMINI", GeminiClient.sanitizeKey(key), "another prompt")
        assertNull(GeminiClient.cacheGet(otherKey))
    }

    @Test
    fun cacheEviction_capsEntries() {
        val prefs = ctx.getSharedPreferences("rafiq_sba_prefs", Context.MODE_PRIVATE)
        for (i in 0 until 151) {
            val k = GeminiClient.cacheKeyFor("GEMINI", "AIzaEvictKey", "evict-prompt-$i")
            GeminiClient.cachePut(k, "response-$i")
        }
        val count = prefs.all.keys.count { it.startsWith("gcache_") }
        assertEquals(150, count)
    }

    // ── Offline engines ─────────────────────────────────────────────────

    @Test
    fun inventorEngine_offlineOutputsNonEmpty() {
        val ideas = InventorEngine.trizIdeas("solar panels", "water pumps")
        assertEquals(3, ideas.size)
        assertTrue(ideas.all { it.isNotBlank() })
        assertTrue(InventorEngine.trizIdeas("", "x").isEmpty())
        val prior = InventorEngine.priorArt("smart water bottle", "agriculture")
        assertTrue(prior.isNotEmpty() && prior.all { it.isNotBlank() })
        val score = InventorEngine.stressScore(2500.0, 25.0, 10.0)
        assertTrue(score in 0.0..100.0)
        assertTrue(InventorEngine.whatIf("gravity").isNotBlank())
        assertEquals(3, InventorEngine.architecture("irrigation", "energy").size)
    }

    @Test
    fun lmdEngine_gpaSchedulerAndDailyHours() {
        val mods = listOf(
            LmdModule(id = "m1", name = "Algo", sem = 1, type = "UEF", coef = 3, credits = 6, td = 14.0, exam = 12.0),
            LmdModule(id = "m2", name = "Physique", sem = 1, type = "UEM", coef = 2, credits = 5, td = 8.0, exam = 9.0)
        )
        val sem = LmdEngine.semester(mods)
        // m1 avg = 14*.4 + 12*.6 = 12.8 ; m2 avg = 8*.4 + 9*.6 = 8.6 ; weighted = (12.8*3 + 8.6*2)/5 = 11.12
        assertEquals(11.12, sem.average, 0.001)
        assertTrue(sem.validated)
        assertEquals(11, sem.totalCredits)
        val targets = LmdEngine.scheduler(mods)
        assertEquals(listOf("m2"), targets.map { it.module.id })
        assertTrue(targets.single().priority > 0.0)
        val hours = LmdEngine.dailyHours(targets, 5.0)
        assertEquals(5.0, hours.sumOf { it.second }, 0.001)
    }

    @Test
    fun slideBuildingAndSerialization_roundTrip() {
        val built = TextTools.buildSlides("عنوان العرض", "طالب اختبار", "أول سطر\nثاني سطر\nثالث سطر")
        assertTrue(built.isNotEmpty())
        assertTrue(built.any { it.bullets.isNotEmpty() || it.title.isNotBlank() })

        val tableSlide = Slide(
            style = 0, title = "جدول",
            bullets = listOf("نقطة"),
            labels = listOf("أ", "ب"),
            values = listOf(1.0, 2.0),
            tableHeaders = listOf("H1", "H2"),
            tableRows = listOf(listOf("1", "2"), listOf("3", "4"))
        )
        val restored = AppData.fromJson(AppData(slides = listOf(tableSlide)).toJson())
        assertEquals(1, restored.slides.size)
        assertEquals(listOf("H1", "H2"), restored.slides[0].tableHeaders)
        assertEquals(listOf(listOf("1", "2"), listOf("3", "4")), restored.slides[0].tableRows)
        assertEquals(listOf("أ", "ب"), restored.slides[0].labels)
        assertEquals(listOf(1.0, 2.0), restored.slides[0].values)
    }

    // ── Dock lens/page math (identical in LTR and RTL) ──────────────────

    @Test
    fun dockLensTarget_plainMultipleOfTabWidth() {
        val w = 80.dp
        assertEquals(0.dp, dockLensTargetDp(-1, w))
        assertEquals(0.dp, dockLensTargetDp(0, w))
        assertEquals(80.dp, dockLensTargetDp(1, w))
        assertEquals(160.dp, dockLensTargetDp(2, w))
        assertEquals(240.dp, dockLensTargetDp(3, w))
    }

    @Test
    fun destPage_mapping() {
        assertEquals(0, destPage(Dest.HOME))
        assertEquals(0, destPage(Dest.INVENTOR))
        assertEquals(0, destPage(Dest.ACADEMIA))
        assertEquals(0, destPage(Dest.INTERNSHIP))
        assertEquals(1, destPage(Dest.PITCH))
        assertEquals(1, destPage(Dest.EXPOSE))
        assertEquals(1, destPage(Dest.MARKET))
        assertEquals(1, destPage(Dest.LOGISTICS))
    }
}
