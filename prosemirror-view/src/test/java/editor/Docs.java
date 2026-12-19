package editor;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts2jso.runtime.*;

/** A small schema, documents and states in it. */
final class Docs {
    private Docs() {}

    static final Schema SCHEMA = new Schema(SchemaSpec.create()
            .nodes(JSRecord.<NodeSpec>create()
                    .put("doc", NodeSpec.create().content("block+"))
                    .put("paragraph", NodeSpec.create().group("block").content("inline*").toDOM(n -> tag("p")).parseDOM(JSArray.of(TagParseRule.create().tag("p"))))
                    .put("text", NodeSpec.create().group("inline")))
            .marks(JSRecord.<MarkSpec>create().put("em", MarkSpec.create().toDOM((m, inline) -> tag("em")))));

    static JSObject tag(String name) { return DOMOutputSpec.of(JSArray.of(Js.of(name), Js.of(0))).toJs(); }
    static Node p(String text) { return SCHEMA.node("paragraph", null, SCHEMA.text(text)); }
    static Node doc(Node... blocks) { return SCHEMA.node("doc", null, JSArray.of(blocks)); }
    static EditorState state(Node doc, Plugin<?>... plugins) { return EditorState.create(EditorStateConfig.create().doc(doc).plugins(JSArray.of(plugins))); }
}
