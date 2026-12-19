import teavmfans.ts2jso.patch.*;

public final class Patch implements LibraryPatch {
    static final String STATE = "prosemirror-state#";

    @Override
    public void apply(Patcher p) {
        p.wholeNumbers();
        p.member(STATE + "Transaction.time").fractions();
        p.member(STATE + "Transaction.setTime").fractions();
        for (var pixels : new String[] {"EditorViewCoordsAtPos", "EditorViewPosAtCoordsCoords", "EditorPropsScrollThreshold", "EditorPropsScrollMargin"}) p.type(pixels).fractions();

        p.type(STATE + "Plugin").keepTypeParams("PluginState");
        p.type(STATE + "PluginKey").keepTypeParams("PluginState");

        // Declared as a union or as a class the package does not export; either way it is this interface.
        p.member("DecorationSet.forChild").type("(offset: number, node: Node) => DecorationSource");
        p.member("DecorationGroup.forChild").type("(offset: number, child: Node) => DecorationSource");
        for (var kind : new String[] {"TextSelection", "NodeSelection", "AllSelection"}) p.member(STATE + kind + ".getBookmark").type("() => SelectionBookmark");
        p.member(STATE + "NodeBookmark.map").type("(mapping: Mappable) => SelectionBookmark");

        p.type("DOMEventMap").accept("a list of the browser's event names; only its names matter, and they are strings");
        p.type("EditorProps").accept("only handleDOMEvents is meant, see there");
        p.member("EditorProps.handleDOMEvents").accept("a dictionary by event name; EditorPropsHandleDOMEvents.js(lambda) makes a handler for it");
        p.type("EditorPropsHandleDOMEvents").accept("the kind of event depends on the name it is registered under");
        for (var overload : new String[] {"(PropName)", "(PropName, (value: NonNullable<EditorProps[PropName]>) => Result)"}) p.member("EditorView.someProp" + overload).accept("the type depends on the name of the property");
        p.type("EditorViewSomePropF").accept("the type depends on the name of the property");
    }
}
