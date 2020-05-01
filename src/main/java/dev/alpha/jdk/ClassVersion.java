package dev.alpha.jdk;

public final class ClassVersion {
    private ClassVersion() {
    }

    public static int feature(int major) {
        return major - 44;
    }

    public static int major(int feature) {
        if (feature < 1) {
            throw new IllegalArgumentException("Java feature release must be positive: " + feature);
        }
        return feature + 44;
    }

    public static String javaName(int major) {
        int value = feature(major);
        if (value < 1) {
            return "pre-Java (major " + major + ")";
        }
        if (value <= 4) {
            return "Java 1." + value;
        }
        return "Java " + value;
    }

    public static String describe(int major, int minor) {
        String suffix = minor == 0xFFFF ? ", preview" : "";
        return javaName(major) + " (major " + major + suffix + ")";
    }
}
