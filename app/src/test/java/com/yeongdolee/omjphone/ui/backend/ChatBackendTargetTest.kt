package com.yeongdolee.omjphone.ui.backend

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatBackendTargetTest {
    @Test fun `voice messages defer to Primary when Chat has an explicit override`() {
        ChatBackendTarget.set("openclaw-secondary")
        try {
            assertNull(ChatBackendTarget.backendIdForMessage(isVoiceInput = true))
        } finally {
            ChatBackendTarget.set(null)
        }
    }

    @Test fun `text messages keep the explicit Chat backend override`() {
        ChatBackendTarget.set("openclaw-secondary")
        try {
            assertEquals("openclaw-secondary", ChatBackendTarget.backendIdForMessage(isVoiceInput = false))
        } finally {
            ChatBackendTarget.set(null)
        }
    }
}
