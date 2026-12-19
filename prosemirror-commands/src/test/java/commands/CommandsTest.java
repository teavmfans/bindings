package commands;

import static commands.Expect.*;
import static teavmfans.ts.prosemirror_commands.ProsemirrorCommands.*;

import org.teavm.jso.core.*;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts2jso.runtime.*;

public final class CommandsTest {
    static final Schema SCHEMA = new Schema(SchemaSpec.create()
            .nodes(JSRecord.<NodeSpec>create()
                    .put("doc", NodeSpec.create().content("block+"))
                    .put("paragraph", NodeSpec.create().group("block").content("inline*"))
                    .put("heading", NodeSpec.create().group("block").content("inline*").attrs(JSRecord.<AttributeSpec>create().put("level", AttributeSpec.create().default_(Js.of(1)))))
                    .put("quote", NodeSpec.create().group("block").content("block+"))
                    .put("text", NodeSpec.create().group("inline")))
            .marks(JSRecord.<MarkSpec>create().put("strong", MarkSpec.create())));

    static NodeType type(String name) { return SCHEMA.nodes().get(name); }

    static EditorState state(int from, int to) {
        var doc = SCHEMA.node("doc", null, SCHEMA.node("paragraph", null, SCHEMA.text("hello")));
        return EditorState.create(EditorStateConfig.create().doc(doc).selection(TextSelection.create(doc, from, to)));
    }

    /** The state after a command, the same one when it does not apply. */
    static EditorState after(EditorState s, Command c) {
        var out = new EditorState[] {s};
        c.call(s, tr -> out[0] = s.apply(tr), null);
        return out[0];
    }

    public static void aCommandIsAValueAndAMethod() {
        same("ho", after(state(2, 5), deleteSelection()).doc().textContent());
        yes(deleteSelection(state(2, 5)), "asked only: it applies");
        yes(!deleteSelection(state(2, 2)), "asked only: nothing to delete");
        same("hello", state(2, 5).doc().textContent());
        var out = new EditorState[1];
        var s = state(2, 5);
        deleteSelection(s, tr -> out[0] = s.apply(tr));
        same("ho", out[0].doc().textContent());
    }

    public static void marksOnAndOff() {
        var bold = toggleMark(SCHEMA.marks().get("strong"));
        var on = after(state(1, 3), bold);
        same("strong", on.doc().firstChild().firstChild().marks().get(0).type().name());
        same(0, after(on, bold).doc().firstChild().firstChild().marks().getLength());
    }

    public static void blocksChangeTheirKind() {
        var h = after(state(1, 1), setBlockType(type("heading"), JSRecord.<org.teavm.jso.JSObject>create().put("level", Js.of(2))));
        same("heading", h.doc().firstChild().type().name());
        same(2, Js.integer(h.doc().firstChild().attrs().get("level")));
        var q = after(state(1, 1), wrapIn(type("quote")));
        same("quote", q.doc().firstChild().type().name());
        same("paragraph", after(q, lift()).doc().firstChild().type().name());
    }

    public static void commandsOfJavaAndOfTheLibraryInOneChain() {
        Command exclaim = (s, dispatch, view) -> {
            if (dispatch != null) dispatch.call(s.tr().insertText("!", s.doc().content().size() - 1));
            return true;
        };
        var either = chainCommands(deleteSelection(), exclaim);
        same("ho", after(state(2, 5), either).doc().textContent());
        same("hello!", after(state(2, 2), either).doc().textContent());
        yes(either.call(state(2, 2), null, null), "asked only");
    }

    public static void theKeysOfAnEditor() {
        yes(baseKeymap().has("Enter"), "Enter is bound");
        same(2, after(state(3, 3), splitBlock()).doc().childCount());
    }
}
