package com.example.userdirectory.views.userList

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.userdirectory.network.ApiClient
import com.example.userdirectory.repository.UserListRepository

class UserListViewModel : ViewModel() {

    private val repository = UserListRepository(ApiClient.userListService)
    private val published = MutableLiveData<UserListRepository.RefreshResult>()
    val data: LiveData<UserListRepository.RefreshResult> = published
    companion object {
        private const val TAG = "UserListViewModel"
    }
    var initialLoadRequested = false
        private set

    fun markInitialLoadRequested() {
        initialLoadRequested = true
    }

    suspend fun fetchUsers() = repository.fetchUsers()

    fun publish(result: UserListRepository.RefreshResult) {
        Log.d(TAG, "publication operation=${result.id} users=${result.users.size}")
        published.value = result
    }

    override fun onCleared() {
        Log.d(TAG, "UserListViewModel onCleared")
    }
}
