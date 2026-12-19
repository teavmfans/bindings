package editor;

import static editor.Docs.*;
import static editor.Expect.*;

import org.teavm.jso.core.*;
import org.teavm.jso.json.JSON;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts.prosemirror_transform.*;
import teavmfans.ts2jso.runtime.*;

public final class StateTest {
    static final PluginKey<JSNumber> COUNT = new PluginKey<>("count");

    /** Counts the changes of the document, in the state of the editor. */
    static Plugin<JSNumber> counter() {
        return new Plugin<>(PluginSpec.<JSNumber>create().key(COUNT).state(StateField.<JSNumber>create()
                .init((config, state) -> JSNumber.valueOf(0))
                .apply((tr, n, before, after) -> tr.docChanged() ? JSNumber.valueOf(n.intValue() + 1) : n)));
    }

    public static void aTransactionMakesANewState() {
        var before = state(doc(p("hello")));
        var after = before.apply(before.tr().insertText("J", 1, 2));
        same("Jello", after.doc().textContent());
        same("hello", before.doc().textContent());
    }

    public static void callsOfTheParentClassChainToo() {
        var s = state(doc(p("hello")));
        var tr = s.tr().delete(1, 3).insertText("ab", 1).setMeta("why", Js.of("test")).split(3).scrollIntoView();
        same("ab" + "llo", tr.doc().textContent());
        same(2, tr.doc().childCount());
        same("test", Js.str(tr.getMeta("why")));
        same(null, tr.getMeta("other"));
        yes(tr.scrolledIntoView(), "asked to scroll");
        yes(tr.time() > 1.7e12, "a time is more than an int holds");
    }

    public static void selections() {
        var s = state(doc(p("hello")));
        yes(s.selection().empty(), "at first nothing is selected");
        var t = s.apply(s.tr().setSelection(TextSelection.create(s.doc(), 2, 4)));
        same(2, t.selection().from());
        same(4, t.selection().to());
        yes(t.selection() instanceof TextSelection, "a text selection");
        same(null, ((TextSelection) t.selection()).$cursor());
        same("hlo", t.apply(t.tr().deleteSelection()).doc().textContent());
        same("paragraph", NodeSelection.create(s.doc(), 0).node().type().name());
    }

    public static void aPluginWithItsOwnState() {
        var s = state(doc(p("a")), counter());
        s = s.apply(s.tr().insertText("b", 1));
        s = s.apply(s.tr().setMeta("only", Js.of(true)));
        s = s.apply(s.tr().insertText("c", 1));
        same(2, COUNT.getState(s).intValue());
        same(2, COUNT.get(s).getState(s).intValue());
        same(null, new PluginKey<JSNumber>("none").getState(s));
    }

    public static void aPluginCanRefuseAndAdd() {
        var refuses = new Plugin<>(PluginSpec.create().filterTransaction((tr, s) -> tr.doc().textContent().length() < 4));
        var adds = new Plugin<>(PluginSpec.create().appendTransaction((all, before, after) -> after.doc().textContent().endsWith("!") ? null : after.tr().insertText("!", after.doc().content().size() - 1)));
        var s = state(doc(p("a")), refuses, adds);
        s = s.apply(s.tr().insertText("b", 1));
        same("ba!", s.doc().textContent());
        same("ba!", s.apply(s.tr().insertText("too long", 1)).doc().textContent());
    }

    public static void aCommandAskedWithoutDispatchGetsNull() {
        var called = new boolean[1];
        Command selectAll = (s, dispatch, view) -> {
            called[0] = dispatch == null && view == null;
            if (dispatch != null) dispatch.call(s.tr().setSelection(new AllSelection(s.doc())));
            return true;
        };
        var s = state(doc(p("a")));
        var commands = JSRecord.create().put("selectAll", Command.js(selectAll));
        yes(Js.bool(Js.call(commands, "selectAll", s)), "it applies");
        yes(called[0], "null for both");
        var done = new EditorState[1];
        Js.call(commands, "selectAll", s, CommandDispatch.js(tr -> done[0] = s.apply(tr)));
        yes(done[0].selection() instanceof AllSelection, "and it did it");
    }

    public static void aBookmarkMovesWithTheText() {
        var s = state(doc(p("hello")));
        var seen = new boolean[1];
        var moved = TextSelection.create(s.doc(), 2, 4).getBookmark().map(Mappable.create().map((pos, assoc) -> { seen[0] = assoc == null; return pos + 1; }));
        same(3, moved.resolve(s.doc()).anchor());
        yes(seen[0], "an argument left out is null");
        var tr = s.tr().insertText("xx", 1);
        same(4, TextSelection.create(s.doc(), 2, 4).getBookmark().map(tr.mapping()).resolve(tr.doc()).anchor());
    }

    public static void aStateAsJson() {
        var s = state(doc(p("a")));
        same("{\"doc\":{\"type\":\"doc\",\"content\":[{\"type\":\"paragraph\",\"content\":[{\"type\":\"text\",\"text\":\"a\"}]}]},\"selection\":{\"type\":\"text\",\"anchor\":1,\"head\":1}}", JSON.stringify(s.toJSON()));
        yes(EditorState.fromJSON(EditorStateFromJSONConfig.create().schema(SCHEMA), s.toJSON()).doc().eq(s.doc()), "and back");
    }

    public static void aStepMapFromTheOtherBinding() {
        Mapping m = state(doc(p("a"))).tr().insertText("b", 1).mapping();
        same(2, m.map(1));
    }
}
