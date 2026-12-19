package prosemirror;

import java.util.Objects;

final class Expect {
    private Expect() {}

    static void same(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("expected " + expected + " but got " + actual);
    }

    static void yes(boolean condition, String what) { if (!condition) throw new AssertionError("not so: " + what); }
}
