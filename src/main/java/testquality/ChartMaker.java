package testquality;

import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.style.Styler;

/** Draws the charts from summary.csv, so they always match the results. */
public class ChartMaker {

    private static final List<String> PROBLEMS = List.of("148 bf", "126 isSorted", "127 intersection");
    private static final Color BLUE = new Color(0x257DE0);
    private static final Color ORANGE = new Color(0xF47230);
    private static final Color GREEN = new Color(0x00B894);
    private static final Color LIGHT_BLUE = new Color(0x84B9F3);
    private static final Color DARK_BLUE = new Color(0x1757AC);

    public static void drawAll(Path results) throws IOException {
        List<String> table = Files.readAllLines(results.resolve("summary.csv"));

        CategoryChart quality = newChart("Quality of the dataset's tests");
        quality.addSeries("Branch coverage", PROBLEMS, column(table, "dataset", "branch_percent"));
        quality.addSeries("Mutants detected", PROBLEMS, column(table, "dataset", "mutation_percent"));
        quality.addSeries("Input categories tested", PROBLEMS, column(table, "dataset", "category_percent"));
        save(quality, results.resolve("dataset_quality.png"), BLUE, ORANGE, GREEN);

        CategoryChart mutation = newChart("Mutants detected");
        mutation.addSeries("Dataset tests", PROBLEMS, column(table, "dataset", "mutation_percent"));
        mutation.addSeries("Improved tests", PROBLEMS, column(table, "improved", "mutation_percent"));
        save(mutation, results.resolve("mutants_before_after.png"), LIGHT_BLUE, DARK_BLUE);

        CategoryChart inputs = newChart("Input categories tested");
        inputs.addSeries("Dataset tests", PROBLEMS, column(table, "dataset", "category_percent"));
        inputs.addSeries("Improved tests", PROBLEMS, column(table, "improved", "category_percent"));
        save(inputs, results.resolve("inputs_before_after.png"), LIGHT_BLUE, DARK_BLUE);
    }

    /** Reads one column of the table, using only the rows for the given tests. */
    private static List<Double> column(List<String> table, String tests, String columnName) {
        int column = List.of(table.get(0).split(",")).indexOf(columnName);
        List<Double> values = new ArrayList<>();
        for (String row : table) {
            String[] cells = row.split(",");
            if (cells[1].equals(tests)) {
                values.add(Double.parseDouble(cells[column]));
            }
        }
        return values;
    }

    private static CategoryChart newChart(String title) {
        return new CategoryChartBuilder().width(600).height(330).title(title).yAxisTitle("Percent").build();
    }

    private static void save(CategoryChart chart, Path file, Color... colors) throws IOException {
        chart.getStyler().setSeriesColors(colors);
        chart.getStyler().setYAxisMin(0.0);
        chart.getStyler().setYAxisMax(110.0);
        chart.getStyler().setAvailableSpaceFill(0.6);
        chart.getStyler().setLabelsVisible(true);
        chart.getStyler().setLabelsPosition(1.06);
        chart.getStyler().setLabelsFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        chart.getStyler().setLegendPosition(Styler.LegendPosition.OutsideS);
        chart.getStyler().setLegendLayout(Styler.LegendLayout.Horizontal);
        chart.getStyler().setLegendBorderColor(Color.WHITE);
        chart.getStyler().setChartBackgroundColor(Color.WHITE);
        chart.getStyler().setPlotBorderVisible(false);
        chart.getStyler().setPlotGridVerticalLinesVisible(false);
        // XChart does not clear an old file first, which can leave old data at the end.
        Files.deleteIfExists(file);
        BitmapEncoder.saveBitmapWithDPI(chart, file.toString(), BitmapEncoder.BitmapFormat.PNG, 300);
    }
}
