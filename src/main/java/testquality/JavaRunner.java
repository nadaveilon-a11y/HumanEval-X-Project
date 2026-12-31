package testquality;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.tools.ToolProvider;

/** Compiles a solution with its tests, and runs them. */
public class JavaRunner {

    /** The Java that runs our tool. A computer can have several versions installed. */
    public static final String JAVA = Path.of(System.getProperty("java.home"), "bin", "java").toString();
    private static final int TIMEOUT_SECONDS = 10;

    /** Saves both source files in a folder and compiles them there. */
    public static void compile(String solution, String tests, Path folder) throws IOException {
        Files.createDirectories(folder);
        Path solutionFile = folder.resolve("Solution.java");
        Path testFile = folder.resolve("Main.java");
        Files.writeString(solutionFile, solution);
        // The dataset's tests use List and Arrays without importing them.
        Files.writeString(testFile, "import java.util.*;\n" + tests);

        // -g keeps the line numbers, which the coverage and mutation tools need.
        int exitCode = ToolProvider.getSystemJavaCompiler()
                .run(null, null, null, "-g", solutionFile.toString(), testFile.toString());
        if (exitCode != 0) {
            throw new IllegalStateException("Compilation failed in " + folder);
        }
    }

    /**
     * Runs the tests in a separate Java process, so a crash or an endless loop cannot stop our tool.
     * Whatever they print is saved in output.txt.
     *
     * @return true if all tests passed
     */
    public static boolean testsPass(Path folder, String... javaOptions) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(JAVA);
        command.addAll(List.of(javaOptions));
        command.addAll(List.of("-cp", folder.toString(), "Main"));

        Process process = new ProcessBuilder(command)
                .redirectOutput(folder.resolve("output.txt").toFile())
                .redirectError(folder.resolve("errors.txt").toFile())
                .start();
        if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            return false;
        }
        // A wrong answer throws an AssertionError, which makes the exit code different from 0.
        return process.exitValue() == 0;
    }
}
