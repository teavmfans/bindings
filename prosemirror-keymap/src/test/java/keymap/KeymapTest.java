package keymap;

import static keymap.Expect.*;
import static teavmfans.ts.prosemirror_keymap.ProsemirrorKeymap.*;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.HTMLDocument;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts.prosemirror_view.*;
import teavmfans.ts2jso.runtime.*;

public final class KeymapTest {
    static final Schema SCHEMA = new Schema(SchemaSpec.create().nodes(JSRecord.<NodeSpec>create()
            .put("doc", NodeSpec.create().content("text*")).put("text", NodeSpec.create())));

    static KeyboardEvent key(String key, boolean ctrl) {
        return JSRecord.<JSObject>create().put("key", Js.of(key)).put("ctrlKey", Js.of(ctrl)).put("shiftKey", Js.of(false)).cast();
    }

    static Command types(String text) {
        return (s, dispatch, view) -> {
            if (dispatch != null) dispatch.call(s.tr().insertText(text));
            return true;
        };
    }

    static EditorView view(Plugin<?>... plugins) {
        return new EditorView(HTMLDocument.current().createElement("div"), DirectEditorProps.create().state(EditorState.create(EditorStateConfig.create().schema(SCHEMA).plugins(JSArray.of(plugins)))));
    }

    static final JSRecord<JSFunction> KEYS = JSRecord.<JSFunction>create().put("Ctrl-b", Command.js(types("bold"))).put("Enter", Command.js(types("\n")));

    public static void aKeyRunsItsCommand() {
        var view = view();
        var handler = keydownHandler(KEYS);
        yes(handler.call(view, key("b", true)), "bound");
        same("bold", view.state().doc().textContent());
        yes(!handler.call(view, key("b", false)), "without Ctrl it is only a letter");
        view.destroy();
    }

    public static void asAPluginOfTheEditor() {
        var keys = keymap(KEYS);
        var view = view(keys);
        yes(keys.props().handleKeyDown().call(view, key("Enter", false)), "the plugin takes the key");
        same("\n", view.state().doc().textContent());
        view.destroy();
    }
}
