package pt.isel.ls.DATA.Mem

import kotlinx.datetime.Instant
import pt.isel.ls.Board
import pt.isel.ls.BoardwJobwCard
import pt.isel.ls.Boardwlist
import pt.isel.ls.Card
import pt.isel.ls.DATA.Data
import pt.isel.ls.Job
import pt.isel.ls.showBoard
import pt.isel.ls.showCard
import pt.isel.ls.showJob
import pt.isel.ls.showJobandboard

var Boards = listOf<Board>(
    Board("first", "first board", users, listOf(Job(1, "sdsd", listOf<Card>(Card(1, "first card", "cradcaraddassa")))))
    /*, Board("Name", "Description of the Board", users, listOf(Job(2, "Name of the List", listOf<Card>(Card(2, "Name of the Card", "Description of the Card")))))*/
)
var maxJobId = 1
var maxCardId = 1

open class BoardMEM() : Data.Board {

    override fun CreateBoard(name: String, description: String, email: String): String? {
        val u = users.find { u -> u.email == email } ?: return null
        val Board = Board(name, description, listOf(u), emptyList())
        Boards = Boards + Board

        return Board.name
    }
    override fun getemailwithtoken(token: String): String? {
        return users.find { u -> u.token == token }?.email
    }

    override fun AddUsertoBoard(UserEmail: String, BoardName: String) {
        val u = users.find { u -> u.email == UserEmail }

        var x = Boards.find { b -> b.name == BoardName }

        if (x != null && u != null) x.users = x.users + u
    }

    override fun GetUserBoards(userEmail: String, skip: Int?, limit: Int?): ArrayList<String> {
        var a = ArrayList<String>()
        var x = Boards.filter { b -> b.users.find { u -> u.email == userEmail } != null }
        x.forEach { b -> a.add(b.name) }
        return a
    }

    override fun SearchUserBoardsNLIMIT(userEmail: String, skip: Int?, limit: Int?, NLimit: Int): List<String> {
        return emptyList()
    }

    override fun checkNumberOfLists(boardName: String): Int? { return 1 }

    override fun SearchUserBoardsNLIMITANDNAME(
        userEmail: String,
        skip: Int?,
        limit: Int?,
        NLimit: Int,
        boardName: String
    ): List<String> {
        var a = listOf<String>()
        var x = Boards.filter { b -> b.users.find { u -> u.email == userEmail } != null }
        x.forEach { b -> a = a + b.name }
        return a
    }

    override fun SearchUserBoardsNAME(userEmail: String, skip: Int?, limit: Int?, boardName: String): ArrayList<String> {
        var a = ArrayList<String>()
        var x = Boards.filter { b -> b.users.find { u -> u.email == userEmail } != null }
        x.forEach { b -> a.add(b.name) }
        return a
    }

    override fun GetBoardUsers(boardname: String, skip: Int?, limit: Int?): ArrayList<String> {
        var a = ArrayList<String>()
        var x = Boards.find { b -> b.name == boardname }
        x?.users?.forEach { b -> a.add(b.email) }
        return a
    }

    override fun GetBoardInfo(name: String): showBoard? {
        var x = Boards.find { b -> b.name == name } ?: return null

        return showBoard(x.name, x.Description)
    }

    override fun GetallBoards(): ArrayList<showBoard> {
        var a = ArrayList<showBoard>()
        Boards.forEach { b -> a.add(showBoard(b.name, b.Description)) }
        return a
    }

    override fun CreateList(boardName: String, listName: String): Int? {
        var x = Boards.find { b -> b.name == boardName } ?: return null

        var i = maxJobId

        x.jobs = x.jobs + Job(i, listName, emptyList())
        maxJobId++
        return i
    }

    override fun GetListsFromBoard(BoardName: String, skip: Int?, limit: Int?): Boardwlist? {
        var x = Boards.find { b -> b.name == BoardName } ?: return null
        var a = ArrayList<showJob>()
        x.jobs.forEach { j -> a.add(showJob(j.id, j.name)) }
        return Boardwlist(x.name, x.Description, a)
    }

    override fun GetListInfo(listId: Int): showJob? {
        var x: showJob? = null
        Boards.forEach { b ->
            b.jobs.forEach { j ->
                if (j.id == listId) x = showJob(j.id, j.name)
            }
        }
        return x
    }

    override fun GetBoardofAList(listId: Int): String? {
        var x: String? = null
        Boards.forEach { b ->
            b.jobs.forEach { j ->
                if (j.id == listId) x = b.name
            }
        }
        return x
    }

    override fun GetListInfoandhisbooard(listId: Int): showJobandboard? {
        var x: showJobandboard? = null
        Boards.forEach { b ->
            b.jobs.forEach { j ->
                if (j.id == listId) x = showJobandboard(j.id, j.name, b.name)
            }
        }
        return x
    }

    override fun CreateCard(
        ListId: Int,
        cardName: String,
        cardDescription: String,
        dueDate: Instant?,
        boardName: String
    ): Int? {
        var x: Int? = null
        Boards.forEach { b ->
            b.jobs.forEach { j ->
                if (j.id == ListId && b.name == boardName) {
                    j.list = j.list + Card(maxCardId, cardName, cardDescription)
                    x = maxCardId
                    maxCardId++
                }
            }
        }
        return x
    }

    override fun GetAllCardsFromList(listId: Int, skip: Int?, limit: Int?): BoardwJobwCard? {
        var y: BoardwJobwCard? = null
        Boards.forEach { b ->
            b.jobs.forEach { j ->
                if (j.id == listId) {
                    y = BoardwJobwCard(b.name, j.id, j.name, j.list)
                }
            }
        }
        return y
    }

    override fun GetCardInfo(cardId: Int): showCard? {
        var x: showCard? = null
        Boards.forEach { b ->
            b.jobs.forEach { j ->
                j.list.forEach { c ->
                    if (c.id == cardId) x = showCard(c.id, c.name, c.description)
                }
            }
        }
        return x
    }

    override fun GetListOfaCard(cardId: Int): Int? {
        var x: Int? = null
        Boards.forEach { b ->
            b.jobs.forEach { j ->
                j.list.forEach { c ->
                    if (c.id == cardId) x = j.id
                }
            }
        }
        return x
    }

    override fun archiveCard(cardId: Int): Boolean { return true }

    override fun MoveCard(cardId: Int, lid: Int, cix: Int) {
        val board = Boards.find { b -> b.jobs.find { j -> j.id == lid } != null }
        val currlist = board?.jobs?.find { j -> j.list.find { c -> c.id == cardId } != null }
        if (board != null) {
            val fromList = board.jobs.find { j -> j.list.any { c -> c.id == currlist?.id } }
            val toList = board.jobs.find { j -> j.id == lid }

            if (fromList != null && toList != null) {
                val card = fromList.list.find { it.id == cardId }
                if (card != null) {
                    fromList.list = fromList.list.filterNot { it.id == cardId }
                    toList.list = toList.list + card
                }
            }
        }
    }

    override fun DeleteBoardAndUser(email: String, boardName: String) {}

    override fun DeleteBoard(boardName: String) {
        Boards = Boards.filter { it.name != boardName }
    }

    override fun DeleteList(listId: Int) {
        Boards = Boards.filter { it.jobs.find { it.id == listId } != null }
    }
    override fun DeleteCard(CardId: Int) {
        Boards = Boards.filter { it.jobs.find { it.list.find { it.id == CardId } != null } != null }
    }

    override fun GetBoardWnoUsers(): ArrayList<String> {
        var a = ArrayList<String>()

        var x = Boards.filter { b -> b.users.isEmpty() }

        x.forEach { b -> a.add(b.name) }

        return a
    }
}
