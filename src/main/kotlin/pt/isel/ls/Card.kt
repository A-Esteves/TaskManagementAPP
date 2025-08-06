package pt.isel.ls

import kotlinx.serialization.Serializable

@Serializable
data class Card(
    val id: Int,
    val name: String,
    val description: String/*, val creationDate: Instant, val conclusionDate: Instant*/
)

@Serializable
data class showCard(
    val id: Int,
    val name: String,
    val description: String/*, val creationDate: Instant, val conclusionDate: Instant?*/
)

@Serializable
data class CardIn(val name: String, val description: String)
