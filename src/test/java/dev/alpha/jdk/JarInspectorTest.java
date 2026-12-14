package dev.alpha.jdk;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;

public final class JarInspectorTest {
    private JarInspectorTest() {
    }

    public static void main(String[] args) throws Exception {
        testClassVersionNames();
        Path dir = Files.createTempDirectory("jar-jdk-test-");
        try {
            testCompatibleAndIncompatible(dir);
            testPreviewRequiresFlag(dir);
            testCorruptClassAndNonJar(dir);
            testMultiReleaseFiltering(dir);
            testJsonEscaping();
            testCli(dir);
        } finally {
            deleteTree(dir);
        }
        System.out.println("JarInspectorTest: all checks passed");
    }

    static byte[] clazz(int major, int minor) {
        return new byte[] {
            (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE,
            (byte) (minor >>> 8), (byte) minor, (byte) (major >>> 8), (byte) major
        };
    }

    static Path writeJar(Path dir, String name, Map<String, byte[]> entries, Map<String, String> manifestAttrs) throws IOException {
        Path path = dir.resolve(name);
        Manifest manifest = null;
        if (manifestAttrs != null) {
            manifest = new Manifest();
            manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
            for (Map.Entry<String, String> item : manifestAttrs.entrySet()) {
                manifest.getMainAttributes().putValue(item.getKey(), item.getValue());
            }
        }
        try (JarOutputStream out = manifest == null
                ? new JarOutputStream(Files.newOutputStream(path))
                : new JarOutputStream(Files.newOutputStream(path), manifest)) {
            for (Map.Entry<String, byte[]> item : entries.entrySet()) {
                out.putNextEntry(new JarEntry(item.getKey()));
                out.write(item.getValue());
                out.closeEntry();
            }
        }
        return path;
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    static void deleteTree(Path dir) throws IOException {
        try (Stream<Path> stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException exc) {
                    throw new RuntimeException(exc);
                }
            });
        }
    }

    static void testClassVersionNames() {
        check("Java 1.1".equals(ClassVersion.javaName(45)), "major 45 maps to Java 1.1");
        check("Java 5".equals(ClassVersion.javaName(49)), "major 49 maps to Java 5");
        check("Java 8".equals(ClassVersion.javaName(52)), "major 52 maps to Java 8");
        check("Java 17".equals(ClassVersion.javaName(61)), "major 61 maps to Java 17");
        check(ClassVersion.major(17) == 61, "feature 17 maps to major 61");
    }

    static void testCompatibleAndIncompatible(Path dir) throws IOException {
        Map<String, byte[]> goodEntries = new LinkedHashMap<>();
        goodEntries.put("module-info.class", clazz(61, 0));
        goodEntries.put("com/example/App.class", clazz(61, 0));
        Path goodJar = writeJar(dir, "good.jar", goodEntries, Map.of("Automatic-Module-Name", "com.example.app"));
        JarInspector.JarInfo good = JarInspector.inspect(goodJar, 61, false);
        check(good.compatible, "JDK 17 class should pass target 17");
        check(good.baseMaxMajor == 61, "base max major should be 61");
        check(good.hasModuleInfo, "module-info should be detected");
        check("com.example.app".equals(good.automaticModule), "automatic module name should be parsed");
        Map<String, byte[]> badEntries = new LinkedHashMap<>();
        badEntries.put("com/example/New.class", clazz(65, 0));
        Path badJar = writeJar(dir, "bad.jar", badEntries, null);
        JarInspector.JarInfo bad = JarInspector.inspect(badJar, 61, false);
        check(!bad.compatible && bad.offending.size() == 1 && bad.baseMaxMajor == 65, "JDK 21 class must fail target 17");
        check(JarInspector.inspect(badJar, 65, false).compatible, "JDK 21 class should pass target 21");
    }

    static void testPreviewRequiresFlag(Path dir) throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("com/example/Preview.class", clazz(61, 0xFFFF));
        Path jar = writeJar(dir, "preview.jar", entries, null);
        JarInspector.JarInfo blocked = JarInspector.inspect(jar, 61, false);
        check(!blocked.compatible && blocked.offending.isEmpty() && blocked.previewClasses.size() == 1, "preview class must fail without flag");
        JarInspector.JarInfo allowed = JarInspector.inspect(jar, 61, true);
        check(allowed.compatible && allowed.previewClasses.size() == 1, "preview class should pass with allowPreview");
    }

    static void testCorruptClassAndNonJar(Path dir) throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("com/example/Broken.class", new byte[] {1, 2, 3});
        entries.put("com/example/App.class", clazz(61, 0));
        Path jar = writeJar(dir, "corrupt.jar", entries, null);
        JarInspector.JarInfo info = JarInspector.inspect(jar, 61, false);
        check(!info.compatible && info.offending.isEmpty() && info.corruptClasses.contains("com/example/Broken.class"), "truncated class header must be flagged");
        Path notJar = dir.resolve("notes.jar");
        Files.writeString(notJar, "not a zip");
        JarInspector.JarInfo broken = JarInspector.inspect(notJar, 61, false);
        check(!broken.compatible && !broken.error.isEmpty(), "non-zip archive must report an error");
    }

    static void testMultiReleaseFiltering(Path dir) throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("com/example/Base.class", clazz(52, 0));
        entries.put("META-INF/versions/21/com/example/New.class", clazz(65, 0));
        Path jar = writeJar(dir, "multi.jar", entries, Map.of("Multi-Release", "true"));
        JarInspector.JarInfo target17 = JarInspector.inspect(jar, 61, false);
        check(target17.compatible && target17.baseMaxMajor == 52 && target17.ignoredVersioned == 1 && target17.maxClassMajor == 52, "versioned 21 entry should be ignored on target 17");
        JarInspector.JarInfo target21 = JarInspector.inspect(jar, 65, false);
        check(target21.compatible && target21.ignoredVersioned == 0 && target21.maxClassMajor == 65, "versioned 21 entry should be used on target 21");
        Map<String, byte[]> badEntries = new LinkedHashMap<>();
        badEntries.put("META-INF/versions/17/com/example/Bad.class", clazz(65, 0));
        Path badJar = writeJar(dir, "multi-bad.jar", badEntries, Map.of("Multi-Release", "true"));
        JarInspector.JarInfo bad = JarInspector.inspect(badJar, 61, false);
        check(!bad.compatible && bad.offending.size() == 1, "active versioned class exceeding target must fail");
    }

    static void testJsonEscaping() {
        String raw = "a\"b\\c\n";
        check("a\\\"b\\\\c\\n".equals(ScanReport.json(raw)), "JSON escape must handle quotes, backslash, newline");
    }

    static void testCli(Path dir) throws IOException {
        Path goodDir = Files.createDirectory(dir.resolve("goodlibs"));
        Path mixedDir = Files.createDirectory(dir.resolve("mixedlibs"));
        Path previewDir = Files.createDirectory(dir.resolve("previewlibs"));
        Map<String, byte[]> good = new LinkedHashMap<>();
        good.put("com/example/App.class", clazz(61, 0));
        writeJar(goodDir, "ok.jar", good, null);
        Map<String, byte[]> bad = new LinkedHashMap<>();
        bad.put("com/example/New.class", clazz(65, 0));
        writeJar(mixedDir, "bad.jar", bad, null);
        Map<String, byte[]> preview = new LinkedHashMap<>();
        preview.put("com/example/Preview.class", clazz(61, 0xFFFF));
        writeJar(previewDir, "preview.jar", preview, null);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int code = JdkCompatScan.run(new String[] {"--target", "17", goodDir.toString(), "--json"}, new PrintStream(out, true), new PrintStream(err, true));
        check(code == 0, "compatible directory should exit 0");
        check(out.toString().contains("\"allCompatible\": true"), "JSON report should mark compatible directory");

        out.reset();
        err.reset();
        code = JdkCompatScan.run(new String[] {"--target=17", mixedDir.toString()}, new PrintStream(out, true), new PrintStream(err, true));
        check(code == 1, "incompatible jar should exit 1");

        out.reset();
        err.reset();
        code = JdkCompatScan.run(new String[] {"--target", "17", previewDir.toString()}, new PrintStream(out, true), new PrintStream(err, true));
        check(code == 1, "preview jar should fail without flag");

        out.reset();
        err.reset();
        code = JdkCompatScan.run(new String[] {"--target", "17", "--allow-preview", previewDir.toString()}, new PrintStream(out, true), new PrintStream(err, true));
        check(code == 0, "preview jar should pass with allow-preview");
        check(out.toString().contains("preview bytecode allowed"), "allow-preview note should be printed");

        out.reset();
        err.reset();
        code = JdkCompatScan.run(new String[] {"--target", "banana", goodDir.toString()}, new PrintStream(out, true), new PrintStream(err, true));
        check(code == 2, "invalid target should exit 2");

        out.reset();
        err.reset();
        code = JdkCompatScan.run(new String[] {"--target", "17", dir.resolve("missing.jar").toString()}, new PrintStream(out, true), new PrintStream(err, true));
        check(code == 2, "missing input should exit 2");
    }
}
