package dev.alpha.jdk;

import java.util.List;

public final class ScanReport {
    public final int targetFeature;
    public final boolean allowPreview;
    public final List<JarInspector.JarInfo> jars;

    public ScanReport(int targetFeature, boolean allowPreview, List<JarInspector.JarInfo> jars) {
        this.targetFeature = targetFeature;
        this.allowPreview = allowPreview;
        this.jars = jars;
    }

    public int errorCount() {
        int count = 0;
        for (JarInspector.JarInfo jar : jars) {
            if (!jar.error.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public int compatibleCount() {
        int count = 0;
        for (JarInspector.JarInfo jar : jars) {
            if (jar.compatible) {
                count++;
            }
        }
        return count;
    }

    public boolean allCompatible() {
        for (JarInspector.JarInfo jar : jars) {
            if (!jar.compatible) {
                return false;
            }
        }
        return true;
    }

    public String renderText(int targetMajor) {
        StringBuilder out = new StringBuilder();
        out.append("Target: ").append(ClassVersion.javaName(targetMajor)).append(" (major ").append(targetMajor).append(")");
        if (allowPreview) {
            out.append(" [preview bytecode allowed]");
        }
        out.append('\n');
        for (JarInspector.JarInfo jar : jars) {
            out.append(jar.path).append(": ").append(jar.compatible ? "OK" : jar.error.isEmpty() ? "INCOMPATIBLE" : "ERROR").append('\n');
            if (!jar.error.isEmpty()) {
                out.append("  ").append(jar.error).append('\n');
                continue;
            }
            out.append("  base max: ").append(jar.baseMaxMajor == 0 ? "no base classes" : ClassVersion.describe(jar.baseMaxMajor, 0));
            if (jar.multiRelease) {
                out.append("; multi-release ignored=").append(jar.ignoredVersioned);
            }
            if (jar.hasModuleInfo) {
                out.append("; module-info=true");
            }
            if (!jar.automaticModule.isEmpty()) {
                out.append("; automatic-module=").append(jar.automaticModule);
            }
            out.append('\n');
            for (JarInspector.ClassRef ref : jar.offending) {
                out.append("  too new: ").append(ref.entry).append(" -> ").append(ClassVersion.describe(ref.major, ref.minor)).append('\n');
            }
            for (String name : jar.corruptClasses) {
                out.append("  corrupt class: ").append(name).append('\n');
            }
            if (!jar.previewClasses.isEmpty()) {
                out.append("  preview classes: ").append(jar.previewClasses.size()).
                        append(allowPreview ? " (allowed)" : " (need --allow-preview)").append('\n');
            }
        }
        out.append("Summary: ").append(compatibleCount()).append(" compatible, ")
                .append(jars.size() - compatibleCount() - errorCount()).append(" incompatible, ")
                .append(errorCount()).append(" error(s) across ").append(jars.size()).append(" JAR(s)");
        return out.toString();
    }

    public String renderJson() {
        StringBuilder out = new StringBuilder();
        out.append("{\n  \"targetFeature\": ").append(targetFeature).append(",\n  \"allowPreview\": ").append(allowPreview).append(",\n  \"allCompatible\": ").append(allCompatible()).append(",\n  \"summary\": {\"compatible\": ").append(compatibleCount()).append(", \"incompatible\": ").append(jars.size() - compatibleCount() - errorCount()).append(", \"errors\": ").append(errorCount()).append("},\n  \"jars\": [\n");
        for (int i = 0; i < jars.size(); i++) {
            JarInspector.JarInfo jar = jars.get(i);
            out.append("    {\"path\": \"").append(json(jar.path.toString())).append("\", \"compatible\": ").append(jar.compatible)
                    .append(", \"error\": \"").append(json(jar.error)).append("\", \"multiRelease\": ").append(jar.multiRelease)
                    .append(", \"ignoredVersioned\": ").append(jar.ignoredVersioned).append(", \"baseMaxMajor\": ").append(jar.baseMaxMajor)
                    .append(", \"maxClassMajor\": ").append(jar.maxClassMajor).append(", \"hasModuleInfo\": ").append(jar.hasModuleInfo)
                    .append(", \"automaticModule\": \"").append(json(jar.automaticModule)).append("\", \"offending\": [");
            for (int j = 0; j < jar.offending.size(); j++) {
                JarInspector.ClassRef ref = jar.offending.get(j);
                if (j > 0) {
                    out.append(", ");
                }
                out.append("{\"entry\": \"").append(json(ref.entry)).append("\", \"major\": ").append(ref.major).append(", \"minor\": ").append(ref.minor).append("}");
            }
            out.append("], \"previewClasses\": [");
            for (int j = 0; j < jar.previewClasses.size(); j++) {
                if (j > 0) {
                    out.append(", ");
                }
                out.append('"').append(json(jar.previewClasses.get(j))).append('"');
            }
            out.append("], \"corruptClasses\": [");
            for (int j = 0; j < jar.corruptClasses.size(); j++) {
                if (j > 0) {
                    out.append(", ");
                }
                out.append('"').append(json(jar.corruptClasses.get(j))).append('"');
            }
            out.append("]}").append(i + 1 < jars.size() ? "," : "").append('\n');
        }
        out.append("  ]\n}");
        return out.toString();
    }

    public static String json(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"' || c == '\\') {
                out.append('\\').append(c);
            } else if (c == '\n') {
                out.append("\\n");
            } else if (c == '\r') {
                out.append("\\r");
            } else if (c == '\t') {
                out.append("\\t");
            } else if (c < 0x20) {
                out.append(String.format("\\u%04x", (int) c));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
