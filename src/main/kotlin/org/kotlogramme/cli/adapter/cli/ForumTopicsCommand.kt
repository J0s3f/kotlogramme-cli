package org.kotlogramme.cli.adapter.cli

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.requireObject
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.groups.mutuallyExclusiveOptions
import com.github.ajalt.clikt.parameters.groups.single
import com.github.ajalt.clikt.parameters.options.convert
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.int
import com.github.ajalt.clikt.parameters.types.long
import org.kotlogramme.cli.adapter.format.renderForumTopics
import org.kotlogramme.cli.application.ListingCursor

/**
 * Lists the topics of a forum supergroup.
 *
 * `--closed` and `--open` narrow the listing to one state, and `--icon` to the topics using one custom
 * emoji; with neither state flag every topic is listed. A full page prints the cursor of its last topic.
 */
class ForumTopicsCommand : CliktCommand(name = "topics") {
    private val appContext by requireObject<AppContext>()

    private val chat by argument("chat", help = "The forum: @username, numeric id or invite link")
    private val query by option("--query", help = "Only topics whose title contains this text")
    private val state by mutuallyExclusiveOptions(
        option("--closed", help = "Only closed topics").flag().convert { true },
        option("--open", help = "Only open topics").flag().convert { false },
    ).single()
    private val icon by option("--icon", help = "Only topics using this custom emoji id").long()
    private val limit by option("--limit", help = "How many topics to list, 1 to 100").int().default(DEFAULT_LIMIT)
    private val after by option("--after", help = "The cursor to continue from, as the last page printed it")

    override fun run() {
        val topics = rejectInvalidInput {
            appContext.forumTopics().topics(chat, limit, after, query, state, icon)
        }
        appContext.output.renderForumTopics(topics)
        if (topics.size == limit) {
            appContext.output.nextPage(ListingCursor.formatTopics(topics.last()))
        }
    }

    private companion object {
        const val DEFAULT_LIMIT = 50
    }
}
