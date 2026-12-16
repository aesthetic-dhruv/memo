package com.phoneuse.memo

/** Memo v1 core: Hinglish-first, live-tree-first, safety-first.
 *  Forked from OpenPhoneUse (MIT). Cyan is only for the launcher icon;
 *  the in-app palette stays neutral charcoal/white. */

enum class MemoMode(val label: String, val hinglish: String) {
    GUIDE("Guide", "Sirf dikhao, click mat karo"),
    DRY_RUN("Dry-run", "Plan dikhao, kuch click mat karo"),
    DRIVE("Drive", "Memo khud click karega")
}

object MemoDesign {
    // Neutral premium palette (cyan is icon-only, per Raj).
    const val BG = 0xFF101114
    const val SURFACE = 0xFF1B1D21
    const val SURFACE_2 = 0xFF26282E
    const val TEXT = 0xFFF5F5F2
    const val MUTED = 0xFFB8BABF
    const val DOT = 0xFFF5F5F2
    const val DANGER = 0xFFFF6B5E
    const val SUCCESS = 0xFF7BD88F
    // Short animations: smooth, never delay the actual action.
    const val ANIM_FAST_MS = 160L
    const val ANIM_MS = 240L
    const val ANIM_SLOW_MS = 340L
    const val ICON_CYAN = 0xFF35D6E8 // launcher icon only
}

object MemoSafety {
    private val bankingHints = listOf(
        "bank", "banking", "hdfc", "icici", "sbi", "axis", "kotak", "pnb",
        "bob", "canara", "unionbank", "idfc", "yesbank", "indusind", "federal",
        "paytm", "phonepe", "gpay", "googlepay", "bhim", "upi", "wallet"
    )
    private val riskyWords = listOf(
        "pay", "payment", "transfer", "send money", "paisa bhejo", "otp",
        "password", "pin", "delete", "hata do", "send", "bhej do", "confirm order",
        "place order", "buy now", "checkout", "withdraw", "login"
    )
    fun isBankingApp(packageName: String?): Boolean {
        val p = packageName?.lowercase().orEmpty()
        if (p.isEmpty()) return false
        return bankingHints.any { p.contains(it) }
    }
    fun needsConfirmation(text: String?): Boolean {
        val t = text?.lowercase().orEmpty()
        return riskyWords.any { t.contains(it) }
    }
    fun bankingBlockedMessage(): String =
        "Ruko Raj — banking/payment app mein Memo kabhi click nahi karega. Ye kaam tum khud karo, safe rahega."
    fun confirmMessage(what: String): String =
        "Ruko — ye $what wala kaam hai. Pakka karu? Haan bolo toh hi aage badhunga."
}

data class MemoProvider(val id: String, val label: String, val baseUrl: String, val model: String)

object MemoKeyDetect {
    /** Auto-detect provider from key prefix. Keys are pasted by Raj in-app;
     *  never hardcode a key value here. */
    fun detect(rawKey: String): MemoProvider? {
        val k = rawKey.trim()
        return when {
            k.startsWith("nvapi-") -> MemoProvider("nvidia", "NVIDIA NIM", "https://integrate.api.nvidia.com/v1", "nvidia/nemotron-3.5-lightning-30b-a3b")
            k.startsWith("AIza") -> MemoProvider("gemini", "Gemini", "https://generativelanguage.googleapis.com/v1beta/openai/", "gemini-3.5-flash-lite")
            k.startsWith("sk-or-") -> MemoProvider("openrouter", "OpenRouter", "https://openrouter.ai/api/v1", "google/gemini-3.5-flash-lite")
            k.startsWith("gsk_") -> MemoProvider("groq", "Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile")
            k.startsWith("sk-") -> MemoProvider("openai", "OpenAI", "https://api.openai.com/v1", "gpt-5-mini")
            else -> null
        }
    }
}

object MemoSpeed {
    /** Live accessibility tree is primary. Screenshot is fallback only:
     *  sparse tree, or likely canvas/WebView/game/map content. */
    fun needsScreenshot(elementCount: Int, packageName: String?, screenText: String?): Boolean {
        if (elementCount < 6) return true
        val p = packageName?.lowercase().orEmpty()
        if (listOf("game", "maps", "webview", "canvas").any { p.contains(it) }) return true
        val t = screenText?.lowercase().orEmpty()
        return t.contains("webview") || t.contains("canvas")
    }
}

enum class LocalKind { SCROLL_DOWN, SCROLL_UP, BACK, HOME, OPEN_APP, TAP_TEXT, TYPE_TEXT, VOLUME_UP, VOLUME_DOWN, STOP }
data class LocalCommand(val kind: LocalKind, val arg: String = "")

object MemoLocalCommand {
    /** Instant commands, no model call. Hinglish + English. Safety gate
     *  still applies in the executor (banking/risky checks). */
    fun parse(raw: String): LocalCommand? {
        val t = raw.trim().lowercase().trim('.', '!', '?')
        if (t.isEmpty()) return null
        fun has(vararg w: String) = w.any { t == it || t.startsWith(it + " ") }
        return when {
            has("ruko", "stop", "band karo", "ruk jao") -> LocalCommand(LocalKind.STOP)
            has("neeche scroll", "scroll down", "neeche karo", "scroll karo") -> LocalCommand(LocalKind.SCROLL_DOWN)
            has("upar scroll", "scroll up", "upar karo") -> LocalCommand(LocalKind.SCROLL_UP)
            has("back", "peeche", "wapas") -> LocalCommand(LocalKind.BACK)
            has("home", "ghar") -> LocalCommand(LocalKind.HOME)
            has("volume up", "awaaz badhao", "awaz badhao") -> LocalCommand(LocalKind.VOLUME_UP)
            has("volume down", "awaaz kam", "awaz kam") -> LocalCommand(LocalKind.VOLUME_DOWN)
            t.startsWith("open ") -> LocalCommand(LocalKind.OPEN_APP, raw.trim().drop(5).trim())
            t.startsWith("kholo ") -> LocalCommand(LocalKind.OPEN_APP, raw.trim().drop(6).trim())
            t.endsWith(" kholo") -> LocalCommand(LocalKind.OPEN_APP, raw.trim().dropLast(6).trim())
            t.startsWith("click ") -> LocalCommand(LocalKind.TAP_TEXT, raw.trim().drop(6).trim())
            t.startsWith("tap ") -> LocalCommand(LocalKind.TAP_TEXT, raw.trim().drop(4).trim())
            t.endsWith(" dabao") -> LocalCommand(LocalKind.TAP_TEXT, raw.trim().dropLast(6).trim())
            t.endsWith(" pe click karo") -> LocalCommand(LocalKind.TAP_TEXT, raw.trim().dropLast(14).trim())
            t.startsWith("type ") -> LocalCommand(LocalKind.TYPE_TEXT, raw.trim().drop(5).trim())
            t.startsWith("likho ") -> LocalCommand(LocalKind.TYPE_TEXT, raw.trim().drop(6).trim())
            else -> null
        }
    }
}

object MemoHinglish {
    fun error(e: String): String = when {
        e.contains("network", true) || e.contains("timeout", true) -> "Net slow hai Raj, phir se try karo."
        e.contains("api key", true) || e.contains("401") -> "API key galat lag rahi hai — Settings mein sahi key paste karo."
        e.contains("permission", true) -> "Permission nahi mili — Accessibility/Overlay on karo."
        else -> "Kuch gadbad ho gayi: $e"
    }
}
