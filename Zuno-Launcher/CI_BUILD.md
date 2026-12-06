# CI build metadata

Current Android compile validation: Compose UI localized dependency resource is patched only in the Gradle transformed cache; app-owned TR/AZ/RU resources remain intact. Compose layout `weight` extension import is removed so RowScope and ColumnScope resolve correctly.
