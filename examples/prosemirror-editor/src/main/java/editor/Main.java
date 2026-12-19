package editor;

import static teavmfans.ts.prosemirror_commands.ProsemirrorCommands.*;
import static teavmfans.ts.prosemirror_history.ProsemirrorHistory.*;
import static teavmfans.ts.prosemirror_keymap.ProsemirrorKeymap.*;
import static teavmfans.ts.prosemirror_schema_list.ProsemirrorSchemaList.*;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import org.teavm.jso.dom.html.*;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_schema_basic.ProsemirrorSchemaBasic;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts.prosemirror_view.*;
import teavmfans.ts2jso.runtime.*;

public final class Main {
    static final HTMLDocument PAGE = HTMLDocument.current();
    static final Schema BASIC = ProsemirrorSchemaBasic.schema();
    static final Schema SCHEMA = new Schema(SchemaSpec.create().nodes(addListNodes(BASIC.spec().nodes(), "paragraph block*", "block")).marks(BASIC.spec().marks()));

    static NodeType node(String name) { return SCHEMA.nodes().get(name); }
    static MarkType mark(String name) { return SCHEMA.marks().get(name); }
    static JSRecord<JSObject> level(int n) { return JSRecord.<JSObject>create().put("level", Js.of(n)); }

    static JSRecord<JSFunction> keys() {
        return JSRecord.<JSFunction>create()
                .put("Mod-z", Command.js(undo()))
                .put("Shift-Mod-z", Command.js(redo()))
                .put("Mod-y", Command.js(redo()))
                .put("Mod-b", Command.js(toggleMark(mark("strong"))))
                .put("Mod-i", Command.js(toggleMark(mark("em"))))
                .put("Enter", Command.js(splitListItem(node("list_item"))))
                .put("Tab", Command.js(sinkListItem(node("list_item"))))
                .put("Shift-Tab", Command.js(liftListItem(node("list_item"))));
    }

    static Toolbar toolbar() {
        return new Toolbar(PAGE.getElementById("bar"))
                .button("Bold", toggleMark(mark("strong")))
                .button("Italic", toggleMark(mark("em")))
                .button("Heading", setBlockType(node("heading"), level(2)))
                .button("Text", setBlockType(node("paragraph")))
                .button("List", wrapInList(node("bullet_list")))
                .button("Quote", wrapIn(node("blockquote")))
                .button("Undo", undo())
                .button("Redo", redo());
    }

    public static void main(String[] args) {
        var text = PAGE.createElement("div");
        text.setInnerHTML(PAGE.getElementById("text").getInnerHTML());
        var state = EditorState.create(EditorStateConfig.create()
                .doc(DOMParser.fromSchema(SCHEMA).parse(text))
                .plugins(JSArray.of(Typing.rules(), keymap(keys()), keymap(baseKeymap()), history(), toolbar().plugin())));
        new EditorView(PAGE.getElementById("editor"), DirectEditorProps.create().state(state)).focus();
    }
}
