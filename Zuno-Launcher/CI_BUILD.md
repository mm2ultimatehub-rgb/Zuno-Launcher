# CI build metadata

The workflow removes only the malformed Compose UI dependency `values-tr` resource from the Gradle transformed cache. Zuno's own Turkish, Azerbaijani and Russian application strings are preserved. The invalid direct Compose `weight` import is removed from the build copy.
