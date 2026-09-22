# JAR JDK Compatibility Scanner

> Platform teams need to know whether a folder of shipped JARs will actually load on their oldest supported JDK before a release. This zero-dependency scanner reads class-file headers, manifest module metadata, preview flags, and multi-release layouts to report the exact Java feature version each archive requires.

**Stack:** Java

**Status:** v0.18.0 development checkpoint (2026-09-22)

## Recent checkpoints
- v0.13.0 (2024-01-19): Wire recursive JAR discovery, target options, JSON mode, and exit codes
- v0.14.0 (2025-05-21): Filter multi-release versioned classes by target runtime feature
- v0.15.0 (2025-05-26): summarize Detect preview bytecode and truncated class headers with allow-preview mode implementation notes...
- v0.16.0 (2025-06-07): polish Detect preview bytecode and truncated class headers with allow-preview mode implementation notes in...
- v0.17.0 (2026-09-16): Detect preview bytecode and truncated class headers with allow-preview mode
- v0.18.0 (2026-09-22): expand Add self-contained JAR fixture tests for compatibility, preview, and corrupt entries implementation...

## Next milestone
- v0.19.0: Add self-contained JAR fixture tests for compatibility, preview, and corrupt entries
