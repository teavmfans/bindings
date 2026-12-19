package prosemirror;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts2jso.runtime.*;

/** A small schema and documents in it. */
final class Docs {
    private Docs() {}

    static final Schema SCHEMA = new Schema(SchemaSpec.create()
            .nodes(JSRecord.<NodeSpec>create()
                    .put("doc", NodeSpec.create().content("block+"))
                    .put("paragraph", NodeSpec.create().group("block").content("inline*").toDOM(n -> tag("p")).parseDOM(JSArray.of(TagParseRule.create().tag("p"))))
                    .put("heading", NodeSpec.create().group("block").content("inline*").attrs(JSRecord.<AttributeSpec>create().put("level", AttributeSpec.create().default_(Js.of(1))))
                            .toDOM(n -> tag("h" + Js.num(n.attrs().get("level")).intValue()))
                            .parseDOM(JSArray.of(TagParseRule.create().tag("h2").getAttrs(e -> JSRecord.<JSObject>create().put("level", Js.of(2))))))
                    .put("text", NodeSpec.create().group("inline")))
            .marks(JSRecord.<MarkSpec>create()
                    .put("em", MarkSpec.create().toDOM((m, inline) -> tag("em")).parseDOM(JSArray.of(TagParseRule.create().tag("em"))))));

    /** ProseMirror's way to say: this element, its content inside. */
    static JSObject tag(String name) { return DOMOutputSpec.of(JSArray.of(Js.of(name), Js.of(0))).toJs(); }

    static Node p(String text) { return SCHEMA.node("paragraph", null, SCHEMA.text(text)); }
    static Node doc(Node... blocks) { return SCHEMA.node("doc", null, JSArray.of(blocks)); }
}
