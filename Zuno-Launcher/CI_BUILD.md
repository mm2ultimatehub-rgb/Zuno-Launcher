# CI build metadata

Android CI now rewrites the source archive's alpha Compose BOM 2026.07.00 to the stable 2026.06.01 BOM and removes the invalid direct `Modifier.weight` import in the build copy. No Gradle cache mutation is used.
