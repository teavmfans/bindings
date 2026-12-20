# TeaVM bindings for JavaScript libraries

Java bindings for [TeaVM](https://teavm.org), generated from each library's own TypeScript declarations by [ts2jso](https://github.com/teavmfans/ts2jso). One folder is one Maven artifact.

- [`cloudflare-workers-types`](cloudflare-workers-types): Cloudflare Workers, from `@cloudflare/workers-types`. Requests and responses, Durable Objects, SQL and key-value storage, WebSockets, WebCrypto, streams, KV, R2, D1, queues and AI.
- [ProseMirror](https://prosemirror.net), the toolkit for rich-text editors:
  - [`prosemirror-model`](prosemirror-model): documents, schemas, and the way to and from HTML
  - [`prosemirror-transform`](prosemirror-transform): changes to a document as steps
  - [`prosemirror-view`](prosemirror-view): the editor on the page, with `prosemirror-state` (the editor's state, selections, plugins) in the same artifact, because the two import each other
  - [`prosemirror-commands`](prosemirror-commands), [`prosemirror-keymap`](prosemirror-keymap), [`prosemirror-history`](prosemirror-history), [`prosemirror-inputrules`](prosemirror-inputrules): what an editor does, its keys, undo, and replacements while typing
  - [`prosemirror-schema-basic`](prosemirror-schema-basic), [`prosemirror-schema-list`](prosemirror-schema-list): ready-made kinds of text, and lists
  - [`orderedmap`](orderedmap): the small map ProseMirror keeps its schemas in
- [`yjs`](yjs): [Yjs](https://yjs.dev), shared text, lists, maps and XML that several people edit at once, also offline, and that merge without conflicts. A document is a `Doc`, its types `YText`, `YArray`, `YMap`; changes travel as bytes, `doc.onUpdate(...)` and `applyUpdate(...)`.

## Use

The Cloudflare binding is on Maven Central:

```xml
<dependency>
    <groupId>io.github.teavmfans</groupId>
    <artifactId>teavmfans-ts-cloudflare_workers_types</artifactId>
    <version>5.20261007.1-1</version>
</dependency>
```

The ProseMirror and Yjs bindings are snapshots for now, so Maven needs Central's snapshot repository:

```xml
<repositories>
    <repository>
        <id>central-portal-snapshots</id>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <releases><enabled>false</enabled></releases>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>

<dependency>
    <groupId>io.github.teavmfans</groupId>
    <artifactId>teavmfans-ts-prosemirror_view</artifactId>
    <version>1.44.4-1-SNAPSHOT</version>
</dependency>
```

```java
Command hello = (state, dispatch, view) -> {
    if (dispatch != null) dispatch.call(state.tr().insertText("Hello"));
    return true;
};
var keys = JSRecord.<JSFunction>create().put("Mod-z", Command.js(undo())).put("Mod-h", Command.js(hello));
var state = EditorState.create(EditorStateConfig.create().schema(schema()).plugins(JSArray.of(history(), keymap(keys), keymap(baseKeymap()))));
var view = new EditorView(place, DirectEditorProps.create().state(state));
```

[`examples/prosemirror-editor`](examples/prosemirror-editor) is a whole editor like this, with a toolbar, keys, undo, lists and input rules: 120 lines of Java, 40 KB of JavaScript beside ProseMirror itself.

The binding only describes the library. Its JavaScript comes from npm as usual: TeaVM's output imports `prosemirror-view` by name, and a bundler or an import map finds it.

## What is in a folder

Only what is specific to its library: which version, the patch, the tests, a report of what became of every declaration (`report.jsonl`) and the list of Java signatures (`api.txt`). The generated Java itself is not kept here. `ts2jso generate <folder>` makes it, the same every time, and it ships in the sources jar.

`ts2jso check <folder>` says whether a binding is good: it generates twice, compiles with `javac` and TeaVM, and runs the tests in the library's real runtime. `src/test/java` in each folder doubles as example code.

Versions are `<npm version>-<revision>`, for example `5.20261007.1-1`.

## Licence

Apache-2.0. The documentation comments in the generated code come from the libraries' own declarations; `@cloudflare/workers-types` is © Cloudflare, licensed MIT or Apache-2.0; ProseMirror and orderedmap are © Marijn Haverbeke and others, Yjs and lib0 are © Kevin Jahns and others, all licensed MIT.
