package testquality;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import org.jacoco.agent.AgentJar;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IClassCoverage;
import org.jacoco.core.tools.ExecFileLoader;

/** Measures line and branch coverage with JaCoCo. */
public class CoverageAnalyzer {

    public record Coverage(int coveredLines, int totalLines, int coveredBranches, int totalBranches) {
    }

    public static Coverage measure(Path folder) throws Exception {
        File agent = folder.resolve("jacocoagent.jar").toFile();
        File recording = folder.resolve("jacoco.exec").toFile();
        AgentJar.extractTo(agent);
        // JaCoCo adds to an existing recording, so remove the one from an earlier run.
        Files.deleteIfExists(recording.toPath());

        // Run the tests while the JaCoCo agent records which code is used.
        if (!JavaRunner.testsPass(folder, "-javaagent:" + agent + "=destfile=" + recording)) {
            throw new IllegalStateException("The tests failed while measuring coverage in " + folder);
        }

        // Compare the recording with the compiled solution.
        ExecFileLoader loader = new ExecFileLoader();
        loader.load(recording);
        CoverageBuilder builder = new CoverageBuilder();
        new Analyzer(loader.getExecutionDataStore(), builder)
                .analyzeAll(folder.resolve("Solution.class").toFile());
        IClassCoverage solution = builder.getClasses().iterator().next();
        return new Coverage(
                solution.getLineCounter().getCoveredCount(), solution.getLineCounter().getTotalCount(),
                solution.getBranchCounter().getCoveredCount(), solution.getBranchCounter().getTotalCount());
    }
}
