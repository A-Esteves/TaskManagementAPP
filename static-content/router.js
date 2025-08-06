const routes = []
let notFoundRouteHandler = () => { throw "Route handler for unknown routes not defined" }

function addRouteHandler(path, handler){
    routes.push({path, handler})
}
function addDefaultNotFoundRouteHandler(notFoundRH) {
    notFoundRouteHandler = notFoundRH
}


function getRouteHandler(path) {
    let result = {
        handler: notFoundRouteHandler,
        params: {},
        query: {}
    };

    const [routePath, query] = path.split('?');
    const queryParams = new URLSearchParams(query);


    routes.forEach(route => {
        const regexParams = new RegExp(`^${route.path.replace(/:[^\s/]+/g, "([^/]+)")}$`);
        const matchParams = routePath.match(regexParams);


        let index = 0

        if (matchParams !== null) {
            result.handler = route.handler;
            route.path.split("/").forEach(part => {
                if (part.startsWith(":")) {
                    const key = part.substring(1);
                    result.params[key] = matchParams[++index];
                }
            });

            queryParams.forEach((value, key) => {

                result.query[key] = value;
            });
            //console.log(result)
        }
    });
    return result;
}




const router = {
    addRouteHandler,
    getRouteHandler,
    addDefaultNotFoundRouteHandler
}

export default router
