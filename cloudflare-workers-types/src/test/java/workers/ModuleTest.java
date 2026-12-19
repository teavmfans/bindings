package workers;

import static workers.Expect.*;

import org.teavm.jso.*;
import teavmfans.ts.cloudflare_workers_types.*;
import teavmfans.ts.cloudflare_workers_types.cloudflare_workflows.NonRetryableError;
import teavmfans.ts2jso.runtime.Js;

public final class ModuleTest {
    public static void variableOfAModule() { yes(Js.has((JSObject) CloudflareWorkers.env(), "HARNESS"), "env of cloudflare:workers has the binding"); }

    public static void classOfAModule() {
        var e = new NonRetryableError("stop");
        same("stop", e.getMessage());
        yes((JSObject) e instanceof NonRetryableError, "instanceof works for a class from a module");
    }

    public static void namespaceMembers() {
        yes(!WebAssembly.validate(new TextEncoder().encode("not wasm")), "garbage is not a wasm module");
    }
}
