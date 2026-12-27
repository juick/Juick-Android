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
package com.juick.android.ui.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.juick.App
import com.juick.android.UsersStore
import com.juick.api.model.User
import com.juick.api.model.isRemote
import com.juick.api.model.remoteHandle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

@Composable
fun rememberRemoteUser(user: User): User? {
    val uri = if (user.isRemote) user.uri else null
    var resolved by remember(uri) {
        mutableStateOf(uri?.let { UsersStore.get(App.instance).user(it) })
    }
    LaunchedEffect(uri) {
        if (uri == null) return@LaunchedEffect
        val store = UsersStore.get(App.instance)
        if (withContext(Dispatchers.IO) { store.user(uri) } != null) return@LaunchedEffect
        resolved = try {
            val remote = App.instance.api.userByUri(uri)
            withContext(Dispatchers.IO) { store.save(uri, remote.uname, remote.avatar, verified = true) }
            remote
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            withContext(Dispatchers.IO) {
                store.save(uri, null, null, verified = false)
                store.user(uri)
            }
        } catch (_: Exception) {
            null
        }
    }
    return resolved
}

fun User.displayName(resolved: User?): String =
    if (isRemote) resolved?.takeIf { it.verified }?.uname?.takeIf { it.isNotBlank() }
        ?: remoteHandle() ?: uname
    else uname
