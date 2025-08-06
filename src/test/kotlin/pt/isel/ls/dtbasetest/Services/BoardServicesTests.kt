package pt.isel.ls.dtbasetest.Services

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.After
import org.junit.Before
import org.junit.Test
import pt.isel.ls.DATA.Mem.BoardMEM
import pt.isel.ls.DATA.Mem.UsersMEM
import pt.isel.ls.SERVICES.ServicesBoard
import pt.isel.ls.SERVICES.ServicesUser
import pt.isel.ls.UserInfo
import pt.isel.ls.showBoard
import pt.isel.ls.showCard
import pt.isel.ls.showJob

val DBboard = BoardMEM()
val DBuser = UsersMEM()
val servicesUser = ServicesUser(DBuser, DBboard)

class BoardServicesTests : ServicesBoard(DBboard) {

    private val userNameOriginal = "TestName"
    private val userEmailOriginal = "testEmail@testing.comm"
    private val boardNameOriginal = "Name"
    private val boardDescriptionOriginal = "Description of the Board"
    private val listNameOriginal = "Name of the List"
    private val cardNameOriginal = "Name of the Card"
    private val cardDescriptionOriginal = "Description of the Card"

    private val boardNameSecondary = "Name1"
    private val boardDescriptionSecondary = "Description of the 1"
    private val listNameSecondary = "Name of the List1"
    private val cardNameSecondary = "Name of the Card1"
    private val cardDescriptionSecondary = "Description of the Card1"

    private lateinit var token: String
    private lateinit var user: UserInfo
    private lateinit var board: showBoard
    private lateinit var list: showJob
    private lateinit var card: showCard

    @Before
    fun `Create a User for the tests`() {
        user = servicesUser.CreateUserServices(userNameOriginal, userEmailOriginal, "password")
        token = user.token
        board = CreateBoardServices(token, boardNameOriginal, boardDescriptionOriginal)
        list = CreateListServices(token, listNameOriginal, boardNameOriginal)
        card = CreateCardServices(token, boardNameOriginal, list.id, cardNameOriginal, cardDescriptionOriginal, null)
    }

    @After
    fun `Erase the User created in the begining`() {
        DeleteCardServices(token, card.id)
        DeleteListServices(token, list.id)
        DeleteBoardServices(token, board.name)
        servicesUser.DeleteUserServices(token)
    }

    @Test
    fun `Create Board`() {
        val boardInfo = CreateBoardServices(token, boardNameSecondary, boardDescriptionSecondary)
        assertNotNull(boardInfo)
        assertEquals("Name1", boardInfo.name)
        assertEquals("Description of the 1", boardInfo.Description)
        assertEquals(showBoard::class, boardInfo::class)
        DeleteBoardServices(token, boardInfo.name)
    }

    @Test
    fun `Add User to Board`() {
        val users = GetUsersInBoardServices(token, board.name, 0, null)
        assertNotNull(users)
        assertNotNull(users.find { it == user.email })
    }

    @Test
    fun `Get information of a Board`() {
        val info = GetInfoBoardServices(token, board.name)
        assertNotNull(info)
        assertEquals("Name", info.name)
        assertEquals("Description of the Board", info.Description)
        assertEquals(showBoard::class, info::class)
    }

    @Test
    fun `Create List on a Board`() {
        val listInfo = CreateListServices(token, listNameSecondary, board.name)
        assertNotNull(listInfo)
        assertEquals("Name of the List1", listInfo.name)
        assertNotNull(listInfo.id)
        assertEquals(showJob::class, listInfo::class)
        DeleteListServices(token, listInfo.id)
    }

    @Test
    fun `Get Lists of a Board`() {
        val lists = GetAllListsInBoardServices(token, board.name, 0, null)
        assertNotNull(lists)
        assertEquals(list, lists.jobs.first())
    }

    @Test
    fun `Get information of a List`() {
        val listInfo = GetListDetailsServices(token, list.id, board.name)
        assertNotNull(listInfo)
        assertEquals(list.id, listInfo.id)
        assertEquals(list.name, listInfo.name)
    }

    @Test
    fun `Create a Card`() {
        val cardInfo = CreateCardServices(token, board.name, list.id, cardNameSecondary, cardDescriptionSecondary, null)
        assertNotNull(cardInfo)
        assertEquals(cardNameSecondary, cardInfo.name)
        DeleteCardServices(token, cardInfo.id)
    }

    @Test
    fun `Get Cards of a List`() {
        val cards = GetAllCardsFromListServices(token, list.id, board.name, 0, null)
        assertNotNull(cards)
        assertNotNull(cards.list.find { it.name == card.name })
    }

    @Test
    fun `Get information of a Card`() {
        val info = GetCardInfoServices(token, board.name, list.id, card.id)
        assertNotNull(info)
        assertEquals(card.id, info.id)
        assertEquals(card.name, info.name)
        assertEquals(card.description, info.description)
    }

    @Test
    fun `Move a Card to another List`() {
        val tempList = CreateListServices(token, "temp", board.name)
        MoveCardServices(token, card.id, list.id, tempList.id, 1000, board.name)
        val newListCards = GetAllCardsFromListServices(token, tempList.id, board.name, 0, null)
        assertNotNull(newListCards)
        assertEquals(1, newListCards.list.size)
        assertEquals(card.id, newListCards.list.first().id)
        DeleteListServices(token, tempList.id)
    }
}
