package com.yeongdolee.omjphone.data.local

import android.app.Application
import androidx.room.Room
import com.yeongdolee.omjphone.data.local.entity.SessionEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ChatDaoTitleUpdateTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun `conditional title update rejects a stale title snapshot`() = runBlocking {
        val sessionId = UUID.randomUUID().toString()
        val oldTitle = "Voice Session 07:44"
        database.chatDao().insertSession(SessionEntity(id = sessionId, title = oldTitle))

        val updatedRows = database.chatDao().updateSessionTitleIfCurrent(
            sessionId,
            expectedTitle = oldTitle,
            newTitle = "안녕 인사",
        )
        val staleRows = database.chatDao().updateSessionTitleIfCurrent(
            sessionId,
            expectedTitle = oldTitle,
            newTitle = "주말 나들이",
        )

        assertEquals(1, updatedRows)
        assertEquals(0, staleRows)
        assertEquals("안녕 인사", database.chatDao().getSessionById(sessionId)?.title)
    }
}
