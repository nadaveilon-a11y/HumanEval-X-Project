package testquality;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Runs PIT, which changes the solution in small ways and checks whether the tests notice. */
public class MutationAnalyzer {

    /** The kinds of change PIT may make, such as < to <=, == to !=, + to -, and true to false. */
    private static final String MUTATORS = "CONDITIONALS_BOUNDARY,NEGATE_CONDITIONALS,MATH,INCREMENTS,"
            + "INVERT_NEGS,VOID_METHOD_CALLS,EMPTY_RETURNS,FALSE_RETURNS,TRUE_RETURNS,NULL_RETURNS,"
            + "PRIMITIVE_RETURNS";
    private static final int TIMEOUT_MINUTES = 5;

    /** One change made by PIT. Its status is KILLED, SURVIVED, NO_COVERAGE or TIMED_OUT. */
    public record Mutant(boolean detected, String status, int line, String description) {
    }

    public static List<Mutant> findMutants(Path folder) throws Exception {
        String classPath = folder + File.pathSeparator + System.getProperty("java.class.path");
        Process pit = new ProcessBuilder(JavaRunner.JAVA, "-cp", classPath,
                "org.pitest.mutationtest.commandline.MutationCoverageReport",
                "--targetClasses", "Solution",
                "--targetTests", "testquality.PitTest",
                "--sourceDirs", folder.toString(),
                "--reportDir", folder.toString(),
                "--mutators", MUTATORS,
                "--outputFormats", "XML",
                "--timestampedReports=false")
                .redirectErrorStream(true)
                .redirectOutput(folder.resolve("pit.log").toFile())
                .start();
        if (!pit.waitFor(TIMEOUT_MINUTES, TimeUnit.MINUTES)) {
            pit.destroyForcibly();
            throw new IllegalStateException("PIT took too long, see pit.log in " + folder);
        }
        if (pit.exitValue() != 0) {
            throw new IllegalStateException("PIT failed, see pit.log in " + folder);
        }
        List<Mutant> mutants = readReport(folder.resolve("mutations.xml").toFile());
        // If PIT cannot load the tests, it still exits with code 0 but detects nothing.
        if (mutants.stream().noneMatch(Mutant::detected)) {
            throw new IllegalStateException("PIT detected no mutants, see pit.log in " + folder
                    + ". This can happen if the project path contains non-English letters.");
        }
        return mutants;
    }

    /** PIT's report has one "mutation" element for each mutant. */
    private static List<Mutant> readReport(File report) throws Exception {
        NodeList nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(report).getElementsByTagName("mutation");
        List<Mutant> mutants = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element node = (Element) nodes.item(i);
            mutants.add(new Mutant(
                    node.getAttribute("detected").equals("true"),
                    node.getAttribute("status"),
                    Integer.parseInt(text(node, "lineNumber")),
                    text(node, "description")));
        }
        return mutants;
    }

    private static String text(Element node, String tag) {
        return node.getElementsByTagName(tag).item(0).getTextContent();
    }
}
