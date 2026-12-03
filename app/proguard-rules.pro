# Keep rules for release builds.
#
# Nothing Launcher has no reflection-based loading of its own. Community themes are
# data only, so no classes are ever instantiated from an imported archive.
# Add project-specific rules below as needed.

# Keep Compose runtime metadata used by tooling and previews.
-dontwarn org.jetbrains.annotations.**

# R8's package-scope optimisation made kotlin.sequences classes package-private while
# merged classes elsewhere still extended them, crashing release builds at startup.
# Keeping the package keeps their modifiers intact.
-keep,allowobfuscation class kotlin.sequences.** { *; }
