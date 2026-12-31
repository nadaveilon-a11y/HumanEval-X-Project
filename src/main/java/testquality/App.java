package testquality;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import testquality.CoverageAnalyzer.Coverage;
import testquality.MutationAnalyzer.Mutant;

/** Measures the quality of the dataset's tests, and compares them with our improved tests. */
public class App {

    private static final Path DATASET = Path.of("data", "humaneval-x-java.jsonl");
    private static final Path RESULTS = Path.of("results");

    // The lines of each result file. The first line holds the column names.
    private static final List<String> summary = new ArrayList<>(List.of(
            "problem,tests,test_cases,lines_covered,lines_total,branches_covered,branches_total,branch_percent,"
                    + "mutants_detected,mutants_total,mutation_percent,"
                    + "categories_tested,categories_total,category_percent"));
    private static final List<String> survivors = new ArrayList<>(List.of("problem,tests,line,status,change"));
    private static final List<String> categories = new ArrayList<>(List.of("problem,tests,category,test_cases"));
    private static final List<String> bugs = new ArrayList<>(List.of("problem,solution,tests,passed"));

    public static void main(String[] args) throws Exception {
        // One easy, one medium and one harder problem.
        for (String taskId : List.of("Java/148", "Java/126", "Java/127")) {
            System.out.println("Evaluating " + taskId + "...");
            evaluate(Problem.load(DATASET, taskId));
        }

        Files.createDirectories(RESULTS);
        Files.write(RESULTS.resolve("summary.csv"), summary);
        Files.write(RESULTS.resolve("surviving_mutants.csv"), survivors);
        Files.write(RESULTS.resolve("input_categories.csv"), categories);
        Files.write(RESULTS.resolve("bugs.csv"), bugs);
        ChartMaker.drawAll(RESULTS);
        System.out.println("Done. The tables and charts are in the results folder.");
    }

    private static void evaluate(Problem problem) throws Exception {
        String folderName = problem.task_id().replace('/', '_');
        Path ourFiles = Path.of("experiments", folderName);
        Path workFolder = Path.of("target", "work", folderName);
        String improvedTests = Files.readString(ourFiles.resolve("ImprovedTests.java"));

        measure(problem, "dataset", problem.test(), workFolder.resolve("dataset"));
        measure(problem, "improved", improvedTests, workFolder.resolve("improved"));

        // A wrong program that passes the tests shows that the tests are too weak.
        String wrongProgram = Files.readString(ourFiles.resolve("WrongProgram.java"));
        boolean passesDataset = passes(wrongProgram, problem.test(), workFolder.resolve("wrong-dataset"));
        boolean passesImproved = passes(wrongProgram, improvedTests, workFolder.resolve("wrong-improved"));
        bugs.add(problem.task_id() + ",WrongProgram,dataset," + passesDataset);
        bugs.add(problem.task_id() + ",WrongProgram,improved," + passesImproved);

        // Mirror tests repeat the dataset's inputs with a change that must not change the answer.
        String mirrorTests = Files.readString(ourFiles.resolve("MirrorTests.java"));
        boolean wrongPassesMirror = passes(wrongProgram, mirrorTests, workFolder.resolve("wrong-mirror"));
        boolean referencePassesMirror =
                passes(problem.referenceSolution(), mirrorTests, workFolder.resolve("reference-mirror"));
        bugs.add(problem.task_id() + ",WrongProgram,mirror," + wrongPassesMirror);
        bugs.add(problem.task_id() + ",reference solution,mirror," + referencePassesMirror);

        // For two of the problems, the reference solution itself gives a wrong answer.
        Path bugFile = ourFiles.resolve("ReferenceBug.java");
        if (Files.exists(bugFile)) {
            String bugTest = Files.readString(bugFile);
            boolean passesBugTest = passes(problem.referenceSolution(), bugTest, workFolder.resolve("bug"));
            bugs.add(problem.task_id() + ",reference solution,ReferenceBug," + passesBugTest);
        }
    }

    private static boolean passes(String solution, String tests, Path folder) throws Exception {
        JavaRunner.compile(solution, tests, folder);
        return JavaRunner.testsPass(folder);
    }

    /** Runs all three techniques on one set of tests. */
    private static void measure(Problem problem, String name, String tests, Path folder) throws Exception {
        if (!passes(problem.referenceSolution(), tests, folder)) {
            throw new IllegalStateException("The reference solution must pass the " + name + " tests");
        }
        String start = problem.task_id() + "," + name + ",";

        Coverage coverage = CoverageAnalyzer.measure(folder);

        List<Mutant> mutants = MutationAnalyzer.findMutants(folder);
        int detected = 0;
        for (Mutant mutant : mutants) {
            if (mutant.detected()) {
                detected++;
            } else {
                survivors.add(start + mutant.line() + "," + mutant.status() + "," + mutant.description());
            }
        }

        List<String> inputs = InputAnalyzer.recordInputs(problem, tests, folder.resolve("inputs"));
        var rules = InputAnalyzer.categories(problem.task_id());
        int tested = 0;
        for (String category : rules.keySet()) {
            long count = inputs.stream().filter(rules.get(category)).count();
            categories.add(start + category + "," + count);
            if (count > 0) {
                tested++;
            }
        }

        summary.add(start + inputs.size()
                + "," + coverage.coveredLines() + "," + coverage.totalLines()
                + "," + withPercent(coverage.coveredBranches(), coverage.totalBranches())
                + "," + withPercent(detected, mutants.size())
                + "," + withPercent(tested, rules.size()));
    }

    /** Returns three columns: the part, the total and the percentage, such as "3,4,75.0". */
    private static String withPercent(int part, int total) {
        double percent = Math.round(1000.0 * part / total) / 10.0;
        return part + "," + total + "," + percent;
    }
}
