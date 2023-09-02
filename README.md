# JAR JDK Compatibility Scanner

> Platform teams need to know whether a folder of shipped JARs will actually load on their oldest supported JDK before a release. This zero-dependency scanner reads class-file headers, manifest module metadata, preview flags, and multi-release layouts to report the exact Java feature version each archive requires.

**Stack:** Java

**Status:** v0.12.0 development checkpoint (2023-09-02)

## Recent checkpoints
- v0.7.0 (2022-01-04): Read class-file headers to compute base and highest bundled versions
- v0.8.0 (2022-01-14): summarize Detect class entries whose major version exceeds the target release implementation notes in DEVLOG
- v0.9.0 (2022-10-08): Detect class entries whose major version exceeds the target release
- v0.10.0 (2022-10-18): polish Render text and JSON scan reports with per-archive summaries implementation notes in DEVLOG
- v0.11.0 (2023-08-28): Render text and JSON scan reports with per-archive summaries
- v0.12.0 (2023-09-02): record Wire recursive JAR discovery, target options, JSON mode, and exit codes implementation notes in DEVLOG

## Next milestone
- v0.13.0: Wire recursive JAR discovery, target options, JSON mode, and exit codes
