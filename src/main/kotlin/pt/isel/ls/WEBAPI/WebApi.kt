package pt.isel.ls.WEBAPI

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.CREATED
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.core.Status.Companion.UNAUTHORIZED
import org.http4k.routing.path
import org.slf4j.Logger
import pt.isel.ls.CardIn
import pt.isel.ls.Email
import pt.isel.ls.ListIn
import pt.isel.ls.ListInwithID
import pt.isel.ls.SERVICES.ServicesBoard
import pt.isel.ls.SERVICES.ServicesUser
import pt.isel.ls.UserIn
import pt.isel.ls.showBoard

class WebApi(private val logger: Logger, private val servicesBoard: ServicesBoard, private val servicesUsers: ServicesUser) {

    fun logRequest(request: Request) {
        logger.info(
            "incoming request: method={}, uri={}, content-type={} accept={}",
            request.method,
            request.uri,
            request.header("content-type"),
            request.header("accept")
        )
    }

    fun handleError(e: Exception): Response {
        return when (e) {
            is IllegalArgumentException -> Response(BAD_REQUEST).body(e.message ?: "")
            is IllegalStateException -> Response(NOT_FOUND).body(e.message ?: "")
            is UnsupportedOperationException -> Response(UNAUTHORIZED).body(e.message ?: "")
            else -> Response(Status.INTERNAL_SERVER_ERROR)
        }
    }

    fun checkToken(request: Request): String? {
        val token = request.header("Authorization")?.removePrefix("Bearer ")
        return if (servicesUsers.CheckTokenServices(token) == null) null else token
    }

    fun CreateBoardWebAPi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val Board = Json.decodeFromString<showBoard>(request.bodyString())
        return try {
            Response(CREATED)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.CreateBoardServices(token, Board.name, Board.Description)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun AddUsertoBoardWebAPi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val email = Json.decodeFromString<Email>(request.bodyString())
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.AddUsertoBoardServices(token, BoardName, email.email)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun SearchUserBoardsWebAPI(request: Request): Response {
        logRequest(request)

        val token = checkToken(request) ?: return Response(UNAUTHORIZED)

        val limit = request.query("limit")?.toInt() // null->null
        val skip = request.query("skip")?.toInt() ?: 0 // null -> 0
        val name = request.query("name")
        val NList = request.query("NList")?.toInt()

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesUsers.SearchUserBoardsServices(token, name, NList, skip, limit)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun createuserWEBAPI(request: Request): Response {
        logRequest(request)
        val User = Json.decodeFromString<UserIn>(request.bodyString())
        return try {
            Response(CREATED)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesUsers.CreateUserServices(User.name, User.email, User.password)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun loginuserWEBAPI(request: Request): Response {
        logRequest(request)
        val email = request.query("email")
        val password = request.query("password")
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesUsers.loginuserServices(email, password)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun getusersinboardWEBAPI(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val board = request.path("BoardName") ?: return Response(NOT_FOUND)

        val limit = request.query("limit")?.toInt()
        val skip = request.query("skip")?.toInt() ?: 0

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.GetUsersInBoardServices(token, board, skip, limit)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun getalllistsinboardWebApi(request: Request): Response {
        logRequest(request)
        val board = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)

        val limit = request.query("limit")?.toInt()
        val skip = request.query("skip")?.toInt() ?: 0

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.GetAllListsInBoardServices(token, board, skip, limit)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun getinfoboardWEBAPI(request: Request): Response {
        logRequest(request)
        val board = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.GetInfoBoardServices(token, board)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun getuserdetailsWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesUsers.GetUserDetailsServices(token)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun CreateListWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val board = request.path("BoardName") ?: return Response(NOT_FOUND)
        val List = Json.decodeFromString<ListIn>(request.bodyString())
        return try {
            Response(CREATED)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.CreateListServices(token, List.name, board)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun GetListDetailsWEBAPI(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val ListID = request.path("ListID") ?: return Response(BAD_REQUEST)
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.GetListDetailsServices(token, ListID.toInt(), BoardName)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun CreateCardWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val ListID = request.path("ListID") ?: return Response(BAD_REQUEST)
        val card = Json.decodeFromString<CardIn>(request.bodyString())
        return try {
            Response(CREATED)
                .header("content-type", "application/json")
                .body(
                    Json.encodeToString(
                        servicesBoard.CreateCardServices(
                            token,
                            BoardName,
                            ListID.toInt(),
                            card.name,
                            card.description,
                            null
                        )
                    )
                )
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun GetCardInfoWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val ListID = request.path("ListID") ?: return Response(BAD_REQUEST)
        val CardID = request.path("CardID") ?: return Response(BAD_REQUEST)
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.GetCardInfoServices(token, BoardName, ListID.toInt(), CardID.toInt())))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun GetAllCardsFromListWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val ListID = request.path("ListID") ?: return Response(BAD_REQUEST)

        val limit = request.query("limit")?.toInt()
        val skip = request.query("skip")?.toInt() ?: 0

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.GetAllCardsFromListServices(token, ListID.toInt(), BoardName, skip, limit)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun MoveCardWebApi(request: Request): Response {
        logRequest(request)

        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val listIDold = request.path("ListID") ?: return Response(BAD_REQUEST)
        val CardID = request.path("CardID") ?: return Response(BAD_REQUEST)

        val listIDnewCix = Json.decodeFromString<ListInwithID>(request.bodyString())

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(
                    Json.encodeToString(
                        servicesBoard.MoveCardServices(
                            token,
                            CardID.toInt(),
                            listIDold.toInt(),
                            listIDnewCix.id,
                            listIDnewCix.cix,
                            BoardName
                        )
                    )
                )
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun archiveCardWebApi(request: Request): Response {
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val listID = request.path("ListID") ?: return Response(BAD_REQUEST)
        val CardID = request.path("CardID") ?: return Response(BAD_REQUEST)

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.archiveCardServices(token, CardID.toInt(), listID.toInt(), BoardName)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun DeleteUserWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)

        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesUsers.DeleteUserServices(token)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun DeleteCardWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val CardID = request.path("CardID") ?: return Response(BAD_REQUEST)
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.DeleteCardServices(token, CardID.toInt())))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun DeleteListWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val ListID = request.path("ListID") ?: return Response(BAD_REQUEST)
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.DeleteListServices(token, ListID.toInt())))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun DeleteBoardWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.DeleteBoardServices(token, BoardName)))
        } catch (e: Exception) {
            handleError(e)
        }
    }

    fun EraseUserfromBoardWebApi(request: Request): Response {
        logRequest(request)
        val token = checkToken(request) ?: return Response(UNAUTHORIZED)
        val BoardName = request.path("BoardName") ?: return Response(BAD_REQUEST)
        val email = request.query("email") ?: return Response(BAD_REQUEST)
        return try {
            Response(OK)
                .header("content-type", "application/json")
                .body(Json.encodeToString(servicesBoard.DeleteUserfromBoardServices(token, email, BoardName)))
        } catch (e: Exception) {
            handleError(e)
        }
    }
}
