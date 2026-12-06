# CI build metadata

The Android CI patch uses a safe Turkish string without an unescaped apostrophe in `default_requested`, retains the app's TR/AZ/RU locales, uses stable Compose BOM 2026.06.01 and removes the direct invalid `weight` import from the build copy.
