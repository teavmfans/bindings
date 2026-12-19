package workers;

import static teavmfans.ts.cloudflare_workers_types.Globals.*;
import static workers.Expect.*;

import org.teavm.jso.core.*;
import org.teavm.jso.typedarrays.*;
import teavmfans.ts.cloudflare_workers_types.*;

public final class GlobalsTest {
    static String hex(ArrayBuffer b) {
        var bytes = new Uint8Array(b);
        var out = new StringBuilder();
        for (var i = 0; i < bytes.getLength(); i++) out.append(Character.forDigit(bytes.get(i) >> 4, 16)).append(Character.forDigit(bytes.get(i) & 15, 16));
        return out.toString();
    }

    public static void digest() {
        var hash = crypto().subtle().digest("SHA-256", new TextEncoder().encode("abc")).await();
        same("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hex(hash));
    }

    public static void randomValuesKeepTheirType() {
        var bytes = crypto().getRandomValues(new Uint8Array(16));
        same(16, bytes.getLength());
        same(36, crypto().randomUUID().length());
    }

    public static void aClassFoundThroughAnObject() {
        var s = new DigestStream("SHA-256");
        var w = s.getWriter();
        w.write(new TextEncoder().encode("abc")).await();
        w.close().await();
        same("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hex(s.digest().await()));
    }

    public static void base64AndText() {
        same("aGk=", btoa("hi"));
        same("hi", atob("aGk="));
        same("h\u00e9", new TextDecoder().decode(new TextEncoder().encode("h\u00e9")));
    }

    public static void timersTakeLambdas() {
        var p = new JSPromise<JSString>((ok, no) -> setTimeout(() -> ok.accept(JSString.valueOf("later")), 5));
        same("later", p.await().stringValue());
        var q = new JSPromise<JSString>((ok, no) -> queueMicrotask(() -> ok.accept(JSString.valueOf("soon"))));
        same("soon", q.await().stringValue());
    }

    public static void renamedWait() { scheduler().wait_(1).await(); }

    public static void eventsCallJava() {
        var target = new EventTarget();
        var seen = new StringBuilder();
        EventListener listener = e -> seen.append(e.type());
        target.addEventListener("ping", listener);
        target.dispatchEvent(new Event("ping"));
        target.removeEventListener("ping", listener);
        target.dispatchEvent(new Event("ping"));
        same("ping", seen.toString());
    }

    public static void sockets() {
        var pair = new WebSocketPair();
        var a = pair._0();
        var b = pair._1();
        a.accept();
        b.accept();
        var got = new JSPromise<JSString>((ok, no) -> b.addEventListener("message", e -> ok.accept((JSString) ((MessageEvent) e).data())));
        a.send("over the wire");
        same("over the wire", got.await().stringValue());
        a.close(1000, "done");
    }

    public static void errorsAreErrors() {
        try {
            new URL("nope");
            yes(false, "an invalid URL throws");
        } catch (Throwable t) {
            yes(String.valueOf(t).contains("Invalid URL"), "message kept: " + t);
        }
    }
}
