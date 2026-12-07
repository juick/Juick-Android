/*
 * Copyright (C) 2008-2026, Juick
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.juick.api.model

import android.os.Parcelable
import com.juick.util.StringUtils
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import java.util.*

/**
 * Created by gerc on 10.02.2016.
 */
@Parcelize
@Serializable
data class Post(
    var user: User,
    var mid: Int = 0,
    var rid: Int = 0,
    var subscribed: Boolean = false,
    var liked: Boolean = false
) : Parcelable {
    var replyto = 0
    var to: User? = null
    private var body: String? = null
    @Serializable(with = DateSerializer::class)
    private var timestamp: Date? = null
    var tags: List<String> = ArrayList()
    var replies = 0
    var likes = 0
    var repliesby: String? = null
    var replyQuote: String? = null
    /** URI of the remote message this post replies to */
    var replyToUri: String? = null
    @SerialName("attachment")
    var photo: Attachment? = null
    var friendsOnly: Boolean = false
    @SerialName("service")
    var isService = false
    var recommendations: List<User> = ArrayList()

    @Serializable
    data class Entity(
        val start: Int = 0,
        val end: Int = 0,
        val text: String = "",
        val type: String = "", // "a" = link, "q" = quote
        val url: String? = null,
    )

    @kotlinx.parcelize.IgnoredOnParcel
    var entities: List<Entity> = emptyList()

    @Transient
    var nextRid = 0

    @Transient
    var prevRid = 0
    val tagsString: String
        get() {
            val builder = StringBuilder()
            if (!tags.isEmpty()) {
                for (tag in tags) builder.append(" *").append(tag)
            }
            return builder.toString()
        }

    fun getId(): String {
        return mid.toString()
    }

    fun getText(): String {
        return body ?: ""
    }

    fun getCreatedAt(): Date {
        return timestamp ?: Date()
    }

    fun getBody(): String? {
        return body
    }

    /**
     * The generated data-class copy() only carries constructor properties, so it drops
     * body, timestamp, tags, entities, counters and attachment — use this when
     * changing [subscribed] or [liked] on a post received from the API.
     */
    fun copyFull(subscribed: Boolean = this.subscribed, liked: Boolean = this.liked): Post =
        Post(user, mid, rid, subscribed, liked).also { post ->
            post.replyto = replyto
            post.to = to
            post.body = body
            post.timestamp = timestamp
            post.tags = tags
            post.replies = replies
            post.likes = likes
            post.repliesby = repliesby
            post.replyQuote = replyQuote
            post.replyToUri = replyToUri
            post.photo = photo
            post.friendsOnly = friendsOnly
            post.isService = isService
            post.recommendations = recommendations
            post.entities = entities
            post.nextRid = nextRid
            post.prevRid = prevRid
        }

    fun setBody(body: String?) {
        this.body = body
    }

    fun getTimestamp(): Date? {
        return timestamp
    }

    fun setTimestamp(timestamp: Date?) {
        this.timestamp = timestamp
    }

    companion object {
        fun empty(): Post {
            val post = Post(user = User(0, "Juick"))
            post.timestamp = Date()
            post.body = StringUtils.EMPTY
            return post
        }
    }
}

fun Post.isReply(): Boolean {
    return rid > 0
}