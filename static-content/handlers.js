function handler(API_BASE_URL, utils, HtmlFunctions) {
    const {Generatequery, checklength, actuallymove, togglehubs} = utils(API_BASE_URL)
    const {label, div, h1, p, form, input, li, button, h2, createElement, a, customWrapper} = HtmlFunctions()

    function getHome(mainContent) {

        togglehubs(token, "homeout")

        mainContent.replaceChildren(
            div(
                h1("Welcome"),
                p("Log in to view your boards and manage your projects."),
                p("Don't have an account yet? Sign up above!")
            )
        )

    }

//let token = "aafd4fd9-fd93-4c00-b08e-822c0327bab1"
    let token = ""

//let email = "User1@email"
    let email = ""

    let globalskip = 0


    function LogOut(mainContent) {

        token = ""
        window.location.hash = 'home'
    }

    function getHomeLoggedIn(mainContent) {

        togglehubs(token, "home-logged")

        mainContent.replaceChildren(
            div(
                h1("HomePage"),
                p("Welcome to your task management dashboard."),
                p("Choose from the cards above, to view your user details or the boards you are assigned to.")
            )
        )
    }

    function logIn(mainContent) {
        togglehubs(token, "login")

        mainContent.replaceChildren(
            div(
                h1("Log in"),
                form(
                    {
                        type: "submit",
                        listener: handleSubmit
                    },
                    p(
                        label("Email:"),
                        input({type: "text", id: "idEmail", required: true})
                    ),
                    p(
                        label("Password:"),
                        input({type: "text", id: "idPassword", required: true})
                    ),
                    p(
                        input({type: "submit"})
                    )
                )
            )
        )

        function handleSubmit(e) {
            e.preventDefault()
            const inputEmail = document.querySelector("#idEmail")
            const inputPassword = document.querySelector("#idPassword")
            fetch(API_BASE_URL + "users/login?" + "email=" + inputEmail.value + "&password=" + inputPassword.value)
                .then(res => res.json())
                .then(t => {
                    token = t
                    window.location.hash = `homelogin`
                }).catch(error => {
                console.log(error)

                alert("Login not valid")
            })
        }


    }

    function signUp(mainContent) {
        togglehubs(token, "signUp")
        mainContent.replaceChildren(
            div(
                h1("Sign up"),
                form(
                    {
                        type: "submit",
                        listener: handleSubmit
                    },
                    p(
                        label("Email:"),
                        input({type: "text", id: "idEmail", required: true})
                    ),
                    p(
                        label("Name:"),
                        input({type: "text", id: "idName", required: true})
                    ),
                    p(
                        label("Password:"),
                        input({type: "text", id: "idPassword", required: true})
                    ),
                    p(
                        input({type: "submit"})
                    )
                )
            )
        )

        function handleSubmit(e) {
            e.preventDefault()
            const inputName = document.querySelector("#idName")
            const inputEmail = document.querySelector("#idEmail")
            const inputPassword = document.querySelector("#idPassword")
            const options = {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    name: inputName.value,
                    email: inputEmail.value,
                    password: inputPassword.value
                })
            }
            fetch(API_BASE_URL + "users", options)
                .then(res => res.json())
                .then(Board => {
                    window.location.hash = `login`
                }).catch(error => {
                alert("A User with that email already exists")

            })
        }

    }


    function getUser(mainContent) {
        togglehubs(token, "getUser")

        fetch(API_BASE_URL + "users/", {
            headers: {
                'Authorization': `${token}`
            }
        })
            .then(res => res.json())
            .then(User => {
                mainContent.replaceChildren(
                    div(
                        h1("User Info"),
                        li("Name : " + User.name),
                        li("Email : " + User.email)
                    )
                )
            }).catch(error => console.log(error))
    }


    function searchboards(mainContent) {
        togglehubs(token, "searchboards")
        mainContent.replaceChildren(
            form(
                null,
                null,
                p(
                    label("Name:"),
                    input({type: "text", id: "idName"})
                ),
                p(
                    label("Number of lists:"),
                    input({type: "text", id: "idDescription"})
                ),
                p(
                    label("LIMIT:"),
                    input({type: "text", id: "idlimit"}),
                    label("SKIP:"),
                    input({type: "text", id: "idskip"}),
                    button({onclick: buttonFunction}, "Search")
                )
            )
        )

        function buttonFunction() {
            const inputskip = document.querySelector("#idskip")
            const inputlimit = document.querySelector("#idlimit")
            const inputName = document.querySelector("#idName")
            const inputDescription = document.querySelector("#idDescription")
            if (inputskip.value !== null && inputskip.value !== undefined && inputskip.value !== "") {
                globalskip = inputskip.value
            } else {
                globalskip = 0
            }
            window.location.hash = Generatequery(inputlimit.value, inputskip.value, inputName.value, inputDescription.value)
        }
    }


    function getUserBoards(mainContent, route) {
        togglehubs(token, "getUserBoards")
        const queryParams = new URLSearchParams();
        route.query.skip = route.query.skip || 0;
        let skip = parseInt(route.query.skip);
        let limit = parseInt(route.query.limit);
        let name = route.query.name
        let Nlist = route.query.NList


        if (!isNaN(skip)) {
            queryParams.set('skip', skip);
        }

        if (!isNaN(limit)) {
            queryParams.set('limit', limit);
        }

        if (!isNaN(Nlist)) {
            queryParams.set('NList', Nlist);
        }

        if (name !== undefined) {
            queryParams.set('name', name)
        }


        //console.log(email)
        const queryString = queryParams.toString();
        const apiUrl = API_BASE_URL + "users/search" + (queryString ? `?${queryString}` : '');


        fetch(apiUrl, {
            headers: {
                'Authorization': `${token}`
            }
        })
            .then(res => res.json())
            .then(async boards => {


                mainContent.replaceChildren(
                    div(
                        customWrapper(
                            {classList: "wrapper"},
                            a({href: "#Boards/create"}, "New Board")
                        ),
                        h1("Boards"),
                        ...boards.map((board) => p(a({href: `#Boards/${board}`}, board))),
                        ...await (async () => {
                            const children = [];
                            if (route.query.limit !== undefined && route.query.limit !== null) {
                                if (skip > globalskip) {
                                    children.push(button({onclick: previousClick}, "Previous"));
                                }

                                let leng = await checklength(queryParams, skip, limit, token);
                                if (leng.toString() !== "0") {
                                    children.push(button({onclick: nextClick}, "Next"));
                                }
                            }
                            return children;
                        })()
                    )
                );


                function nextClick() {
                    route.query.skip = skip + limit;

                    window.location.hash = Generatequery(route.query.limit, route.query.skip, route.query.name, route.query.NList)
                }

                function previousClick() {
                    route.query.skip = skip - limit;
                    window.location.hash = Generatequery(route.query.limit, route.query.skip, route.query.name, route.query.NList)
                }


            }).catch(error => console.log(error))
    }


    function createBoard(mainContent) {
        togglehubs(token, "getUserBoards")
        mainContent.replaceChildren(
            form(
                {type: "submit", listener: handleSubmit},
                p(
                    label("Name:"),
                    input({type: "text", id: "idName", required: true})
                ),
                p(
                    label("Description:"),
                    input({type: "text", id: "idDescription", required: true})
                ),
                p(
                    input({type: "submit"})
                )
            )
        )

        function handleSubmit(e) {
            e.preventDefault()
            const inputName = document.querySelector("#idName")
            const inputDescription = document.querySelector("#idDescription")


            const options = {
                method: "POST",
                headers: {
                    'Authorization': `${token}`,
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    name: inputName.value,
                    Description: inputDescription.value
                })
            }
            fetch(API_BASE_URL + "Boards", options)
                .then(res => res.json())
                .then(Board => {

                    window.location.hash = `Boards/${inputName.value}`
                }).catch(error => {


                alert("A Board with that name already exists")

            })
        }
    }


    function createList(mainContent, route) {
        togglehubs(token, "createList")
        mainContent.replaceChildren(
            form(
                {
                    type: "submit",
                    listener: handleSubmit
                },
                customWrapper(
                    {classList: "wrapper"},
                    a({href: `#Boards/${route.params.Boardname}`}, "Parent Board")
                ),
                p(
                    label("Name:"),
                    input({type: "text", id: "idName", required: true})
                ),
                p(
                    input({type: "submit"})
                )
            )
        )

        function handleSubmit(e) {
            e.preventDefault()
            const inputName = document.querySelector("#idName")


            const options = {
                method: "POST",
                headers: {
                    'Authorization': `${token}`,
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    name: inputName.value,
                })
            }
            fetch(API_BASE_URL + "Boards/" + route.params.Boardname + "/lists", options)
                .then(res => res.json())
                .then(List => {

                    window.location.hash = 'Boards/' + route.params.Boardname
                })
        }
    }


    function createCard(mainContent, route) {
        togglehubs(token, "createCard")
        mainContent.replaceChildren(
            form(
                {
                    type: "submit",
                    listener: handleSubmit
                },
                customWrapper(
                    {classList: "wrapper"},
                    a({href: `#Boards/${route.params.Boardname}/Lists/${route.params.Listid}`}, "Parent List")
                ),
                p(
                    label("Name:"),
                    input({type: "text", id: "idName", required: true})
                ),
                p(
                    label("Description:"),
                    input({type: "text", id: "idDescription", required: true})
                ),
                p(
                    input({type: "submit"})
                )
            )
        )


        function handleSubmit(e) {
            e.preventDefault()
            const inputName = document.querySelector("#idName")
            const inputDescription = document.querySelector("#idDescription")


            const options = {
                method: "POST",
                headers: {
                    'Authorization': `${token}`,
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    name: inputName.value,
                    description: inputDescription.value
                })
            }
            fetch(API_BASE_URL + 'Boards/' + route.params.Boardname + '/lists/' + route.params.Listid + '/cards', options)
                .then(res => res.json())
                .then(Card => {

                    window.location.hash = 'Boards/' + route.params.Boardname + '/Lists/' + route.params.Listid
                })
        }

    }

    function getBoardInfo(mainContent, route) {
        togglehubs(token, "getBoardInfo")

        fetch(API_BASE_URL + "Boards/" + route.params.Boardname + "/lists", {
            headers: {
                'Authorization': `${token}`
            }
        })
            .then(res => res.json())
            .then(info => {
                mainContent.replaceChildren(
                    div(
                        customWrapper(
                            {classList: "wrapper"},
                            a({href: `#Boards/${info.name}/Lists/create`}, "New List"),
                            a({href: `#Boards/${route.params.Boardname}/delete`}, "Delete Board"),
                            a({href: `#Boards/${route.params.Boardname}/users`}, "Users Allowed")
                        )
                    ),
                    h1("Board Info"),
                    p(
                        li(`Board name: ${info.name}`)
                    ),
                    p(
                        li(`Board description: ${info.Description}`)
                    ),
                    p(
                        li("List of jobs present in this board (name):"),
                        ...info.jobs.map((List) => p(a({href: `#Boards/${info.name}/Lists/${List.id}`}, List.name)))
                    )
                )
            })

    }


    function getlistdetails(mainContent, route) {

        togglehubs(token, "getlistdetails")

        fetch(API_BASE_URL + "Boards/" + route.params.Boardname + "/lists/" + route.params.Listid + "/cards", {
            headers: {
                'Authorization': `${token}`
            }
        })
            .then(res => res.json())
            .then(info => {
                mainContent.replaceChildren(
                    div(
                        customWrapper(
                            {classList: "wrapper"},
                            a({href: `#Boards/${info.Boardname}/Lists/${info.id}/Cards/create`}, "New Card"),
                            a({href: `#Boards/${route.params.Boardname}/Lists/${route.params.Listid}/delete`}, "Delete List"),
                            a({href: `#Boards/${route.params.Boardname}`}, "Parent Board")
                        )
                    ),
                    h1("List Info"),
                    p(
                        li(`List id: ${info.id}`)
                    ),
                    p(
                        li(`List Name: ${info.name}`)
                    ),
                    p(
                        li("List of cards present in this board (name):"),
                        ...info.list.map((Card) => p(a({href: `#Boards/${info.Boardname}/Lists/${info.id}/Cards/${Card.id}`}, Card.name)))
                    )
                )
            })

    }

    function deleteboard(mainContent, route) {
        const options = {
            method: "DELETE",
            headers: {
                'Authorization': `${token}`,
            },
        }
        fetch(API_BASE_URL + 'Boards/' + route.params.Boardname, options)
            .then(res => res.json())
            .then(Card => {
                window.location.hash = 'users/search'
            })

    }

    function deletelist(mainContent, route) {
        const options = {
            method: "DELETE",
            headers: {
                'Authorization': `${token}`,
            },
        }
        fetch(API_BASE_URL + 'Boards/' + route.params.Boardname + '/lists/' + route.params.Listid, options)
            .then(res => res.json())
            .then(Card => {
                window.location.hash = 'Boards/' + route.params.Boardname
            })

    }

    function deletecard(mainContent, route) {
        const options = {
            method: "DELETE",
            headers: {
                'Authorization': `${token}`,
            },
        }
        fetch(API_BASE_URL + 'Boards/' + route.params.Boardname + '/lists/' + route.params.Listid + '/cards/' + route.params.Cardid, options)
            .then(res => res.json())
            .then(Card => {
                window.location.hash = 'Boards/' + route.params.Boardname + '/Lists/' + route.params.Listid
            })

    }


    function movecard(mainContent, route) {
        togglehubs(token, "movecard")

        fetch(API_BASE_URL + "Boards/" + route.params.Boardname + "/lists", {
            headers: {
                'Authorization': `${token}`
            }
        })
            .then(res => res.json())
            .then(info => {
                mainContent.replaceChildren(
                    div(
                        customWrapper(
                            {classList: "wrapper"},
                            a(
                                {href: `#Boards/${route.params.Boardname}/Lists/${route.params.Listid}/Cards/${route.params.Cardid}`},
                                "Parent Card"
                            )
                        )
                    ),
                    p(
                        label("Index"),
                        input({type: "text", id: "idDescription", required: true})
                    ),
                    p(
                        button(
                            {onclick: () => archiveCard(route.params.Boardname, route.params.Listid, route.params.Cardid)},
                            "Move to Archive"
                        )
                    ),
                    h2("Lists to move:"),
                    ...info.jobs
                        .filter((List) => List.id != route.params.Listid)
                        .map((List) =>
                            p(
                                button(
                                    {
                                        onclick: () => {
                                            const inputDescription = document.querySelector("#idDescription")
                                            actuallymove(route.params.Boardname, route.params.Listid, List.id, route.params.Cardid, parseInt(inputDescription.value), token)
                                        }
                                    },
                                    List.name
                                )
                            )
                        )
                )
            })

    }


    function archiveCard(boardname, listid, cardid) {

        const options = {
            method: "PUT",
            headers: {
                'Authorization': `${token}`,
                "Content-Type": "application/json",
                "Accept": "application/json"
            }
        }
        fetch(API_BASE_URL + 'Boards/' + boardname + '/lists/' + listid + '/cards/' + cardid + '/archive', options)
            .then(res => res.json())
            .then(Card => {
                window.location.hash = 'Boards/' + boardname
            })

    }


    function getcarddetails(maincontent, route) {
        togglehubs(token, "getcarddetails")


        fetch(API_BASE_URL + "Boards/" + route.params.Boardname + "/lists/" + route.params.Listid + "/cards/" + route.params.Cardid, {
            headers: {
                'Authorization': `${token}`
            }
        })
            .then(res => res.json())
            .then(info => {
                mainContent.replaceChildren(
                    div(
                        customWrapper(
                            {classList: "wrapper"},
                            a({href: `#Boards/${route.params.Boardname}`}, "Parent Board"),
                            a({href: `#Boards/${route.params.Boardname}/Lists/${route.params.Listid}`}, "Parent List"),
                            a(
                                {href: `#Boards/${route.params.Boardname}/Lists/${route.params.Listid}/Cards/${route.params.Cardid}/delete`},
                                "Delete Card"
                            ),
                            a(
                                {href: `#Boards/${route.params.Boardname}/Lists/${route.params.Listid}/Cards/${route.params.Cardid}/move`},
                                "Move Card"
                            )
                        )
                    ),
                    h1("Card Info"),
                    p(li(`Card id: ${info.id}`)),
                    p(li(`Card Name: ${info.name}`)),
                    p(li(`Card description: ${info.description}`))
                )
            })


    }


    function GetBoardUsers(mainContent, route) {
        togglehubs(token, "GetBoardUsers")
        fetch(API_BASE_URL + "Boards/" + route.params.Boardname + "/users", {
            headers: {
                'Authorization': `${token}`
            }
        })
            .then(res => res.json())
            .then(info => {
                mainContent.replaceChildren(
                    div(
                        customWrapper(
                            {classList: "wrapper"},
                            a({href: `#Boards/${route.params.Boardname}`}, "Parent Board"),
                            a({href: `#Boards/${route.params.Boardname}/users/add`}, "Add User")
                        )
                    ),
                    h2(a("List of Users emails that have access to this Board"))
                );

                info.forEach(user => {
                    mainContent.appendChild(p(li(user)));
                })
            })


    }


    function ADDBoardUsers(mainContent, route) {
        togglehubs(token, "ADDBoardUsers")
        mainContent.replaceChildren(
            form(
                {type: "submit", listener: handleSubmit},
                customWrapper(
                    {classList: "wrapper"},
                    a({href: `#Boards/${route.params.Boardname}`}, "Parent Board")
                ),
                p(
                    label("Email"),
                    input({type: "text", id: "idName", required: true}),
                    input({type: "submit"})
                )
            )
        )

        function handleSubmit(e) {
            e.preventDefault();

            const inputName = document.querySelector("#idName");

            const options = {
                method: "PUT",
                headers: {
                    Authorization: `${token}`,
                    "Content-Type": "application/json",
                    Accept: "application/json"
                },
                body: JSON.stringify({
                    email: inputName.value
                })
            };

            fetch(API_BASE_URL + "Boards/" + route.params.Boardname + "/users", options)
                .then(res => res.json())
                .then(Card => {
                    window.location.hash = "Boards/" + route.params.Boardname;
                })
                .catch(error => {
                    alert("That User does not exist or already belongs to the board");
                });
        }

    }


    return {
        getHome,
        LogOut,
        logIn,
        signUp,
        getUserBoards,
        getUser,
        getBoardInfo,
        getlistdetails,
        getcarddetails,
        GetBoardUsers,
        createBoard,
        createList,
        createCard,
        deleteboard,
        deletelist,
        deletecard,
        movecard,
        ADDBoardUsers,
        searchboards,
        getHomeLoggedIn
    }
}

export default handler

