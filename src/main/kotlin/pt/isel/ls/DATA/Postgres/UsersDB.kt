package pt.isel.ls.DATA.Postgres

import org.postgresql.ds.PGSimpleDataSource
import pt.isel.ls.DATA.Data
import pt.isel.ls.UserInfo

open class UsersDB(private val connection: PGSimpleDataSource, private val jdbcDatabaseURL: String) : Data.User {
    override fun CreateUser(name: String, email: String, token: String, password: String): UserInfo? {
        val dataSource = connection

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("insert into users values (default, '$name', '$email', '$token','$password')")
            stm.executeUpdate()

            val stm2 = it.prepareStatement("select * from users where email = '$email'")
            val rs = stm2.executeQuery()
            val x = rs.next()
            if (!x) return null

            val nametable = rs.getString("nameuser")
            val emailtable = rs.getString("email")
            val tokentable = rs.getString("token")

            return UserInfo(nametable, emailtable, tokentable)
        }
    }

    override fun GetUser(email: String): UserInfo? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from users where email = '$email'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            val name = rs.getString("nameuser")
            val emailtable = rs.getString("email")
            val token = rs.getString("token")

            return UserInfo(name, emailtable, token)
        }
    }

    override fun LoginUser(email: String, password: String): String? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from users where email = '$email' and password='$password'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null

            return rs.getString("token")
        }
    }

    override fun DeleteUser(email: String) {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("delete from users where email = '$email'")
            stm.executeUpdate()
        }
    }
}
