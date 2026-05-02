package repositories

import USER_DATAFILE
import models.User

class UserRepository {
    private val dataReader = DataReader(USER_DATAFILE)

    fun findByUsername(username: String): User {
        val users = getUserList()
        return users.first { user -> user.username == username }
    }

    private fun getUserList(): List<User> {
        val usersStrList = dataReader.readAllLines()
        return usersStrList.map { userStr ->
            val userDataParts = userStr.split(";")
            User(userDataParts[0], userDataParts[1])
        }
    }
}