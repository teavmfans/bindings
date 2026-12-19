package editor;

import static editor.Docs.*;
import static editor.Expect.*;

import org.teavm.jso.core.*;
import org.teavm.jso.dom.html.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts.prosemirror_view.*;
import teavmfans.ts2jso.runtime.*;

/** An editor on a page made by happy-dom. */
public final class ViewTest {
    static HTMLElement place() {
        var div = HTMLDocument.current().createElement("div");
        HTMLDocument.current().getBody().appendChild(div);
        return div;
    }

    static DirectEditorProps props(EditorState state) { return DirectEditorProps.create().state(state); }

    public static void anEditorShowsItsDocument() {
        var place = place();
        var view = new EditorView(place, props(state(doc(p("hello")))));
        same("<p>hello</p>", view.dom().getInnerHTML());
        yes(place.getFirstChild() == view.dom(), "it is on the page");
        yes(view.editable(), "and can be edited");
        view.destroy();
        yes(view.isDestroyed(), "gone");
        same(null, place.getFirstChild());
    }

    public static void aTransactionChangesThePage() {
        var view = new EditorView(place(), props(state(doc(p("hello")))));
        view.dispatch(view.state().tr().insertText("J", 1, 2));
        same("<p>Jello</p>", view.dom().getInnerHTML());
        view.destroy();
    }

    public static void javaDecidesWhatATransactionDoes() {
        var seen = new StringBuilder();
        var view = new EditorView[1];
        view[0] = new EditorView(place(), props(state(doc(p("a")))).dispatchTransaction(tr -> {
            seen.append(tr.docChanged() ? "changed" : "same");
            view[0].updateState(view[0].state().apply(tr));
        }));
        view[0].dispatch(view[0].state().tr().insertText("b", 1));
        same("changed", seen.toString());
        same("ba", view[0].state().doc().textContent());
        view[0].destroy();
    }

    public static void decorationsFromAPlugin() {
        var marks = new Plugin<>(PluginSpec.create().props(EditorProps.create()
                .decorations(s -> DecorationSet.create(s.doc(), JSArray.of(Decoration.inline(1, 3, DecorationAttrs.create().class_("found")))))));
        var view = new EditorView(place(), props(state(doc(p("hello")), marks)));
        same("<p><span class=\"found\">he</span>llo</p>", view.dom().getInnerHTML());
        view.destroy();
    }

    public static void aWidgetMadeInJava() {
        WidgetConstructorFunction make = (view, getPos) -> {
            var b = HTMLDocument.current().createElement("b");
            b.setInnerHTML("at " + Js.integer(getPos.call()));
            return b;
        };
        var view = new EditorView(place(), DirectEditorProps.create().handleKeyDown((v, event) -> false).state(state(doc(p("ab")))));
        view.setProps(DirectEditorProps.create().state(state(doc(p("ab")), new Plugin<>(PluginSpec.create().props(EditorProps.create()
                .decorations(s -> DecorationSet.create(s.doc(), JSArray.of(Decoration.widget(2, make)))))))));
        yes(view.dom().getInnerHTML().contains(">at 2</b>"), view.dom().getInnerHTML());
        view.destroy();
    }

    public static void aNodeDrawnInJava() {
        var destroyed = new boolean[1];
        var draw = NodeViewConstructor.js((node, view, getPos, decorations, inner) -> {
            var section = HTMLDocument.current().createElement("section");
            return NodeView.create().dom(section).contentDOM(section).destroy(() -> destroyed[0] = true);
        });
        var props = props(state(doc(p("hello"))));
        props.nodeViews(JSRecord.<JSFunction>create().put("paragraph", draw));
        var view = new EditorView(place(), props);
        same("<section>hello</section>", view.dom().getInnerHTML());
        view.destroy();
        yes(destroyed[0], "told when it goes");
    }

    public static void aPluginSeesTheView() {
        var log = new StringBuilder();
        var watcher = new Plugin<>(PluginSpec.create().view(view -> PluginView.create()
                .update((v, before) -> log.append("update from ").append(before.doc().textContent()).append("; "))
                .destroy(() -> log.append("destroy"))));
        var view = new EditorView(place(), props(state(doc(p("a")), watcher)));
        view.dispatch(view.state().tr().insertText("b", 1));
        view.destroy();
        same("update from a; destroy", log.toString());
    }

    public static void positionsAndThePage() {
        var view = new EditorView(place(), props(state(doc(p("hello"), p("you")))));
        var at = view.domAtPos(3);
        same(2, at.offset());
        same("hello", at.node().getNodeValue());
        same(3, view.posAtDOM(at.node(), at.offset()));
        same("P", view.nodeDOM(7).getNodeName());
        yes(view.root() instanceof DocumentOrDocumentFragment.OfDocument, "a document, not a shadow root");
        view.destroy();
    }
}
