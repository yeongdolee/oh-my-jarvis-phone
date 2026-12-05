package com.yeongdolee.omjphone.backend

import com.yeongdolee.omjphone.data.SettingsRepository

object VoiceBackendSelector {
    fun selectBackendId(
        voiceTarget: String,
        backends: List<AgentBackendConfig>,
    ): String? {
        val enabled = backends.filter { it.enabled }
        return when (voiceTarget) {
            SettingsRepository.VOICE_TARGET_OPENCLAW,
            SettingsRepository.VOICE_TARGET_HERMES -> enabled.firstOrNull { it.isPrimary }?.id
            else -> null
        }
    }
}
