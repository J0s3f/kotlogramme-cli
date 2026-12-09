package org.kotlogramme.cli.application.port.spi

import org.kotlogramme.cli.domain.ForumTopic

/** The forum-topic listing the facade exposes, in domain terms. */
interface ForumTopicGateway {
    /** Lists a page of the topics of the forum [reference]; see [org.kotlogramme.cli.application.port.api.ForumTopics.topics]. */
    fun topics(
        reference: String,
        limit: Int,
        cursor: String?,
        query: String?,
        closed: Boolean?,
        iconEmojiId: Long?,
    ): List<ForumTopic>
}
