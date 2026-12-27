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

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.juick.api.model.User

/** Persistent profile records of ActivityPub authors, keyed by actor URI. */
class UsersStore(context: Context) : SQLiteOpenHelper(context, "users.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE users (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "uri TEXT UNIQUE NOT NULL, " +
                "uname TEXT, " +
                "avatar TEXT, " +
                "verified INTEGER NOT NULL DEFAULT 0, " +
                "fetched_at INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    }

    fun user(uri: String): User? {
        readableDatabase.query(
            "users", arrayOf("uri", "uname", "avatar", "verified"),
            "uri = ?", arrayOf(uri), null, null, null, "1",
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return User(uid = 0, uname = cursor.getString(1) ?: "").apply {
                this.uri = cursor.getString(0)
                avatar = cursor.getString(2) ?: ""
                verified = cursor.getInt(3) != 0
            }
        }
    }

    fun save(uri: String, uname: String?, avatar: String?, verified: Boolean) {
        val values = ContentValues().apply {
            put("uri", uri)
            put("uname", uname)
            put("avatar", avatar)
            put("verified", if (verified) 1 else 0)
            put("fetched_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("users", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    companion object {
        @Volatile
        private var instance: UsersStore? = null

        fun get(context: Context): UsersStore = instance ?: synchronized(this) {
            instance ?: UsersStore(context.applicationContext).also { instance = it }
        }
    }
}
