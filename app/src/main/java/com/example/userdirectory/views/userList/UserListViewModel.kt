package com.example.userdirectory.views.userList

import android.util.Log
import androidx.annotation.MainThread
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.userdirectory.network.ApiClient
import com.example.userdirectory.repository.UserListRepository
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class UserListViewModel : ViewModel() {
    data class UiState(
        val result: UserListRepository.RefreshResult? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val repository = UserListRepository(ApiClient.userListService)
    private val currentState = MutableLiveData(UiState())
    val state: LiveData<UiState> = currentState

    init {
        refresh()
    }

    @MainThread
    fun refresh() {
        val previous = checkNotNull(currentState.value)
        if (previous.isLoading) return
        currentState.value = previous.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val result = repository.fetchUsers()
                Log.d("UserDirectory", "publication operation=${result.id} users=${result.users.size}")
                currentState.value = UiState(result = result)
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                publishError(error)
            } catch (error: HttpException) {
                publishError(error)
            } catch (error: JsonParseException) {
                publishError(error)
            }
        }
    }

    private fun publishError(error: Exception) {
        Log.d("UserDirectory", "network error ${error.javaClass.simpleName}: ${error.message}")
        currentState.value = checkNotNull(currentState.value).copy(
            isLoading = false,
            error = error.message ?: error.javaClass.simpleName
        )
    }

    override fun onCleared() {
        Log.d("UserDirectory", "UserListViewModel onCleared")
    }
}
