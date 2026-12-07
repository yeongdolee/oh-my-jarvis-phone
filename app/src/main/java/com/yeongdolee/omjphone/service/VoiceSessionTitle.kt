package com.yeongdolee.omjphone.service

import android.content.Context
import com.yeongdolee.omjphone.backend.BackendManager
import com.yeongdolee.omjphone.backend.BackendType
import com.yeongdolee.omjphone.backend.PrimaryBackendDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

internal data class VoiceSessionExchange(
    val currentTitle: String,
    val userText: String,
    val assistantText: String,
    val agentId: String? = null,
)

internal object VoiceSessionTitle {
    private const val MAX_TITLE_CODE_POINTS = 20
    private const val REQUEST_TIMEOUT_MS = 30_000L

    suspend fun generate(context: Context, exchange: VoiceSessionExchange): String? = generate(exchange) {
        val hermes = BackendManager.getInstance(context).backends.first()
            .firstOrNull { it.enabled && it.isPrimary && it.type == BackendType.HERMES_API_SERVER }
        hermes?.let {
            PrimaryBackendDispatcher.send(
                context = context,
                userText = prompt(exchange),
                backendId = it.id,
                sessionId = null,
                agentId = exchange.agentId,
            )?.text
        }
    }

    internal suspend fun generate(
        exchange: VoiceSessionExchange,
        requestTitle: suspend () -> String?,
    ): String? = try {
        withTimeoutOrNull(REQUEST_TIMEOUT_MS) {
            acceptModelOutput(exchange.currentTitle, requestTitle())
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }

    internal fun acceptModelOutput(currentTitle: String, response: String?): String? {
        val firstLine = response?.lineSequence()?.firstOrNull { it.isNotBlank() }?.trim()
            ?: return null
        val rawTitle = firstLine.removePrefix("제목:").trim()
            .trim('"', '\'', '“', '”', '‘', '’', '`')
        val withoutEmoji = buildString {
            var index = 0
            while (index < rawTitle.length) {
                val codePoint = rawTitle.codePointAt(index)
                index += Character.charCount(codePoint)
                if (!isEmoji(codePoint)) appendCodePoint(codePoint)
            }
        }.trim()
        if (withoutEmoji.isBlank()) return null

        val endIndex = withoutEmoji.offsetByCodePoints(
            0,
            minOf(MAX_TITLE_CODE_POINTS, withoutEmoji.codePointCount(0, withoutEmoji.length)),
        )
        val title = withoutEmoji.substring(0, endIndex).trim()
        if (title.isBlank() || title.none { isKorean(it.code) }) return null
        return title.takeIf { it != currentTitle }
    }

    private fun prompt(exchange: VoiceSessionExchange): String = """
        대화의 세션 제목만 한국어로 작성하세요. 이모지를 쓰지 말고 20자 이내로 답하세요.
        현재 제목이 대화 내용을 이미 잘 설명하고 있고 주제가 같거나 바뀌었는지 확실하지 않으면 현재 제목을 그대로 답하세요.
        현재 제목이 시간 기반 이름이나 임시 이름이면 이번 대화의 핵심으로 바꾸세요.
        주제가 명확히 달라진 경우에만 새 제목으로 바꾸세요. 설명이나 따옴표는 붙이지 마세요.

        현재 제목: ${exchange.currentTitle}
        사용자: ${exchange.userText}
        어시스턴트: ${exchange.assistantText}
    """.trimIndent()

    private fun isEmoji(codePoint: Int): Boolean {
        val type = Character.getType(codePoint)
        return type == Character.OTHER_SYMBOL.toInt() ||
            type == Character.MODIFIER_SYMBOL.toInt() ||
            codePoint == 0x200D ||
            codePoint == 0x20E3 ||
            codePoint == 0xFE0E ||
            codePoint == 0xFE0F ||
            codePoint in 0x1F3FB..0x1F3FF ||
            codePoint in 0xE0020..0xE007F
    }

    private fun isKorean(codePoint: Int): Boolean =
        codePoint in 0xAC00..0xD7A3 ||
            codePoint in 0x1100..0x11FF ||
            codePoint in 0x3130..0x318F ||
            codePoint in 0xA960..0xA97F ||
            codePoint in 0xD7B0..0xD7FF
}
