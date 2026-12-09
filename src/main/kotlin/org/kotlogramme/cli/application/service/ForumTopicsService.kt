package org.kotlogramme.cli.application.service

import org.kotlogramme.cli.application.port.api.ForumTopics
import org.kotlogramme.cli.application.port.spi.ForumTopicGateway
import org.kotlogramme.cli.domain.ForumTopic

/** Lists a forum's topics, rejecting a page size Telegram would refuse before any request is made. */
class ForumTopicsService(private val gateway: ForumTopicGateway) : ForumTopics {
    override fun topics(
        reference: String,
        limit: Int,
        cursor: String?,
        query: String?,
        closed: Boolean?,
        iconEmojiId: Long?,
    ): List<ForumTopic> {
        require(limit in 1..MAX_LIMIT) { "limit must be between 1 and $MAX_LIMIT but was $limit" }
        return gateway.topics(reference, limit, cursor, query?.takeIf { it.isNotEmpty() }, closed, iconEmojiId)
    }

    private companion object {
        const val MAX_LIMIT = 100
    }
}
