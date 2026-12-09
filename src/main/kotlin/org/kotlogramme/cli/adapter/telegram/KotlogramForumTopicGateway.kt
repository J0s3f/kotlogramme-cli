package org.kotlogramme.cli.adapter.telegram

import org.kotlogramme.cli.application.ListingCursor
import org.kotlogramme.cli.application.port.spi.ForumTopicGateway
import org.kotlogramme.cli.domain.ForumTopic

/** The [ForumTopicGateway] backed by the kotlogramme facade. */
internal class KotlogramForumTopicGateway(
    private val operations: FacadeForumTopicOperations,
    private val resolver: ChatReferenceResolver,
) : ForumTopicGateway {
    override fun topics(
        reference: String,
        limit: Int,
        cursor: String?,
        query: String?,
        closed: Boolean?,
        iconEmojiId: Long?,
    ): List<ForumTopic> {
        val offset = cursor?.let(ListingCursor::parseTopics)
        return operations.topics(
            peer = resolver.resolve(reference),
            query = query,
            iconEmojiId = iconEmojiId,
            closed = closed,
            offsetDate = offset?.dateMillis ?: 0L,
            offsetId = offset?.topMessageId ?: 0,
            offsetTopic = offset?.topicId ?: 0,
            limit = limit,
        ).topics.map { it.toForumTopic() }
    }
}
