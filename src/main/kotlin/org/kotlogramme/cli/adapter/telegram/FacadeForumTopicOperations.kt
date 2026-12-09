package org.kotlogramme.cli.adapter.telegram

import com.github.badoualy.telegram.api.TelegramClient
import com.github.badoualy.telegram.api.TelegramPeer
import org.kotlogramme.protocol.ForumTopicsPage

/**
 * The facade forum-topic call the gateway needs, narrowed to a seam a test can implement.
 */
internal interface FacadeForumTopicOperations {
    /** Lists a page of the topics of [peer], which is `messagesGetForumTopics`. */
    fun topics(
        peer: TelegramPeer,
        query: String?,
        iconEmojiId: Long?,
        closed: Boolean?,
        offsetDate: Long,
        offsetId: Int,
        offsetTopic: Int,
        limit: Int,
    ): ForumTopicsPage
}

/** The real [FacadeForumTopicOperations], delegating straight to the facade client. */
internal class KotlogramForumTopicOperations(private val client: TelegramClient) : FacadeForumTopicOperations {
    override fun topics(
        peer: TelegramPeer,
        query: String?,
        iconEmojiId: Long?,
        closed: Boolean?,
        offsetDate: Long,
        offsetId: Int,
        offsetTopic: Int,
        limit: Int,
    ): ForumTopicsPage = client.messagesGetForumTopics(
        peer,
        query = query,
        iconEmojiId = iconEmojiId,
        closed = closed,
        offsetDate = offsetDate,
        offsetId = offsetId,
        offsetTopic = offsetTopic,
        limit = limit,
    )
}
