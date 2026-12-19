package history;

import static history.Expect.*;
import static teavmfans.ts.prosemirror_history.ProsemirrorHistory.*;

import org.teavm.jso.core.*;
import teavmfans.ts.prosemirror_history.*;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts2jso.runtime.*;

public final class HistoryTest {
    static final Schema SCHEMA = new Schema(SchemaSpec.create().nodes(JSRecord.<NodeSpec>create()
            .put("doc", NodeSpec.create().content("text*")).put("text", NodeSpec.create())));

    static EditorState after(EditorState s, Command c) {
        var out = new EditorState[] {s};
        c.call(s, tr -> out[0] = s.apply(tr), null);
        return out[0];
    }

    static EditorState type(EditorState s, String text) { return s.apply(closeHistory(s.tr()).insertText(text)); }

    public static void undoAndRedo() {
        var s = EditorState.create(EditorStateConfig.create().schema(SCHEMA).plugins(JSArray.of(ProsemirrorHistory.history())));
        yes(!undo(s), "nothing to undo yet");
        s = type(type(s, "one "), "two");
        same(2, Js.integer(undoDepth(s)));
        s = after(s, undo());
        same("one ", s.doc().textContent());
        same("", after(s, undo()).doc().textContent());
        same("one two", after(s, redo()).doc().textContent());
        same(1, Js.integer(redoDepth(s)));
    }

    public static void itForgetsWhatIsTooOld() {
        var s = EditorState.create(EditorStateConfig.create().schema(SCHEMA).plugins(JSArray.of(ProsemirrorHistory.history(HistoryOptions.create().depth(1).newGroupDelay(0)))));
        for (var i = 0; i < 40; i++) s = type(s, "x");
        yes(Js.integer(undoDepth(s)) < 40, "only some are kept: " + Js.integer(undoDepth(s)));
    }
}
