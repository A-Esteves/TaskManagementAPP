package pt.isel.ls

import kotlinx.serialization.Serializable

@Serializable
data class Board(val name: String, val Description: String, var users: List<User>, var jobs: List<Job>)

@Serializable
data class Boardwlist(val name: String, val Description: String, var jobs: ArrayList<showJob>)

@Serializable
data class showBoard(val name: String, val Description: String)
