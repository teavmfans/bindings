package inputrules;

import static inputrules.Expect.*;
import static teavmfans.ts.prosemirror_inputrules.ProsemirrorInputrules.*;

import org.teavm.jso.core.*;
import org.teavm.jso.dom.html.HTMLDocument;
import teavmfans.ts.prosemirror_inputrules.*;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts.prosemirror_view.*;
import teavmfans.ts2jso.runtime.*;

public final class InputRulesTest {
    static final Schema SCHEMA = new Schema(SchemaSpec.create().nodes(JSRecord.<NodeSpec>create()
            .put("doc", NodeSpec.create().content("text*")).put("text", NodeSpec.create())));

    /** What is in the editor after a text is typed, letter by letter. */
    static String typed(String text, InputRule... rules) {
        var plugin = inputRules(ProsemirrorInputrulesInputRulesOptions.create().rules(JSArray.of(rules)));
        var view = new EditorView(HTMLDocument.current().createElement("div"), DirectEditorProps.create().state(EditorState.create(EditorStateConfig.create().schema(SCHEMA).plugins(JSArray.of(plugin)))));
        for (var c : text.split("")) {
            var at = view.state().selection().from();
            if (!plugin.props().handleTextInput().call(view, at, at, c, () -> null)) view.dispatch(view.state().tr().insertText(c));
        }
        var out = view.state().doc().textContent();
        view.destroy();
        return out;
    }

    public static void theRulesOfTheLibrary() {
        same("a — b", typed("a -- b", emDash()));
        same("so…", typed("so...", ellipsis()));
    }

    public static void aRuleWrittenInJava() {
        var doubled = new InputRule(JSRegExp.create("(\\w+)\\*2$"), (state, match, start, end, text) -> state.tr().insertText(match.group(1) + match.group(1), start, end));
        same("hoho!", typed("ho*2!", doubled));
    }

    public static void aRuleWithATextInItsPlace() {
        same("(c) is ©", typed("(c) is (C)", new InputRule(JSRegExp.create("\\(C\\)$"), "©")));
    }
}
