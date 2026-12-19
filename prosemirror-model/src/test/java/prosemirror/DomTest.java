package prosemirror;

import static prosemirror.Docs.*;
import static prosemirror.Expect.*;

import org.teavm.jso.dom.html.*;
import teavmfans.ts.prosemirror_model.*;

/** To a web page and back, in a document made by happy-dom. */
public final class DomTest {
    static HTMLElement div() { return HTMLDocument.current().createElement("div"); }

    static String html(Node d) {
        var into = div();
        switch (DOMSerializer.fromSchema(SCHEMA).serializeFragment(d.content())) {
            case DocumentFragmentOrHTMLElement.OfDocumentFragment f -> into.appendChild(f.value());
            case DocumentFragmentOrHTMLElement.OfHTMLElement e -> into.appendChild(e.value());
        }
        return into.getInnerHTML();
    }

    public static void aDocumentAsHtml() {
        var em = SCHEMA.text("you", SCHEMA.mark("em").addToSet(Mark.none()));
        same("<p>hello</p><p><em>you</em></p>", html(doc(p("hello"), SCHEMA.node("paragraph", null, em))));
    }

    public static void htmlAsADocument() {
        var from = div();
        from.setInnerHTML("<h2>Title</h2><p>some <em>text</em></p>");
        var d = DOMParser.fromSchema(SCHEMA).parse(from);
        same("heading", d.firstChild().type().name());
        same("<h2>Title</h2><p>some <em>text</em></p>", html(d));
    }

    public static void aFunctionOfTheSpecCanBeCalledFromJava() {
        var spec = DOMOutputSpec.from(SCHEMA.nodes().get("paragraph").spec().toDOM().call(p("x")));
        yes(spec instanceof DOMOutputSpec.OfArray, "an array");
        yes(DOMOutputSpec.from(div()) instanceof DOMOutputSpec.OfElement, "an element");
    }
}
