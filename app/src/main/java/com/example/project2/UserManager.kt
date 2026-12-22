package com.example.project2

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

val Context.userListDataStore: DataStore<UserList> by dataStore(
    fileName = "userlist.json",
    serializer = UserListSerializer
)

class UserManager(private val repository: UserRepository) : ViewModel() {
    val users: StateFlow<List<User>> = repository.usersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun updateUserAtIndex(index: Int, updatedUsername: String, updatedBestTime: Double, updatedCompleted: Boolean) {
        // returns User at index, or null if out of bounds (prevents crashes)
        val existing = users.value.getOrNull(index)
        if (existing != null) {
            viewModelScope.launch {
                // tell the repository to update the user; pass in
                // a copy of the current user with the three properties
                // updated to the new values; this makes use of the
                // copy method, enabled by "data" class
                repository.updateUserAt(
                    index = index,
                    updatedUser = existing.copy(
                        username = updatedUsername,
                        bestTime = updatedBestTime,
                        completed = updatedCompleted
                    )
                )
            }
        }
    }

    fun addUser(username: String) {
        val newUser = User(username, -1.0, false)
        viewModelScope.launch {
            repository.addUser(newUser)
        }
    }

    fun removeUserAt(index: Int) {
        viewModelScope.launch {
            repository.removeUserAt(index)
        }
    }

    companion object {
        val factory = viewModelFactory {
            initializer {
                // get a reference to the current app
                val application = (this[APPLICATION_KEY] as Application)

                // create the UserRepository object using the application's DataStore
                val repository = UserRepository(application.userListDataStore)

                // fully initialize the UserManager object with the UserRepository
                UserManager(repository)
            }
        }
    }
}