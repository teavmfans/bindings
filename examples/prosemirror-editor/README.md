# An editor in Java

A small ProseMirror editor with a toolbar, keys, undo, lists and input rules. All of it is Java in `src/main/java/editor`, compiled by TeaVM.

```sh
npm install                      # ProseMirror itself
mvn package                      # writes target/web/editor.js
jwebserver -p 8000               # comes with the JDK; then open http://localhost:8000
```

The page finds ProseMirror's modules through an import map, so no bundler is needed. `undo()`, `toggleMark(...)` and the rest are ProseMirror's own commands; `Command.js(...)` puts a command, or a lambda, into the key map.
