package editor;

import static editor.Main.*;
import static teavmfans.ts.prosemirror_inputrules.ProsemirrorInputrules.*;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import teavmfans.ts.prosemirror_inputrules.*;
import teavmfans.ts.prosemirror_state.Plugin;

/** What becomes something else while it is typed. */
final class Typing {
    private Typing() {}

    static Plugin<?> rules() {
        return inputRules(ProsemirrorInputrulesInputRulesOptions.create().rules(JSArray.of(
                emDash(), ellipsis(),
                textblockTypeInputRule(JSRegExp.create("^(#{1,3})\\s$"), node("heading"), match -> level(match.group(1).length())),
                wrappingInputRule(JSRegExp.create("^\\s*>\\s$"), node("blockquote")),
                wrappingInputRule(JSRegExp.create("^\\s*([-*])\\s$"), node("bullet_list")))));
    }
}
