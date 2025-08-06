package pt.isel.ls.DATA

import kotlinx.datetime.Instant
import pt.isel.ls.BoardwJobwCard
import pt.isel.ls.Boardwlist
import pt.isel.ls.UserInfo
import pt.isel.ls.showBoard
import pt.isel.ls.showCard
import pt.isel.ls.showJob
import pt.isel.ls.showJobandboard

interface Data {

    interface Board {
        fun CreateBoard(name: String, description: String, email: String): String?

        fun getemailwithtoken(token: String): String?

        fun AddUsertoBoard(UserEmail: String, BoardName: String)

        fun GetUserBoards(userEmail: String, skip: Int?, limit: Int?): ArrayList<String>

        fun SearchUserBoardsNLIMIT(userEmail: String, skip: Int?, limit: Int?, NLimit: Int): List<String>

        fun checkNumberOfLists(boardName: String): Int?

        fun SearchUserBoardsNLIMITANDNAME(
            userEmail: String,
            skip: Int?,
            limit: Int?,
            NLimit: Int,
            boardName: String
        ): List<String>

        fun SearchUserBoardsNAME(userEmail: String, skip: Int?, limit: Int?, boardName: String): ArrayList<String>

        fun GetBoardUsers(boardname: String, skip: Int?, limit: Int?): ArrayList<String>

        fun GetBoardInfo(name: String): showBoard?

        fun GetallBoards(): ArrayList<showBoard>

        fun CreateList(boardName: String, listName: String): Int?

        fun GetListsFromBoard(BoardName: String, skip: Int?, limit: Int?): Boardwlist?

        fun GetListInfo(listId: Int): showJob?

        fun GetBoardofAList(listId: Int): String?

        fun GetListInfoandhisbooard(listId: Int): showJobandboard?

        fun CreateCard(
            ListId: Int,
            cardName: String,
            cardDescription: String,
            dueDate: Instant?,
            boardName: String
        ): Int?

        fun GetAllCardsFromList(listId: Int, skip: Int?, limit: Int?): BoardwJobwCard?

        fun GetCardInfo(cardId: Int): showCard?

        fun GetListOfaCard(cardId: Int): Int?

        fun archiveCard(cardId: Int): Boolean

        fun MoveCard(cardId: Int, lid: Int, cix: Int)

        fun DeleteBoardAndUser(email: String, boardName: String)

        fun DeleteBoard(boardName: String)

        fun DeleteList(listId: Int)
        fun DeleteCard(CardId: Int)

        fun GetBoardWnoUsers(): ArrayList<String>
    }

    interface User {

        fun CreateUser(name: String, email: String, token: String, password: String): UserInfo?

        fun GetUser(email: String): UserInfo?
        fun LoginUser(email: String, password: String): String?

        fun DeleteUser(email: String)
    }
}
