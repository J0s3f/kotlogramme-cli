package org.kotlogramme.cli.application.service

import org.kotlogramme.cli.application.port.spi.ForumTopicGateway
import org.kotlogramme.cli.domain.ForumTopic
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ForumTopicsServiceTest {
    private val topic = ForumTopic(1, "General", Instant.EPOCH, 5, null, 0, 0, false, false, false, false)

    @Test
    fun `topics reads through the gateway with every argument`() {
        val gateway = RecordingGateway(listOf(topic))

        val result = ForumTopicsService(gateway).topics("@forum", 20, "1:2:3", "bugs", true, 9L)

        assertEquals<List<List<Any?>>>(listOf(listOf("@forum", 20, "1:2:3", "bugs", true, 9L)), gateway.calls)
        assertEquals(listOf(topic), result)
    }

    @Test
    fun `an empty query is not passed on`() {
        val gateway = RecordingGateway(emptyList())

        ForumTopicsService(gateway).topics("@forum", 20, query = "")

        assertNull(gateway.calls.single()[3])
    }

    @Test
    fun `the limit bounds are inclusive at 1 and 100`() {
        val gateway = RecordingGateway(emptyList())
        val service = ForumTopicsService(gateway)

        service.topics("@forum", 1)
        service.topics("@forum", 100)

        assertEquals(2, gateway.calls.size)
    }

    @Test
    fun `a limit outside 1 to 100 is refused before the gateway is asked`() {
        val gateway = RecordingGateway(emptyList())
        val service = ForumTopicsService(gateway)

        for (limit in listOf(0, -1, 101)) {
            assertFailsWith<IllegalArgumentException> { service.topics("@forum", limit) }
        }
        assertTrue(gateway.calls.isEmpty())
    }

    private class RecordingGateway(private val canned: List<ForumTopic>) : ForumTopicGateway {
        val calls = mutableListOf<List<Any?>>()

        override fun topics(
            reference: String,
            limit: Int,
            cursor: String?,
            query: String?,
            closed: Boolean?,
            iconEmojiId: Long?,
        ): List<ForumTopic> {
            calls += listOf(reference, limit, cursor, query, closed, iconEmojiId)
            return canned
        }
    }
}
