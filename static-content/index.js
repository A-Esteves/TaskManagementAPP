import router from "./router.js";
import utils from "./utils.js"
import HtmlFunctions from "./htmlFunctions.js";
import handler from "./handlers.js";

const API_BASE_URL = "https://service-ls-2223-2-leic42d-g13.onrender.com/"
//const API_BASE_URL = "http://localhost:9000/"

const handlers = handler(API_BASE_URL, utils, HtmlFunctions)
console.log(handlers)
window.addEventListener('load', loadHandler)
window.addEventListener('hashchange', hashChangeHandler)

function loadHandler(){

    router.addRouteHandler("home", handlers.getHome)
    router.addRouteHandler("LogOut", handlers.LogOut)

    router.addRouteHandler("homelogin", handlers.getHomeLoggedIn)

    router.addRouteHandler("login", handlers.logIn)
    router.addRouteHandler("signUp", handlers.signUp)

    router.addRouteHandler("users/Boards", handlers.getUserBoards)
    router.addRouteHandler("users", handlers.getUser)
    router.addRouteHandler("Boards/:Boardname", handlers.getBoardInfo)
    router.addRouteHandler("Boards/:Boardname/Lists/:Listid", handlers.getlistdetails)
    router.addRouteHandler("Boards/:Boardname/Lists/:Listid/Cards/:Cardid", handlers.getcarddetails)
    router.addRouteHandler("Boards/create", handlers.createBoard)
    router.addRouteHandler("Boards/:Boardname/Lists/create", handlers.createList)
    router.addRouteHandler("Boards/:Boardname/Lists/:Listid/Cards/create", handlers.createCard)
    router.addRouteHandler("Boards/:Boardname/Lists/:Listid/delete", handlers.deletelist)
    router.addRouteHandler("Boards/:Boardname/delete", handlers.deleteboard)
    router.addRouteHandler("Boards/:Boardname/Lists/:Listid/Cards/:Cardid/delete", handlers.deletecard)
    router.addRouteHandler("Boards/:Boardname/Lists/:Listid/Cards/:Cardid/move", handlers.movecard)
    router.addRouteHandler("users/search", handlers.searchboards)

    router.addRouteHandler("Boards/:Boardname/users", handlers.GetBoardUsers)
    router.addRouteHandler("Boards/:Boardname/users/add", handlers.ADDBoardUsers)

    router.addDefaultNotFoundRouteHandler(() => window.location.hash = "home")

    hashChangeHandler()
}



function hashChangeHandler(){
    const mainContent = document.getElementById("mainContent");
    const path = window.location.hash.replace("#", "");
    const route = router.getRouteHandler(path);


    if (route.params !== null  || route.params !== {} ) {
        route.handler(mainContent, route);
    }
}
