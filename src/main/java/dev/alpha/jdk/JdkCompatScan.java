package dev.alpha.jdk;

import java.io.PrintStream;

public final class JdkCompatScan {
    private static final String USAGE = String.join("\n",
            "Usage: java -cp out dev.alpha.jdk.JdkCompatScan [--target <release>] <jar-or-dir>...",
            "  --target <release>   Target Java feature release");
    private JdkCompatScan() {
    }
    public static void main(String[] args) {
        run(args, System.out, System.err);
    }
    public static int run(String[] args, PrintStream out, PrintStream err) {
        int targetFeature = Runtime.version().feature();
        int inputs = 0;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("-h") || arg.equals("--help")) {
                out.println(USAGE);
                return 0;
            }
            if (arg.equals("--target")) {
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
            } else {
                inputs++;
            }
        }
        if (inputs == 0) {
            err.println("error: provide at least one JAR file or directory");
            return 2;
        }
        out.println("Target: " + ClassVersion.javaName(ClassVersion.major(targetFeature)) + "; " + inputs + " input(s) queued");
        return 0;
    }
}
