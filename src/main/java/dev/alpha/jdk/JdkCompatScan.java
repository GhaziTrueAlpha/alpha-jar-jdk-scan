package dev.alpha.jdk;

import java.io.PrintStream;

public final class JdkCompatScan {
    private static final String USAGE = "Usage: java dev.alpha.jdk.JdkCompatScan <jar-or-dir>...";
    private JdkCompatScan() {
    }
    public static void main(String[] args) {
        run(args, System.out, System.err);
    }
    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 0 || args[0].equals("-h") || args[0].equals("--help")) {
            out.println(USAGE);
            return args.length == 0 ? 2 : 0;
        }
        out.println("jar-jdk-scan: " + args.length + " input(s) queued");
        return 0;
    }
}
