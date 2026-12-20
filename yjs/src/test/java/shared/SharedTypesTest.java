package shared;

import static shared.Expect.*;

import org.teavm.jso.core.*;
import org.teavm.jso.json.JSON;
import teavmfans.ts.yjs.*;
import teavmfans.ts2jso.runtime.*;

/** Text, lists, maps and XML inside one document. */
public final class SharedTypesTest {
    static JSString s(String text) { return JSString.valueOf(text); }

    public static void textIsEditedByPosition() {
        var text = new Doc().getText("t");
        text.insert(0, "Hello world");
        text.insert(5, ",");
        text.delete(7, 5);
        text.insert(7, "Nairobi 👋");
        same("Hello, Nairobi 👋", text.toString());
        same("Hello, Nairobi 👋".length(), text.length());
    }

    public static void formattedTextComesBackAsADelta() {
        var text = new Doc().getText("t");
        text.insert(0, "bold and plain");
        text.format(0, 4, JSRecord.create().put("bold", JSBoolean.valueOf(true)));
        same("[{\"insert\":\"bold\",\"attributes\":{\"bold\":true}},{\"insert\":\" and plain\"}]", JSON.stringify(text.toDelta()));
    }

    public static void aListHoldsValuesInOrder() {
        var list = new Doc().<JSString>getArray("l");
        list.push(JSArray.of(s("b"), s("c")));
        list.insert(0, JSArray.of(s("a")));
        list.delete(1);
        same(2, list.length());
        same("c", list.get(1).stringValue());
        var seen = new StringBuilder();
        list.forEach((value, index, all) -> seen.append(index).append('=').append(value.stringValue()).append(' ').append(all.length()).append(';'));
        same("0=a 2;1=c 2;", seen.toString());
    }

    public static void aMapHoldsValuesByName() {
        var map = new Doc().<JSString>getMap("m");
        map.set("name", s("Ada"));
        map.set("place", s("London"));
        map.delete("place");
        same("Ada", map.get("name").stringValue());
        same(null, map.get("place"));
        yes(map.has("name") && !map.has("place"), "only name is there");
        same(1, map.size());
        same("{\"name\":\"Ada\"}", JSON.stringify(map.toJSON()));
    }

    public static void sharedTypesNest() {
        var doc = new Doc();
        var people = doc.<YMap<JSString>>getArray("people");
        var ada = new YMap<JSString>();
        ada.set("name", s("Ada"));
        people.push(JSArray.of(ada));
        ada.set("name", s("Ada L."));
        same("{\"people\":[{\"name\":\"Ada L.\"}]}", JSON.stringify(doc.toJSON()));
        same(doc, people.get(0).doc());
    }

    public static void xmlHasElementsAttributesAndText() {
        var page = new Doc().getXmlFragment("page");
        var p = new YXmlElement("p");
        page.insert(0, JSArray.of(p));
        p.setAttribute("class", "lead");
        p.insert(0, JSArray.of(new YXmlText("Hi")));
        same("<p class=\"lead\">Hi</p>", page.toString());
        same("lead", p.getAttribute("class"));
        same(null, p.getAttribute("id"));
        switch (page.firstChild()) {
            case YXmlElementOrYXmlText.OfYXmlElement e -> same("p", e.value().nodeName());
            case null, default -> throw new AssertionError("an element was expected");
        }
    }

    public static void aClientIdCanBeLargerThanAnInt() {
        var doc = new Doc();
        doc.clientID(4_294_967_295d);
        doc.getText("t").insert(0, "x");
        same(1.0, Yjs.getState(doc.store(), 4_294_967_295d));
    }
}
