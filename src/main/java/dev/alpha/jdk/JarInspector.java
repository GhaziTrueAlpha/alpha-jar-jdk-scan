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

    public static JarInfo inspect(Path path) {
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
            }
        } catch (IOException | SecurityException exc) {
            info.compatible = false;
            info.error = exc.getClass().getSimpleName() + ": " + exc.getMessage();
        }
        return info;
    }

}
