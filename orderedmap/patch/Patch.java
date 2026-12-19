import teavmfans.ts2jso.patch.*;

public final class Patch implements LibraryPatch {
    @Override
    public void apply(Patcher p) {
        p.wholeNumbers();
        p.type("OrderedMap").keepTypeParams("T");
    }
}
