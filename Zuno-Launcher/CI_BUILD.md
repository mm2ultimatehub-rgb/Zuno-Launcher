# CI build metadata

Android project is restored from `.source/` before every build.

Stable Compose BOM: 2026.06.01.

The workflow patches only the malformed `default_requested` string in the cached Compose UI Turkish dependency resource; the app's own Turkish, Azerbaijani and Russian translations are unchanged. The invalid direct import of the Compose `weight` extension has also been removed.
