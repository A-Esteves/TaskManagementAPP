function HtmlFunctions() {
    function createElement(elementName, ...children) {
        const element = document.createElement(elementName);

        children.forEach(child => {
            if (typeof child === 'string') {
                const textNode = document.createTextNode(child);
                element.appendChild(textNode);
            } else if (child instanceof HTMLElement) {
                element.appendChild(child);
            }
        });

        return element;
    }

    function h1(...children) {
        return createElement("h1", ...children)
    }

    function p(...children) {
        return createElement("p", ...children)
    }

    function form(attributes, ...children) {
        const form = createElement("form", ...children)
        if(attributes) form.addEventListener(attributes.type, attributes.listener)
        return form

    }
    function a(attributes, ...children) {
        let a = createElement("a", ...children)
        if(attributes) a.href = attributes.href
        return a
    }

    function input(attributes, ...children) {
        let input = createElement("input", ...children)
        if(attributes) {
            input.type = attributes.type
            input.id = attributes.id
            input.required = attributes.required
        }
        return input
    }

    function li(...children) {
        return createElement("li", ...children)
    }

    function button(attributes, ...children) {
        const button = createElement("button", ...children)
        if(attributes) button.onclick = attributes.onclick
        return button
    }

    function customWrapper(attributes, ...children) {
        const wrap = createElement("custom-wrapper", ...children)
        if(attributes)wrap.classList.add(attributes.classList)
        return wrap
    }

    function h2(...children) {
        return createElement("h2", ...children)
    }

    function div(...children) {
        return createElement("div", ...children)
    }
    function label(...children) {
        return createElement("label", ...children)
    }

    return {
        label,
        div,
        h1,
        p,
        form,
        input,
        li,
        button,
        h2,
        createElement,
        a,
        customWrapper
    }

}


export default HtmlFunctions
