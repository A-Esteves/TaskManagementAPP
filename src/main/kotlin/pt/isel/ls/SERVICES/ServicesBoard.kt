package pt.isel.ls.SERVICES

import kotlinx.datetime.Instant
import pt.isel.ls.BoardwJobwCard
import pt.isel.ls.Boardwlist
import pt.isel.ls.DATA.Data
import pt.isel.ls.showBoard
import pt.isel.ls.showCard
import pt.isel.ls.showJob
import java.lang.IllegalArgumentException

open class ServicesBoard(private val DBboard: Data.Board) {

    fun CreateBoardServices(token: String, NameBoard: String, description: String): showBoard {
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        if (DBboard.GetallBoards().find { x -> x.name == NameBoard } != null) throw IllegalArgumentException()
        DBboard.CreateBoard(NameBoard, description, email)
        val bool = DBboard.GetUserBoards(email, null, null)
        val board = DBboard.GetBoardInfo(NameBoard) ?: throw IllegalArgumentException()
        if (bool.find { name -> name == NameBoard } == NameBoard) {
            return board
        } else {
            throw UnsupportedOperationException(
                "User Unauthorized"
            )
        }
    }

    fun AddUsertoBoardServices(token: String, BoardName: String, email: String): List<String> {
        val e = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        if (DBboard.GetBoardUsers(BoardName, null, null).find { user -> user == e } == null ||
            DBboard.GetBoardUsers(BoardName, null, null).find { user -> user == email } != null
        ) {
            throw IllegalArgumentException()
        }
        DBboard.AddUsertoBoard(email, BoardName)
        return DBboard.GetBoardUsers(BoardName, null, null)
    }

    fun GetUsersInBoardServices(token: String, Board: String, skip: Int, limit: Int?): List<String> {
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        if (limit != null) {
            if (skip < 0 || limit < 0) throw IllegalArgumentException()
        }
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { name -> name == Board } == null) throw UnsupportedOperationException("User Unauthorized")
        return DBboard.GetBoardUsers(Board, skip, limit)
    }

    fun GetAllListsInBoardServices(token: String, Board: String, skip: Int, limit: Int?): Boardwlist {
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        if (limit != null) {
            if (skip < 0 || limit < 0) throw IllegalArgumentException()
        }
        val b = DBboard.GetallBoards()
        if (b.find { board -> board.name == Board } == null) throw IllegalArgumentException()
        val bool = DBboard.GetUserBoards(email, null, null)
        val lists = DBboard.GetListsFromBoard(Board, skip, limit) ?: throw IllegalArgumentException()
        if (bool.find { name -> name == Board } != null) return lists else throw UnsupportedOperationException("User Unauthorized")
    }

    fun GetInfoBoardServices(token: String, Board: String): showBoard {
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { name -> name == Board } == null) throw UnsupportedOperationException("User Unauthorized")
        val b = DBboard.GetallBoards()
        if (b.find { board -> board.name == Board } == null) throw IllegalArgumentException()
        return DBboard.GetBoardInfo(Board) ?: throw IllegalArgumentException()
    }

    fun CreateListServices(token: String, name: String, boardName: String): showJob {
        val b = DBboard.GetallBoards()
        if (b.find { board -> board.name == boardName } == null) throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { Name -> Name == boardName } == null) throw UnsupportedOperationException("User Unauthorized")
        val listId = DBboard.CreateList(boardName, name)
        if (listId != null) {
            return DBboard.GetListInfo(listId)
                ?: throw IllegalArgumentException()
        } else {
            throw IllegalArgumentException()
        }
    }

    fun GetListDetailsServices(token: String, listid: Int, boardname: String): showJob {
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { name -> name == boardname } == null) throw IllegalArgumentException()
        return DBboard.GetListInfo(listid) ?: throw IllegalArgumentException()
    }

    fun CreateCardServices(
        token: String,
        boardName: String,
        listid: Int,
        name: String,
        description: String,
        dueDate: Instant?
    ): showCard {
        val b = DBboard.GetallBoards()
        if (b.find { board -> board.name == boardName } == null) throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { Name -> Name == boardName } == null) throw UnsupportedOperationException("User Unauthorized")
        val l = DBboard.GetListInfoandhisbooard(listid) ?: throw IllegalArgumentException()
        if (l.boardname != boardName) throw IllegalArgumentException()
        val cardId = DBboard.CreateCard(l.id, name, description, dueDate, boardName)
        if (cardId != null) {
            return DBboard.GetCardInfo(cardId)
                ?: throw IllegalArgumentException()
        } else {
            throw IllegalArgumentException()
        }
    }

    fun GetCardInfoServices(
        token: String,
        boardName: String,
        listid: Int,
        Cardid: Int
    ): showCard {
        val b = DBboard.GetallBoards()
        if (b.find { board -> board.name == boardName } == null) throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { name -> name == boardName } == null) throw UnsupportedOperationException("User Unauthorized")

        val l = DBboard.GetListInfoandhisbooard(listid) ?: throw IllegalArgumentException()
        if (l.boardname != boardName) throw IllegalArgumentException()

        val list = DBboard.GetListOfaCard(Cardid) ?: throw IllegalArgumentException()
        if (list != listid) throw IllegalArgumentException()

        val card = DBboard.GetCardInfo(Cardid) ?: throw IllegalStateException()
        return card
    }

    fun GetAllCardsFromListServices(
        token: String,
        listid: Int,
        boardName: String,
        skip: Int,
        limit: Int?
    ): BoardwJobwCard {
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        if (limit != null) {
            if (skip < 0 || limit < 0) throw IllegalArgumentException()
        }

        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { name -> name == boardName } == null) throw UnsupportedOperationException("User Unauthorized")
        val l = DBboard.GetListInfoandhisbooard(listid) ?: throw IllegalArgumentException()

        if (l.boardname != boardName) throw IllegalArgumentException()
        val r = DBboard.GetAllCardsFromList(l.id, skip, limit)

        if (r != null) return r else throw IllegalArgumentException()
    }

    fun MoveCardServices(
        token: String,
        cardId: Int,
        listIDold: Int,
        lid: Int,
        cix: Int,
        nameboard: String
    ): showCard {
        val b = DBboard.GetallBoards()
        if (b.find { board -> board.name == nameboard } == null) throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { name -> name == nameboard } == null) throw UnsupportedOperationException("User Unauthorized")
        val listsfromboard = DBboard.GetListsFromBoard(nameboard, null, null) ?: throw IllegalArgumentException()
        val lold = DBboard.GetListInfo(listIDold) ?: throw IllegalArgumentException()
        val lnew = DBboard.GetListInfo(lid) ?: throw IllegalArgumentException()
        if (listsfromboard.jobs.find { l -> l == lold } == null && listsfromboard.jobs.find { l -> l == lnew } == null) throw IllegalArgumentException()
        val card = DBboard.GetCardInfo(cardId) ?: throw IllegalArgumentException()
        val cardsfromlist = DBboard.GetAllCardsFromList(lold.id, null, null) ?: throw IllegalArgumentException()
        if (cardsfromlist.list.find { c -> c.id == card.id } == null) throw IllegalArgumentException()
        DBboard.MoveCard(card.id, lnew.id, cix)
        return DBboard.GetCardInfo(cardId) ?: throw IllegalArgumentException()
    }

    fun DeleteCardServices(token: String, CardId: Int): String {
        val card = DBboard.GetCardInfo(CardId) ?: throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val list = DBboard.GetListOfaCard(card.id) ?: throw IllegalArgumentException()
        val boards = DBboard.GetUserBoards(email, null, null)
        boards.find { board -> board == DBboard.GetBoardofAList(list) }
            ?: throw UnsupportedOperationException("User Unauthorized")
        DBboard.DeleteCard(CardId)
        return "The card with id $CardId was deleted "
    }

    fun DeleteListServices(token: String, listId: Int): String {
        DBboard.GetListInfo(listId) ?: throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val boards = DBboard.GetUserBoards(email, null, null)
        boards.find { board -> board == DBboard.GetBoardofAList(listId) }
            ?: throw UnsupportedOperationException("User Unauthorized")
        DBboard.DeleteList(listId)
        return "The list with id $listId was deleted "
    }

    fun DeleteBoardServices(token: String, boardName: String): String {
        DBboard.GetBoardInfo(boardName) ?: throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val boards = DBboard.GetUserBoards(email, null, null)
        boards.find { board -> board == boardName } ?: throw UnsupportedOperationException("User Unauthorized")
        DBboard.DeleteBoard(boardName)
        return "The Board with name $boardName was deleted "
    }

    fun DeleteUserfromBoardServices(token: String, email: String, BoardName: String): String {
        val user = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val userinboard = DBboard.GetBoardUsers(BoardName, null, null)
        if (userinboard.find { u -> u == user } == null || userinboard.find { u -> u == email } == null) throw IllegalArgumentException()
        DBboard.DeleteBoardAndUser(email, BoardName)
        DBboard.GetBoardWnoUsers().forEach { DBboard.DeleteBoard(it) }
        return "The user with $email was removed from the board $BoardName "
    }

    fun archiveCardServices(token: String, cardId: Int, listID: Int, nameboard: String): Boolean {
        val b = DBboard.GetallBoards()
        if (b.find { board -> board.name == nameboard } == null) throw IllegalArgumentException()
        val email = DBboard.getemailwithtoken(token) ?: throw UnsupportedOperationException("User Unauthorized")
        val bool = DBboard.GetUserBoards(email, null, null)
        if (bool.find { name -> name == nameboard } == null) throw UnsupportedOperationException("User Unauthorized")

        val listsfromboard = DBboard.GetListsFromBoard(nameboard, null, null) ?: throw IllegalArgumentException()
        val list = DBboard.GetListInfo(listID) ?: throw IllegalArgumentException()
        if (listsfromboard.jobs.find { l -> l == list } == null) throw IllegalArgumentException()

        val card = DBboard.GetCardInfo(cardId) ?: throw IllegalArgumentException()
        val cardsfromlist = DBboard.GetAllCardsFromList(list.id, null, null) ?: throw IllegalArgumentException()
        if (cardsfromlist.list.find { c -> c.id == card.id } == null) throw IllegalArgumentException()

        return DBboard.archiveCard(card.id)
    }
}
