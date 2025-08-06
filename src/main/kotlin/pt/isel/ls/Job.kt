package pt.isel.ls

import kotlinx.serialization.Serializable

@Serializable
data class Job(val id: Int, val name: String, var list: List<Card>)

@Serializable
data class BoardwJobwCard(val Boardname: String, val id: Int, val name: String, var list: List<Card>)

@Serializable
data class showJob(val id: Int, val name: String)

@Serializable
data class showJobandboard(val id: Int, val name: String, val boardname: String)

@Serializable
data class ListIn(val name: String)

@Serializable
data class ListInwithID(val id: Int, val cix: Int)
