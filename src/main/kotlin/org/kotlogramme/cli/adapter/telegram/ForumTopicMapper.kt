package org.kotlogramme.cli.adapter.telegram

import org.kotlogramme.cli.domain.ForumTopic
import java.time.Instant
import org.kotlogramme.protocol.ForumTopic as FacadeForumTopic

/** Maps a facade forum topic to the domain topic a terminal lists. The facade's date is epoch milliseconds. */
internal fun FacadeForumTopic.toForumTopic(): ForumTopic = ForumTopic(
    id = id,
    title = title,
    createdAt = Instant.ofEpochMilli(date),
    topMessageId = topMessageId,
    iconEmojiId = iconEmojiId,
    unreadCount = unreadCount,
    unreadMentions = unreadMentionsCount,
    pinned = pinned,
    closed = closed,
    hidden = hidden,
    mine = mine,
)
