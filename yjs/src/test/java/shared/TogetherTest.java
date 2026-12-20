package shared;

import static shared.Expect.*;
import static teavmfans.ts.yjs.Yjs.*;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.*;
import teavmfans.ts.yjs.*;
import teavmfans.ts2jso.runtime.*;

/** Several documents that are edited apart and end up the same: what Yjs is for. */
public final class TogetherTest {
    static final JSString REMOTE = JSString.valueOf("remote");

    /** Every change of one is sent to the other, as a network would do it. */
    static void connect(Doc a, Doc b) {
        a.onUpdate((update, origin, doc, transaction) -> { if (origin != REMOTE) applyUpdate(b, update, REMOTE); });
        b.onUpdate((update, origin, doc, transaction) -> { if (origin != REMOTE) applyUpdate(a, update, REMOTE); });
    }

    public static void aChangeArrivesAtTheOtherDocument() {
        var a = new Doc();
        var b = new Doc();
        connect(a, b);
        a.getText("t").insert(0, "from a");
        b.getText("t").insert(6, ", from b");
        same("from a, from b", a.getText("t").toString());
        same("from a, from b", b.getText("t").toString());
    }

    public static void editsMadeApartAreMerged() {
        var a = new Doc();
        var b = new Doc();
        a.getText("t").insert(0, "The cat sat.");
        applyUpdate(b, encodeStateAsUpdate(a));
        a.getText("t").insert(4, "old ");
        b.getText("t").insert(11, " down");
        b.getText("t").delete(0, 3);
        b.getText("t").insert(0, "A");
        var fromA = encodeStateAsUpdate(a, encodeStateVector(b));
        var fromB = encodeStateAsUpdate(b, encodeStateVector(a));
        applyUpdate(a, fromB);
        applyUpdate(b, fromA);
        same("A old cat sat down.", a.getText("t").toString());
        same(a.getText("t").toString(), b.getText("t").toString());
    }

    public static void threeDocumentsAgreeWhateverTheOrder() {
        var docs = new Doc[] {new Doc(), new Doc(), new Doc()};
        for (var i = 0; i < docs.length; i++) for (var k = 0; k < 20; k++) {
            var list = docs[i].<JSNumber>getArray("l");
            list.insert((k * 7 + i) % (list.length() + 1), JSArray.of(JSNumber.valueOf(i * 100 + k)));
            if (k % 5 == 4) list.delete(k % list.length());
        }
        for (var from : docs) for (var to : docs) if (from != to) applyUpdate(to, encodeStateAsUpdate(from));
        for (var from : docs) for (var to : docs) if (from != to) applyUpdateV2(to, encodeStateAsUpdateV2(from));
        var first = org.teavm.jso.json.JSON.stringify(docs[0].toJSON());
        for (var d : docs) same(first, org.teavm.jso.json.JSON.stringify(d.toJSON()));
        same(48, docs[0].getArray("l").length());
    }

    public static void updatesCanBeMergedWithoutADocument() {
        var a = new Doc();
        var updates = new JSArray<org.teavm.jso.typedarrays.Uint8Array>();
        a.onUpdate((update, origin, doc, transaction) -> updates.push(update));
        a.getText("t").insert(0, "one ");
        a.getText("t").insert(4, "two");
        same(2, updates.getLength());
        var b = new Doc();
        applyUpdate(b, mergeUpdates(updates));
        same("one two", b.getText("t").toString());
    }

    public static void aListenerCanBeTakenAway() {
        var a = new Doc();
        var seen = new int[2];
        DocEventsUpdate listener = (update, origin, doc, transaction) -> seen[0]++;
        a.onUpdate(listener);
        a.onceUpdate((update, origin, doc, transaction) -> seen[1]++);
        a.getText("t").insert(0, "1");
        a.getText("t").insert(0, "2");
        a.offUpdate(listener);
        a.getText("t").insert(0, "3");
        same(2, seen[0]);
        same(1, seen[1]);
    }

    public static void anObserverSeesWhatChanged() {
        var doc = new Doc();
        var text = doc.getText("t");
        var seen = new StringBuilder();
        AbstractTypeObserveF<YTextEvent> observer = (event, transaction) -> {
            for (var i = 0; i < event.delta().getLength(); i++) {
                var d = event.delta().get(i);
                seen.append(d.retain() != null ? "keep " + d.retain() : d.delete() != null ? "delete " + d.delete() : "insert " + d.insert()).append("; ");
            }
            seen.append(transaction.local()).append("\n");
        };
        text.observe(observer);
        text.insert(0, "abc");
        doc.transact(t -> { text.delete(1, 1); text.insert(2, "d"); return null; });
        text.unobserve(observer);
        text.insert(0, "unseen");
        same("insert abc; true\nkeep 1; delete 1; keep 1; insert d; true\n", seen.toString());
    }

    public static void aMapObserverSeesTheNamesThatChanged() {
        var map = new Doc().<JSString>getMap("m");
        var seen = new StringBuilder();
        map.observe((event, transaction) -> {
            for (var change : Js.<JSArray<JSObject>>list(event.keys())) seen.append(change.get(0)).append(' ').append(((YEventKeys) change.get(1)).action()).append("; ");
        });
        map.set("a", JSString.valueOf("1"));
        map.set("a", JSString.valueOf("2"));
        map.delete("a");
        same("a add; a update; a delete; ", seen.toString());
    }

    public static void undoTakesBackOnlyOnesOwnChanges() {
        var doc = new Doc();
        var text = doc.getText("t");
        var mine = JSString.valueOf("mine");
        var undo = new UndoManager(text, UndoManagerOptions.create().captureTimeout(0).trackedOrigins(new JSSet<>(JSArray.of(mine))));
        var steps = new int[1];
        undo.onStackItemAdded((event, manager) -> steps[0]++);
        doc.transact(t -> { text.insert(0, "mine"); return null; }, mine);
        doc.transact(t -> { text.insert(4, " theirs"); return null; });
        yes(undo.canUndo(), "there is a step to undo");
        undo.undo();
        same(" theirs", text.toString());
        undo.redo();
        same("mine theirs", text.toString());
        yes(steps[0] >= 2, "each step was announced, " + steps[0]);
    }

    public static void aPositionStaysWithItsText() {
        var doc = new Doc();
        var text = doc.getText("t");
        text.insert(0, "Hello world");
        var sent = encodeRelativePosition(createRelativePositionFromTypeIndex(text, 6));
        text.insert(0, "Oh! ");
        var found = createAbsolutePositionFromRelativePosition(decodeRelativePosition(sent), doc);
        same(10, found.index());
        same(text, found.type());
    }

    public static void anOldStateCanBeBroughtBack() {
        var doc = new Doc(DocOpts.create().gc(false));
        doc.getText("t").insert(0, "first");
        var then = snapshot(doc);
        doc.getText("t").delete(0, 5);
        doc.getText("t").insert(0, "second");
        same("first", createDocFromSnapshot(doc, then).getText("t").toString());
        yes(equalSnapshots(then, decodeSnapshot(encodeSnapshot(then))), "a snapshot survives being written");
    }
}
