# packages/

Shared libraries used by several apps. Nothing here runs on its own.

Examples to come:

- `api-client/` — TypeScript types and client generated from the API's OpenAPI contract (M1), used by `web` and later `extension`
- `anchors/` — the anchor format and re-anchoring logic (feats)

Rule: a package must not depend on any app.
