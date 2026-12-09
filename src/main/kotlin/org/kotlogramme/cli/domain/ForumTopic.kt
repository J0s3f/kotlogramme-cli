package org.kotlogramme.cli.domain

import java.time.Instant

/**
 * One topic of a forum supergroup.
 *
 * [topMessageId] is the newest message of the topic and, with [createdAt] and [id], what a listing
 * continues from. [iconEmojiId] is the custom emoji the topic uses as its icon, null for the default.
 */
data class ForumTopic(
    val id: Int,
    val title: String,
    val createdAt: Instant,
    val topMessageId: Int,
    val iconEmojiId: Long?,
    val unreadCount: Int,
    val unreadMentions: Int,
    val pinned: Boolean,
    val closed: Boolean,
    val hidden: Boolean,
    val mine: Boolean,
)
