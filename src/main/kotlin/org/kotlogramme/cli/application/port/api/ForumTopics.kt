package org.kotlogramme.cli.application.port.api

import org.kotlogramme.cli.domain.ForumTopic

/** The topics of a forum supergroup. */
interface ForumTopics {
    /**
     * Lists the topics of the forum [reference], one page at a time.
     *
     * [query] keeps topics whose title contains it, [closed] keeps closed (`true`) or open (`false`)
     * topics and [iconEmojiId] topics using that custom emoji. [limit] is between 1 and 100; [cursor]
     * continues from a previous page, as the `# next:` line printed it.
     */
    fun topics(
        reference: String,
        limit: Int,
        cursor: String? = null,
        query: String? = null,
        closed: Boolean? = null,
        iconEmojiId: Long? = null,
    ): List<ForumTopic>
}
