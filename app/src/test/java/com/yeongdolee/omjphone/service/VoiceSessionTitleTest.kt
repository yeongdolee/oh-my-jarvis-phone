package com.yeongdolee.omjphone.service

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceSessionTitleTest {
    @Test
    fun `accepts only changed Korean titles within the limit`() {
        val currentTitle = "여행 준비"
        val supplementaryCharacter = String(Character.toChars(0x20000))
        val cases = listOf(
            Case("null model response", null, null),
            Case("blank response", " \n ", null),
            Case("same title", currentTitle, null),
            Case("emoji removed", "제목: \"안녕😀 여행\"", "안녕 여행"),
            Case("emoji only", "😀", null),
            Case("non-Korean title", "A useful title", null),
            Case(
                "20 Unicode code points",
                "가".repeat(19) + supplementaryCharacter + "나",
                "가".repeat(19) + supplementaryCharacter,
            ),
        )

        cases.forEach { case ->
            val title = VoiceSessionTitle.acceptModelOutput(currentTitle, case.response)
            assertEquals(case.name, case.expected, title)
        }
    }

    @Test
    fun `returns no title when the model request fails`() = runBlocking {
        val title = VoiceSessionTitle.generate(
            VoiceSessionExchange("Voice Session 21:10", "안녕", "안녕하세요."),
        ) {
            throw IllegalStateException("model unavailable")
        }

        assertNull(title)
    }

    private data class Case(
        val name: String,
        val response: String?,
        val expected: String?,
    )
}
