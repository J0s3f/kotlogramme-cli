package org.kotlogramme.cli.adapter.format

import org.kotlogramme.cli.application.port.spi.Output
import org.kotlogramme.cli.domain.ForumTopic

internal val FORUM_TOPIC_HEADERS = listOf("id", "title", "created", "unread", "mentions", "pinned", "closed", "hidden", "icon")

/** Prints the forum topics as the configured output format. */
fun Output.renderForumTopics(topics: List<ForumTopic>) {
    table(FORUM_TOPIC_HEADERS, topics.map(::forumTopicRow))
}

/** The row for one [topic]; pure so it can be tested without an [Output]. */
internal fun forumTopicRow(topic: ForumTopic): List<String> = listOf(
    topic.id.toString(),
    topic.title,
    topic.createdAt.toString(),
    topic.unreadCount.toString(),
    topic.unreadMentions.toString(),
    if (topic.pinned) "yes" else "",
    if (topic.closed) "yes" else "",
    if (topic.hidden) "yes" else "",
    topic.iconEmojiId?.toString().orEmpty(),
)
