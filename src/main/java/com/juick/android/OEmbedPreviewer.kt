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
package com.juick.android

import com.juick.App
import com.juick.api.model.LinkPreview
import com.juick.api.model.Post
import kotlinx.coroutines.CancellationException
import java.net.URI

class OEmbedPreviewer : LinkPreviewer {
    override fun hasViewableContent(post: Post): Boolean = previewUrl(post) != null

    override suspend fun getPreview(post: Post): LinkPreview? {
        val url = previewUrl(post) ?: return null
        val oembed = try {
            App.instance.api.oembed(url)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return null
        }
        if (oembed.title.isEmpty() && oembed.description.isEmpty() && oembed.image.isEmpty()) {
            return null
        }
        return LinkPreview(
            source = url,
            image = oembed.image,
            title = oembed.title,
            description = oembed.description,
            card = oembed.card,
        )
    }

    private fun previewUrl(post: Post): String? =
        post.entities
            .asSequence()
            .filter { it.type == "a" }
            .mapNotNull { it.url }
            .firstOrNull(::isPreviewable)

    private fun isPreviewable(url: String): Boolean {
        val uri = try {
            URI(url)
        } catch (_: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return false
        val host = uri.host?.lowercase() ?: return false
        return host != "juick.com" && !host.endsWith(".juick.com")
    }
}