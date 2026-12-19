package prosemirror;

import static prosemirror.Docs.*;
import static prosemirror.Expect.*;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import org.teavm.jso.json.JSON;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts2jso.runtime.*;

public final class ModelTest {
    public static void aDocumentAndItsSizes() {
        var d = doc(p("hello"), p("you"));
        same("hello" + "you", d.textContent());
        same(2, d.childCount());
        same(12, d.content().size());
        same("paragraph", d.child(0).type().name());
        same("you", d.lastChild().firstChild().text());
    }

    public static void whatIsMissingIsNull() {
        var d = doc(p("hello"));
        same(null, d.text());
        same(null, d.maybeChild(5));
        same(null, d.nodeAt(7));
        same(null, SCHEMA.nodes().get("table"));
    }

    public static void walkingThroughADocument() {
        var seen = new StringBuilder();
        doc(p("one"), p("two")).descendants((node, pos, parent, index) -> {
            seen.append(node.type().name()).append('@').append(pos).append(parent == null ? "" : " in " + parent.type().name()).append("; ");
            return true;
        });
        same("paragraph@0 in doc; text@1 in paragraph; paragraph@5 in doc; text@6 in paragraph; ", seen.toString());
    }

    public static void aCallbackCanStopTheWalk() {
        var seen = new int[1];
        doc(p("one"), p("two")).descendants((node, pos, parent, index) -> { seen[0]++; return false; });
        same(2, seen[0]);
    }

    public static void aPositionKnowsWhereItIs() {
        var at = doc(p("hello"), p("you")).resolve(3);
        same("paragraph", at.parent().type().name());
        same(1, at.depth());
        same(2, at.parentOffset());
        same("he", at.nodeBefore().text());
        same("llo", at.nodeAfter().text());
        same(1, at.start());
        same(0, at.start(0));
    }

    public static void attributesAndTheirDefaults() {
        same(1, Js.integer(SCHEMA.node("heading").attrs().get("level")));
        same(3, Js.integer(SCHEMA.node("heading", JSRecord.<JSObject>create().put("level", Js.of(3))).attrs().get("level")));
        same(1, Js.integer(SCHEMA.spec().nodes().get("heading").attrs().get("level").default_()));
    }

    public static void marks() {
        var em = SCHEMA.mark("em");
        var text = SCHEMA.text("x", em.addToSet(Mark.none()));
        same(1, text.marks().getLength());
        same("em", text.marks().get(0).type().name());
        yes(em.isInSet(text.marks()), "em is in the set");
        yes(Mark.sameSet(Mark.none(), em.removeFromSet(text.marks())), "and can be taken out");
    }

    public static void jsonAndBack() {
        var d = doc(p("hello"));
        same("{\"type\":\"doc\",\"content\":[{\"type\":\"paragraph\",\"content\":[{\"type\":\"text\",\"text\":\"hello\"}]}]}", JSON.stringify(d.toJSON()));
        yes(d.eq(Node.fromJSON(SCHEMA, d.toJSON())), "the same document");
        yes(d.eq(SCHEMA.nodeFromJSON(d.toJSON())), "the same document, by the schema");
    }

    public static void cutAndReplace() {
        var d = doc(p("hello"), p("you"));
        var slice = d.slice(1, 3);
        same("he", slice.content().firstChild().text());
        same("hello", d.cut(0, 7).textContent());
        same("helloheyou", d.replace(8, 8, slice).textContent());
        same(0, Slice.empty().size());
    }

    public static void fragments() {
        var f = Fragment.from(p("a")).append(Fragment.fromArray(JSArray.of(p("b"), p("c"))));
        var all = new StringBuilder();
        f.forEach((node, offset, index) -> all.append(node.textContent()).append(offset).append(index));
        same("a00b31c62", all.toString());
        same(null, f.findDiffStart(f));
        same(3, f.findDiffStart(Fragment.from(p("a"))));
    }

    public static void whatMayStandWhere() {
        var paragraph = SCHEMA.nodes().get("paragraph");
        var start = SCHEMA.topNodeType().contentMatch();
        yes(!start.validEnd(), "an empty document is not allowed");
        yes(start.matchType(paragraph).validEnd(), "one paragraph is enough");
        same(null, start.matchType(SCHEMA.nodes().get("text")));
        same("paragraph", SCHEMA.topNodeType().createAndFill().firstChild().type().name());
        same("normal", paragraph.whitespace());
    }

    public static void aMistakeIsAJavaException() {
        var message = "";
        try { SCHEMA.node("table"); } catch (Throwable t) { message = String.valueOf(t.getMessage()); }
        yes(message.contains("Unknown node type: table"), "the library's own message, got: " + message);
    }

    public static void aPlainObjectOrAMapOfNodes() {
        var spec = SchemaSpec.create().nodes(SCHEMA.spec().nodes()).topNode("doc");
        yes(spec.nodes() instanceof NodeSpecOrderedMapOrNodeSpecRecord.OfNodeSpecOrderedMap, "a map of nodes");
        same("doc", new Schema(spec).topNodeType().name());
        yes(SchemaSpec.create().nodes(JSRecord.<NodeSpec>create()).nodes() instanceof NodeSpecOrderedMapOrNodeSpecRecord.OfNodeSpecRecord, "a plain object");
    }
}
