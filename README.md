# JAR JDK Compatibility Scanner

Platform teams need to know whether a folder of shipped JARs will actually load on their oldest supported JDK before a release. This zero-dependency scanner reads class-file headers, manifest module metadata, preview flags, and multi-release layouts to report the exact Java feature version each archive requires.

**Stack:** Java  
**Edition:** Public  
**Maintainer:** Alpha Insiders

## Features
- Reads class-file major and minor versions without loading or executing application classes
- Understands Multi-Release JAR selection, Automatic-Module-Name, and module-info descriptors
- Flags preview bytecode and corrupt entries with text or JSON reports and CI exit codes

## Quick start
```bash
javac -d out $(find src/main/java -name '*.java') && java -cp out dev.alpha.jdk.JdkCompatScan --target 17 --json libs/
```

## Project layout
- `CHANGELOG.md`
- `LICENSE`
- `README.md`
- `VERSION`
- `docs/DEVLOG.md`
- `src/main/java/dev/alpha/jdk/ClassVersion.java`
- `src/main/java/dev/alpha/jdk/JarInspector.java`
- `src/main/java/dev/alpha/jdk/JdkCompatScan.java`
- `src/main/java/dev/alpha/jdk/ScanReport.java`
- `src/test/java/dev/alpha/jdk/JarInspectorTest.java`

## Versioning
This repository follows a versioned commit timeline: each commit in the history records a concrete milestone, starting from 0.1.0 up to v1.0.0. See `CHANGELOG.md` for the full release timeline.

## License
MIT © 2026 Alpha Insiders
