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
package com.juick.api

import android.net.Uri
import com.juick.android.updater.Release
import com.juick.api.model.*
import com.juick.api.model.Tag
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*
import java.net.URL

/**
 * Created by gerc on 14.02.2016.
 */
interface Api {
    @GET("me")
    suspend fun me(): User
    @GET("info/{uname}")
    suspend fun info(@Path("uname") uname: String): User
    @GET("u/")
    suspend fun userByUri(@Query("uri") uri: String): User
    @POST("users/wl")
    suspend fun toggleVIP(@Query("name") userName: String): Response<Void>
    @POST("messages/set_privacy")
    suspend fun togglePrivacy(@Query("mid") mid: Int): Response<Void>
    @GET
    suspend fun getPosts(@Url url: Uri): List<Post>

    @GET("pm")
    suspend fun pm(@Query("uname") uname: String): List<Post>

    @FormUrlEncoded
    @POST("pm")
    suspend fun postPm(@Query("uname") uname: String, @Field("body") body: String): Post

    @Multipart
    @POST("post")
    suspend fun newPost(
        @Part("body") body: RequestBody?,
        @Part("uri") replyToUri: RequestBody? = null,
        @Part file: MultipartBody.Part? = null
    ): PostResponse

    @GET("v2/oembed")
    suspend fun oembed(
        @Query("url") url: String,
        @Query("activitypub") activitypub: Int? = null,
    ): Oembed

    @POST("like")
    suspend fun like(
        @Query("mid") mid: Int
    ): Post

    @POST("react")
    suspend fun react(
        @Query("mid") mid: Int,
        @Query("reactionId") reactionId: Int,
    ): Post

    @POST("subscribe")
    suspend fun subscribe(
        @Query("mid") mid: Int
    ): Post

    @GET("tags")
    suspend fun tags(): List<Tag>

    @GET("thread")
    suspend fun thread(@Query("mid") messageId: Int): List<Post>

    @POST("thread/mark_read/{mid}/{rid}")
    suspend fun markRead(@Path("mid") mid: Int, @Path("rid") rid: Int): Response<Void>

    @PUT("notifications")
    suspend fun registerPush(@Body tokens: List<ExternalToken>)

    @GET("groups_pms")
    suspend fun groupsPms(@Query("cnt") cnt: Int): Pms

    @FormUrlEncoded
    @POST("_google")
    suspend fun googleAuth(@Field("idToken") token: String): AuthResponse

    @FormUrlEncoded
    @POST("signup")
    suspend fun signup(
        @Field("username") username: String?,
        @Field("verificationCode") verificationCode: String?
    ): User
    @GET("apps/android/releases")
    suspend fun releases(): List<Release>

    @GET
    suspend fun download(@Url url: String): ResponseBody

    @Multipart
    @POST("me/upload")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): Response<Void>
}
