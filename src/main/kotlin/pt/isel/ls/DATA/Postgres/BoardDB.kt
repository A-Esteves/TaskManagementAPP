package pt.isel.ls.DATA.Postgres

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.postgresql.ds.PGSimpleDataSource
import pt.isel.ls.BoardwJobwCard
import pt.isel.ls.Boardwlist
import pt.isel.ls.Card
import pt.isel.ls.DATA.Data
import pt.isel.ls.showBoard
import pt.isel.ls.showCard
import pt.isel.ls.showJob
import pt.isel.ls.showJobandboard

open class BoardDB(private val connection: PGSimpleDataSource, private val jdbcDatabaseURL: String) : Data.Board {
    private fun SkipAndLimit(skip: Int?, limit: Int?): String {
        if (skip == 0 && limit != null) {
            return "skip0limit_NOTNULL"
        } else if (skip != 0 && skip != null && limit == null) {
            return "skipNOTZero_limitNULL"
        } else if (skip == 0 && limit == null) {
            return "skip0_limitNULL"
        } else if (skip != null && limit != null) {
            return "skipNOTNULL_limitNOTNULL"
        } else {
            return ""
        }
    }

    override fun CreateBoard(name: String, description: String, email: String): String? {
        val dataSource = connection

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("insert into BOARD values (default, '$name', '$description')")
            stm.executeUpdate()
            val stm1 = it.prepareStatement("insert into boardsandusers values ( '$email', '$name')")
            stm1.executeUpdate()
            val stm2 = it.prepareStatement("select name from BOARD where name = '$name'")
            val rs = stm2.executeQuery()
            val x = rs.next()
            if (!x) return null
            val name = rs.getString("name")
            return name
        }
    }

    override fun getemailwithtoken(token: String): String? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select email from users where token = '$token'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            return rs.getString("email")
        }
    }

    override fun AddUsertoBoard(UserEmail: String, BoardName: String) {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("insert into BOARDSandUSERS values ('$UserEmail', '$BoardName')")
            stm.executeUpdate()
        }
    }

    override fun GetUserBoards(userEmail: String, skip: Int?, limit: Int?): ArrayList<String> {
        val dataSource = connection
        val BoardList = ArrayList<String>()

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            when (SkipAndLimit(skip, limit)) {
                "skip0limit_NOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' LIMIT '$limit';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }

                "skipNOTZero_limitNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }

                "skipNOTNULL_limitNOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' LIMIT '$limit'  OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }

                else -> {
                    val stm = it.prepareStatement("select * from BOARDSandUSERS where email = '$userEmail'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }
            }
        }
    }

    override fun SearchUserBoardsNLIMIT(userEmail: String, skip: Int?, limit: Int?, NLimit: Int): List<String> {
        val dataSource = connection
        val BoardList = ArrayList<String>()

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            when (SkipAndLimit(skip, limit)) {
                "skip0limit_NOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")

                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }

                    if (limit == null) return emptyList()
                    return BoardList.take(limit)
                }

                "skipNOTZero_limitNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }
                    if (skip == null) return emptyList()
                    return BoardList.drop(skip)
                }

                "skipNOTNULL_limitNOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }
                    if (skip == null || limit == null) return emptyList()
                    return BoardList.drop(skip).take(limit)
                }

                else -> {
                    val stm = it.prepareStatement("select * from BOARDSandUSERS where email = '$userEmail'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }
                    return BoardList
                }
            }
        }
    }

    override fun checkNumberOfLists(boardName: String): Int? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm =
                it.prepareStatement("SELECT COUNT(*) AS listCount FROM LIST WHERE boardName = '$boardName';")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            return rs.getString("listcount").toInt()
        }
    }

    override fun SearchUserBoardsNLIMITANDNAME(userEmail: String, skip: Int?, limit: Int?, NLimit: Int, boardName: String): List<String> {
        val dataSource = connection
        val BoardList = ArrayList<String>()

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            when (SkipAndLimit(skip, limit)) {
                "skip0limit_NOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%')")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")

                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }

                    if (limit == null) return emptyList()
                    return BoardList.take(limit)
                }

                "skipNOTZero_limitNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%')")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }
                    if (skip == null) return emptyList()
                    return BoardList.drop(skip)
                }

                "skipNOTNULL_limitNOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%')")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }
                    if (skip == null || limit == null) return emptyList()
                    return BoardList.drop(skip).take(limit)
                }

                else -> {
                    val stm = it.prepareStatement("select * from BOARDSandUSERS where email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%')")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        if (NLimit == checkNumberOfLists(BoardName)) BoardList.add(BoardName)
                    }
                    return BoardList
                }
            }
        }
    }

    override fun SearchUserBoardsNAME(userEmail: String, skip: Int?, limit: Int?, boardName: String): ArrayList<String> {
        val dataSource = connection
        val BoardList = ArrayList<String>()

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            when (SkipAndLimit(skip, limit)) {
                "skip0limit_NOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%')  LIMIT '$limit';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }

                "skipNOTZero_limitNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%') OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }

                "skipNOTNULL_limitNOTNULL" -> {
                    val stm =
                        it.prepareStatement("SELECT * FROM BOARDSandUSERS WHERE email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%') LIMIT '$limit'  OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }

                else -> {
                    val stm = it.prepareStatement("select * from BOARDSandUSERS where email = '$userEmail' AND (LOWER(boardname) like '%$boardName' or LOWER(boardname) like '$boardName%')")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val BoardName = rs.getString("boardname")
                        BoardList.add(BoardName)
                    }
                    return BoardList
                }
            }
        }
    }

    override fun GetBoardUsers(boardname: String, skip: Int?, limit: Int?): ArrayList<String> {
        val dataSource = connection
        val emailList = ArrayList<String>()

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            when (SkipAndLimit(skip, limit)) {
                "skip0limit_NOTNULL" -> {
                    val stm =
                        it.prepareStatement("select * from BOARDSandUSERS where boardname = '$boardname' LIMIT '$limit';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val email = rs.getString("email")
                        emailList.add(email)
                    }
                    return emailList
                }

                "skipNOTZero_limitNULL" -> {
                    val stm =
                        it.prepareStatement("select * from BOARDSandUSERS where boardname = '$boardname' OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val email = rs.getString("email")
                        emailList.add(email)
                    }
                    return emailList
                }

                "skipNOTNULL_limitNOTNULL" -> {
                    val stm =
                        it.prepareStatement("select * from BOARDSandUSERS where boardname = '$boardname' LIMIT '$limit'  OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val email = rs.getString("email")
                        emailList.add(email)
                    }
                    return emailList
                }

                else -> {
                    val stm = it.prepareStatement("select * from BOARDSandUSERS where boardname = '$boardname'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val email = rs.getString("email")
                        emailList.add(email)
                    }
                    return emailList
                }
            }
        }
    }

    override fun GetBoardInfo(name: String): showBoard? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from BOARD where name = '$name'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            val BoardName = rs.getString("name")
            val BoardDesc = rs.getString("description")

            return showBoard(BoardName, BoardDesc)
        }
    }

    override fun GetallBoards(): ArrayList<showBoard> {
        val dataSource = connection
        val boardlList = ArrayList<showBoard>()
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from BOARD ")
            val rs = stm.executeQuery()
            while (rs.next()) {
                val BoardName = rs.getString("name")
                val BoardDesc = rs.getString("description")
                boardlList.add(showBoard(BoardName, BoardDesc))
            }

            return boardlList
        }
    }

    override fun CreateList(boardName: String, listName: String): Int? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("insert into LIST values (default, '$listName', '$boardName')")
            stm.executeUpdate()
            val stm2 = it.prepareStatement("select MAX(listid) as NewestId from list")
            val rs = stm2.executeQuery()
            val x = rs.next()
            if (!x) return null
            return rs.getInt("NewestId")
        }
    }

    override fun GetListsFromBoard(BoardName: String, skip: Int?, limit: Int?): Boardwlist? {
        val dataSource = connection
        val Lists = ArrayList<showJob>()

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            when (SkipAndLimit(skip, limit)) {
                "skip0limit_NOTNULL" -> {
                    val stm = it.prepareStatement("select * from LIST where boardName = '$BoardName' LIMIT '$limit';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val ListId = rs.getString("listId")
                        val Name = rs.getString("name")
                        Lists.add(showJob(ListId.toInt(), Name))
                    }
                    val board = GetBoardInfo(BoardName)
                    if (board != null) {
                        return Boardwlist(board.name, board.Description, Lists)
                    } else {
                        return null
                    }
                }

                "skipNOTZero_limitNULL" -> {
                    val stm = it.prepareStatement("select * from LIST where boardName = '$BoardName' OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val ListId = rs.getString("listId")
                        val Name = rs.getString("name")
                        Lists.add(showJob(ListId.toInt(), Name))
                    }
                    val board = GetBoardInfo(BoardName)

                    if (board != null) {
                        return Boardwlist(board.name, board.Description, Lists)
                    } else {
                        return null
                    }
                }

                "skipNOTNULL_limitNOTNULL" -> {
                    val stm =
                        it.prepareStatement("select * from LIST where boardName = '$BoardName' LIMIT '$limit'  OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val ListId = rs.getString("listId")
                        val Name = rs.getString("name")
                        Lists.add(showJob(ListId.toInt(), Name))
                    }
                    val board = GetBoardInfo(BoardName)

                    if (board != null) {
                        return Boardwlist(board.name, board.Description, Lists)
                    } else {
                        return null
                    }
                }

                else -> {
                    val stm = it.prepareStatement("select * from LIST where boardName = '$BoardName'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val ListId = rs.getString("listId")
                        val Name = rs.getString("name")

                        Lists.add(showJob(ListId.toInt(), Name))
                    }
                    val board = GetBoardInfo(BoardName)

                    if (board != null) {
                        return Boardwlist(board.name, board.Description, Lists)
                    } else {
                        return null
                    }
                }
            }
        }
    }

    override fun GetListInfo(listId: Int): showJob? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from LIST where listId = '$listId'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            val listName = rs.getString("name")

            return showJob(listId, listName)
        }
    }

    override fun GetBoardofAList(listId: Int): String? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from LIST where listId = '$listId'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            return rs.getString("boardname")
        }
    }

    override fun GetListInfoandhisbooard(listId: Int): showJobandboard? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from LIST where listid = '$listId'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            val listName = rs.getString("name")
            val BoardName = rs.getString("boardname")

            return showJobandboard(listId, listName, BoardName)
        }
    }

    override fun CreateCard(ListId: Int, cardName: String, cardDescription: String, dueDate: Instant?, boardName: String): Int? {
        val dataSource = connection
        val currentDate = Clock.System.now()

        val DDate = dueDate ?: "NULL"
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val getindex = it.prepareStatement("select MAX(listindex) as maxindex from Card where listid = '$ListId'")
            val indexrs = getindex.executeQuery()
            indexrs.next()
            val index = indexrs.getInt("maxindex") + 1
            val stm =
                it.prepareStatement("insert into CARD values (default, '$cardName', '$currentDate', $DDate, '$cardDescription', '$ListId','$index','$boardName',False)")
            stm.executeUpdate()
            val stm2 = it.prepareStatement("select MAX(cardId) as NewestId from CARD")
            val rs = stm2.executeQuery()
            val x = rs.next()
            if (!x) return null
            val id = rs.getString("NewestId")
            return id.toInt()
        }
    }

    override fun GetAllCardsFromList(listId: Int, skip: Int?, limit: Int?): BoardwJobwCard? {
        val dataSource = connection
        val Lists = ArrayList<Card>()
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            when (SkipAndLimit(skip, limit)) {
                "skip0limit_NOTNULL" -> {
                    val stm =
                        it.prepareStatement("select * from CARD where listId = '$listId' AND archived = False order by listindex LIMIT '$limit' ")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val cardId = rs.getInt("cardId")
                        val name = rs.getString("name")
                        val description = rs.getString("description")

                        Lists.add(Card(cardId, name, description))
                    }
                    val list = GetListInfoandhisbooard(listId)
                    if (list != null) {
                        return BoardwJobwCard(list.boardname, list.id, list.name, Lists)
                    } else {
                        return null
                    }
                }

                "skipNOTZero_limitNULL" -> {
                    val stm =
                        it.prepareStatement("select * from CARD where listId = '$listId' AND archived = False order by listindex OFFSET '$skip'")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val cardId = rs.getInt("cardId")
                        val name = rs.getString("name")
                        val description = rs.getString("description")

                        Lists.add(Card(cardId, name, description))
                    }
                    val list = GetListInfoandhisbooard(listId)
                    if (list != null) {
                        return BoardwJobwCard(list.boardname, list.id, list.name, Lists)
                    } else {
                        return null
                    }
                }

                "skipNOTNULL_limitNOTNULL" -> {
                    val stm =
                        it.prepareStatement("select * from CARD where listId = '$listId' AND archived = False order by listindex LIMIT '$limit'  OFFSET '$skip';")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val cardId = rs.getInt("cardId")
                        val name = rs.getString("name")
                        val description = rs.getString("description")

                        Lists.add(Card(cardId, name, description))
                    }
                    val list = GetListInfoandhisbooard(listId)
                    if (list != null) {
                        return BoardwJobwCard(list.boardname, list.id, list.name, Lists)
                    } else {
                        return null
                    }
                }

                else -> {
                    val stm = it.prepareStatement("select * from CARD where listId = '$listId' AND archived = False order by listindex")
                    val rs = stm.executeQuery()
                    while (rs.next()) {
                        val cardId = rs.getInt("cardId")
                        val name = rs.getString("name")
                        val description = rs.getString("description")

                        Lists.add(Card(cardId, name, description))
                    }
                    val list = GetListInfoandhisbooard(listId)
                    if (list != null) {
                        return BoardwJobwCard(list.boardname, list.id, list.name, Lists)
                    } else {
                        return null
                    }
                }
            }
        }
    }

    override fun GetCardInfo(cardId: Int): showCard? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from CARD where cardId = '$cardId'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            val Name = rs.getString("name")
            /*val creationDate = rs.getTimestamp("creationDate").toInstant()
        val conclusionDate = rs.getTimestamp("conclusiondate")?.toInstant()*/
            val description = rs.getString("description")
            return showCard(cardId, Name, description/*, creationDate, conclusionDate*/)
        }
    }

    override fun GetListOfaCard(cardId: Int): Int? {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm = it.prepareStatement("select * from CARD where cardId = '$cardId'")
            val rs = stm.executeQuery()
            val x = rs.next()
            if (!x) return null
            val description = rs.getString("listid")

            return description.toInt()
        }
    }

    override fun archiveCard(cardId: Int): Boolean {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm =
                it.prepareStatement("update CARD set listid = NULL , archived = True where cardId = '$cardId'")
            stm.executeUpdate()
            return true
        }
    }

    override fun MoveCard(cardId: Int, lid: Int, cix: Int) {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val getindex = it.prepareStatement("select * from Card where listindex = '$cix' AND listid = '$lid'")
            val indexrs = getindex.executeQuery()
            val boolean = indexrs.next()
            val getmaxindex = it.prepareStatement("select MAX(listindex) as maxindex from Card where listid = '$lid'")
            val maxindexrs = getmaxindex.executeQuery()
            maxindexrs.next()
            val maxindex = maxindexrs.getInt("maxindex") + 1
            var index = cix
            val currentindex = it.prepareStatement("select *  from Card where cardid = '$cardId'")
            val currentindexrs = currentindex.executeQuery()
            currentindexrs.next()
            val currindex = currentindexrs.getInt("listindex")
            val currlist = currentindexrs.getInt("listid")

            if (!boolean) {
                if (maxindex < cix || index < 1) index = maxindex
                if (currindex == cix && currlist == lid) index = cix

                val stm =
                    it.prepareStatement("update CARD set listId = '$lid', listIndex = '$index' where cardId = '$cardId'")
                stm.executeUpdate()
            } else {
                val incrementIndex =
                    it.prepareStatement("update CARD set listIndex = listIndex + 1 where listId = '$lid' AND listIndex >= '$cix'")
                incrementIndex.executeUpdate()
                val stm =
                    it.prepareStatement("update CARD set listId = '$lid', listIndex = '$index' where cardId = '$cardId'")
                stm.executeUpdate()
            }
        }
    }

    override fun DeleteBoardAndUser(email: String, boardName: String) {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm =
                it.prepareStatement("delete from boardsandusers where email = '$email' AND boardname='$boardName'")
            stm.executeUpdate()
        }
    }

    override fun DeleteBoard(boardName: String) {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm1 = it.prepareStatement("delete from board where name = '$boardName'")
            stm1.executeUpdate()
        }
    }

    override fun DeleteList(listId: Int) {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm1 = it.prepareStatement("delete from list where listid = '$listId'")
            stm1.executeUpdate()
        }
    }

    override fun DeleteCard(CardId: Int) {
        val dataSource = connection
        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm1 = it.prepareStatement("delete from card where cardid = '$CardId'")
            stm1.executeUpdate()
        }
    }

    override fun GetBoardWnoUsers(): ArrayList<String> {
        val dataSource = connection
        val list = ArrayList<String>()

        dataSource.setURL(jdbcDatabaseURL)
        dataSource.getConnection().use {
            val stm =
                it.prepareStatement("SELECT Board.name FROM BOARD WHERE Board.name NOT IN (SELECT DISTINCT boardname FROM boardsandusers); ")
            val rs = stm.executeQuery()
            while (rs.next()) {
                val BoardName = rs.getString("name")
                list.add(BoardName)
            }

            return list
        }
    }
}
