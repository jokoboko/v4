package com.udl.rafiqstudent.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

// ─────────────────────────────────────────────────────────────
//  Enums
// ─────────────────────────────────────────────────────────────

enum class AppLang(val code: String, val label: String, val rtl: Boolean) {
    AR("ar", "العربية", true),
    FR("fr", "Français", false),
    EN("en", "English", false);

    companion object {
        fun from(code: String): AppLang = values().firstOrNull { it.code == code } ?: AR
    }
}

enum class AppRole(val ar: String, val fr: String, val en: String, val emoji: String) {
    STUDENT("طالب", "Étudiant", "Student", "🎓"),
    SUPERVISOR("أستاذ مشرف", "Encadreur", "Supervisor", "👨‍🏫"),
    COMPANY("مؤسسة اقتصادية", "Entreprise", "Company", "🏢"),
    COMMITTEE("لجنة القرار 1275", "Comité 1275", "Committee 1275", "⚖️");

    fun label(lang: AppLang): String = when (lang) {
        AppLang.AR -> ar
        AppLang.FR -> fr
        AppLang.EN -> en
    }

    companion object {
        fun from(name: String): AppRole = values().firstOrNull { it.name == name } ?: STUDENT
    }
}

enum class FacilityCategory(val ar: String, val fr: String, val en: String) {
    FACULTY("كليات", "Facultés", "Faculties"),
    RESIDENCE("إقامات", "Résidences", "Residences"),
    VITAL("مرافق حيوية", "Services", "Services")
}

// ─────────────────────────────────────────────────────────────
//  Domain models
// ─────────────────────────────────────────────────────────────

data class Facility(
    val id: Int,
    val nameAr: String,
    val nameFr: String,
    val category: FacilityCategory,
    val place: String,
    val lat: Double,
    val lng: Double,
    val tram: String
)

data class TramStation(val nameAr: String, val nameFr: String, val note: String)

data class Commune(val nameAr: String, val nameFr: String, val km: Int)

data class LmdModule(
    val id: String,
    val name: String,
    val sem: Int,
    val type: String,
    val coef: Int,
    val credits: Int,
    val td: Double,
    val exam: Double,
    /** Weight mode: "0.40" (default TD 40%/Ex 60%) | "0.50" (50/50) | "exam" (100% exam). */
    val mode: String = "0.40"
)

data class Slide(
    val style: Int,
    val title: String,
    val bullets: List<String>,
    val labels: List<String>,
    val values: List<Double>,
    val notes: List<String> = emptyList(),
    val layoutType: String = "focus",
    // ── Rich visual slide editor fields (defaults keep old JSON / call sites valid) ──
    /** Multi-column table headers (visual table builder). Empty = legacy 2-column labels/values table. */
    val tableHeaders: List<String> = emptyList(),
    /** Multi-column table body rows; each row's cells align with [tableHeaders]. */
    val tableRows: List<List<String>> = emptyList(),
    /** Picked slide image: absolute file path in app-private storage ("" = none). */
    val imageUri: String = "",
    /** Built-in diagram kind: "" | "steps" | "compare" | "timeline" | "icons". */
    val graphicKind: String = "",
    /** Design template: "classic" | "dark" | "split" | "cards". */
    val theme: String = "classic",
    /** Accent preset hex, e.g. "#FFD60A". */
    val accent: String = "#FFD60A",
    // ── Full cover / title-slide metadata (rendered on slide 0) ──
    val subtitle: String = "",
    val coverUniversity: String = "جامعة جيلالي ليابس - سيدي بلعباس",
    val coverFaculty: String = "",
    val coverDepartment: String = "",
    val coverStudent: String = "",
    val coverSupervisor: String = "",
    val coverYear: String = "",
    /** Academic badge/emblem selector value (emoji). */
    val coverBadge: String = "🎓"
)

data class MarketItem(
    val id: String,
    val title: String,
    val author: String,
    val price: Int,
    val summary: String,
    val mine: Boolean
)

data class BankFile(
    val id: String,
    val title: String,
    val category: String,
    val author: String,
    val content: String
)

data class Listing(
    val id: String,
    val kind: String,
    val title: String,
    val place: String,
    val price: Int,
    val seats: Int,
    val contact: String
)

data class Offer(
    val id: String,
    val company: String,
    val title: String,
    val field: Int,
    val commune: String,
    val duration: String,
    val mine: Boolean
)

data class Certificate(
    val code: String,
    val track: Int,
    val score: Double,
    val tech: Double,
    val sjt: Double,
    val digital: Double,
    val academic: Double,
    val date: String
)

data class EscrowOrder(
    val id: String,
    val title: String,
    val category: String,
    val price: Int,
    val buyer: String,
    val author: String,
    val status: String = "held",  // held -> released
    val createdAt: String = ""
)

data class GearListing(
    val id: String,
    val item: String,
    val kind: String,
    val place: String,
    val note: String,
    val taken: Boolean = false
)

data class BusReport(val status: String, val at: String)

data class InventorProject(val id: String, val title: String, val domain: String, val createdAt: String)

data class MicroGig(
    val id: String,
    val title: String,
    val category: String,
    val price: Int,
    val author: String
)

data class RoadStep(
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val docs: List<String>
)

// ─────────────────────────────────────────────────────────────
//  Persisted application data
// ─────────────────────────────────────────────────────────────

data class AppData(
    val dark: Boolean = true,
    val lang: String = "ar",
    val role: String = "STUDENT",
    val studentName: String = "",
    val matricule: String = "",
    val faculty: String = "",
    val specialty: String = "",
    val level: String = "L3",
    val modules: List<LmdModule> = emptyList(),
    val cert: Certificate? = null,
    val savedOffers: Set<String> = emptySet(),
    val userOffers: List<Offer> = emptyList(),
    val roadmapDone: Set<Int> = emptySet(),
    val commune: String = "",
    val female: Boolean = false,
    val wallet: Int = 0,
    val earnings: Int = 0,
    val purchased: Set<String> = emptySet(),
    val userMarket: List<MarketItem> = emptyList(),
    val userBank: List<BankFile> = emptyList(),
    val listings: List<Listing> = emptyList(),
    val bookedIds: Set<String> = emptySet(),
    val tutoringJoined: Set<String> = emptySet(),
    val consultations: List<String> = emptyList(),
    val presentationTitle: String = "عرضي الأول",
    val slides: List<Slide> = listOf(
        Slide(0, "عنوان العرض", listOf("اسم الطالب • جامعة جيلالي ليابس - سيدي بلعباس"), emptyList(), emptyList())
    ),
    val fontSize: Int = 20,
    val bmc: Map<String, String> = emptyMap(),
    val growth: List<Double> = listOf(120.0, 340.0, 780.0, 1500.0),
    val supervisorName: String = "",
    val companyName: String = "",
    // ── Unified architecture sections (master schema rafiq_sba_state_v2) ──
    val distanceKm: Int = 0,
    val parentIncomeDZD: Int = 0,
    val platformRevenueDZD: Int = 0,
    val competenceLevel: String = "beginner",
    val inventorProjects: List<InventorProject> = emptyList(),
    val thesisTitle: String = "",
    val thesisProblem: String = "",
    val thesisHypotheses: List<String> = emptyList(),
    val thesisRefs: List<String> = emptyList(),
    val teamMatches: List<String> = emptyList(),
    val escrowOrders: List<EscrowOrder> = emptyList(),
    val gearListings: List<GearListing> = emptyList(),
    val busReports: Map<String, BusReport> = emptyMap(),
    val microGigs: List<MicroGig> = emptyList()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("dark", dark); put("lang", lang); put("role", role)
        put("studentName", studentName); put("matricule", matricule)
        put("faculty", faculty); put("specialty", specialty); put("level", level)

        cert?.let { c ->
            put("cert", JSONObject().put("code", c.code).put("track", c.track).put("score", c.score)
                .put("tech", c.tech).put("sjt", c.sjt).put("digital", c.digital)
                .put("academic", c.academic).put("date", c.date))
        }
        put("savedOffers", savedOffers.toList().jArr())
        put("userOffers", userOffers.jObjs {
            JSONObject().put("id", it.id).put("company", it.company).put("title", it.title)
                .put("field", it.field).put("commune", it.commune).put("duration", it.duration).put("mine", it.mine)
        })
        put("roadmapDone", JSONArray().also { a -> roadmapDone.forEach { a.put(it) } })
        put("commune", commune); put("female", female)
        put("wallet", wallet); put("earnings", earnings)
        put("purchased", purchased.toList().jArr())
        put("userMarket", userMarket.jObjs {
            JSONObject().put("id", it.id).put("title", it.title).put("author", it.author)
                .put("price", it.price).put("summary", it.summary).put("mine", it.mine)
        })
        put("userBank", userBank.jObjs {
            JSONObject().put("id", it.id).put("title", it.title).put("category", it.category)
                .put("author", it.author).put("content", it.content)
        })
        put("listings", listings.jObjs {
            JSONObject().put("id", it.id).put("kind", it.kind).put("title", it.title).put("place", it.place)
                .put("price", it.price).put("seats", it.seats).put("contact", it.contact)
        })
        put("bookedIds", bookedIds.toList().jArr())
        put("tutoringJoined", tutoringJoined.toList().jArr())
        put("consultations", consultations.jArr())
        put("presentationTitle", presentationTitle)

        put("fontSize", fontSize)
        put("bmc", JSONObject().also { o -> bmc.forEach { (k, v) -> o.put(k, v) } })
        put("growth", JSONArray().also { a -> growth.forEach { a.put(it) } })
        put("supervisorName", supervisorName)
        put("companyName", companyName)
        put("distanceKm", distanceKm)
        put("parentIncomeDZD", parentIncomeDZD)
        put("platformRevenueDZD", platformRevenueDZD)
        put("competenceLevel", competenceLevel)
        put("inventorProjects", inventorProjects.jObjs {
            JSONObject().put("id", it.id).put("title", it.title).put("domain", it.domain).put("createdAt", it.createdAt)
        })
        put("thesisTitle", thesisTitle)
        put("thesisProblem", thesisProblem)
        put("thesisHypotheses", thesisHypotheses.jArr())
        put("thesisRefs", thesisRefs.jArr())
        put("teamMatches", teamMatches.jArr())
        put("escrowOrders", escrowOrders.jObjs {
            JSONObject().put("id", it.id).put("title", it.title).put("category", it.category)
                .put("price", it.price).put("buyer", it.buyer).put("author", it.author)
                .put("status", it.status).put("createdAt", it.createdAt)
        })
        put("gearListings", gearListings.jObjs {
            JSONObject().put("id", it.id).put("item", it.item).put("kind", it.kind)
                .put("place", it.place).put("note", it.note).put("taken", it.taken)
        })
        put("busReports", JSONObject().also { o -> busReports.forEach { (k, v) -> o.put(k, JSONObject().put("status", v.status).put("at", v.at)) } })
        put("microGigs", microGigs.jObjs {
            JSONObject().put("id", it.id).put("title", it.title).put("category", it.category)
                .put("price", it.price).put("author", it.author)
        })
        put("modules", modules.jObjs {
            JSONObject().put("id", it.id).put("name", it.name).put("sem", it.sem).put("type", it.type)
                .put("coef", it.coef).put("credits", it.credits).put("td", it.td).put("exam", it.exam).put("mode", it.mode)
        })
        put("slides", slides.jObjs {
            JSONObject().put("style", it.style).put("title", it.title).put("bullets", it.bullets.jArr())
                .put("labels", it.labels.jArr())
                .put("values", JSONArray().also { a -> it.values.forEach { v -> a.put(v) } })
                .put("notes", it.notes.jArr()).put("layoutType", it.layoutType)
                .put("tableHeaders", it.tableHeaders.jArr())
                .put("tableRows", JSONArray().also { rows -> it.tableRows.forEach { row -> rows.put(row.jArr()) } })
                .put("imageUri", it.imageUri).put("graphicKind", it.graphicKind)
                .put("theme", it.theme).put("accent", it.accent)
                .put("subtitle", it.subtitle).put("coverUniversity", it.coverUniversity)
                .put("coverFaculty", it.coverFaculty).put("coverDepartment", it.coverDepartment)
                .put("coverStudent", it.coverStudent).put("coverSupervisor", it.coverSupervisor)
                .put("coverYear", it.coverYear).put("coverBadge", it.coverBadge)
        })
    }

    companion object {
        fun fromJson(o: JSONObject): AppData {
            val d = AppData()
            val certObj = o.optJSONObject("cert")
            val bmcObj = o.optJSONObject("bmc")
            val bmcMap = HashMap<String, String>()
            if (bmcObj != null) {
                val keysIt = bmcObj.keys()
                while (keysIt.hasNext()) {
                    val k = keysIt.next()
                    bmcMap[k] = bmcObj.optString(k, "")
                }
            }
            return AppData(
                dark = o.optBoolean("dark", true),
                lang = o.optString("lang", "ar"),
                role = o.optString("role", "STUDENT"),
                studentName = o.optString("studentName", ""),
                matricule = o.optString("matricule", ""),
                faculty = o.optString("faculty", ""),
                specialty = o.optString("specialty", ""),
                level = o.optString("level", "L3"),
                modules = o.optJSONArray("modules")?.objs {
                    LmdModule(
                        it.optString("id"), it.optString("name"), it.optInt("sem", 1), it.optString("type", "UEF"),
                        it.optInt("coef", 1), it.optInt("credits", 1), it.optDouble("td", 0.0), it.optDouble("exam", 0.0),
                        it.optString("mode", "0.40")
                    )
                } ?: emptyList(),
                cert = certObj?.let {
                    Certificate(
                        it.optString("code"), it.optInt("track", 0), it.optDouble("score", 0.0),
                        it.optDouble("tech", 0.0), it.optDouble("sjt", 0.0), it.optDouble("digital", 0.0),
                        it.optDouble("academic", 0.0), it.optString("date")
                    )
                },
                savedOffers = o.optJSONArray("savedOffers")?.strings()?.toSet() ?: emptySet(),
                userOffers = o.optJSONArray("userOffers")?.objs {
                    Offer(
                        it.optString("id"), it.optString("company"), it.optString("title"), it.optInt("field", 0),
                        it.optString("commune"), it.optString("duration"), it.optBoolean("mine", true)
                    )
                } ?: emptyList(),
                roadmapDone = o.optJSONArray("roadmapDone")?.let { a -> (0 until a.length()).map { a.getInt(it) }.toSet() } ?: emptySet(),
                commune = o.optString("commune", ""),
                female = o.optBoolean("female", false),
                wallet = o.optInt("wallet", 0),
                earnings = o.optInt("earnings", 0),
                purchased = o.optJSONArray("purchased")?.strings()?.toSet() ?: emptySet(),
                userMarket = o.optJSONArray("userMarket")?.objs {
                    MarketItem(
                        it.optString("id"), it.optString("title"), it.optString("author"), it.optInt("price", 0),
                        it.optString("summary"), it.optBoolean("mine", true)
                    )
                } ?: emptyList(),
                userBank = o.optJSONArray("userBank")?.objs {
                    BankFile(it.optString("id"), it.optString("title"), it.optString("category"), it.optString("author"), it.optString("content"))
                } ?: emptyList(),
                listings = o.optJSONArray("listings")?.objs {
                    Listing(
                        it.optString("id"), it.optString("kind"), it.optString("title"), it.optString("place"),
                        it.optInt("price", 0), it.optInt("seats", 0), it.optString("contact")
                    )
                } ?: emptyList(),
                bookedIds = o.optJSONArray("bookedIds")?.strings()?.toSet() ?: emptySet(),
                tutoringJoined = o.optJSONArray("tutoringJoined")?.strings()?.toSet() ?: emptySet(),
                consultations = o.optJSONArray("consultations")?.strings() ?: emptyList(),
                presentationTitle = o.optString("presentationTitle", d.presentationTitle),
                slides = o.optJSONArray("slides")?.objs {
                    Slide(
                        it.optInt("style", 0), it.optString("title"),
                        it.optJSONArray("bullets")?.strings() ?: emptyList(),
                        it.optJSONArray("labels")?.strings() ?: emptyList(),
                        it.optJSONArray("values")?.let { a -> (0 until a.length()).map { i -> a.getDouble(i) } } ?: emptyList(),
                        it.optJSONArray("notes")?.strings() ?: emptyList(),
                        it.optString("layoutType", "focus"),
                        it.optJSONArray("tableHeaders")?.strings() ?: emptyList(),
                        it.optJSONArray("tableRows")?.let { rows -> (0 until rows.length()).map { ri -> rows.optJSONArray(ri)?.strings() ?: emptyList() } } ?: emptyList(),
                        it.optString("imageUri", ""),
                        it.optString("graphicKind", ""),
                        it.optString("theme", "classic"),
                        it.optString("accent", "#FFD60A"),
                        it.optString("subtitle", ""),
                        it.optString("coverUniversity", "جامعة جيلالي ليابس - سيدي بلعباس"),
                        it.optString("coverFaculty", ""),
                        it.optString("coverDepartment", ""),
                        it.optString("coverStudent", ""),
                        it.optString("coverSupervisor", ""),
                        it.optString("coverYear", ""),
                        it.optString("coverBadge", "🎓")
                    )
                }?.ifEmpty { null } ?: d.slides,
                fontSize = o.optInt("fontSize", 20),
                bmc = bmcMap,
                growth = o.optJSONArray("growth")?.let { a -> (0 until a.length()).map { a.getDouble(it) } }?.ifEmpty { null } ?: d.growth,
                supervisorName = o.optString("supervisorName", ""),
                companyName = o.optString("companyName", ""),
                distanceKm = o.optInt("distanceKm", 0),
                parentIncomeDZD = o.optInt("parentIncomeDZD", 0),
                platformRevenueDZD = o.optInt("platformRevenueDZD", 0),
                competenceLevel = o.optString("competenceLevel", "beginner"),
                inventorProjects = o.optJSONArray("inventorProjects")?.objs {
                    InventorProject(it.optString("id"), it.optString("title"), it.optString("domain"), it.optString("createdAt"))
                } ?: emptyList(),
                thesisTitle = o.optString("thesisTitle", ""),
                thesisProblem = o.optString("thesisProblem", ""),
                thesisHypotheses = o.optJSONArray("thesisHypotheses")?.strings() ?: emptyList(),
                thesisRefs = o.optJSONArray("thesisRefs")?.strings() ?: emptyList(),
                teamMatches = o.optJSONArray("teamMatches")?.strings() ?: emptyList(),
                escrowOrders = o.optJSONArray("escrowOrders")?.objs {
                    EscrowOrder(
                        it.optString("id"), it.optString("title"), it.optString("category"), it.optInt("price", 0),
                        it.optString("buyer"), it.optString("author"), it.optString("status", "held"), it.optString("createdAt")
                    )
                } ?: emptyList(),
                gearListings = o.optJSONArray("gearListings")?.objs {
                    GearListing(it.optString("id"), it.optString("item"), it.optString("kind"), it.optString("place"), it.optString("note"), it.optBoolean("taken", false))
                } ?: emptyList(),
                microGigs = o.optJSONArray("microGigs")?.objs {
                    MicroGig(it.optString("id"), it.optString("title"), it.optString("category"), it.optInt("price", 0), it.optString("author"))
                } ?: emptyList(),
                busReports = o.optJSONObject("busReports")?.let { o ->
                    val keysIt = o.keys()
                    val map = HashMap<String, BusReport>()
                    while (keysIt.hasNext()) {
                        val k = keysIt.next()
                        val v = o.optJSONObject(k)
                        if (v != null) map[k] = BusReport(v.optString("status"), v.optString("at"))
                    }
                    map
                } ?: emptyMap()
            )
        }
    }
}

private fun JSONArray.strings(): List<String> = (0 until length()).map { getString(it) }
private fun List<String>.jArr(): JSONArray = JSONArray().also { a -> forEach { a.put(it) } }
private fun <T> JSONArray.objs(f: (JSONObject) -> T): List<T> = (0 until length()).map { f(getJSONObject(it)) }
private fun <T> List<T>.jObjs(f: (T) -> JSONObject): JSONArray = JSONArray().also { a -> forEach { a.put(f(it)) } }

// ─────────────────────────────────────────────────────────────
//  Observable state holder + SharedPreferences persistence
// ─────────────────────────────────────────────────────────────

class AppState(private val ctx: Context) {
    var data: AppData by mutableStateOf(load())
        private set

    /**
     * Epoch millis of the last successful sync with the (conceptual) backend.
     * Persisted separately so it survives process death and is readable even
     * before the [AppData] document is parsed. Backed by [mutableStateOf] so
     * the connectivity banner recomposes when it changes.
     */
    var lastSyncedAt: Long by mutableStateOf(prefs().getLong("last_synced", 0L))
        private set

    /**
     * True while there are local changes that have not yet been uploaded.
     * Becomes true on every local mutation and is cleared by [syncNow].
     * Backed by [mutableStateOf] so the banner recomposes when it changes.
     */
    var hasPendingSync: Boolean by mutableStateOf(prefs().getBoolean("pending_sync", false))
        private set

    /**
     * First-launch mode gate: false until the user picks Offline or Online
     * (with their personal Gemini key) on the startup selector. Persisted in
     * the same private prefs file as [STATE_KEY]; the prefs file is excluded
     * from Android backup (see res/xml/backup_rules.xml), so the mode choice
     * and the API key stay on this device only.
     */
    var hasConfiguredMode: Boolean by mutableStateOf(prefs().getBoolean("hasConfiguredMode", false))
        private set

    /** True when the user chose Smart Online (Gemini) mode; false = fully offline. */
    var isOnlineMode: Boolean by mutableStateOf(prefs().getBoolean("isOnlineMode", false))
        private set

    /**
     * The user's OWN Gemini API key, entered on-device and stored only in
     * private SharedPreferences (never in the [AppData] JSON document, never
     * in backups/exports, never hardcoded in the APK).
     */
    var userGeminiApiKey: String by mutableStateOf(prefs().getString("userGeminiApiKey", "") ?: "")
        private set

    /**
     * Selected free AI provider id (see GeminiClient.PROVIDERS) used to
     * route keys that carry no recognizable prefix (e.g. SambaNova, Z.ai).
     * Persisted only in private prefs, like the mode/key above.
     */
    var selectedApiProvider: String by mutableStateOf(prefs().getString("selectedApiProvider", "GEMINI") ?: "GEMINI")
        private set

    /** Persist the provider chosen in the API-key dialog selector. */
    fun setApiProvider(id: String) {
        if (selectedApiProvider == id) return
        selectedApiProvider = id
        prefs().edit().putString("selectedApiProvider", id).apply()
    }

    /** Enter Offline mode immediately: no network, deterministic local engines only. */
    fun setOfflineMode() {
        isOnlineMode = false
        hasConfiguredMode = true
        prefs().edit()
            .putBoolean("isOnlineMode", false)
            .putBoolean("hasConfiguredMode", true)
            .apply()
    }

    /**
     * Enter Smart Online mode with the user's personal key.
     * @return false (and changes nothing) when [apiKey] is blank.
     */
    fun setOnlineMode(apiKey: String): Boolean {
        val key = apiKey.trim().replace(Regex("\\s"), "")
        if (key.isEmpty()) return false
        userGeminiApiKey = key
        isOnlineMode = true
        hasConfiguredMode = true
        prefs().edit()
            .putString("userGeminiApiKey", key)
            .putBoolean("isOnlineMode", true)
            .putBoolean("hasConfiguredMode", true)
            .apply()
        return true
    }

    /** Remove the personal key and fall back to Offline mode (gate stays configured). */
    fun clearGeminiApiKey() {
        userGeminiApiKey = ""
        isOnlineMode = false
        hasConfiguredMode = true
        prefs().edit()
            .putString("userGeminiApiKey", "")
            .putBoolean("isOnlineMode", false)
            .putBoolean("hasConfiguredMode", true)
            .apply()
    }

    /** True only when Online mode is on AND a personal key is stored. */
    fun isGeminiReady(): Boolean = isOnlineMode && userGeminiApiKey.isNotBlank()

    private fun prefs() = ctx.getSharedPreferences("rafiq_sba_prefs", Context.MODE_PRIVATE)

    /** Unified single-source-of-truth key for the whole student document. */
    companion object {
        const val STATE_KEY = "rafiq_sba_state_v2"
        const val LEGACY_KEY = "data"
    }

    private fun load(): AppData = try {
        val raw = prefs().getString(STATE_KEY, null)
        // One-time migration: read the legacy key once, write the v2 key,
        // and drop the legacy key so both can never disagree.
        val migrated = raw ?: prefs().getString(LEGACY_KEY, null).also { legacy ->
            if (legacy != null) {
                prefs().edit().putString(STATE_KEY, legacy).remove(LEGACY_KEY).apply()
            }
        }
        if (migrated == null) AppData() else AppData.fromJson(JSONObject(migrated))
    } catch (e: Exception) {
        AppData()
    }

    /**
     * Apply a local mutation. The whole [AppData] document is written to
     * SharedPreferences immediately, so the change works fully offline, and we
     * flag a pending sync that will be flushed when connectivity returns.
     */
    fun update(block: AppData.() -> AppData) {
        data = data.block()
        save()
        markPending()
    }

    private fun markPending() {
        if (!hasPendingSync) {
            hasPendingSync = true
            prefs().edit().putBoolean("pending_sync", true).apply()
        }
    }

    /**
     * Flush the offline queue to the backend. Called automatically by the UI
     * when [NetworkStatus] transitions back to ONLINE. Local data is always the
     * source of truth (offline-first), so this simply records that the queued
     * changes have been uploaded and stamps the sync time.
     *
     * @return true if a sync was performed.
     */
    fun syncNow(): Boolean {
        lastSyncedAt = System.currentTimeMillis()
        hasPendingSync = false
        prefs().edit()
            .putLong("last_synced", lastSyncedAt)
            .putBoolean("pending_sync", false)
            .apply()
        return true
    }

    fun save() {
        prefs().edit().putString(STATE_KEY, data.toJson().toString()).apply()
    }

    fun exportJson(): String = data.toJson().toString(2)

    fun importJson(text: String): Boolean = try {
        data = AppData.fromJson(JSONObject(text))
        save()
        true
    } catch (e: Exception) {
        false
    }
}

// ─────────────────────────────────────────────────────────────
//  Verified UDL dataset
//  (Coordinates are approximate positions used for map navigation.)
// ─────────────────────────────────────────────────────────────

object UdlDataset {

    val tramLine = listOf(
        TramStation("الحديقة العامة", "Jardin Public", "بداية الخط • كلية الحقوق"),
        TramStation("ساحة أول نوفمبر", "Place 1er Novembre", "وسط المدينة"),
        TramStation("محطة الدائرة", "Station Daïra", "كلية العلوم الاقتصادية"),
        TramStation("سيدي الجيلالي", "Sidi Djillali", "الجامعة المركزية والإقامات"),
        TramStation("المستشفى الجامعي", "CHU Abdelkader Hassani", "كلية الطب"),
        TramStation("القطب الجامعي حي الوئام", "Pôle Universitaire El Wiam", "نهاية الخط")
    )

    const val TRAM_LENGTH_KM = 14.7

    val facilities: List<Facility> = listOf(
        // ── 9 Faculties ──
        Facility(1, "كلية العلوم الدقيقة", "Faculté des Sciences Exactes", FacilityCategory.FACULTY, "الجامعة المركزية", 35.1912, -0.6498, "سيدي الجيلالي"),
        Facility(2, "كلية التكنولوجيا", "Faculté de Technologie", FacilityCategory.FACULTY, "الجامعة المركزية", 35.1905, -0.6488, "سيدي الجيلالي"),
        Facility(3, "كلية الهندسة الكهربائية", "Faculté de Génie Électrique", FacilityCategory.FACULTY, "سيدي الجيلالي", 35.1881, -0.6521, "سيدي الجيلالي"),
        Facility(4, "كلية العلوم الاقتصادية والتجارية وعلوم التسيير", "Faculté des Sciences Économiques, Commerciales et de Gestion", FacilityCategory.FACULTY, "محيط الدائرة / طريق تلمسان", 35.1863, -0.6392, "محطة الدائرة"),
        Facility(5, "كلية الحقوق والعلوم السياسية", "Faculté de Droit et Sciences Politiques", FacilityCategory.FACULTY, "محيط الحديقة العامة", 35.1931, -0.6352, "الحديقة العامة"),
        Facility(6, "كلية الطب", "Faculté de Médecine", FacilityCategory.FACULTY, "سيدي الجيلالي بمحاذاة المستشفى الجامعي عبد القادر حساني", 35.1836, -0.6556, "المستشفى الجامعي"),
        Facility(7, "كلية علوم الطبيعة والحياة", "Faculté des Sciences de la Nature et de la Vie", FacilityCategory.FACULTY, "طريق معسكر", 35.2012, -0.6284, "ساحة أول نوفمبر"),
        Facility(8, "كلية الآداب واللغات والفنون", "Faculté des Lettres, Langues et Arts", FacilityCategory.FACULTY, "القطب الجامعي حي الوئام", 35.1702, -0.6108, "القطب الجامعي حي الوئام"),
        Facility(9, "كلية العلوم الإنسانية والاجتماعية", "Faculté des Sciences Humaines et Sociales", FacilityCategory.FACULTY, "القطب الجامعي حي الوئام", 35.1696, -0.6097, "القطب الجامعي حي الوئام"),
        // ── 10 Residences ──
        Facility(10, "الإقامة الجامعية سيدي الجيلالي 1 (ذكور)", "Résidence Sidi Djillali 1 (Garçons)", FacilityCategory.RESIDENCE, "سيدي الجيلالي", 35.1868, -0.6535, "سيدي الجيلالي"),
        Facility(11, "الإقامة الجامعية سيدي الجيلالي 2 (ذكور)", "Résidence Sidi Djillali 2 (Garçons)", FacilityCategory.RESIDENCE, "سيدي الجيلالي", 35.1861, -0.6547, "سيدي الجيلالي"),
        Facility(12, "الإقامة الجامعية طريق تلمسان 2000 سرير (ذكور)", "Résidence Route de Tlemcen 2000 lits (Garçons)", FacilityCategory.RESIDENCE, "طريق تلمسان", 35.1832, -0.6441, "محطة الدائرة"),
        Facility(13, "الإقامة الجامعية 19 ماي 1956 (ذكور)", "Résidence 19 Mai 1956 (Garçons)", FacilityCategory.RESIDENCE, "وسط المدينة", 35.1921, -0.6322, "ساحة أول نوفمبر"),
        Facility(14, "الإقامة الجامعية حي الوئام (ذكور)", "Résidence El Wiam (Garçons)", FacilityCategory.RESIDENCE, "القطب الجامعي حي الوئام", 35.1688, -0.6119, "القطب الجامعي حي الوئام"),
        Facility(15, "الإقامة الجامعية العربي بن مهيدي (إناث)", "Résidence Larbi Ben M'hidi (Filles)", FacilityCategory.RESIDENCE, "وسط المدينة", 35.1893, -0.6341, "ساحة أول نوفمبر"),
        Facility(16, "الإقامة الجامعية حسيبة بن بوعلي (إناث)", "Résidence Hassiba Benbouali (Filles)", FacilityCategory.RESIDENCE, "سيدي الجيلالي", 35.1874, -0.6509, "سيدي الجيلالي"),
        Facility(17, "الإقامة الجامعية طريق تلمسان (إناث)", "Résidence Route de Tlemcen (Filles)", FacilityCategory.RESIDENCE, "طريق تلمسان", 35.1846, -0.6428, "محطة الدائرة"),
        Facility(18, "الإقامة الجامعية حي الوئام (إناث)", "Résidence El Wiam (Filles)", FacilityCategory.RESIDENCE, "القطب الجامعي حي الوئام", 35.1679, -0.6126, "القطب الجامعي حي الوئام"),
        Facility(19, "الإقامة الجامعية 1000 سرير القطب الجامعي (إناث)", "Résidence 1000 lits Pôle Universitaire (Filles)", FacilityCategory.RESIDENCE, "القطب الجامعي حي الوئام", 35.1671, -0.6104, "القطب الجامعي حي الوئام"),
        // ── 9 Vital facilities ──
        Facility(20, "رئاسة جامعة جيلالي ليابس", "Rectorat de l'Université Djillali Liabès", FacilityCategory.VITAL, "الجامعة المركزية", 35.1917, -0.6505, "سيدي الجيلالي"),
        Facility(21, "المكتبة المركزية", "Bibliothèque Centrale", FacilityCategory.VITAL, "الجامعة المركزية", 35.1909, -0.6479, "سيدي الجيلالي"),
        Facility(22, "حاضنة الأعمال الجامعية (Incubator 1275)", "Incubateur Universitaire (Incubator 1275)", FacilityCategory.VITAL, "الجامعة المركزية", 35.1914, -0.6491, "سيدي الجيلالي"),
        Facility(23, "مركز تطوير المقاولاتية (CDE)", "Centre de Développement de l'Entrepreneuriat (CDE)", FacilityCategory.VITAL, "الجامعة المركزية", 35.1908, -0.6502, "سيدي الجيلالي"),
        Facility(24, "مديرية الخدمات الجامعية (DOU)", "Direction des Œuvres Universitaires (DOU)", FacilityCategory.VITAL, "سيدي الجيلالي", 35.1877, -0.6528, "سيدي الجيلالي"),
        Facility(25, "المطعم الجامعي المركزي", "Restaurant Universitaire Central", FacilityCategory.VITAL, "سيدي الجيلالي", 35.1871, -0.6518, "سيدي الجيلالي"),
        Facility(26, "وحدة الطب الوقائي", "Unité de Médecine Préventive", FacilityCategory.VITAL, "سيدي الجيلالي", 35.1866, -0.6526, "سيدي الجيلالي"),
        Facility(27, "الوكالة التجارية لترامواي سيدي بلعباس (SETRAM)", "Agence Commerciale Tramway SBA (SETRAM)", FacilityCategory.VITAL, "ساحة أول نوفمبر", 35.1897, -0.6312, "ساحة أول نوفمبر"),
        Facility(28, "محطة حافلات النقل الجامعي للبلديات (ONOU)", "Gare de Transport Universitaire des communes (ONOU)", FacilityCategory.VITAL, "سيدي الجيلالي", 35.1859, -0.6539, "سيدي الجيلالي")
    )

    val communes: List<Commune> = listOf(
        Commune("سيدي لحسن", "Sidi Lahcene", 6),
        Commune("طابية", "Tabia", 12),
        Commune("تسالة", "Tessala", 16),
        Commune("بوخنيفيس", "Boukhanafis", 18),
        Commune("تنيرة", "Tenira", 22),
        Commune("عين البرد", "Aïn El Berd", 24),
        Commune("مصطفى بن إبراهيم", "Mostefa Ben Brahim", 26),
        Commune("لمطار", "Lamtar", 28),
        Commune("سيدي علي بن يوب", "Sidi Ali Benyoub", 30),
        Commune("سفيزف", "Sfisef", 34),
        Commune("ابن باديس", "Ben Badis", 42),
        Commune("مولاي سليسن", "Moulay Slissen", 48),
        Commune("تلاغ", "Telagh", 52),
        Commune("مرين", "Mérine", 65),
        Commune("رأس الماء", "Ras El Ma", 90)
    )

    val offers: List<Offer> = listOf(
        Offer("o_enie", "ENIE – المؤسسة الوطنية للصناعات الإلكترونية", "تربص ميداني في الصيانة الإلكترونية وخطوط التجميع", 2, "سيدي بلعباس", "شهران", false),
        Offer("o_sonelgaz", "سونلغاز – مديرية التوزيع", "تربص في شبكات توزيع الكهرباء والغاز", 2, "سيدي بلعباس", "شهران", false),
        Offer("o_at", "اتصالات الجزائر", "تربص في أنظمة الشبكات والإعلام الآلي", 1, "سيدي بلعباس", "شهر ونصف", false),
        Offer("o_bdl", "بنك التنمية المحلية BDL", "تربص في العمليات البنكية والتحليل المالي", 0, "سيدي بلعباس", "شهران", false),
        Offer("o_dwe", "مديرية التشغيل للولاية DWE", "تربص في تسيير الموارد البشرية ومرافقة طالبي العمل", 0, "سيدي بلعباس", "شهر", false),
        Offer("o_ona", "الديوان الوطني للتطهير ONA", "تربص في معالجة المياه المستعملة والتطهير", 2, "سيدي بلعباس", "شهران", false)
    )

    val trackNames = listOf(
        Triple("إدارة الموارد البشرية والتسيير (GRH / Finance)", "GRH & Gestion (GRH / Finance)", "HR & Management (HRM / Finance)"),
        Triple("الإعلام الآلي والأنظمة", "Informatique & Systèmes", "Computer Science & Systems"),
        Triple("التكنولوجيا والهندسة (ST)", "Technologie & Ingénierie (ST)", "Technology & Engineering (ST)")
    )

    val roadmap: List<RoadStep> = listOf(
        RoadStep("التسجيل على منصة Progres", "Inscription sur Progres", "Register on Progres",
            listOf("شهادة البكالوريا الأصلية", "كشف نقاط البكالوريا", "بطاقة التعريف الوطنية", "صور شمسية")),
        RoadStep("دفع حقوق التسجيل", "Paiement des droits d'inscription", "Pay registration fees",
            listOf("استمارة التسجيل النهائي من Progres", "وصل دفع الحقوق")),
        RoadStep("ملف الإيواء ONOU", "Dossier d'hébergement ONOU", "ONOU housing file",
            listOf("طلب الإيواء من بوابة الخدمات الجامعية", "شهادة الإقامة", "شهادة طبية", "شهادة ميلاد رقم 12")),
        RoadStep("المنحة وبطاقة النقل", "Bourse et carte de transport", "Scholarship & transport card",
            listOf("نسخة من الحساب البريدي/البنكي", "شهادة التسجيل", "صورة لبطاقة التعريف")),
        RoadStep("استلام بطاقة الطالب", "Retrait de la carte d'étudiant", "Collect student card",
            listOf("شهادة التسجيل", "وصل الدفع", "صورة شمسية حديثة"))
    )

    val bmcBlocks = listOf(
        "الشركاء الرئيسيون" to "جامعة جيلالي ليابس، مديرية الخدمات الجامعية DOU، ONOU، مؤسسات اقتصادية بالولاية (سونلغاز، اتصالات الجزائر، BDL...)",
        "الأنشطة الرئيسية" to "تقييم الكفاءات، ربط الطلبة بالتربصات، سوق الملخصات، دليل لوجستي للطالب، تصدير العروض.",
        "الموارد الرئيسية" to "قاعدة بيانات موثقة لـ 28 مرفقاً، محرك تقييم تكيفي، تطبيق يعمل دون اتصال.",
        "عرض القيمة" to "رفيق واحد يجمع الدراسة والتربص والمنحة والسكن والنقل — بدون إنترنت وبثلاث لغات.",
        "علاقات الزبائن" to "مرشد ذكي، مجموعات دعم الأقران، استشارات إحصائية.",
        "القنوات" to "تطبيق أندرويد، حاضنة الأعمال الجامعية، شبكة الأساتذة المشرفين.",
        "شرائح الزبائن" to "طلبة الجامعة، الأساتذة المشرفون، المؤسسات الاقتصادية، لجان الحاضنة.",
        "هيكل التكاليف" to "التطوير والصيانة، الاستضافة الاختيارية للمزامنة، التسويق الجامعي.",
        "مصادر الإيراد" to "عمولة 20% من سوق الملخصات، اشتراكات المؤسسات لنشر العروض، رعاية الخدمات."
    )

    val seedBank: List<BankFile> = listOf(
        BankFile(
            "seed_lmd", "دليل نظام LMD وحساب المعدل", "Cours", "منصة رفيق الطالب",
            "نظام LMD: ليسانس 180 رصيداً (6 سداسيات) وماستر 120 رصيداً (4 سداسيات)، لكل سداسي 30 رصيداً.\n" +
                "معدل المقياس = 0.40 × (TD/TP) + 0.60 × الامتحان.\n" +
                "معدل السداسي = Σ(معدل المقياس × المعامل) ÷ Σ المعاملات.\n" +
                "تُكتسب الوحدة بمعدل 10/20 فأكثر، وتُكتسب كل أرصدة السداسي إذا كان معدله 10/20 فأكثر (التعويض)."
        ),
        BankFile(
            "seed_td", "منهجية حل سلاسل TD/TP بفعالية", "TD/TP", "منصة رفيق الطالب",
            "1) اقرأ الدرس قبل الحصة.\n2) حاول حل التمرين وحدك 15 دقيقة.\n3) دوّن الصيغ والقوانين المستعملة.\n4) راجع الأخطاء الشائعة بعد التصحيح.\n5) أعد حل تمرين مشابه دون النظر للحل."
        ),
        BankFile(
            "seed_exam", "خطة مراجعة الامتحانات في 14 يوماً", "Examens", "منصة رفيق الطالب",
            "الأيام 1-5: مراجعة المحاضرات وتلخيصها.\nالأيام 6-10: حل امتحانات السنوات السابقة بتوقيت حقيقي.\nالأيام 11-13: مراجعة الأخطاء والنقاط الضعيفة.\nاليوم 14: راحة ومراجعة خفيفة للقوانين الأساسية."
        )
    )

    val seedMarket: List<MarketItem> = listOf(
        MarketItem(
            "m_lmd", "ملخص شامل: حساب المعدل والتعويض في LMD", "منصة رفيق الطالب", 200,
            "ملخص مركز لقواعد حساب معدل المقياس والوحدة والسداسي، وشروط التعويض والأرصدة، مع أمثلة محلولة خطوة بخطوة.", false
        ),
        MarketItem(
            "m_cv", "دليل إعداد السيرة الذاتية وطلب التربص", "منصة رفيق الطالب", 150,
            "نماذج منظمة لكتابة السيرة الذاتية ورسالة طلب التربص وكيفية التحضير للمقابلة مع المؤسسات الاقتصادية.", false
        ),
        MarketItem(
            "m_stat", "مدخل إلى التحليل الإحصائي (SPSS / R / Excel)", "منصة رفيق الطالب", 300,
            "شرح مبسط للإحصاء الوصفي، الارتباط، اختبار T، وكيفية تفسير مخرجات SPSS في مذكرة التخرج.", false
        )
    )

    val tutoringGroups = listOf(
        "tg_math" to "مجموعة الرياضيات والإحصاء (السنة الأولى)",
        "tg_info" to "مجموعة الخوارزميات والبرمجة",
        "tg_eco" to "مجموعة المحاسبة والمالية",
        "tg_elec" to "مجموعة الكهرباء والإلكترونيات",
        "tg_lang" to "مجموعة اللغة الفرنسية والإنجليزية التقنية"
    )

    fun communeByName(name: String): Commune? = communes.firstOrNull { it.nameAr == name }
}
