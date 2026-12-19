package workers;

import static workers.Expect.*;

import org.teavm.jso.*;
import org.teavm.jso.core.*;
import teavmfans.ts.cloudflare_workers_types.*;

public final class CurationTest {
    @JSBody(script = "return { get(k, o) { return Promise.resolve(JSON.stringify([k, o && o.type, Array.isArray(k)])); },"
        + " getWithMetadata(k, o) { return Promise.resolve(JSON.stringify(['m', k, o && o.type])); } };")
    static native KVNamespace fakeKv();

    @JSBody(params = "x", script = "return x;")
    static native String text(JSObject x);

    public static void kvOverloadsKeepTheirOwnNames() {
        var kv = fakeKv();
        var json = KVNamespaceGetOptions.<JSString>create().type(JSString.valueOf("json"));
        same("[\"k\",\"json\",false]", text(kv.getJson("k", json).await()));
        var stream = KVNamespaceGetOptions.<JSString>create().type(JSString.valueOf("stream"));
        same("[\"k\",\"stream\",false]", text(kv.getStream("k", stream).await()));
        var buf = KVNamespaceGetOptions.<JSString>create().type(JSString.valueOf("arrayBuffer"));
        same("[\"k\",\"arrayBuffer\",false]", text(kv.getArrayBuffer("k", buf).await()));
        same("[\"m\",\"k\",\"json\"]", text(kv.getWithMetadataJson("k", json).await()));
    }

    public static void queuingStrategyNamesReadAsWhatTheyAre() {
        var init = QueuingStrategyInit.create().highWaterMark(7);
        var count = new CountQueuingStrategy(init);
        same(7.0, count.highWaterMarkValue());
        same(1.0, count.sizeOf());
        var bytes = new ByteLengthQueuingStrategy(init);
        same(7.0, bytes.highWaterMarkValue());
    }

    @JSBody(script = "return function (a) { return a + 1; };")
    static native teavmfans.ts.cloudflare_workers_types.CloudflareDurableObjectsRetryableValue plusOne();

    @JSBody(script = "return { kind: \"method\", name: \"m\", private: false, static: false, addInitializer() {} };")
    static native JSObject context();

    public static void decoratorFunctionIsCallableFromJava() {
        var wrapped = teavmfans.ts.cloudflare_workers_types.CloudflareDurableObjects.retryable(plusOne(), context());
        yes(wrapped != null, "retryable returns the wrapped method");
    }
}
