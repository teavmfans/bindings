# TeaVM bindings for JavaScript libraries

Java bindings for [TeaVM](https://teavm.org), generated from each library's own TypeScript declarations by [ts2jso](https://github.com/teavmfans/ts2jso). One folder is one npm package and one Maven artifact.

- [`cloudflare-workers-types`](cloudflare-workers-types): Cloudflare Workers, from `@cloudflare/workers-types`. Requests and responses, Durable Objects, SQL and key-value storage, WebSockets, WebCrypto, streams, KV, R2, D1, queues and AI.

A folder holds only what is specific to its library: which version, the patch, the tests, a report of what became of every declaration (`report.jsonl`) and the list of Java signatures (`api.txt`). The generated Java itself is not kept here. `ts2jso generate <folder>` makes it, the same every time, and it ships in the sources jar.

`ts2jso check <folder>` says whether a binding is good: it generates twice, compiles with `javac` and TeaVM, and runs the tests in the library's real runtime.

Versions are `<npm version>-<revision>`, for example `5.20261007.1-1`.

## Licence

Apache-2.0. The documentation comments in the generated code come from the libraries' own declarations; `@cloudflare/workers-types` is © Cloudflare, licensed MIT or Apache-2.0.
