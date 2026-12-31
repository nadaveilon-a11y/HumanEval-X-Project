package testquality;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** One HumanEval-X problem. The field names are the ones used in the dataset file. */
public record Problem(String task_id, String prompt, String canonical_solution, String test) {

    /** Finds a problem in the dataset file, which holds one JSON object per line. */
    public static Problem load(Path datasetFile, String taskId) throws IOException {
        for (String line : Files.readAllLines(datasetFile)) {
            Problem problem = new Gson().fromJson(line, Problem.class);
            if (problem.task_id().equals(taskId)) {
                return problem;
            }
        }
        throw new IllegalArgumentException("Problem not found: " + taskId);
    }

    /** The full code of the reference solution. */
    public String referenceSolution() {
        return prompt + canonical_solution;
    }
}
