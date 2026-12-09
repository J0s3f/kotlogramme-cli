package org.kotlogramme.cli.adapter.cli

import org.kotlogramme.cli.domain.ForumTopic
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ForumTopicsCommandTest {
    private val topic = ForumTopic(
        id = 2,
        title = "General",
        createdAt = Instant.parse("2026-01-01T12:00:00Z"),
        topMessageId = 40,
        iconEmojiId = 99,
        unreadCount = 3,
        unreadMentions = 1,
        pinned = true,
        closed = false,
        hidden = false,
        mine = true,
    )

    @Test
    fun `topics lists with the default limit and no filters`() {
        val fake = FakeForumTopics(listOf(topic))
        val fixture = cliFixture(forumTopics = fake)

        val result = fixture.run("topics", "@forum")

        assertEquals(0, result.statusCode)
        assertEquals(listOf(ForumTopicsCall("@forum", 50, null, null, null, null)), fake.calls)
        assertEquals(
            listOf(
                "id\ttitle\tcreated\tunread\tmentions\tpinned\tclosed\thidden\ticon",
                "2\tGeneral\t2026-01-01T12:00:00Z\t3\t1\tyes\t\t\t99",
            ),
            fixture.output.lines,
        )
    }

    @Test
    fun `topics passes every filter to the use case`() {
        val fake = FakeForumTopics(listOf(topic))
        val fixture = cliFixture(forumTopics = fake)

        fixture.run("topics", "@forum", "--query", "bugs", "--closed", "--icon", "99", "--limit", "20", "--after", "1000:40:2")

        assertEquals(listOf(ForumTopicsCall("@forum", 20, "1000:40:2", "bugs", true, 99L)), fake.calls)
    }

    @Test
    fun `--open asks for open topics only`() {
        val fake = FakeForumTopics(listOf(topic))

        cliFixture(forumTopics = fake).run("topics", "@forum", "--open")

        assertEquals(false, fake.calls.single().closed)
    }

    @Test
    fun `--closed and --open together are a usage error`() {
        val fake = FakeForumTopics(listOf(topic))

        val result = cliFixture(forumTopics = fake).run("topics", "@forum", "--closed", "--open")

        assertTrue(result.statusCode != 0)
        assertTrue(fake.calls.isEmpty())
    }

    @Test
    fun `a full page prints the cursor of its last topic`() {
        val topics = (1..3).map { topic.copy(id = it, topMessageId = 10 * it) }
        val fixture = cliFixture(forumTopics = FakeForumTopics(topics))

        fixture.run("topics", "@forum", "--limit", "3")

        assertTrue(
            fixture.output.text.contains("# next: --after 1767268800000:30:3"),
            fixture.output.text,
        )
    }

    @Test
    fun `a short page has no cursor`() {
        val fixture = cliFixture(forumTopics = FakeForumTopics(listOf(topic)))

        fixture.run("topics", "@forum")

        assertFalse(fixture.output.text.contains("# next:"), fixture.output.text)
    }

    @Test
    fun `a malformed cursor is rejected`() {
        val fixture = cliFixture(forumTopics = FakeForumTopics(listOf(topic)))

        val result = fixture.run("topics", "@forum", "--after", "abc")

        assertEquals(1, result.statusCode)
        assertTrue(result.stderr.contains("malformed cursor"), "stderr was: ${result.stderr}")
    }
}
