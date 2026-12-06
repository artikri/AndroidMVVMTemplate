package com.example.userdirectory.network

import com.example.userdirectory.domain.UserListItem
import retrofit2.http.GET

interface UserListService {
    @GET("users")
    suspend fun getUserList(): List<UserListItem>
}
