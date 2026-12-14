package dev.alpha.jdk;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

public final class JdkCompatScan {
    private static final String USAGE = String.join("\n",
            "Usage: java -cp out dev.alpha.jdk.JdkCompatScan [options] <jar-or-dir>...",
            "Options:",
            "  --target <release>   Target Java feature release (default: current runtime)",
            "  --allow-preview      Accept preview class files that need --enable-preview",
            "  --json               Emit a JSON report",
            "  -h, --help           Show this help");

    private JdkCompatScan() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out, System.err);
        if (code != 0) {
            System.exit(code);
        }
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        int targetFeature = Runtime.version().feature();
        boolean allowPreview = false;
        boolean json = false;
        List<String> inputs = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("-h") || arg.equals("--help")) {
                out.println(USAGE);
                return 0;
            } else if (arg.equals("--json")) {
                json = true;
            } else if (arg.equals("--allow-preview")) {
                allowPreview = true;
            } else if (arg.equals("--target")) {
                if (i + 1 >= args.length) {
                    err.println("error: --target requires a Java feature release");
                    return 2;
                }
                try {
                    targetFeature = Integer.parseInt(args[++i]);
                    ClassVersion.major(targetFeature);
                } catch (RuntimeException exc) {
                    err.println("error: invalid target release: " + args[i]);
                    return 2;
                }
            } else if (arg.startsWith("--target=")) {
                String value = arg.substring("--target=".length());
                try {
                    targetFeature = Integer.parseInt(value);
                    ClassVersion.major(targetFeature);
                } catch (RuntimeException exc) {
                    err.println("error: invalid target release: " + value);
                    return 2;
                }
            } else if (arg.startsWith("-")) {
                err.println("error: unknown option: " + arg);
                return 2;
            } else {
                inputs.add(arg);
            }
        }
        if (inputs.isEmpty()) {
            err.println("error: provide at least one JAR file or directory");
            err.println(USAGE);
            return 2;
        }
        List<Path> jars;
        try {
            jars = collectJars(inputs);
        } catch (IOException exc) {
            err.println("error: " + exc.getMessage());
            return 2;
        }
        if (jars.isEmpty()) {
            err.println("error: no JAR files found");
            return 2;
        }
        int targetMajor = ClassVersion.major(targetFeature);
        List<JarInspector.JarInfo> results = new ArrayList<>();
        for (Path jar : jars) {
            results.add(JarInspector.inspect(jar, targetMajor, allowPreview));
        }
        ScanReport report = new ScanReport(targetFeature, allowPreview, results);
        out.println(json ? report.renderJson() : report.renderText(targetMajor));
        return report.allCompatible() ? 0 : 1;
    }

    private static List<Path> collectJars(List<String> inputs) throws IOException {
        Set<Path> paths = new LinkedHashSet<>();
        for (String input : inputs) {
            Path path = Paths.get(input).toAbsolutePath().normalize();
            if (!Files.exists(path)) {
                throw new IOException("path not found: " + input);
            }
            if (Files.isDirectory(path)) {
                try (Stream<Path> stream = Files.walk(path)) {
                    stream.filter(Files::isRegularFile)
                            .filter(item -> item.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                            .sorted()
                            .forEach(paths::add);
                }
            } else {
                paths.add(path);
            }
        }
        return new ArrayList<>(paths);
    }
}
