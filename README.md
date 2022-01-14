# JAR JDK Compatibility Scanner

> Platform teams need to know whether a folder of shipped JARs will actually load on their oldest supported JDK before a release. This zero-dependency scanner reads class-file headers, manifest module metadata, preview flags, and multi-release layouts to report the exact Java feature version each archive requires.

**Stack:** Java

**Status:** v0.8.0 development checkpoint (2022-01-14)

## Recent checkpoints
- v0.3.0 (2020-05-07): clarify Inspect JAR manifests for multi-release, automatic module, and module-info metadata implementation...
- v0.4.0 (2020-07-09): Inspect JAR manifests for multi-release, automatic module, and module-info metadata
- v0.5.0 (2020-07-14): prepare Read class-file headers to compute base and highest bundled versions implementation notes in DEVLOG
- v0.6.0 (2020-07-25): capture Read class-file headers to compute base and highest bundled versions implementation notes in DEVLOG
- v0.7.0 (2022-01-04): Read class-file headers to compute base and highest bundled versions
- v0.8.0 (2022-01-14): summarize Detect class entries whose major version exceeds the target release implementation notes in DEVLOG

## Next milestone
- v0.9.0: Detect class entries whose major version exceeds the target release
