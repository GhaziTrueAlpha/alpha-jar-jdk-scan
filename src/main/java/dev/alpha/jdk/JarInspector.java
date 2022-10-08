package dev.alpha.jdk;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

public final class JarInspector {
    private JarInspector() {
    }

    public static final class ClassRef {
        public final String entry;
        public final int major;
        public final int minor;

        public ClassRef(String entry, int major, int minor) {
            this.entry = entry;
            this.major = major;
            this.minor = minor;
        }

        public boolean isPreview() {
            return minor == 0xFFFF;
        }
    }

    public static final class JarInfo {
        public final Path path;
        public boolean compatible = true;
        public String error = "";
        public boolean multiRelease;
        public String automaticModule = "";
        public boolean hasModuleInfo;
        public int baseMaxMajor;
        public int maxClassMajor;
        public int ignoredVersioned;
        public final List<ClassRef> offending = new ArrayList<>();
        public final List<String> previewClasses = new ArrayList<>();
        public final List<String> corruptClasses = new ArrayList<>();

        public JarInfo(Path path) {
            this.path = path;
        }
    }

    private static ClassRef readClassRef(JarFile jar, JarEntry entry, String name) throws IOException {
        byte[] header = new byte[8];
        int read = 0;
        try (InputStream stream = jar.getInputStream(entry)) {
            while (read < header.length) {
                int count = stream.read(header, read, header.length - read);
                if (count < 0) {
                    break;
                }
                read += count;
            }
        }
        if (read < 8 || (header[0] & 0xFF) != 0xCA || (header[1] & 0xFF) != 0xFE
                || (header[2] & 0xFF) != 0xBA || (header[3] & 0xFF) != 0xBE) {
            return null;
        }
        int minor = ((header[4] & 0xFF) << 8) | (header[5] & 0xFF);
        int major = ((header[6] & 0xFF) << 8) | (header[7] & 0xFF);
        if (major < 45) {
            return null;
        }
        return new ClassRef(name, major, minor);
    }

    public static JarInfo inspect(Path path, int targetMajor) {
        JarInfo info = new JarInfo(path);
        try (JarFile jar = new JarFile(path.toFile())) {
            Manifest manifest = jar.getManifest();
            if (manifest != null) {
                Attributes attributes = manifest.getMainAttributes();
                info.multiRelease = "true".equalsIgnoreCase(attributes.getValue("Multi-Release"));
                String automatic = attributes.getValue("Automatic-Module-Name");
                if (automatic != null) {
                    info.automaticModule = automatic.trim();
                }
            }
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory() || !name.endsWith(".class")) {
                    continue;
                }
                if (name.equals("module-info.class") || name.endsWith("/module-info.class")) {
                    info.hasModuleInfo = true;
                }
                ClassRef ref = readClassRef(jar, entry, name);
                if (ref == null) {
                    continue;
                }
                info.baseMaxMajor = Math.max(info.baseMaxMajor, ref.major);
                info.maxClassMajor = Math.max(info.maxClassMajor, ref.major);
                if (ref.major > targetMajor) {
                    info.offending.add(ref);
                }
            }
            info.compatible = info.offending.isEmpty();
        } catch (IOException | SecurityException exc) {
            info.compatible = false;
            info.error = exc.getClass().getSimpleName() + ": " + exc.getMessage();
        }
        return info;
    }

}
