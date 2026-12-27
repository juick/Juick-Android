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
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * Created by gerc on 10.02.2016.
 */
@Parcelize
@Serializable
data class User(
    val uid: Int = 0,
    val uname: String
) : Parcelable {
    var unreadCount: Int = 0
    val premium: Boolean = false
    val admin: Boolean = false
    val vip: List<User> = listOf()
    val ignored: List<User> = listOf()
    var hash: String? = null
    var fullname: String? = null
    var isBanned = false
    var avatar = ""
    var read: List<User>? = null
    /** Actor URI of a remote ActivityPub user; Juick reports such users without uid or avatar. */
    var uri: String? = null
    var verified: Boolean = false

    fun getId(): String {
        return uname
    }

    fun getName(): String {
        return uname
    }
}

val User.isRemote: Boolean
    get() = uid == 0 && !uri.isNullOrBlank()

/** Handle built from a remote actor URI, e.g. @aschentar@mastodon.ml. */
fun User.remoteHandle(): String? {
    val parsed = try {
        java.net.URI(uri ?: return null)
    } catch (_: Exception) {
        return null
    }
    val host = parsed.host?.takeIf { it.isNotEmpty() } ?: return null
    val name = parsed.path?.trim('/')?.substringAfterLast('/')?.trimStart('@')?.takeIf { it.isNotEmpty() } ?: return null
    return "@$name@$host"
}