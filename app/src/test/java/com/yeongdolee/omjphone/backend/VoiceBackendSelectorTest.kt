package com.yeongdolee.omjphone.backend

import com.yeongdolee.omjphone.data.SettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceBackendSelectorTest {
    @Test fun `OpenClaw wake phrase uses Hermes Primary when both are configured`() {
        val hermes = backend("hermes", BackendType.HERMES_API_SERVER, primary = true)
        val openClaw = backend("openclaw", BackendType.OPENCLAW_HTTP)

        val selected = VoiceBackendSelector.selectBackendId(
            voiceTarget = SettingsRepository.VOICE_TARGET_OPENCLAW,
            backends = listOf(hermes, openClaw),
        )

        assertEquals("hermes", selected)
    }

    @Test fun `Hermes wake phrase uses OpenClaw Primary when both are configured`() {
        val gateway = backend("gateway", BackendType.OPENCLAW_GATEWAY, primary = true)
        val hermes = backend("hermes", BackendType.HERMES_API_SERVER)

        val selected = VoiceBackendSelector.selectBackendId(
            voiceTarget = SettingsRepository.VOICE_TARGET_HERMES,
            backends = listOf(gateway, hermes),
        )

        assertEquals("gateway", selected)
    }

    @Test fun `missing target returns null`() {
        val selected = VoiceBackendSelector.selectBackendId(
            voiceTarget = SettingsRepository.VOICE_TARGET_HERMES,
            backends = emptyList(),
        )

        assertNull(selected)
    }

    @Test fun `disabled Primary does not route voice to a secondary`() {
        val disabledHermes = backend("hermes", BackendType.HERMES_API_SERVER, primary = true).copy(enabled = false)
        val openClaw = backend("openclaw", BackendType.OPENCLAW_HTTP)

        assertNull(
            VoiceBackendSelector.selectBackendId(
                voiceTarget = SettingsRepository.VOICE_TARGET_OPENCLAW,
                backends = listOf(disabledHermes, openClaw),
            ),
        )
    }

    private fun backend(id: String, type: BackendType, primary: Boolean = false) = AgentBackendConfig(
        id = id,
        displayName = id,
        type = type,
        enabled = true,
        isPrimary = primary,
        baseUrl = "http://$id.test",
        host = "$id.test",
        port = 1234,
    )
}
