package orderedmap;

import static orderedmap.Expect.*;

import org.teavm.jso.core.*;
import teavmfans.ts.orderedmap.*;
import teavmfans.ts2jso.runtime.JSRecord;

public final class OrderedMapTest {
    static OrderedMap<JSString> map() { return OrderedMap.from(JSRecord.of("a", "1", "b", "2")); }

    static String keys(OrderedMap<JSString> m) {
        var out = new StringBuilder();
        m.forEach((key, value) -> { out.append(key).append(value.stringValue()).append(' '); return null; });
        return out.toString().trim();
    }

    public static void madeFromARecord() {
        same(2, map().size());
        same("1", map().get("a").stringValue());
        same(null, map().get("none"));
    }

    public static void everyChangeIsANewMap() {
        var m = map();
        same("a1 b2 c3", keys(m.addToEnd("c", JSString.valueOf("3"))));
        same("z0 a1 b2", keys(m.addToStart("z", JSString.valueOf("0"))));
        same("a1 x9 b2", keys(m.addBefore("b", "x", JSString.valueOf("9"))));
        same("b2", keys(m.remove("a")));
        same("k7 b2", keys(m.update("a", JSString.valueOf("7"), "k")));
        same("a1 b2", keys(m));
    }

    public static void mapsAndRecordsCanBeJoined() {
        same("a1 b2 c3", keys(map().append(JSRecord.of("c", "3"))));
        same("c3 a1 b2", keys(map().prepend(OrderedMap.from(JSRecord.of("c", "3")))));
        same("a1", keys(map().subtract(JSRecord.of("b", "anything"))));
    }

    public static void aMapIsToldFromARecord() {
        yes(MapLike.from(map()) instanceof MapLike.OfOrderedMap, "a map");
        yes(MapLike.from(JSRecord.of("a", "1")) instanceof MapLike.OfRecord, "a record");
    }
}
