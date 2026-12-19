/** What changed in the page: the browser's MutationRecord, or ProseMirror's own note that the selection moved. */
interface ViewMutationRecord {
  readonly type: "childList" | "attributes" | "characterData" | "selection";
  readonly target: DOMNode;
  readonly attributeName?: string | null;
  readonly oldValue?: string | null;
}
