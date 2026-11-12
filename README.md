# JAR JDK Compatibility Scanner

> Platform teams need to know whether a folder of shipped JARs will actually load on their oldest supported JDK before a release. This zero-dependency scanner reads class-file headers, manifest module metadata, preview flags, and multi-release layouts to report the exact Java feature version each archive requires.

**Stack:** Java

**Status:** v0.21.0 development checkpoint (2026-11-12)

## Recent checkpoints
- v0.16.0 (2025-06-07): polish Detect preview bytecode and truncated class headers with allow-preview mode implementation notes in...
- v0.17.0 (2026-09-16): Detect preview bytecode and truncated class headers with allow-preview mode
- v0.18.0 (2026-09-22): expand Add self-contained JAR fixture tests for compatibility, preview, and corrupt entries implementation...
- v0.19.0 (2026-10-06): Add self-contained JAR fixture tests for compatibility, preview, and corrupt entries
- v0.20.0 (2026-11-09): Harden JSON string escaping and add multi-release regression tests
- v0.21.0 (2026-11-12): capture Finalize allow-preview CLI wiring and end-to-end scanner exit-code tests implementation notes in...

## Next milestone
- v1.0.0: Finalize allow-preview CLI wiring and end-to-end scanner exit-code tests
