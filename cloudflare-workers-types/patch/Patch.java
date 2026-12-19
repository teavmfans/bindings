import teavmfans.ts2jso.patch.*;

public final class Patch implements LibraryPatch {
    public void apply(Patcher p) {
        p.type("DigestStream").runtimeName("crypto.DigestStream");
        p.member("(globals).queueMicrotask").type("(task: () => void) => void");
        p.member("SubtleCryptoDeriveKeyAlgorithm.$public").javaName("publicKey").runtimeName("public");
        p.member("Response.status").asInt();
        p.member("ResponseInit.status").asInt();
        p.member("WebSocket.readyState").asInt();
        p.member("CloseEvent.code").asInt();
        p.member("KVNamespace.get(string, KVNamespaceGetOptions<\"json\">?)").javaName("getJson");
        p.member("KVNamespace.get(string, KVNamespaceGetOptions<\"arrayBuffer\">?)").javaName("getArrayBuffer");
        p.member("KVNamespace.get(string, KVNamespaceGetOptions<\"stream\">?)").javaName("getStream");
        p.member("KVNamespace.get(Array<string>, KVNamespaceGetOptions<\"json\">?)").javaName("getJson");
        p.member("KVNamespace.getWithMetadata(string, KVNamespaceGetOptions<\"json\">)").javaName("getWithMetadataJson");
        p.member("KVNamespace.getWithMetadata(string, KVNamespaceGetOptions<\"arrayBuffer\">)").javaName("getWithMetadataArrayBuffer");
        p.member("KVNamespace.getWithMetadata(string, KVNamespaceGetOptions<\"stream\">)").javaName("getWithMetadataStream");
        p.member("KVNamespace.getWithMetadata(Array<string>, KVNamespaceGetOptions<\"json\">?)").javaName("getWithMetadataJson");
        p.member("ByteLengthQueuingStrategy.highWaterMark").javaName("highWaterMarkValue");
        p.member("CountQueuingStrategy.highWaterMark").javaName("highWaterMarkValue");
        p.member("ByteLengthQueuingStrategy.size").javaName("sizeOf");
        p.member("CountQueuingStrategy.size").javaName("sizeOf");
        p.member("AutoRAG.aiSearch(AutoRagAiSearchRequest): Promise<AutoRagAiSearchResponse | Response>").accept("the other overloads already return Response or AutoRagAiSearchResponse, the union return adds nothing a Java caller can use");
        p.member("cloudflare:durable-objects/ (functions).retryable").type("(value: (...args: any[]) => any, context: any) => (...args: any[]) => any");
    }
}
