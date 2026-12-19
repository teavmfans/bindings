package transform;

import static teavmfans.ts.prosemirror_transform.ProsemirrorTransform.*;
import static transform.Expect.*;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import teavmfans.ts.prosemirror_model.*;
import teavmfans.ts.prosemirror_transform.*;
import teavmfans.ts2jso.runtime.*;

public final class TransformTest {
    static final Schema SCHEMA = new Schema(SchemaSpec.create()
            .nodes(JSRecord.<NodeSpec>create()
                    .put("doc", NodeSpec.create().content("block+"))
                    .put("paragraph", NodeSpec.create().group("block").content("inline*"))
                    .put("quote", NodeSpec.create().group("block").content("block+").attrs(JSRecord.<AttributeSpec>create().put("by", AttributeSpec.create().default_(Js.of("nobody")))))
                    .put("text", NodeSpec.create().group("inline")))
            .marks(JSRecord.<MarkSpec>create().put("em", MarkSpec.create())));

    static NodeType type(String name) { return SCHEMA.nodes().get(name); }
    static Node p(String text) { return SCHEMA.node("paragraph", null, SCHEMA.text(text)); }
    static Node doc(Node... blocks) { return SCHEMA.node("doc", null, JSArray.of(blocks)); }

    public static void stepsChain() {
        var t = new Transform(doc(p("hello"), p("you"))).delete(1, 3).insert(1, SCHEMA.text("J")).split(3);
        same("Jlloyou", t.doc().textContent());
        same(3, t.doc().childCount());
        same(3, t.steps().getLength());
        yes(t.docChanged(), "changed");
        same("helloyou", t.before().textContent());
    }

    public static void aPositionIsMappedThroughTheSteps() {
        var t = new Transform(doc(p("hello"))).insert(1, SCHEMA.text("ab"));
        same(5, t.mapping().map(3));
        same(1, t.mapping().map(1, -1));
        same(3, t.mapping().map(1, 1));
        yes(new Transform(doc(p("hello"))).delete(2, 4).mapping().mapResult(3).deleted(), "what was there is gone");
    }

    public static void aStepAndItsInverse() {
        var d = doc(p("hello"));
        var step = replaceStep(d, 1, 3);
        var after = step.apply(d);
        same(null, after.failed());
        same("llo", after.doc().textContent());
        yes(step.invert(d).apply(after.doc()).doc().eq(d), "back where it was");
        yes(step instanceof ReplaceStep, "its own class");
        same(1, ((ReplaceStep) step).from());
    }

    public static void aStepAsJson() {
        var d = doc(p("hello"));
        var step = Step.fromJSON(SCHEMA, replaceStep(d, 1, 3).toJSON());
        same("llo", step.apply(d).doc().textContent());
    }

    public static void marksAndAttributes() {
        var t = new Transform(doc(p("hello"))).addMark(1, 3, SCHEMA.mark("em"));
        same("em", t.doc().firstChild().firstChild().marks().get(0).type().name());
        same("he", t.doc().firstChild().firstChild().text());
        var q = new Transform(doc(SCHEMA.node("quote", null, p("x")))).setNodeAttribute(0, "by", Js.of("someone"));
        same("someone", Js.str(q.doc().firstChild().attrs().get("by")));
    }

    public static void wrapAndLift() {
        var d = doc(p("hello"));
        var range = d.resolve(2).blockRange();
        var around = findWrapping(range, type("quote"), JSRecord.of("by", "me"));
        same(1, around.getLength());
        var t = new Transform(d).wrap(range, JSArray.of(TransformWrapWrappers.create().type(type("quote")).attrs(JSRecord.of("by", "me"))));
        same("quote", t.doc().firstChild().type().name());
        same("me", Js.str(t.doc().firstChild().attrs().get("by")));
        var inner = t.doc().resolve(3).blockRange();
        same(0, liftTarget(inner));
        yes(t.lift(inner, liftTarget(inner)).doc().eq(d), "out again");
        same(null, liftTarget(d.resolve(2).blockRange()));
    }

    public static void whereThingsCanGo() {
        var d = doc(p("ab"), p("cd"));
        yes(canSplit(d, 2), "inside a paragraph");
        yes(canJoin(d, 4), "between two paragraphs");
        same(null, joinPoint(d, 4));
        same(5, joinPoint(doc(SCHEMA.node("quote", null, p("a")), SCHEMA.node("quote", null, p("b"))), 7));
        same(0, insertPoint(d, 1, type("quote")));
    }

    public static void aMapFromNumbers() {
        var m = new StepMap(JSArray.of(JSNumber.valueOf(2), JSNumber.valueOf(0), JSNumber.valueOf(4)));
        var seen = new StringBuilder();
        m.forEach((oldStart, oldEnd, newStart, newEnd) -> seen.append(oldStart + "-" + oldEnd + " to " + newStart + "-" + newEnd));
        same("2-2 to 2-6", seen.toString());
        same(9, m.map(5));
        same(5, m.invert().map(9));
    }
}
