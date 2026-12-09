package org.kotlogramme.cli.adapter.telegram

import com.github.badoualy.telegram.api.TelegramPeer
import org.kotlogramme.protocol.ForumTopic as FacadeForumTopic
import org.kotlogramme.protocol.ForumTopicsPage
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class KotlogramForumTopicGatewayTest {
    private val forum = peer(id = -1001, kind = "channel", username = "forum", name = "Forum", megagroup = true)

    private fun facadeTopic(id: Int, closed: Boolean = false) = FacadeForumTopic(
        id = id,
        title = "topic $id",
        date = 1_700_000_000_000,
        iconColor = 1,
        iconEmojiId = if (id == 1) 77 else null,
        topMessageId = 40 + id,
        readInboxMaxId = 0,
        readOutboxMaxId = 0,
        unreadCount = 3,
        unreadMentionsCount = 2,
        unreadReactionsCount = 0,
        unreadPollVotesCount = 0,
        pinned = id == 1,
        closed = closed,
    )

    @Test
    fun `the first page starts from zero offsets and sends every filter`() {
        val operations = FakeForumTopicOperations(ForumTopicsPage(count = 1, topics = listOf(facadeTopic(1))))

        gateway(operations).topics("@forum", 10, null, "bugs", true, 77L)

        val call = operations.calls.single()
        assertEquals(forum, call.peer)
        assertEquals("bugs", call.query)
        assertEquals(true, call.closed)
        assertEquals(77L, call.iconEmojiId)
        assertEquals(Triple(0L, 0, 0), Triple(call.offsetDate, call.offsetId, call.offsetTopic))
        assertEquals(10, call.limit)
    }

    @Test
    fun `no filter is sent as null`() {
        val operations = FakeForumTopicOperations(ForumTopicsPage(count = 0))

        gateway(operations).topics("@forum", 10, null, null, null, null)

        val call = operations.calls.single()
        assertNull(call.query)
        assertNull(call.closed)
        assertNull(call.iconEmojiId)
    }

    @Test
    fun `a cursor continues from its date, top message and topic`() {
        val operations = FakeForumTopicOperations(ForumTopicsPage(count = 0))

        gateway(operations).topics("@forum", 10, "1700000000000:41:1", null, null, null)

        val call = operations.calls.single()
        assertEquals(Triple(1_700_000_000_000L, 41, 1), Triple(call.offsetDate, call.offsetId, call.offsetTopic))
    }

    @Test
    fun `a malformed cursor is refused before any request`() {
        val operations = FakeForumTopicOperations(ForumTopicsPage(count = 0))

        assertFailsWith<IllegalArgumentException> { gateway(operations).topics("@forum", 10, "nope", null, null, null) }
        assertEquals(0, operations.calls.size)
    }

    @Test
    fun `topics are mapped to the domain with their date as an instant`() {
        val operations = FakeForumTopicOperations(
            ForumTopicsPage(count = 2, topics = listOf(facadeTopic(1), facadeTopic(2, closed = true))),
        )

        val topics = gateway(operations).topics("@forum", 10, null, null, null, null)

        assertEquals(listOf(1, 2), topics.map { it.id })
        assertEquals(Instant.ofEpochMilli(1_700_000_000_000), topics[0].createdAt)
        assertEquals(77L, topics[0].iconEmojiId)
        assertNull(topics[1].iconEmojiId)
        assertEquals(true, topics[0].pinned)
        assertEquals(listOf(false, true), topics.map { it.closed })
        assertEquals(41, topics[0].topMessageId)
        assertEquals(3, topics[0].unreadCount)
        assertEquals(2, topics[0].unreadMentions)
    }

    private fun gateway(operations: FakeForumTopicOperations) = KotlogramForumTopicGateway(
        operations,
        ChatReferenceResolver(FakeChatOperations().apply { resolvedPeer = forum }),
    )
}

private class FakeForumTopicOperations(private val page: ForumTopicsPage) : FacadeForumTopicOperations {
    data class Call(
        val peer: TelegramPeer,
        val query: String?,
        val iconEmojiId: Long?,
        val closed: Boolean?,
        val offsetDate: Long,
        val offsetId: Int,
        val offsetTopic: Int,
        val limit: Int,
    )

    val calls = mutableListOf<Call>()

    override fun topics(
        peer: TelegramPeer,
        query: String?,
        iconEmojiId: Long?,
        closed: Boolean?,
        offsetDate: Long,
        offsetId: Int,
        offsetTopic: Int,
        limit: Int,
    ): ForumTopicsPage {
        calls += Call(peer, query, iconEmojiId, closed, offsetDate, offsetId, offsetTopic, limit)
        return page
    }
}
