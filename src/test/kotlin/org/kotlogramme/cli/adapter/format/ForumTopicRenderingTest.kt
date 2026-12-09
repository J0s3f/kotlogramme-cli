package org.kotlogramme.cli.adapter.format

import org.kotlogramme.cli.application.port.spi.OutputFormat
import org.kotlogramme.cli.domain.ForumTopic
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class ForumTopicRenderingTest {
    private val topics = listOf(
        ForumTopic(2, "General", Instant.parse("2026-01-01T12:00:00Z"), 40, 99, 3, 1, true, false, false, true),
        ForumTopic(3, "Old", Instant.parse("2025-06-01T00:00:00Z"), 8, null, 0, 0, false, true, true, false),
    )

    private fun render(format: OutputFormat, block: ConsoleOutput.() -> Unit): String {
        val buffer = ByteArrayOutputStream()
        ConsoleOutput(format, PrintStream(buffer, true, Charsets.UTF_8)).block()
        return buffer.toString(Charsets.UTF_8).replace("\r\n", "\n").trimEnd()
    }

    @Test
    fun `plain topics are tab separated and flags read yes or blank`() {
        assertEquals(
            listOf(
                "id\ttitle\tcreated\tunread\tmentions\tpinned\tclosed\thidden\ticon",
                "2\tGeneral\t2026-01-01T12:00:00Z\t3\t1\tyes\t\t\t99",
                // `render` trims the output, which drops the last row's empty icon cell.
                "3\tOld\t2025-06-01T00:00:00Z\t0\t0\t\tyes\tyes",
            ),
            render(OutputFormat.PLAIN) { renderForumTopics(topics) }.lines(),
        )
    }

    @Test
    fun `json topics are an array of objects`() {
        assertEquals(
            """[{"id":"2","title":"General","created":"2026-01-01T12:00:00Z","unread":"3","mentions":"1","pinned":"yes","closed":"","hidden":"","icon":"99"}]""",
            render(OutputFormat.JSON) { renderForumTopics(topics.take(1)) },
        )
    }
}
