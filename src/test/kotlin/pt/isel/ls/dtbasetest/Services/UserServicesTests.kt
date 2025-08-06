package pt.isel.ls.dtbasetest.Services

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.After
import org.junit.Before
import org.junit.Test
import pt.isel.ls.SERVICES.ServicesBoard
import pt.isel.ls.SERVICES.ServicesUser
import pt.isel.ls.UserInfo

val servicesBoard = ServicesBoard(DBboard)
class UserServicesTests : ServicesUser(DBuser, DBboard) {

    private val userName = "TestName"
    private val userEmail = "testEmail@testing.com"
    private val userName1 = "TestName1"
    private val userEmail1 = "testEmail@testing.com1"
    private val password = "password"

    private lateinit var user: UserInfo

    @Before
    fun `Create User to use in one other test`() {
        user = CreateUserServices(userName1, userEmail1, password)
    }

    @After
    fun `Erase the Users created in the begining`() {
        DeleteUserServices(user.token)
    }

    @Test
    fun `Create a User`() {
        val user1 = CreateUserServices(userName, userEmail, "password")
        assertNotNull(user1)
        assertEquals(UserInfo::class, user1::class)
        assertEquals(userEmail, user1.email)
        assertEquals(userName, user1.name)
        DeleteUserServices(user1.token)
    }

    @Test
    fun `Get a User Details`() {
        val userInfo = GetUserDetailsServices(user.token)
        assertNotNull(userInfo)
        assertEquals(UserInfo::class, userInfo::class)
        assertEquals(userEmail1, userInfo.email)
        assertEquals(userName1, userInfo.name)
    }

    @Test
    fun `Login a User`() {
        val logintoken = DBuser.LoginUser(user.email, password)
        assertNotNull(logintoken)
        assertEquals(logintoken, user.token)
    }
}
