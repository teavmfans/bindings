package workers;

import static workers.Expect.*;

import org.teavm.jso.core.*;
import org.teavm.jso.json.JSON;
import teavmfans.ts.cloudflare_workers_types.*;
import teavmfans.ts2jso.runtime.*;

public final class HttpTest {
    public static void responseWithOptions() {
        var r = new Response("hello", ResponseInit.create().status(201).headers(JSRecord.of("x-a", "1", "content-type", "text/plain")));
        same(201, r.status());
        same("1", r.headers().get("x-a"));
        same(null, r.headers().get("x-none"));
        same("hello", r.text().await().stringValue());
    }

    public static void staticJson() {
        var r = Response.json(JSRecord.of("a", "b"), ResponseInit.create().status(404));
        same(404, r.status());
        same("{\"a\":\"b\"}", r.text().await().stringValue());
    }

    public static void cloneKeepsTheBody() {
        var r = new Response("x");
        var copy = r.clone();
        same("x", r.text().await().stringValue());
        same("x", copy.text().await().stringValue());
    }

    public static void requestFromOptions() {
        var q = new Request("https://example.com/a?b=c", RequestInit.create().method("POST").body("{\"n\":5}").headers(JSRecord.of("authorization", "Bearer t")));
        same("POST", q.method());
        same("Bearer t", q.headers().get("authorization"));
        same("{\"n\":5}", JSON.stringify(q.json().await()));
    }

    public static void optionsReadBack() {
        var init = RequestInit.create().method("PUT").body("text");
        same("PUT", init.method());
        same(null, init.redirect());
        same(null, init.signal());
        yes(init.body() instanceof BodyInit.Str s && s.value().equals("text"), "body is a string");
        yes(RequestInit.create().body(BodyInit.of(new URLSearchParams("a=1"))).body() instanceof BodyInit.OfURLSearchParams, "body is URLSearchParams");
        yes(RequestInit.create().headers(new Headers()).headers() instanceof HeadersInit.OfHeaders, "headers are Headers");
        yes(RequestInit.create().headers(JSRecord.of()).headers() instanceof HeadersInit.OfStringRecord, "headers are a record");
    }

    public static void headersInAJavaLoop() {
        var h = new Headers(JSRecord.of("b", "2", "a", "1"));
        var seen = new StringBuilder();
        for (var e : h.list()) seen.append(e.get(0).stringValue()).append('=').append(e.get(1).stringValue()).append(' ');
        same("a=1 b=2 ", seen.toString());
        var keys = new StringBuilder();
        h.forEach((value, key, parent) -> keys.append(key).append(value).append(parent == h));
        same("a1trueb2true", keys.toString());
    }

    public static void urls() {
        var u = new URL("/v1/auth/go?n=abc&x=1#f", "https://example.com:8443/base");
        same("https://example.com:8443", u.origin());
        same("/v1/auth/go", u.pathname());
        same("abc", u.searchParams().get("n"));
        same(null, u.searchParams().get("none"));
        u.searchParams().set("n", "a b");
        same("https://example.com:8443/v1/auth/go?n=a+b&x=1#f", u.toString());
        same(null, URL.parse("not a url"));
        same("a=1&b=2", new URLSearchParams(JSRecord.of("a", "1", "b", "2")).toString());
    }

    public static void formDataHoldsAUnion() {
        var f = new FormData();
        f.append("a", "text");
        f.append("b", new File(JSArray.of(JSString.valueOf("abc")), "n.txt"));
        yes(f.get("a") instanceof FileOrString.Str s && s.value().equals("text"), "a is a string");
        yes(f.get("b") instanceof FileOrString.OfFile o && o.value().name().equals("n.txt") && o.value().size() == 3, "b is a file");
        same(null, f.get("none"));
    }
}
