package com.phoneuse.memo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoCoreTest {
    @Test fun keyDetect() {
        assertEquals("nvidia", MemoKeyDetect.detect("nvapi-x")?.id)
        assertEquals("gemini-3.5-flash-lite", MemoKeyDetect.detect("AIza-x")?.model)
        assertEquals("openrouter", MemoKeyDetect.detect("sk-or-x")?.id)
        assertEquals("groq", MemoKeyDetect.detect("gsk_x")?.id)
        assertEquals("openai", MemoKeyDetect.detect("sk-x")?.id)
    }
    @Test fun safetyAndSpeed() {
        assertTrue(MemoSafety.isBankingApp("com.hdfcbank.app"))
        assertFalse(MemoSafety.isBankingApp("com.whatsapp"))
        assertFalse(MemoSpeed.needsScreenshot(40, "com.whatsapp", "chat"))
        assertTrue(MemoSpeed.needsScreenshot(2, "com.whatsapp", ""))
    }
    @Test fun localCommands() {
        assertEquals(LocalKind.SCROLL_DOWN, MemoLocalCommand.parse("neeche scroll karo")?.kind)
        assertEquals(LocalKind.OPEN_APP, MemoLocalCommand.parse("WhatsApp kholo")?.kind)
        assertEquals(LocalKind.STOP, MemoLocalCommand.parse("ruko")?.kind)
    }
}
