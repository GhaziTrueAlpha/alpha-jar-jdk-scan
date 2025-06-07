# JAR JDK Compatibility Scanner

> Platform teams need to know whether a folder of shipped JARs will actually load on their oldest supported JDK before a release. This zero-dependency scanner reads class-file headers, manifest module metadata, preview flags, and multi-release layouts to report the exact Java feature version each archive requires.

**Stack:** Java

**Status:** v0.16.0 development checkpoint (2025-06-07)

## Recent checkpoints
- v0.11.0 (2023-08-28): Render text and JSON scan reports with per-archive summaries
- v0.12.0 (2023-09-02): record Wire recursive JAR discovery, target options, JSON mode, and exit codes implementation notes in DEVLOG
- v0.13.0 (2024-01-19): Wire recursive JAR discovery, target options, JSON mode, and exit codes
- v0.14.0 (2025-05-21): Filter multi-release versioned classes by target runtime feature
- v0.15.0 (2025-05-26): summarize Detect preview bytecode and truncated class headers with allow-preview mode implementation notes...
- v0.16.0 (2025-06-07): polish Detect preview bytecode and truncated class headers with allow-preview mode implementation notes in...

## Next milestone
- v0.17.0: Detect preview bytecode and truncated class headers with allow-preview mode
