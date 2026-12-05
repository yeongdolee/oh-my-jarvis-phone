package com.yeongdolee.omjphone.service

import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService

/**
 * Service that hosts the VoiceInteractionSession.
 */
class OpenClawAssistantSessionService : VoiceInteractionSessionService() {
    override fun onNewSession(args: Bundle?): VoiceInteractionSession {
        return OpenClawSession(this, args)
    }
}
