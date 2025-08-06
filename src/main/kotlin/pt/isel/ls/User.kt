package pt.isel.ls

import kotlinx.serialization.Serializable

@Serializable
data class UserInfo(val name: String, val email: String, val token: String)

@Serializable
data class UserIn(val name: String, val email: String, val password: String)

@Serializable
data class User(val name: String, val email: String, val token: String, val id: Int, val password: String)

@Serializable
data class Email(val email: String)
