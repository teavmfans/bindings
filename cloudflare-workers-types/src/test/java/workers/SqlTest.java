package workers;

import static teavmfans.ts2jso.runtime.Js.of;
import static workers.Expect.*;

import org.teavm.jso.*;
import teavmfans.ts.cloudflare_workers_types.*;

public final class SqlTest {
    public interface Row extends JSObject {
        @JSProperty("name") String name();
        @JSProperty("size") double size();
    }

    static SqlStorage table(DurableObjectState state, String name) {
        var sql = state.storage().sql();
        sql.exec("CREATE TABLE " + name + " (name TEXT, size REAL)");
        sql.exec("INSERT INTO " + name + " VALUES (?, ?), (?, ?)", of("a"), of(1.5), of("b"), of(2));
        return sql;
    }

    public static void rows(DurableObjectState state) {
        var rows = table(state, "t1").<Row>exec("SELECT * FROM t1 ORDER BY name").toArray();
        same(2, rows.getLength());
        same("b", rows.get(1).name());
        same(1.5, rows.get(0).size());
    }

    public static void cursorInAJavaLoop(DurableObjectState state) {
        var total = 0.0;
        for (var r : table(state, "t2").<Row>exec("SELECT * FROM t2").list()) total += r.size();
        same(3.5, total);
    }

    public static void nextIsAUnion(DurableObjectState state) {
        SqlStorageCursor<Row> cursor = table(state, "t3").exec("SELECT * FROM t3 WHERE name = ?", of("a"));
        var seen = new StringBuilder();
        for (var more = true; more; ) {
            switch (cursor.next()) {
                case SqlStorageCursorNext.OfSqlStorageCursorNextDoneFalse row -> seen.append(((Row) row.value().value()).name());
                case SqlStorageCursorNext.OfSqlStorageCursorNextDoneTrue _ -> more = false;
            }
        }
        same("a", seen.toString());
    }

    public static void storageAnswersWithAPromise(DurableObjectState state) {
        state.storage().put("k", of("v")).await();
        same("v", teavmfans.ts2jso.runtime.Js.str(state.storage().<JSObject>get("k").await()));
        same(null, teavmfans.ts2jso.runtime.Js.str(state.storage().<JSObject>get("none").await()));
    }
}
