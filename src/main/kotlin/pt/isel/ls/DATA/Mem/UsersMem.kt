package pt.isel.ls.DATA.Mem

import pt.isel.ls.DATA.Data
import pt.isel.ls.User
import pt.isel.ls.UserInfo

var id = 1

var users = listOf<User>(
    User("admin", "admin@administrator.com", "12345abc12345", 1, "password")
    /*,User("TestName","testEmail@testing.comm","token",2,"pass")*/
)

fun idgenerator(): Int {
    return users.last().id + 1
}

open class UsersMEM() : Data.User {

    override fun CreateUser(name: String, email: String, token: String, password: String): UserInfo? {
        val user = User(name, email, token, idgenerator(), password)

        users = users + user

        return UserInfo(user.name, user.email, user.token)
    }

    override fun GetUser(email: String): UserInfo? {
        var u = users.find { user -> user.email == email } ?: return null
        return UserInfo(u.name, u.email, u.token)
    }

    override fun LoginUser(email: String, password: String): String? {
        var x = users.find { u -> (u.email == email) && (u.password == password.hashCode().toString()) } ?: return null

        return x.token
    }

    override fun DeleteUser(email: String) {
        users = users.filter { u -> u.email != email }
    }
}
