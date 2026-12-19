package lists;

import static lists.Expect.*;
import static teavmfans.ts.prosemirror_schema_list.ProsemirrorSchemaList.*;

import org.teavm.jso.core.*;
import teavmfans.ts.orderedmap.OrderedMap;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts2jso.runtime.*;

public final class SchemaListTest {
    static final OrderedMap<NodeSpec> NODES = OrderedMap.from(JSRecord.<NodeSpec>create()
            .put("doc", NodeSpec.create().content("block+"))
            .put("paragraph", NodeSpec.create().group("block").content("inline*"))
            .put("text", NodeSpec.create().group("inline")));
    static final Schema SCHEMA = new Schema(SchemaSpec.create().nodes(addListNodes(NODES, "paragraph block*", "block")));

    static NodeType type(String name) { return SCHEMA.nodes().get(name); }

    static EditorState after(EditorState s, Command c) {
        var out = new EditorState[] {s};
        c.call(s, tr -> out[0] = s.apply(tr), null);
        return out[0];
    }

    public static void aParagraphBecomesAListAndGrows() {
        var doc = SCHEMA.node("doc", null, SCHEMA.node("paragraph", null, SCHEMA.text("onetwo")));
        var s = EditorState.create(EditorStateConfig.create().doc(doc).selection(TextSelection.create(doc, 4)));
        s = after(s, wrapInList(type("bullet_list")));
        same("doc(bullet_list(list_item(paragraph(\"onetwo\"))))", Js.str(Js.call(s.doc(), "toString")));
        s = after(s, splitListItem(type("list_item")));
        same(2, s.doc().firstChild().childCount());
        s = after(s, sinkListItem(type("list_item")));
        same("doc(bullet_list(list_item(paragraph(\"one\"), bullet_list(list_item(paragraph(\"two\"))))))", Js.str(Js.call(s.doc(), "toString")));
        s = after(s, liftListItem(type("list_item")));
        same(2, s.doc().firstChild().childCount());
    }
}
