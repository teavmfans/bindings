package basic;

import static basic.Expect.*;
import static teavmfans.ts.prosemirror_schema_basic.ProsemirrorSchemaBasic.*;

import org.teavm.jso.core.*;
import org.teavm.jso.dom.html.HTMLDocument;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts2jso.runtime.*;

public final class SchemaBasicTest {
    public static void theSchemaReadsAndWritesHtml() {
        var from = HTMLDocument.current().createElement("div");
        var html = "<h2>Title</h2><p>a <strong>bold</strong> <a href=\"https://example.org\">link</a></p><blockquote><p>said</p></blockquote>";
        from.setInnerHTML(html);
        var doc = DOMParser.fromSchema(schema()).parse(from);
        same("Title" + "a bold link" + "said", doc.textContent());
        same(2, Js.integer(doc.firstChild().attrs().get("level")));
        var to = HTMLDocument.current().createElement("div");
        if (DOMSerializer.fromSchema(schema()).serializeFragment(doc.content()) instanceof DocumentFragmentOrHTMLElement.OfDocumentFragment f) to.appendChild(f.value());
        same(html, to.getInnerHTML());
    }

    public static void itsPartsCanGoIntoAnotherSchema() {
        var small = new Schema(SchemaSpec.create()
                .nodes(JSRecord.<NodeSpec>create().put("doc", nodes().doc()).put("paragraph", nodes().paragraph()).put("text", nodes().text()))
                .marks(JSRecord.<MarkSpec>create().put("em", marks().em())));
        same(null, small.nodes().get("heading"));
        same("em", small.marks().get("em").name());
    }
}
