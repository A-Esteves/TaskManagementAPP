
function utils(API_BASE_URL) {
    function Generatequery(limit, skip, name, Nlist) {


        let interrog = "?";

        let apiUrl = "users/Boards";

        if (limit !== null && limit !== undefined && limit !== "") {
            apiUrl += interrog + "limit=" + limit;
            interrog = "&";
        }

        if (skip !== null && skip !== undefined && skip !== "") {
            apiUrl += interrog + "skip=" + skip;
            interrog = "&";
        }


        if (name !== null && name !== undefined && name !== "") {
            apiUrl += interrog + "name=" + name;
            interrog = "&";
        }

        if (Nlist !== null && Nlist !== undefined && Nlist !== "") {
            apiUrl += interrog + "NList=" + Nlist;
            interrog = "&";
        }

        return apiUrl
    }

    function checklength(route, skip, limit, token) {
        route.set('skip', skip + limit);


        return fetch(API_BASE_URL + "users/" + email + "/search?" + route.toString(), {
            headers: {
                'Authorization': token
            }
        })
            .then(res => res.json())
            .then(boards => {
                return boards.length;
            })
            .catch(error => {
                console.log(error);
                throw error;
            });
    }

    function actuallymove(boardname, listidold, listidnew, cardid, cix, token) {

        let Ncix = cix
        if (isNaN(cix)) {
            Ncix = -1;
        }

        const options = {
            method: "PUT",
            headers: {
                'Authorization': `${token}`,
                "Content-Type": "application/json",
                "Accept": "application/json"
            },
            body: JSON.stringify({
                id: listidnew,
                cix: Ncix
            })
        }
        fetch(API_BASE_URL + 'Boards/' + boardname + '/lists/' + listidold + '/cards/' + cardid, options)
            .then(res => res.json())
            .then(Card => {
                window.location.hash = 'Boards/' + boardname
            })

    }


    function togglehubs(token, href) {

        const home = document.querySelector('a[href="#homelogin"]');
        const homeout = document.querySelector('a[href="#home"]');
        const users = document.querySelector('a[href="#users"]');
        const userboard = document.querySelector('a[href="#users/search"]');
        const login = document.querySelector('a[href="#login"]');
        const signUp = document.querySelector('a[href="#signUp"]');
        const LogOut = document.querySelector('a[href="#LogOut"]');


        switch (href) {
            case "homeout":
                if (home.style.display == 'inline') home.style.display = 'none';
                if (users.style.display == 'inline') users.style.display = 'none';
                if (userboard.style.display == 'inline') userboard.style.display = 'none';
                if (login.style.display == 'none') login.style.display = 'inline-block';
                if (signUp.style.display == 'none') signUp.style.display = 'inline-block';
                if (homeout.style.display == 'inline-block' || homeout.style.display == 'inline') homeout.style.display = 'none';
                if (LogOut.style.display == 'inline') LogOut.style.display = 'none';
                break;

            case "home-logged":
                if (token === "") window.location.hash = 'home';
                if (home.style.display == 'none') home.style.display = 'inline';
                if (users.style.display == 'none') users.style.display = 'inline';
                if (userboard.style.display == 'none') userboard.style.display = 'inline';
                if (login.style.display == 'inline-block') login.style.display = 'none';
                if (signUp.style.display == 'inline-block') signUp.style.display = 'none';
                if (LogOut.style.display == 'none') LogOut.style.display = 'inline';
                if (homeout.style.display == 'inline-block' || homeout.style.display == 'inline') homeout.style.display = 'none';
                break;

            case "login":
                if (home.style.display == 'inline') home.style.display = 'none';
                if (users.style.display == 'inline') users.style.display = 'none';
                if (userboard.style.display == 'inline') userboard.style.display = 'none';
                if (login.style.display == 'inline-block') login.style.display = 'none';
                if (signUp.style.display == 'none') signUp.style.display = 'inline-block';
                if (homeout.style.display == 'none') homeout.style.display = 'inline';
                if (LogOut.style.display == 'inline') LogOut.style.display = 'none';
                break;
            case "signUp":
                if (home.style.display == 'inline') home.style.display = 'none';
                if (users.style.display == 'inline') users.style.display = 'none';
                if (userboard.style.display == 'inline') userboard.style.display = 'none';
                if (signUp.style.display == 'inline-block') signUp.style.display = 'none';
                if (login.style.display == 'none') login.style.display = 'inline-block';
                if (homeout.style.display == 'none') homeout.style.display = 'inline-block';
                if (LogOut.style.display == 'inline') LogOut.style.display = 'none';
                break;

            case "getUser":
                if (token === "") window.location.hash = 'home';
                if (home.style.display == 'none') home.style.display = 'inline';
                if (users.style.display == 'none') users.style.display = 'inline';
                if (userboard.style.display == 'none') userboard.style.display = 'inline';
                if (login.style.display == 'inline-block') login.style.display = 'none';
                if (signUp.style.display == 'inline-block') signUp.style.display = 'none';
                if (LogOut.style.display == 'none') LogOut.style.display = 'inline';
                if (homeout.style.display == 'inline-block' || homeout.style.display == 'inline') homeout.style.display = 'none';
                break;
            case "getUserBoards":
                if (token === "") window.location.hash = 'home';
                if (home.style.display == 'inline') home.style.display = 'none';
                if (users.style.display == 'inline') users.style.display = 'none';
                if (userboard.style.display == 'none') userboard.style.display = 'inline';
                if (login.style.display == 'inline-block') login.style.display = 'none';
                if (signUp.style.display == 'inline-block') signUp.style.display = 'none';
                if (LogOut.style.display == 'none') LogOut.style.display = 'inline';
                if (homeout.style.display == 'inline-block' || homeout.style.display == 'inline') homeout.style.display = 'none';
                break;
            case "searchboards":
                if (token === "") window.location.hash = 'home';
                if (home.style.display == 'none') home.style.display = 'inline';
                if (users.style.display == 'none') users.style.display = 'inline';
                if (userboard.style.display == 'none') userboard.style.display = 'inline';
                if (login.style.display == 'inline-block') login.style.display = 'none';
                if (signUp.style.display == 'inline-block') signUp.style.display = 'none';
                if (LogOut.style.display == 'none') LogOut.style.display = 'inline';
                if (homeout.style.display == 'inline-block' || homeout.style.display == 'inline') homeout.style.display = 'none';

                break;
            case "getBoardInfo":
                if (token === "") window.location.hash = 'home';
                if (home.style.display == 'inline') home.style.display = 'none';
                if (users.style.display == 'inline') users.style.display = 'none';
                if (userboard.style.display == 'none') userboard.style.display = 'inline';
                if (login.style.display == 'inline-block') login.style.display = 'none';
                if (signUp.style.display == 'inline-block') signUp.style.display = 'none';
                if (LogOut.style.display == 'none') LogOut.style.display = 'inline';
                if (homeout.style.display == 'inline-block' || homeout.style.display == 'inline') homeout.style.display = 'none';
                break;

            default:
                if (token === "") window.location.hash = 'home';
                if (home.style.display == 'inline') home.style.display = 'none';
                if (users.style.display == 'inline') users.style.display = 'none';
                if (userboard.style.display == 'inline') userboard.style.display = 'none';
                if (login.style.display == 'inline-block') login.style.display = 'none';
                if (signUp.style.display == 'inline-block') signUp.style.display = 'none';
                if (LogOut.style.display == 'none') LogOut.style.display = 'inline';
                if (homeout.style.display == 'inline-block' || homeout.style.display == 'inline') homeout.style.display = 'none';
                break;
        }
    }

    return {
        Generatequery,
        checklength,
        actuallymove,
        togglehubs
    }
}

export default utils