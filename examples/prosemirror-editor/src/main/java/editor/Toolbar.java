package editor;

import java.util.*;
import org.teavm.jso.JSObject;
import org.teavm.jso.dom.html.*;
import teavmfans.ts.prosemirror_state.*;
import teavmfans.ts.prosemirror_view.EditorView;

/** Buttons that run commands, and how many words there are. A button is off when its command does not apply. */
final class Toolbar {
    final HTMLElement bar, words = HTMLDocument.current().createElement("output");
    final Map<HTMLButtonElement, Command> buttons = new LinkedHashMap<>();

    Toolbar(HTMLElement bar) { this.bar = bar; }

    Toolbar button(String label, Command command) {
        var b = HTMLDocument.current().createElement("button").<HTMLButtonElement>cast();
        b.setInnerText(label);
        bar.appendChild(b);
        buttons.put(b, command);
        return this;
    }

    Plugin<JSObject> plugin() {
        return new Plugin<>(PluginSpec.create().view(view -> {
            buttons.forEach((b, command) -> b.onClick(e -> {
                command.call(view.state(), view::dispatch, view);
                view.focus();
            }));
            bar.appendChild(words);
            show(view);
            return PluginView.create().update((v, before) -> show(v));
        }));
    }

    void show(EditorView view) {
        buttons.forEach((b, command) -> b.setDisabled(!command.call(view.state(), null, null)));
        var text = view.state().doc().textBetween(0, view.state().doc().content().size(), " ").strip();
        words.setInnerText((text.isEmpty() ? 0 : text.split("\\s+").length) + " words");
    }
}
