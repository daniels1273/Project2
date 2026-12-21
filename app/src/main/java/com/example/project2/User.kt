package com.example.project2

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class User(
    var username: String,
    var bestTime: Double,
    var completed: Boolean
)

@Serializable
data class UserList(
    val users: List<User> = listOf(
        User("admin",-1.0,false)
    )
)

object UserListSerializer : Serializer<UserList> {
    override val defaultValue: UserList = UserList()

    override suspend fun readFrom(input: InputStream): UserList {
        return try {
            Json.decodeFromString(
                deserializer = UserList.serializer(),
                string = input.readBytes().decodeToString()
            )
        } catch (exception: SerializationException) {
            throw CorruptionException("Cannot read JSON playlist.", exception)
        }
    }

    override suspend fun writeTo(t: UserList, output: OutputStream) {
        output.write(
            Json.encodeToString(
                serializer = UserList.serializer(),
                value = t
            ).encodeToByteArray()
        )
    }
}

class UserRepository(private val dataStore: DataStore<UserList>) {
    val usersFlow: Flow<List<User>> = dataStore.data.map { list ->
        list.users
    }

    suspend fun updateUserAt(index: Int, updatedUser: User) {
        dataStore.updateData { currentList ->
            // make sure the index is in bounds, if not, exit
            // the lambda early and return the current list
            if (index !in currentList.users.indices) {
                return@updateData currentList
            }

            // make a mutable copy of the current list
            val mutable = currentList.users.toMutableList()

            // update list by replacing the updated User at the index
            mutable[index] = updatedUser

            // return a copy of the current UserList with
            // the users property updated to list with the change
            // included; we use toList to create an immutable version;
            // this uses the copy method, enabled by "data class"
            currentList.copy(users = mutable.toList())
        }
    }
    suspend fun addUser(user: User) {
        dataStore.updateData { currentList ->
            // Create a new mutable version of the current
            // UserList that can be added to
            val updatedUsers = currentList.users.toMutableList()

            // add new user to the end of the list
            updatedUsers.add(user)

            // return a copy of the current UserList with the users
            // property updated to an immutable verion of the modified list
            currentList.copy(users = updatedUsers.toList())
        }
    }

    suspend fun removeUserAt(index: Int) {
        dataStore.updateData { currentList ->
            // make sure the index is in bounds, if not, exit
            // the lambda early and return the current list
            if (index !in currentList.users.indices) {
                return@updateData currentList
            }

            // Create a new mutable version of the current
            // UserList that can be added to
            val updatedUsers = currentList.users.toMutableList()

            // remove user at index
            updatedUsers.removeAt(index)

            // return a copy of the current UserList with the users
            // property updated to an immutable verion of the modified list
            currentList.copy(users = updatedUsers)
        }
    }
}