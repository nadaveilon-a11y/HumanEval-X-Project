# How good are the tests in HumanEval-X?

HumanEval-X is a benchmark that checks code written by AI models. This project measures how good its
tests are for three Java problems, and shows wrong programs that pass them.

| Problem | Difficulty | Task |
|---|---|---|
| Java/148 `bf` | Easy | Which planets are between two given planets? |
| Java/126 `isSorted` | Medium | Is a list in ascending order, with no number more than twice? |
| Java/127 `intersection` | Harder | Is the length of the overlap of two intervals a prime number? |

## Main findings

- One wrong program for each problem passes all of the dataset's tests, even where branch coverage is 100%.
- `intersection` has the lowest mutation score: its tests detect 7 of 14 mutants, and all 14 with our added cases.
- Two of the three reference solutions give a wrong answer for large numbers.

## Setup

You need a **JDK, version 17 or newer**, and an internet connection for the first run. Everything else
is downloaded automatically, including Maven. The project was tested with JDK 25 on Windows 11.

If Java is not found, set the `JAVA_HOME` environment variable to the folder of your JDK.

The path of the project folder should contain only English letters. Otherwise, Java or PIT may not
find the files of the tool.

## Run

Run one command in the project folder. It repeats the whole evaluation and takes less than a minute
after the first run.

Windows:

```
.\mvnw.cmd compile exec:exec
```

Mac or Linux:

```
sh mvnw compile exec:exec
```

If you already have Maven 3.9 or newer, you can use `mvn compile exec:exec` instead.

### Tests of the tool (optional)

The tool also has a few small tests of its own. They check that it puts inputs in the right categories, and
they are not needed to reproduce the results. To run them, use `test` instead of `compile exec:exec`, for
example `.\mvnw.cmd test`.

### If the command fails

If it fails with "Could not find or load main class", an open code editor may be rebuilding the project
at the same moment. Close the editor and run the command again.

If it fails with "No compiler is provided in this environment", Maven is using an old Java or a JRE, which
has no compiler. Set `JAVA_HOME` to the folder of a JDK, version 17 or newer.

## Results

The command writes these files to the `results` folder:

| File | Content |
|---|---|
| `summary.csv` | Coverage, mutation score and input categories for each set of tests |
| `surviving_mutants.csv` | Every mutant that the tests did not detect |
| `input_categories.csv` | How many test cases belong to each kind of input |
| `bugs.csv` | Whether the wrong programs and the reference solutions pass the tests, including the mirror tests |
| `examples.csv` | The expected and actual answers for the examples in the report |
| `dataset_quality.png` | Chart: the three measures for the dataset's tests |
| `mutants_before_after.png` | Chart: mutants detected by the dataset's tests and by our improved tests |
| `inputs_before_after.png` | Chart: input categories tested by the dataset's tests and by our improved tests |

## How it works

For each problem, the tool measures the dataset's tests and our improved tests in three ways:

1. **Code coverage** (JaCoCo): how many lines and branches of the reference solution do the tests run?
2. **Mutation testing** (PIT): how many small changes to the reference solution do the tests detect?
3. **Input-space analysis**: which kinds of input (normal, boundary, empty, invalid, large) do the tests use?

It also runs a wrong program against both sets of tests, and runs **mirror tests** (known as metamorphic
testing). They repeat the dataset's inputs with a change that must not change the answer, such as swapping the
two planets.

| Folder | Content |
|---|---|
| `src` | The evaluation tool and its tests. Start reading at `App.java`. |
| `data` | The Java part of HumanEval-X, unmodified |
| `experiments` | Our improved tests, wrong programs, mirror tests, tests that show bugs in the reference solutions, and the examples from the report |
| `results` | The output of the tool |

## Dependencies

Maven downloads these libraries. The versions are set in `pom.xml`.

| Library | Used for |
|---|---|
| [JaCoCo](https://www.jacoco.org/jacoco/) | Code coverage |
| [PIT](https://pitest.org/) | Mutation testing |
| [JUnit 4](https://junit.org/junit4/) | Lets PIT run the tests, and tests our tool |
| [Gson](https://github.com/google/gson) | Reading the dataset |
| [XChart](https://knowm.org/open-source/xchart/) | Drawing the charts |

Dataset: [HumanEval-X](https://huggingface.co/datasets/THUDM/humaneval-x), Apache License 2.0.
