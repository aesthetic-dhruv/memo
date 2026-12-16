package com.phoneuse.i18n

/** Key UI strings in Hinglish (Roman Hindi + English). Unmapped strings
 *  stay English so nothing breaks. */
object HinglishStrings {
    private val map = mapOf(
        "Settings" to "Settings",
        "Stop" to "Ruko",
        "Cancel" to "Cancel karo",
        "Save" to "Save karo",
        "Delete" to "Hata do",
        "Send" to "Bhejo",
        "Listening" to "Sun raha hu…",
        "Thinking" to "Soch raha hu…",
        "Working" to "Kar raha hu…",
        "Done" to "Ho gaya",
        "Error" to "Gadbad ho gayi",
        "Ask me anything" to "Kuch bhi bolo…",
        "Tap to talk" to "Baat karne ke liye dabao",
        "API key" to "API key yaha paste karo",
        "Accessibility" to "Accessibility on karo",
        "Allow" to "Allow karo",
        "Guide" to "Guide — sirf dikhao",
        "Dry-run" to "Dry-run — plan dikhao",
        "Drive" to "Drive — Memo click karega"
    )
    fun translate(en: String): String = map[en] ?: en
}
