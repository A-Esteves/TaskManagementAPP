package pt.isel.ls.SERVICES

import pt.isel.ls.DATA.Data
import pt.isel.ls.UserInfo
import java.lang.IllegalArgumentException
import java.util.UUID

open class ServicesUser(private val DBuser: Data.User, private val DBboard: Data.Board) {

    fun DeleteUserServices(token: String): String {
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        DBuser.DeleteUser(email)
        DBboard.GetBoardWnoUsers().forEach { DBboard.DeleteBoard(it) }
        return "The user with email $email was deleted"
    }

    fun SearchUserBoardsServices(
        token: String,
        name: String?,
        NList: Int?,
        skip: Int,
        limit: Int?
    ): ArrayList<String> {
        var email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")

        if (limit != null) {
            if (skip < 0 || limit < 0) throw IllegalArgumentException()
        }

        if (name != null && NList != null) {
            return ArrayList(
                DBboard.SearchUserBoardsNLIMITANDNAME(
                    email,
                    skip,
                    limit,
                    NList,
                    name
                )
            )
        }
        if (name == null && NList != null) return ArrayList(DBboard.SearchUserBoardsNLIMIT(email, skip, limit, NList))
        if (name != null && NList == null) return DBboard.SearchUserBoardsNAME(email, skip, limit, name)
        return DBboard.GetUserBoards(email, skip, limit)
    }

    fun CreateUserServices(name: String, email: String, password: String): UserInfo {
        val token = UUID.randomUUID().toString()
        val user = DBuser.GetUser(email)
        if (user != null) throw IllegalArgumentException()
        val pss = password.hashCode()
        return DBuser.CreateUser(name, email, token, pss.toString()) ?: throw IllegalArgumentException()
    }

    fun loginuserServices(email: String?, password: String?): String {
        if (email == null || password == null) throw IllegalArgumentException()
        val pss = password.hashCode()
        return DBuser.LoginUser(email, pss.toString()) ?: throw IllegalArgumentException()
    }

    fun GetUserDetailsServices(token: String): UserInfo {
        var email = DBboard.getemailwithtoken(token) ?: throw IllegalStateException("User Not Found")

        return DBuser.GetUser(email) ?: throw IllegalStateException("User Not Found")
    }

    fun CheckTokenServices(token: String?): String? =
        if (token != null) DBboard.getemailwithtoken(token) else throw UnsupportedOperationException("User Unauthorized")
}
