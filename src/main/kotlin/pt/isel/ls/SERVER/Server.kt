package pt.isel.ls.SERVER

import org.http4k.core.Method
import org.http4k.routing.ResourceLoader
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.routing.singlePageApp
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.postgresql.ds.PGSimpleDataSource
import org.slf4j.LoggerFactory
import pt.isel.ls.DATA.Postgres.BoardDB
import pt.isel.ls.DATA.Postgres.UsersDB
import pt.isel.ls.SERVICES.ServicesBoard
import pt.isel.ls.SERVICES.ServicesUser
import pt.isel.ls.WEBAPI.WebApi

private val logger = LoggerFactory.getLogger("pt.isel.ls.SERVER.Server")
val jdbcDatabaseURL = System.getenv("JDBC_DATABASE_URL")
val connection = PGSimpleDataSource()

val userDB = UsersDB(connection, jdbcDatabaseURL)
val boardDB = BoardDB(connection, jdbcDatabaseURL)

val servuser = ServicesUser(userDB, boardDB)
val servBoard = ServicesBoard(boardDB)

val webAPI = WebApi(logger, servBoard, servuser)

fun main() {
    val usersRoutes = webAPI.run {
        routes(

            "users/login" bind Method.GET to ::loginuserWEBAPI,
            "users" bind Method.POST to ::createuserWEBAPI,
            "users" bind Method.GET to ::getuserdetailsWebApi,
            "users" bind Method.DELETE to ::DeleteUserWebApi,
            "users/search" bind Method.GET to ::SearchUserBoardsWebAPI,

            "Boards" bind Method.POST to ::CreateBoardWebAPi,

            "Boards/{BoardName}" bind Method.GET to ::getinfoboardWEBAPI,
            "Boards/{BoardName}" bind Method.DELETE to ::DeleteBoardWebApi,

            "Boards/{BoardName}/users" bind Method.PUT to ::AddUsertoBoardWebAPi,
            "Boards/{BoardName}/users" bind Method.GET to ::getusersinboardWEBAPI,
            "Boards/{BoardName}/users" bind Method.DELETE to ::EraseUserfromBoardWebApi,

            "Boards/{BoardName}/lists" bind Method.POST to ::CreateListWebApi,
            "Boards/{BoardName}/lists" bind Method.GET to ::getalllistsinboardWebApi,
            "Boards/{BoardName}/lists/{ListID}" bind Method.GET to ::GetListDetailsWEBAPI,
            "Boards/{BoardName}/lists/{ListID}" bind Method.DELETE to ::DeleteListWebApi,

            "Boards/{BoardName}/lists/{ListID}/cards" bind Method.POST to ::CreateCardWebApi,
            "Boards/{BoardName}/lists/{ListID}/cards" bind Method.GET to ::GetAllCardsFromListWebApi,
            "Boards/{BoardName}/lists/{ListID}/cards/{CardID}" bind Method.GET to ::GetCardInfoWebApi,
            "Boards/{BoardName}/lists/{ListID}/cards/{CardID}" bind Method.PUT to ::MoveCardWebApi,
            "Boards/{BoardName}/lists/{ListID}/cards/{CardID}/archive" bind Method.PUT to ::archiveCardWebApi,
            "Boards/{BoardName}/lists/{ListID}/cards/{CardID}" bind Method.DELETE to ::DeleteCardWebApi

        )
    }

    val app = routes(
        usersRoutes,
        singlePageApp(ResourceLoader.Directory("static-content"))
    )

    val jettyServer = app.asServer(Jetty(9000)).start()
    logger.info("server started listening")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
