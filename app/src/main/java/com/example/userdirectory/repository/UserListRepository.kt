package com.example.userdirectory.repository

import android.os.SystemClock
import android.util.Log
import com.example.userdirectory.domain.UserListItem
import com.example.userdirectory.network.UserListService
import com.google.gson.JsonParseException
import java.io.IOException
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException

class UserListRepository(private val service: UserListService) {
    data class RefreshResult(val id: Long, val users: List<UserListItem>)

    suspend fun fetchUsers(): RefreshResult {
        val id = nextId.incrementAndGet()
        val started = SystemClock.elapsedRealtime()
        fun log(event: String) {
            Log.d(TAG, "operation=$id request=$id $event elapsedMs=${SystemClock.elapsedRealtime() - started}")
        }
        try {
            log("HTTP start GET users")
            val users = service.getUserList()
            log("HTTP response users=${users.size}; processing start")
            delay(5000)
            log("operation completed")
            return RefreshResult(id, users.shuffled())
        } catch (error: CancellationException) {
            log("operation cancelled")
            throw error
        } catch (error: IOException) {
            log("operation failed IO: ${error.message}")
            throw error
        } catch (error: HttpException) {
            log("HTTP error code=${error.code()}; operation failed")
            throw error
        } catch (error: JsonParseException) {
            log("operation failed parsing: ${error.message}")
            throw error
        }
    }

    private companion object {
        val nextId = AtomicLong()
        const val TAG = "UserListRepository"
    }
}
