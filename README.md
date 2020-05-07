# JAR JDK Compatibility Scanner

> Platform teams need to know whether a folder of shipped JARs will actually load on their oldest supported JDK before a release. This zero-dependency scanner reads class-file headers, manifest module metadata, preview flags, and multi-release layouts to report the exact Java feature version each archive requires.

**Stack:** Java

**Status:** v0.3.0 development checkpoint (2020-05-07)

## Recent checkpoints
- v0.1.0 (2019-12-06): Bootstrap JAR scanner CLI entry point and usage stub
- v0.2.0 (2020-05-01): Add class-file major version mapping and target release parsing
- v0.3.0 (2020-05-07): clarify Inspect JAR manifests for multi-release, automatic module, and module-info metadata implementation...

## Next milestone
- v0.4.0: Inspect JAR manifests for multi-release, automatic module, and module-info metadata
